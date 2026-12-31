package app.aapam.patches.idfc.privacy

import app.aapam.patches.idfc.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val PRIVACY_HELPER = "Lapp/aapam/extension/idfc/IdfcPrivacyHelper;"

private fun invokeFilter(reg: Int, ref: ImmutableMethodReference): BuilderInstruction =
    if (reg < 16) {
        BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, reg, 0, 0, 0, 0, ref)
    } else {
        BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, reg, 1, ref)
    }

@Suppress("unused")
val hideInstalledAppsPatch = patch(
    name = "Hide installed apps from fingerprinting",
    description = "Filters PackageManager.getInstalledApplications so fingerprinting SDKs only see standard Android/Google apps and IDFC itself.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_IDFC)
    extendWith("extensions/extension.mpe")

    execute {
        val filterRef = ImmutableMethodReference(
            PRIVACY_HELPER,
            "filterInstalledApps",
            listOf("Ljava/util/List;"),
            "Ljava/util/List;",
        )
        methodCall(
            definingClass = "Landroid/content/pm/PackageManager;",
            name = "getInstalledApplications",
            parameters = listOf("I"),
            returnType = "Ljava/util/List;",
        ).matchAllMethodIndicesForEach { callIdx ->
            val moveIdx = callIdx + 1
            val moveInsn = getInstruction(moveIdx)
            if (moveInsn.opcode != Opcode.MOVE_RESULT_OBJECT) return@matchAllMethodIndicesForEach
            val listReg = (moveInsn as OneRegisterInstruction).registerA
            addInstructions(
                moveIdx + 1,
                listOf(
                    invokeFilter(listReg, filterRef),
                    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, listReg),
                ),
            )
        }
    }
}
