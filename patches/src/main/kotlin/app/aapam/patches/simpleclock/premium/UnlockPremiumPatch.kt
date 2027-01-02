package app.aapam.patches.simpleclock.premium

import app.aapam.patches.simpleclock.shared.Constants
import app.aapam.patches.simpleclock.shared.SimpleClockCachedPremiumFingerprint
import app.aapam.patches.simpleclock.shared.SimpleClockEntitlementPremiumFingerprint
import app.aapam.patches.simpleclock.shared.SimpleClockLegacyPremiumFingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Enables all local premium entitlement gates in Simple Clock.",
) {
    compatibleWith(Constants.COMPATIBILITY_SIMPLE_CLOCK)

    execute {
        SimpleClockLegacyPremiumFingerprint.method.returnEarly(true)
        SimpleClockEntitlementPremiumFingerprint.method.returnEarly(true)
        SimpleClockCachedPremiumFingerprint.method.returnEarly(true)
    }
}
