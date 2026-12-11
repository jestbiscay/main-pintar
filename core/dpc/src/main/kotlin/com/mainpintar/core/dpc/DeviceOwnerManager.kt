package com.mainpintar.core.dpc

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log

/**
 * DeviceOwnerManager - wraps DevicePolicyManager calls used for hardening.
 *
 * Capabilities unlocked only when the app is Device Owner:
 *  - setUninstallBlocked(packageName, true)  -> child cannot uninstall
 *  - setLockTaskPackages(...)                -> kiosk mode
 *  - addUserRestriction(DISALLOW_SAFE_BOOT)  -> no safe-mode bypass
 *  - setStatusBarDisabled(true)              -> no notification-shade escape
 *  - setKeyguardDisabled(false)              -> keep lock screen
 */
class DeviceOwnerManager(private val context: Context) {

    private val dpm: DevicePolicyManager? =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager

    private val admin: ComponentName = MainPintarDeviceAdminReceiver.componentName(context)

    val isDeviceOwner: Boolean
        get() = dpm?.isDeviceOwnerApp(context.packageName) == true

    val isProfileOwner: Boolean
        get() = dpm?.isProfileOwnerApp(context.packageName) == true

    val isAdminActive: Boolean
        get() = dpm?.isAdminActive(admin) == true

    /** Block uninstall of this app. Requires Device Owner. */
    fun blockSelfUninstall(): Boolean {
        val manager = dpm ?: return false
        if (!isDeviceOwner) return false
        return runCatching {
            manager.setUninstallBlocked(admin, context.packageName, true)
            true
        }.getOrElse {
            Log.e(TAG, "blockSelfUninstall failed", it)
            false
        }
    }

    fun unblockSelfUninstall(): Boolean {
        val manager = dpm ?: return false
        if (!isDeviceOwner) return false
        return runCatching {
            manager.setUninstallBlocked(admin, context.packageName, false)
            true
        }.getOrDefault(false)
    }

    /** Apply the baseline hardening policy. Safe to call repeatedly. */
    fun applyBaselinePolicy(): Boolean {
        val manager = dpm ?: return false
        if (!isDeviceOwner) {
            Log.w(TAG, "applyBaselinePolicy skipped: not device owner")
            return false
        }
        return runCatching {
            // 1. Cannot uninstall
            manager.setUninstallBlocked(admin, context.packageName, true)

            // 2. No safe boot (prevents bypass by booting into safe mode)
            manager.addUserRestriction(admin, android.os.UserManager.DISALLOW_SAFE_BOOT)

            // 3. No factory reset by child
            manager.addUserRestriction(admin, android.os.UserManager.DISALLOW_FACTORY_RESET)

            // 4. No adding/removing accounts
            manager.addUserRestriction(admin, android.os.UserManager.DISALLOW_ADD_USER)
            manager.addUserRestriction(admin, android.os.UserManager.DISALLOW_REMOVE_USER)

            // 5. No mounting physical media
            manager.addUserRestriction(admin, android.os.UserManager.DISALLOW_MOUNT_PHYSICAL_MEDIA)

            // 6. No USB debugging toggle by child
            manager.addUserRestriction(admin, android.os.UserManager.DISALLOW_DEBUGGING_FEATURES)

            // 7. Keep our own app always allowed in lock task
            manager.setLockTaskPackages(admin, arrayOf(context.packageName))

            // 8. Hide the uninstall UI for our package
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                manager.setUninstallBlocked(admin, context.packageName, true)
            }

            Log.i(TAG, "Baseline device-owner policy applied")
            true
        }.getOrElse {
            Log.e(TAG, "applyBaselinePolicy failed", it)
            false
        }
    }

    /** Enter kiosk / lock-task mode for the given activity. */
    fun startKioskMode(activity: android.app.Activity) {
        if (!isDeviceOwner) return
        runCatching {
            activity.startLockTask()
        }.onFailure { Log.e(TAG, "startLockTask failed", it) }
    }

    fun stopKioskMode(activity: android.app.Activity) {
        runCatching { activity.stopLockTask() }
    }

    /** Suspend a package (e.g. a game) without uninstalling it. */
    fun suspendPackage(packageName: String): Boolean {
        val manager = dpm ?: return false
        if (!isDeviceOwner) return false
        return runCatching {
            manager.setPackagesSuspended(admin, arrayOf(packageName), true)
            true
        }.getOrDefault(false)
    }

    fun unsuspendPackage(packageName: String): Boolean {
        val manager = dpm ?: return false
        if (!isDeviceOwner) return false
        return runCatching {
            manager.setPackagesSuspended(admin, arrayOf(packageName), false)
            true
        }.getOrDefault(false)
    }

    /** Hide an app from the launcher (API 21+). */
    fun setApplicationHidden(packageName: String, hidden: Boolean): Boolean {
        val manager = dpm ?: return false
        if (!isDeviceOwner) return false
        return runCatching {
            manager.setApplicationHidden(admin, packageName, hidden)
        }.getOrDefault(false)
    }

    /** Wipe app data on uninstall attempt (defence in depth). */
    fun wipeDeviceData(): Boolean {
        val manager = dpm ?: return false
        if (!isDeviceOwner) return false
        return runCatching {
            manager.wipeData(0)
            true
        }.getOrDefault(false)
    }

    companion object {
        const val TAG = "EarnedDPC"
    }
}

