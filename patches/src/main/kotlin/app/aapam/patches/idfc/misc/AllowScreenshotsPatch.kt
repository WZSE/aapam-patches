package app.aapam.patches.idfc.misc

import app.aapam.patches.idfc.shared.Constants
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val FLAG_SECURE = 0x2000L

internal object SetWindowSecureFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/view/Window;"),
    returnType = "V",
    filters = listOf(
        literal(FLAG_SECURE),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "setFlags",
            parameters = listOf("I", "I"),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object ReactModalSecureFlagFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/react/views/modal/ReactModalHostView;",
    name = "showOrUpdate",
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(
        literal(FLAG_SECURE),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "setFlags",
            parameters = listOf("I", "I"),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
    ),
)

@Suppress("unused")
val allowScreenshotsPatch = patch(
    name = "Allow screenshots",
    description = "Removes FLAG_SECURE from IDFC app windows and modals so screenshots and screen recording work.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_IDFC)

    execute {
        SetWindowSecureFingerprint.method.returnEarly()

        ReactModalSecureFlagFingerprint.matchOrNull()?.let { match ->
            val literalIdx = match.instructionMatches.first().index
            val reg = match.method.getInstruction<OneRegisterInstruction>(literalIdx).registerA
            match.method.replaceInstruction(
                literalIdx,
                BuilderInstruction11n(Opcode.CONST_4, reg, 0),
            )
        }
    }
}
