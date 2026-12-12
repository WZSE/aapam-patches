package app.aapam.patches.hotstar.misc

import app.aapam.patches.hotstar.shared.Constants
import app.aapam.patches.util.returnEarly
import app.morphe.patcher.patch.patch

@Suppress("unused")
val disableSplashSoundPatch = patch(
    name = "Disable launch sound",
    description = "Disables the splash loading sound when opening JioHotstar.",
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)

    execute {
        SplashSoundPlayFingerprint.method.returnEarly()
    }
}
