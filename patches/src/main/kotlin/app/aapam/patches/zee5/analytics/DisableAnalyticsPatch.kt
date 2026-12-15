package app.aapam.patches.zee5.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.aapam.patches.zee5.shared.AnalyticsTrackEventFingerprint
import app.aapam.patches.zee5.shared.CleverTapInitFingerprint
import app.aapam.patches.zee5.shared.Constants
import app.aapam.patches.zee5.shared.FirebaseInitFingerprint

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Disables third-party analytics (CleverTap, Firebase, " +
        "Mixpanel, and videoanalytics) by short-circuiting central event " +
        "dispatch and preventing CleverTap and Firebase Analytics SDKs from " +
        "initializing. No tracking data or advertising ID (GAID) is sent.",
) {
    compatibleWith(Constants.COMPATIBILITY_ZEE5_TV)

    execute {
        // Short-circuit central analytics dispatch.
        AnalyticsTrackEventFingerprint.method.addInstructions(
            0,
            "return-void",
        )

        // Prevent CleverTap SDK initialization.
        CleverTapInitFingerprint.method.addInstructions(
            0,
            "return-void",
        )

        // Prevent Firebase Analytics initialization while keeping the super
        // constructor call intact so the ART verifier accepts the constructor.
        val firebaseInit = FirebaseInitFingerprint.method
        val superCallIndex = firebaseInit.instructions.indexOfFirst { ins ->
            (ins as? ReferenceInstruction)?.reference is MethodReference &&
                (ins.reference as MethodReference).name == "<init>"
        }
        check(superCallIndex >= 0) {
            "Could not locate super constructor call in DefaultFirebaseAnalytics.<init>"
        }
        firebaseInit.addInstructions(superCallIndex + 1, "return-void\n")
    }
}
