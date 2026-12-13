package app.aapam.patches.hotstar.spoof

import app.aapam.patches.hotstar.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HEADER_SPOOF_HELPER =
    "Lapp/aapam/extension/hotstar/HeaderSpoofHelper;"
private const val REQUEST_BUILDER_TYPE = "Lokhttp3/Request\$Builder;"
private val HEADER_METHOD_NAMES = setOf("addHeader", "header")

/**
 * Intercepts `OkHttp Request.Builder.addHeader(String, String)` and `header(String, String)` calls
 * in [method] and rewrites TV platform/client headers to mobile client values before they are added.
 */
private fun hookRequestBuilderHeaders(method: MutableMethod) {
    val hookIndices = method.instructions.mapIndexedNotNull { index, instruction ->
        if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return@mapIndexedNotNull null
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@mapIndexedNotNull null
        if (ref.definingClass != REQUEST_BUILDER_TYPE ||
            ref.name !in HEADER_METHOD_NAMES ||
            ref.parameterTypes.size != 2
        ) {
            return@mapIndexedNotNull null
        }
        val regs = instruction as? FiveRegisterInstruction ?: return@mapIndexedNotNull null
        index to (regs.registerD to regs.registerE)
    }

    check(hookIndices.isNotEmpty()) {
        "No Request.Builder header calls found in ${method.definingClass}->${method.name}"
    }

    for ((index, regs) in hookIndices.asReversed()) {
        val (nameReg, valueReg) = regs
        method.addInstructions(
            index,
            """
                invoke-static { v$nameReg, v$valueReg }, $HEADER_SPOOF_HELPER->spoofHeaderValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$valueReg
            """,
        )
    }
}

@Suppress("unused")
val spoofMobileClientPatch = bytecodePatch(
    name = "Spoof mobile client headers",
    description = "Spoofs JioHotstar Android TV network headers (X-HS-Platform, X-HS-App, X-HS-Client, " +
        "and User-Agent) to identify as the Android mobile client.",
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    extendWith("extensions/extension.mpe")

    execute {
        val commonIntercept = CommonHeaderInterceptorFingerprint.method
        // Capture current request URL from Chain (p1) before any headers are added.
        commonIntercept.addInstructions(
            0,
            "invoke-static { p1 }, $HEADER_SPOOF_HELPER->setCurrentChain(Ljava/lang/Object;)V",
        )
        hookRequestBuilderHeaders(commonIntercept)
        val returnIndices = commonIntercept.instructions.mapIndexedNotNull { index, instruction ->
            if (instruction.opcode == Opcode.RETURN_OBJECT) index else null
        }
        for (index in returnIndices.asReversed()) {
            commonIntercept.addInstructions(
                index,
                "invoke-static {}, $HEADER_SPOOF_HELPER->clearCurrentUrl()V",
            )
        }
        hookRequestBuilderHeaders(UserAgentInterceptorFingerprint.method)
    }
}
