package app.aapam.extension.hotstar;

/**
 * Rewrites JioHotstar Android TV client identification headers to match the Android mobile client
 * on playback/content requests while preserving TV headers for login/UI endpoints.
 */
public final class HeaderSpoofHelper {

    private static final String MOBILE_PLATFORM = "android";
    private static final String MOBILE_APP_VERSION_CODE = "13332";

    private static final ThreadLocal<String> CURRENT_URL = new ThreadLocal<>();

    private HeaderSpoofHelper() {
    }

    public static void setCurrentChain(Object chain) {
        if (chain == null) {
            CURRENT_URL.remove();
            return;
        }
        try {
            Object req = chain.getClass().getMethod("request").invoke(chain);
            Object url = req.getClass().getMethod("url").invoke(req);
            CURRENT_URL.set(url != null ? url.toString() : null);
        } catch (Throwable ignored) {
            CURRENT_URL.remove();
        }
    }

    private static boolean shouldSpoofCurrentUrl() {
        String url = CURRENT_URL.get();
        if (url == null) {
            return true;
        }
        return !url.contains("/v2/start")
            && !url.contains("/v2/config")
            && !url.contains("/string-store/")
            && !url.contains("/v2/pages/mypage")
            && !url.contains("/v2/pages/detail")
            && !url.contains("/login")
            && !url.contains("/identity")
            && !url.contains("/auth")
            && !url.contains("/qr")
            && !url.contains("/otp")
            && !url.contains("/onboarding");
    }

    public static String spoofHeaderValue(String name, String value) {
        if (name == null || value == null || !shouldSpoofCurrentUrl()) {
            return value;
        }
        if ("X-HS-Platform".equalsIgnoreCase(name)) {
            return MOBILE_PLATFORM;
        }
        if ("X-HS-App".equalsIgnoreCase(name)) {
            return MOBILE_APP_VERSION_CODE;
        }
        if ("X-HS-Client".equalsIgnoreCase(name)) {
            return value
                .replace("platform:androidtv", "platform:android")
                .replace("platform:firetv", "platform:android")
                .replace(";os:dplush;", ";os:Android;");
        }
        if ("User-Agent".equalsIgnoreCase(name) && value.contains(" (Android/")) {
            return value.replaceFirst("\\.\\d+ \\(Android/", "." + MOBILE_APP_VERSION_CODE + " (Android/");
        }
        return value;
    }

    public static void clearCurrentUrl() {
        CURRENT_URL.remove();
    }
}
