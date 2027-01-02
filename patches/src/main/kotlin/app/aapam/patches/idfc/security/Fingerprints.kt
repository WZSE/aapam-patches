package app.aapam.patches.idfc.security

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object TalsecHandlerStartFingerprint : Fingerprint(
    definingClass = "Lcom/talsecreactnativesecurityplugin/TalsecHandler;",
    name = "start",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/talsecreactnativesecurityplugin/TalsecRemoteConfigHandler;",
        "Lcom/talsecreactnativesecurityplugin/TalsecMode;",
    ),
    returnType = "V",
)

internal object TalsecHandlerEmitEventFingerprint : Fingerprint(
    definingClass = "Lcom/talsecreactnativesecurityplugin/TalsecHandler;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("LFd/u;"),
    returnType = "V",
    strings = listOf("event", "appReactContext"),
)

internal object TalsecHandlerMalwareListFingerprint : Fingerprint(
    definingClass = "Lcom/talsecreactnativesecurityplugin/TalsecHandler;",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    parameters = listOf("Ljava/util/List;"),
    returnType = "V",
)
