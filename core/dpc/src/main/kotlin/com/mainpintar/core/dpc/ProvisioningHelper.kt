package com.mainpintar.core.dpc

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log

/**
 * ProvisioningHelper - guides the parent through Device Owner provisioning.
 *
 * Device Owner can only be set on a device with NO accounts and NO existing
 * device owner. Two supported paths:
 *   1. QR code provisioning at first boot (recommended for a dedicated child phone)
 *   2. ADB: `adb shell dpm set-device-owner <pkg>/<receiver>`
 */
class ProvisioningHelper(private val context: Context) {

    fun isProvisioningPossible(): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            ?: return false
        if (dpm.isDeviceOwnerApp(context.packageName)) return false
        // Cannot provision if any accounts exist
        val am = android.accounts.AccountManager.get(context)
        return am.accounts.isEmpty()
    }

    /** Build the QR payload for Android's device-owner provisioning flow. */
    fun buildQrPayload(checksum: String): String {
        val admin = MainPintarDeviceAdminReceiver.componentName(context)
        return """
            {
              "android.app.extra.PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME": "${admin.flattenToString()}",
              "android.app.extra.PROVISIONING_DEVICE_ADMIN_PACKAGE_DOWNLOAD_LOCATION": "https://earnedclone.app/download/latest.apk",
              "android.app.extra.PROVISIONING_DEVICE_ADMIN_PACKAGE_CHECKSUM": "$checksum",
              "android.app.extra.PROVISIONING_SKIP_ENCRYPTION": false,
              "android.app.extra.PROVISIONING_LEAVE_ALL_SYSTEM_APPS_ENABLED": true,
              "android.app.extra.PROVISIONING_ADMIN_EXTRAS_BUNDLE": {
                "role": "child",
                "familyId": ""
              }
            }
        """.trimIndent()
    }

    /** ADB command shown to the parent for manual provisioning. */
    fun adbCommand(): String {
        val admin = MainPintarDeviceAdminReceiver.componentName(context)
        return "adb shell dpm set-device-owner ${admin.flattenToString()}"
    }

    /** Open the system device-admin settings screen. */
    fun openDeviceAdminSettings() {
        val intent = Intent(android.provider.Settings.ACTION_DEVICE_ADMIN_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
            .onFailure { Log.e(TAG, "Cannot open device admin settings", it) }
    }

    /** Request device admin (non-owner) activation. */
    fun requestDeviceAdmin(activity: android.app.Activity, requestCode: Int = 1001) {
        val admin = MainPintarDeviceAdminReceiver.componentName(context)
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
            .putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Earned memerlukan izin admin perangkat agar anak tidak bisa menghapus aplikasi."
            )
        activity.startActivityForResult(intent, requestCode)
    }

    companion object {
        const val TAG = "EarnedDPC"
    }
}

