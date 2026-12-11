package app.aapam.patches.hotstar.spoof

import app.morphe.patcher.Fingerprint

internal object CommonHeaderInterceptorFingerprint : Fingerprint(
    returnType = "Lokhttp3/Response;",
    parameters = listOf("Lokhttp3/Interceptor\$Chain;"),
    strings = listOf("X-HS-Client", "X-HS-Platform", "X-HS-App"),
)

internal object UserAgentInterceptorFingerprint : Fingerprint(
    returnType = "Lokhttp3/Response;",
    parameters = listOf("Lokhttp3/Interceptor\$Chain;"),
    strings = listOf("User-Agent", " (Android/"),
)
