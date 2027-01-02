package app.aapam.patches.simpleclock.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SIMPLE_CLOCK = Compatibility(
        packageName = "com.wssc.simpleclock",
        name = "Simple Clock",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1E88E5,
        targets = listOf(
            AppTarget(
                version = "1.5.5.9",
                minSdk = 32,
            ),
            AppTarget(
                version = null,
                minSdk = 32,
                isExperimental = true,
            ),
        ),
    )
}
