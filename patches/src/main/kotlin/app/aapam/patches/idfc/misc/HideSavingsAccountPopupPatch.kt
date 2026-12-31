package app.aapam.patches.idfc.misc

import app.aapam.patches.idfc.shared.Constants
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val PROMO_HELPER = "Lapp/aapam/extension/idfc/IdfcPromoHelper;"

internal object LaunchFlutterModuleFingerprint : Fingerprint(
    definingClass = "Lcom/fluttermodulenative/FlutterModuleNativeModule;",
    name = "launchFlutterModule",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
)

@Suppress("unused")
val hideSavingsAccountPopupPatch = patch(
    name = "Hide Savings Account promo popup",
    description = "Blocks the recurring OneClickSA / SeamlessSA Savings Account promotional Flutter popup.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_IDFC)
    extendWith("extensions/extension.mpe")

    execute {
        LaunchFlutterModuleFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $PROMO_HELPER->shouldBlockFlutterModule(Ljava/lang/String;Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :cond_allow
                return-void
                :cond_allow
                nop
            """,
        )
    }
}
