package com.mainpintar.core.dpc

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

/**
 * MainPintarDeviceAdminReceiver - Device Owner / Device Admin entry point.
 *
 * This is the core security improvement over the original Earned app:
 * when provisioned as Device Owner, the app can
 *  - block uninstall (setUninstallBlocked)
 *  - prevent app suspension / force-stop
 *  - enforce kiosk (lock task) mode
 *  - keep itself in the foreground allowlist
 */
class MainPintarDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        Log.i(TAG, "Device admin enabled")
    }

    override fun onDisabled(context: Context, intent: Intent) {
        Log.w(TAG, "Device admin disabled - protection weakened")
    }

    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        Log.i(TAG, "Profile provisioning complete")
        DeviceOwnerManager(context).applyBaselinePolicy()
    }

    companion object {
        const val TAG = "EarnedDPC"

        fun componentName(context: Context): ComponentName =
            ComponentName(context, MainPintarDeviceAdminReceiver::class.java)
    }
}

