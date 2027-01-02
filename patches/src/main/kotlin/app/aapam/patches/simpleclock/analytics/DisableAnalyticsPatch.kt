package app.aapam.patches.simpleclock.analytics

import app.aapam.patches.simpleclock.shared.AppMeasurementSetDefaultEventParametersFingerprint
import app.aapam.patches.simpleclock.shared.Constants
import app.aapam.patches.simpleclock.shared.FirebaseAnalyticsLogEventFingerprint
import app.aapam.patches.simpleclock.shared.FirebaseAnalyticsSetCurrentScreenFingerprint
import app.aapam.patches.simpleclock.shared.FirebaseAnalyticsSetUserPropertyFingerprint
import app.aapam.patches.simpleclock.shared.RevenueCatDiagnosticsOnEventTrackedFingerprint
import app.aapam.patches.simpleclock.shared.RevenueCatDiagnosticsSyncFingerprint
import app.aapam.patches.simpleclock.shared.RevenueCatDiagnosticsTrackEventFingerprint
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import org.w3c.dom.Element

private val TRACKING_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

private val MEASUREMENT_COMPONENTS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
    "com.google.firebase.sessions.SessionLifecycleService",
)

private val TELEMETRY_REGISTRARS = setOf(
    "com.google.firebase.components:com.google.firebase.sessions.FirebaseSessionsRegistrar",
    "com.google.firebase.components:com.google.firebase.analytics.connector.internal.AnalyticsConnectorRegistrar",
)

private val ANALYTICS_OPT_OUT_META_DATA = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
)

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Disables Firebase Analytics, Crashlytics, Firebase Sessions, advertising ID collection, measurement services, and RevenueCat diagnostics.",
) {
    compatibleWith(Constants.COMPATIBILITY_SIMPLE_CLOCK)

    execute {
        // 1. Short-circuit FirebaseAnalytics reporting calls while keeping getInstance() intact.
        FirebaseAnalyticsLogEventFingerprint.method.returnEarly()
        FirebaseAnalyticsSetUserPropertyFingerprint.method.returnEarly()
        FirebaseAnalyticsSetCurrentScreenFingerprint.method.returnEarly()
        AppMeasurementSetDefaultEventParametersFingerprint.method.returnEarly()

        // 2. Disable RevenueCat diagnostics tracking & syncing (purchases/entitlements untouched).
        RevenueCatDiagnosticsTrackEventFingerprint.method.returnEarly()
        RevenueCatDiagnosticsSyncFingerprint.method.returnEarly()
        RevenueCatDiagnosticsOnEventTrackedFingerprint.method.returnEarly()

        // 3. Harden AndroidManifest.xml: strip tracking permissions, disable measurement
        // components, and set official Firebase/Google Measurement opt-out flags.
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement ?: return@use
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: return@use

            val nodes = manifest.getElementsByTagName("*")
            val toRemove = mutableListOf<Element>()
            val existingMetaData = mutableMapOf<String, Element>()

            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                val androidName = el.getAttribute("android:name")
                when (el.tagName) {
                    "uses-permission" -> {
                        if (androidName in TRACKING_PERMISSIONS) {
                            toRemove.add(el)
                        }
                    }

                    "receiver", "service" -> {
                        if (androidName in MEASUREMENT_COMPONENTS) {
                            el.setAttribute("android:enabled", "false")
                        }
                    }

                    "meta-data" -> {
                        if (androidName in TELEMETRY_REGISTRARS) {
                            toRemove.add(el)
                        } else if (el.parentNode === application && androidName in ANALYTICS_OPT_OUT_META_DATA) {
                            existingMetaData[androidName] = el
                        }
                    }
                }
            }

            toRemove.forEach { it.parentNode?.removeChild(it) }

            for ((key, value) in ANALYTICS_OPT_OUT_META_DATA) {
                val existing = existingMetaData[key]
                if (existing != null) {
                    existing.setAttribute("android:value", value)
                } else {
                    val metaData = document.createElement("meta-data")
                    metaData.setAttribute("android:name", key)
                    metaData.setAttribute("android:value", value)
                    application.appendChild(metaData)
                }
            }
        }
    }
}
