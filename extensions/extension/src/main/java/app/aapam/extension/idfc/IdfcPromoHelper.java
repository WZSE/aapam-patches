package app.aapam.extension.idfc;

import org.json.JSONObject;

import java.util.Locale;

/**
 * Blocks recurring promotional Flutter overlays (such as the OneClickSA / SeamlessSA
 * Savings Account popup shown over Credit Card screens) before a FlutterEngine or
 * DialogFragment is instantiated.
 */
@SuppressWarnings("unused")
public final class IdfcPromoHelper {

    private IdfcPromoHelper() {
    }

    public static boolean shouldBlockFlutterModule(String routeName, String jsonData) {
        if (isSavingsAccountPromoTarget(routeName)) {
            return true;
        }
        if (jsonData != null && !jsonData.isEmpty()) {
            try {
                String route = new JSONObject(jsonData).optString("route", "");
                if (isSavingsAccountPromoTarget(route)) {
                    return true;
                }
            } catch (Throwable ignored) {
                // Ignore malformed JSON; launchFlutterModule handles it separately.
            }
        }
        return false;
    }

    private static boolean isSavingsAccountPromoTarget(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        String lower = value.toLowerCase(Locale.ROOT);
        return lower.contains("oneclicksa")
                || lower.contains("one_click_sa")
                || lower.contains("seamlesssa")
                || lower.contains("acesa");
    }
}
