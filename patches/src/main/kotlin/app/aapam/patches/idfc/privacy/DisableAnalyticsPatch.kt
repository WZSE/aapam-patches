package app.aapam.patches.idfc.privacy

import app.aapam.patches.idfc.shared.Constants
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"
private const val CLEVERTAP_MODULE = "Lcom/clevertap/react/CleverTapModule;"

private val CLEVERTAP_BLOCKED_METHODS = setOf(
    "recordEvent",
    "recordScreenView",
    "recordChargedEvent",
    "onUserLogin",
    "profileSet",
    "profileSetMultiValues",
    "profileAddMultiValue",
    "profileAddMultiValues",
    "profileIncrementValueForKey",
    "profileDecrementValueForKey",
    "enableDeviceNetworkInfoReporting",
    "enablePersonalization",
    "pushInstallReferrer",
    "pushDisplayUnitClickedEventForID",
    "pushDisplayUnitViewedEventForID",
)

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics & tracking",
    description = "Disables AppsFlyer attribution and CleverTap event/profile tracking without affecting banking features.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_IDFC)

    execute {
        // 1. No-op AppsFlyerLib concrete implementation start() and logEvent() methods.
        val appsFlyerImpls = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.superclass == APPSFLYER_LIB) {
                appsFlyerImpls.add(classDef.type)
            }
        }
        check(appsFlyerImpls.isNotEmpty()) { "No concrete $APPSFLYER_LIB implementation found" }
        for (implType in appsFlyerImpls) {
            val mutableClass = mutableClassDefBy(implType)
            mutableClass.methods
                .filter { it.returnType == "V" && (it.name == "start" || it.name == "logEvent") }
                .forEach { it.returnEarly() }
        }

        // 2. No-op CleverTap React Native tracking methods (leaving Callback-based getters intact).
        val cleverTapClass = mutableClassDefBy(CLEVERTAP_MODULE)
        cleverTapClass.methods
            .filter { it.returnType == "V" && it.name in CLEVERTAP_BLOCKED_METHODS }
            .forEach { it.returnEarly() }
    }
}
