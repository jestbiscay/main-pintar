package com.mainpintar.core.integrity

/**
 * IntegrityEvaluator - turns raw signals into a pass/fail report.
 * Fail-closed policy: any CRITICAL issue disables earning.
 */
class IntegrityEvaluator(
    private val policy: Policy = Policy()
) {

    data class Policy(
        val blockOnRoot: Boolean = true,
        val blockOnEmulator: Boolean = true,
        val blockOnFrida: Boolean = true,
        val blockOnXposed: Boolean = true,
        val blockOnSignatureMismatch: Boolean = true,
        val blockOnDebuggable: Boolean = true,
        val requireUsageAccess: Boolean = true,
        val requireOverlay: Boolean = true,
        val requireNotifications: Boolean = true,
        val requireScreenLock: Boolean = false,
        val requirePlayStoreInstall: Boolean = false,
        val requireDeviceOwner: Boolean = false
    )

    fun evaluate(signals: IntegritySignals): IntegrityReport {
        val issues = mutableListOf<IntegrityIssue>()

        if (policy.blockOnRoot && signals.isRooted) {
            issues += IntegrityIssue(IncidentKind.ROOT_DETECTED, Severity.CRITICAL,
                "Perangkat terdeteksi sudah di-root", fixable = false)
        }
        if (policy.blockOnEmulator && signals.isEmulator) {
            issues += IntegrityIssue(IncidentKind.EMULATOR_DETECTED, Severity.CRITICAL,
                "Aplikasi berjalan di emulator", fixable = false)
        }
        if (policy.blockOnFrida && signals.isFridaDetected) {
            issues += IntegrityIssue(IncidentKind.FRIDA_DETECTED, Severity.CRITICAL,
                "Alat instrumentasi (Frida) terdeteksi", fixable = false)
        }
        if (policy.blockOnXposed && signals.isXposedDetected) {
            issues += IntegrityIssue(IncidentKind.TAMPER_DETECTED, Severity.CRITICAL,
                "Framework hooking (Xposed) terdeteksi", fixable = false)
        }
        if (policy.blockOnSignatureMismatch && !signals.appSignatureValid) {
            issues += IntegrityIssue(IncidentKind.SIGNATURE_MISMATCH, Severity.CRITICAL,
                "Tanda tangan aplikasi tidak valid", fixable = false)
        }
        if (policy.blockOnDebuggable && signals.isDebuggable) {
            issues += IntegrityIssue(IncidentKind.TAMPER_DETECTED, Severity.CRITICAL,
                "Build debug terdeteksi", fixable = false)
        }
        if (policy.requireUsageAccess && !signals.usageAccess) {
            issues += IntegrityIssue(IncidentKind.PERMISSION_REVOKED, Severity.CRITICAL,
                "Akses penggunaan aplikasi dimatikan", fixable = true)
        }
        if (policy.requireOverlay && !signals.overlayPermission) {
            issues += IntegrityIssue(IncidentKind.PERMISSION_REVOKED, Severity.CRITICAL,
                "Izin tampil di atas aplikasi lain dimatikan", fixable = true)
        }
        if (policy.requireNotifications && !signals.notificationsEnabled) {
            issues += IntegrityIssue(IncidentKind.PERMISSION_REVOKED, Severity.WARNING,
                "Notifikasi dimatikan", fixable = true)
        }
        if (!signals.monitoringServiceRunning) {
            issues += IntegrityIssue(IncidentKind.MONITORING_STOPPED, Severity.CRITICAL,
                "Layanan pemantauan berhenti", fixable = true)
        }
        if (!signals.isPaired) {
            issues += IntegrityIssue(IncidentKind.PROTECTION_OFF, Severity.CRITICAL,
                "Perangkat belum terhubung ke keluarga", fixable = true)
        }
        if (!signals.isSignedIn) {
            issues += IntegrityIssue(IncidentKind.PROTECTION_OFF, Severity.CRITICAL,
                "Pengguna sudah keluar dari akun", fixable = true)
        }
        if (policy.requireScreenLock && !signals.isScreenLockSet) {
            issues += IntegrityIssue(IncidentKind.PROTECTION_OFF, Severity.WARNING,
                "Kunci layar belum diatur", fixable = true)
        }
        if (policy.requirePlayStoreInstall && !signals.installedFromPlayStore) {
            issues += IntegrityIssue(IncidentKind.SIGNATURE_MISMATCH, Severity.WARNING,
                "Aplikasi tidak dipasang dari Play Store", fixable = false)
        }
        if (policy.requireDeviceOwner && !signals.isDeviceOwner) {
            issues += IntegrityIssue(IncidentKind.PROTECTION_OFF, Severity.WARNING,
                "Mode Device Owner belum aktif", fixable = true)
        }
        if (signals.playIntegrityVerdict == PlayIntegrityVerdict.FAILED) {
            issues += IntegrityIssue(IncidentKind.INTEGRITY_FAILED, Severity.CRITICAL,
                "Verifikasi Play Integrity gagal", fixable = false)
        }

        val canEarn = issues.none { it.severity == Severity.CRITICAL }

        return IntegrityReport(
            deviceId = "",
            childId = "",
            failing = issues,
            signals = signals,
            canEarn = canEarn
        )
    }

    fun criticalIssues(report: IntegrityReport): List<IntegrityIssue> =
        report.failing.filter { it.severity == Severity.CRITICAL }

    fun fixableIssues(report: IntegrityReport): List<IntegrityIssue> =
        report.failing.filter { it.fixable }
}

