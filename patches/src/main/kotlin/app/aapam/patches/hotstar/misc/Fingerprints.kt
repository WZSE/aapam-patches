package app.aapam.patches.hotstar.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object SplashSoundPlayFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/SoundPool;",
            name = "play",
        ),
    ),
    custom = { _, classDef ->
        classDef.type.startsWith("Lcom/hotstar/feature/splash/")
    },
)
