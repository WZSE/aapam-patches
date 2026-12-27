package app.aapam.patches.hotstarmobile.misc

import app.aapam.patches.hotstarmobile.shared.Constants
import app.aapam.patches.util.returnEarly
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val MOBILE_LOG_CLASS = "Lapp/aapam/extension/hotstarmobile/MobileLog;"

@Suppress("unused")
val enableMobileLogsPatch = patch(
    name = "Enable logs",
    description = "Logs JioHotstar mobile patch diagnostics (HotstarMute, HotstarTabs) to logcat.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_MOBILE)
    extendWith("extensions/extension.mpe")

    execute {
        val logClass = mutableClassDefBy(MOBILE_LOG_CLASS)
        val method = logClass.methods.firstOrNull {
            it.name == "isEnabled" && it.parameterTypes.isEmpty()
        } ?: error("isEnabled() not found in $MOBILE_LOG_CLASS")

        method.returnEarly(true)
    }
}
