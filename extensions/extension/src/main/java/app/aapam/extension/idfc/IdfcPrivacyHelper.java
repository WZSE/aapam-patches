package app.aapam.extension.idfc;

import android.content.pm.ApplicationInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Sanitizes {@code PackageManager.getInstalledApplications(...)} results used by device
 * fingerprinting SDKs so only standard stock Android / Google packages and the app itself are
 * visible, rather than returning a suspiciously empty list or exposing user-installed apps.
 */
@SuppressWarnings("unused")
public final class IdfcPrivacyHelper {

    private static final String[] FALLBACK_PACKAGES = {
            "com.android.settings",
            "com.android.systemui",
            "com.android.phone",
            "com.google.android.gms",
            "com.android.vending",
            "com.android.chrome",
            "com.idfcfirstbank.optimus",
    };

    private IdfcPrivacyHelper() {
    }

    public static List<ApplicationInfo> filterInstalledApps(List<ApplicationInfo> apps) {
        List<ApplicationInfo> safe = new ArrayList<>();
        if (apps != null) {
            for (ApplicationInfo info : apps) {
                if (info == null || info.packageName == null) continue;
                if (isBenignPackage(info.packageName)) {
                    safe.add(info);
                }
            }
        }
        if (safe.isEmpty()) {
            for (String pkg : FALLBACK_PACKAGES) {
                ApplicationInfo info = new ApplicationInfo();
                info.packageName = pkg;
                info.sourceDir = pkg.equals("com.idfcfirstbank.optimus")
                        ? "/data/app/" + pkg + "/base.apk"
                        : "/system/app/" + pkg + "/base.apk";
                safe.add(info);
            }
        }
        return safe;
    }

    private static boolean isBenignPackage(String pkg) {
        return pkg.equals("android")
                || pkg.equals("com.idfcfirstbank.optimus")
                || pkg.equals("com.whatsapp")
                || pkg.startsWith("com.android.")
                || pkg.startsWith("com.google.android.");
    }
}
