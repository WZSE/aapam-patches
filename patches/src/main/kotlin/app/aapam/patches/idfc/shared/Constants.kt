package app.aapam.patches.idfc.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_IDFC = Compatibility(
        packageName = "com.idfcfirstbank.optimus",
        name = "IDFC FIRST Bank",
        description = "IDFC FIRST Bank Mobile Banking",
        apkFileType = ApkFileType.APKS,
        formFactor = FormFactor.MOBILE,
        appIconColor = 0x9C1D26,
        targets = listOf(
            AppTarget(
                version = "2.80",
                minSdk = 28,
            ),
        ),
    )
}
