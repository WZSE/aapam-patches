package app.aapam.patches.simpleclock.shared

import app.morphe.patcher.Fingerprint

internal object FirebaseAnalyticsLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
)

internal object FirebaseAnalyticsSetUserPropertyFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

internal object FirebaseAnalyticsSetCurrentScreenFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setCurrentScreen",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Ljava/lang/String;", "Ljava/lang/String;"),
)

internal object AppMeasurementSetDefaultEventParametersFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/measurement/internal/AppMeasurementDynamiteService;",
    name = "setDefaultEventParameters",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object RevenueCatDiagnosticsTrackEventFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/common/diagnostics/DiagnosticsTracker;",
    name = "trackEvent",
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/common/diagnostics/DiagnosticsEntry;"),
)

internal object RevenueCatDiagnosticsSyncFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/common/diagnostics/DiagnosticsSynchronizer;",
    name = "syncDiagnosticsFileIfNeeded",
    returnType = "V",
    parameters = emptyList(),
)

internal object RevenueCatDiagnosticsOnEventTrackedFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/common/diagnostics/DiagnosticsSynchronizer;",
    name = "onEventTracked",
    returnType = "V",
    parameters = emptyList(),
)

internal object SimpleClockLegacyPremiumFingerprint : Fingerprint(
    definingClass = "Lag2;",
    name = "c",
    returnType = "Z",
    parameters = emptyList(),
)

internal object SimpleClockEntitlementPremiumFingerprint : Fingerprint(
    definingClass = "Lag2;",
    name = "d",
    returnType = "Z",
    parameters = listOf("Lcom/revenuecat/purchases/CustomerInfo;"),
)

internal object SimpleClockCachedPremiumFingerprint : Fingerprint(
    definingClass = "Lag2;",
    name = "e",
    returnType = "Z",
    parameters = emptyList(),
)
