package app.aapam.patches.idfc.security

import app.aapam.patches.idfc.shared.Constants
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val suppressSecurityLockoutPatch = patch(
    name = "Suppress security lockout",
    description = "Prevents Talsec RASP checks from closing the app on rooted or modified devices.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_IDFC)

    execute {
        TalsecHandlerStartFingerprint.method.returnEarly()
        TalsecHandlerEmitEventFingerprint.method.returnEarly()
        TalsecHandlerMalwareListFingerprint.method.returnEarly()
    }
}
