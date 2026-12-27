package app.aapam.patches.hotstarmobile.ads

import app.aapam.patches.hotstarmobile.shared.Constants
import app.aapam.patches.util.returnEarly
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val AD_BREAK_INTERVENTION_SOURCE =
    "Lcom/hotstar/ui/model/feature/intervention/AdBreakInterventionSource;"
private const val COROUTINE_SINGLETONS =
    "Lkotlin/coroutines/intrinsics/CoroutineSingletons;"

private fun com.android.tools.smali.dexlib2.iface.Method.findKotlinUnitField(): FieldReference? =
    implementation?.instructions?.lastOrNull { insn ->
        if (insn.opcode != Opcode.SGET_OBJECT) return@lastOrNull false
        val ref = (insn as ReferenceInstruction).reference as? FieldReference ?: return@lastOrNull false
        ref.definingClass == ref.type && ref.definingClass != COROUTINE_SINGLETONS
    }?.let { (it as ReferenceInstruction).reference as FieldReference }

private fun com.android.tools.smali.dexlib2.iface.Method.findFailureWrapperCtor(): MethodReference? {
    val insns = implementation?.instructions?.toList() ?: return null
    val msgIdx = insns.indexOfFirst { insn ->
        insn.opcode == Opcode.CONST_STRING &&
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
            "FuseHttpClient config is not set"
    }
    if (msgIdx < 0) return null
    return (msgIdx + 1 until insns.size).firstNotNullOfOrNull { idx ->
        val insn = insns[idx]
        if (insn.opcode != Opcode.INVOKE_DIRECT) return@firstNotNullOfOrNull null
        val ref = (insn as ReferenceInstruction).reference as? MethodReference ?: return@firstNotNullOfOrNull null
        if (ref.name == "<init>" && ref.parameterTypes == listOf("Ljava/lang/Exception;")) ref else null
    }
}

@Suppress("unused")
val removeMobileAdsPatch = patch(
    name = "Remove ads",
    description = "Removes video, live-match, and banner ads across the app.",
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_MOBILE)
    category("Mobile")

    execute {
        // 1. Force AdMetadata flags to disable pre-roll/mid-roll and clear ssaiTag/userSegment.
        val adMetaCtor = MobileAdMetadataConstructorFingerprint.method
        val adMetaOverrides = buildString {
            adMetaCtor.parameterTypes.forEachIndexed { idx, type ->
                val p = idx + 1
                when {
                    idx < 2 && type == "Z" -> appendLine("const/4 p$p, 0x1")
                    idx < 5 && type == "Z" -> appendLine("const/4 p$p, 0x0")
                    type == "Ljava/lang/String;" -> appendLine("const-string p$p, \"\"")
                }
            }
            append("nop")
        }
        adMetaCtor.addInstructions(0, adMetaOverrides)

        // 2. Skip live-ad and SGAI initialization in WatchLiveAdsViewModel.
        MobileWatchLiveAdsInitDataFingerprint.method.returnEarly()
        MobileWatchLiveAdsInitSgaiFingerprint.matchOrNull()?.method?.returnEarly()

        // 3. Skip LiveAdsManager queue, tick loop, and midroll ad requests (returning Kotlin Unit).
        listOf(
            MobileLiveAdsManagerQueueFingerprint,
            MobileLiveAdsManagerTickFingerprint,
            MobileLiveAdsManagerRequestFingerprint,
        ).forEach { fp ->
            fp.matchOrNull()?.method?.let { method ->
                val unitField = method.findKotlinUnitField()
                if (unitField != null) {
                    method.addInstructions(
                        0,
                        """
                            sget-object v0, ${unitField.definingClass}->${unitField.name}:${unitField.type}
                            return-object v0
                        """,
                    )
                }
            }
        }

        // 4. Short-circuit SGAI prefetcher network fetch by returning its own Failure wrapper.
        MobileSgaiPrefetcherFetchFingerprint.matchOrNull()?.method?.let { method ->
            val failureCtor = method.findFailureWrapperCtor()
            if (failureCtor != null) {
                method.addInstructions(
                    0,
                    """
                        new-instance v0, ${failureCtor.definingClass}
                        new-instance v1, Ljava/lang/IllegalStateException;
                        const-string v2, "SGAI ad fetch disabled"
                        invoke-direct { v1, v2 }, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V
                        invoke-direct { v0, v1 }, ${failureCtor.definingClass}-><init>(Ljava/lang/Exception;)V
                        return-object v0
                    """,
                )
            }
        }

        // 5. Collapse Compose DisplayAd widgets (and force its companion boolean check to false).
        MobileDisplayAdComposableFingerprint.matchOrNull()?.let { match ->
            match.method.returnEarly()
            match.classDef.methods.firstOrNull {
                it.returnType == "Z" &&
                    it.parameterTypes == listOf("Lcom/hotstar/bff/models/widget/DisplayAdData;")
            }?.let { helper ->
                mutableClassDefBy(match.classDef).methods
                    .first { it.name == helper.name && it.parameterTypes == helper.parameterTypes }
                    .returnEarly(false)
            }
        }

        // 6. Bypass SGAI client-side HLS manifest tailoring by returning the raw InputStream (p2).
        MobileSgaiManifestTailorFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            "return-object p2",
        )

        // 7. Replace ad-break cue points list with an empty list.
        val cuePoints = MobileAdCuePointsConverterFingerprint.matchOrNull()?.method ?: return@execute
        val cueInsns = cuePoints.instructions
        val fetchIndex = cueInsns.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == AD_BREAK_INTERVENTION_SOURCE && ref.name == "getCuePointsList"
        }
        if (fetchIndex >= 0) {
            val resultIndex = (fetchIndex + 1..minOf(fetchIndex + 3, cueInsns.lastIndex))
                .firstOrNull { cueInsns[it].opcode == Opcode.MOVE_RESULT_OBJECT }
            if (resultIndex != null) {
                val listRegister = cuePoints.getInstruction<OneRegisterInstruction>(resultIndex).registerA
                cuePoints.addInstructions(
                    resultIndex + 1,
                    """
                        invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                        move-result-object v$listRegister
                    """,
                )
            }
        }
    }
}
