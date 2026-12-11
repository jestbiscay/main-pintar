package com.mainpintar.core.integrity

import kotlinx.serialization.Serializable

/**
 * IntegritySignals - raw signals collected from the device.
 * Deliberately stricter than the original app (which had no root/emulator checks).
 */
@Serializable
data class IntegritySignals(
    val usageAccess: Boolean = false,
    val overlayPermission: Boolean = false,
    val notificationsEnabled: Boolean = false,
    val batteryOptimizationIgnored: Boolean = false,
    val backgroundRestricted: Boolean = false,
    val monitoringServiceRunning: Boolean = false,
    val isPaired: Boolean = false,
    val isSignedIn: Boolean = false,
    val isRooted: Boolean = false,
    val isEmulator: Boolean = false,
    val isDebuggable: Boolean = false,
    val isFridaDetected: Boolean = false,
    val isXposedDetected: Boolean = false,
    val isMockLocation: Boolean = false,
    val isDeveloperOptionsOn: Boolean = false,
    val isAdbEnabled: Boolean = false,
    val isScreenLockSet: Boolean = false,
    val isDeviceOwner: Boolean = false,
    val isProfileOwner: Boolean = false,
    val playIntegrityVerdict: PlayIntegrityVerdict = PlayIntegrityVerdict.UNKNOWN,
    val appSignatureValid: Boolean = true,
    val installedFromPlayStore: Boolean = false,
    val collectedAt: Long = System.currentTimeMillis()
)

@Serializable
enum class PlayIntegrityVerdict {
    UNKNOWN,
    MEETS_DEVICE_INTEGRITY,
    MEETS_BASIC_INTEGRITY,
    MEETS_STRONG_INTEGRITY,
    FAILED
}

@Serializable
enum class IncidentKind {
    PROTECTION_OFF,
    MONITORING_STOPPED,
    PERMISSION_REVOKED,
    TAMPER_DETECTED,
    ROOT_DETECTED,
    EMULATOR_DETECTED,
    FRIDA_DETECTED,
    SIGNATURE_MISMATCH,
    INTEGRITY_FAILED,
    HEARTBEAT_MISSED
}

@Serializable
enum class IncidentCause {
    USER_ACTION,
    SYSTEM_ACTION,
    MALICIOUS,
    UNKNOWN
}

@Serializable
enum class ExitReason {
    USER_SIGN_OUT,
    PARENT_REMOVED,
    DEVICE_RELEASED,
    PROTECTION_DISABLED,
    APP_UNINSTALLED,
    CRASH,
    UNKNOWN
}

@Serializable
data class IntegrityIssue(
    val kind: IncidentKind,
    val severity: Severity,
    val message: String,
    val fixable: Boolean = true
)

@Serializable
enum class Severity {
    INFO, WARNING, CRITICAL
}

@Serializable
data class IntegrityReport(
    val deviceId: String,
    val childId: String,
    val failing: List<IntegrityIssue> = emptyList(),
    val signals: IntegritySignals,
    val canEarn: Boolean,
    val reportedAt: Long = System.currentTimeMillis()
)

@Serializable
data class IntegrityIncident(
    val incidentId: String,
    val deviceId: String,
    val kind: IncidentKind,
    val cause: IncidentCause,
    val detectedAt: Long,
    val resolvedAt: Long? = null,
    val details: String? = null
)

@Serializable
data class DeviceRegistration(
    val deviceId: String,
    val childId: String,
    val familyId: String,
    val deviceModel: String,
    val androidVersion: String,
    val appVersion: String,
    val registeredAt: Long,
    val lastHeartbeatAt: Long,
    val isDeviceOwner: Boolean = false
)

@Serializable
data class HeartbeatPolicy(
    val intervalMinutes: Int = 15,
    val graceMinutes: Int = 30,
    val maxMissedBeats: Int = 2
) {
    val graceMillis: Long get() = graceMinutes * 60_000L
    val intervalMillis: Long get() = intervalMinutes * 60_000L
}

