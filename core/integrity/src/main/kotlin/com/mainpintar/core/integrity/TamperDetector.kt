package com.mainpintar.core.integrity

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import java.io.File

/**
 * TamperDetector - hardened checks that the original Earned app did NOT have.
 * This is the main security improvement over the analysed APK.
 */
class TamperDetector(private val context: Context) {

    fun collectSignals(): IntegritySignals = IntegritySignals(
        isRooted = isRooted(),
        isEmulator = isEmulator(),
        isDebuggable = isDebuggable(),
        isFridaDetected = isFridaDetected(),
        isXposedDetected = isXposedDetected(),
        isMockLocation = isMockLocationEnabled(),
        isDeveloperOptionsOn = isDeveloperOptionsOn(),
        isAdbEnabled = isAdbEnabled(),
        isScreenLockSet = isScreenLockSet(),
        appSignatureValid = isSignatureValid(),
        installedFromPlayStore = isInstalledFromPlayStore()
    )

    /** Root detection: su binaries, Magisk paths, writable system partitions. */
    fun isRooted(): Boolean {
        val paths = listOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su",
            "/magisk/.core/bin/su",
            "/sbin/.magisk",
            "/data/adb/magisk",
            "/data/adb/modules"
        )
        if (paths.any { runCatching { File(it).exists() }.getOrDefault(false) }) return true

        // build tags
        val tags = Build.TAGS ?: ""
        if (tags.contains("test-keys")) return true

        // which su
        return runCatching {
            val process = Runtime.getRuntime().exec(arrayOf("which", "su"))
            process.inputStream.bufferedReader().readLine() != null
        }.getOrDefault(false)
    }

    fun isEmulator(): Boolean {
        val fingerprint = Build.FINGERPRINT ?: ""
        val model = Build.MODEL ?: ""
        val product = Build.PRODUCT ?: ""
        val hardware = Build.HARDWARE ?: ""
        val brand = Build.BRAND ?: ""
        val device = Build.DEVICE ?: ""

        return fingerprint.startsWith("generic") ||
            fingerprint.contains("vbox") ||
            fingerprint.contains("emulator") ||
            model.contains("google_sdk") ||
            model.contains("Emulator") ||
            model.contains("Android SDK built for") ||
            product.contains("sdk_gphone") ||
            product.contains("google_sdk") ||
            product.contains("sdk") ||
            hardware.contains("goldfish") ||
            hardware.contains("ranchu") ||
            brand.startsWith("generic") && device.startsWith("generic")
    }

    fun isDebuggable(): Boolean = (context.applicationInfo.flags and
        android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0 || Debug.isDebuggerConnected()

    /** Frida detection: default port, process name, named pipes, thread names. */
    fun isFridaDetected(): Boolean {
        // 1. Default Frida server port
        val portOpen = runCatching {
            java.net.Socket().use { socket ->
                socket.connect(java.net.InetSocketAddress("127.0.0.1", 27042), 100)
                true
            }
        }.getOrDefault(false)
        if (portOpen) return true

        // 2. Frida process names in /proc
        val fridaProcs = runCatching {
            File("/proc").listFiles()
                ?.filter { it.name.all(Char::isDigit) }
                ?.any { pidDir ->
                    runCatching {
                        File(pidDir, "cmdline").readText().contains("frida", ignoreCase = true)
                    }.getOrDefault(false)
                } ?: false
        }.getOrDefault(false)
        if (fridaProcs) return true

        // 3. Named pipes
        val pipes = runCatching {
            File("/proc/net/unix").readText().contains("frida", ignoreCase = true)
        }.getOrDefault(false)
        if (pipes) return true

        // 4. Maps containing frida agent
        val maps = runCatching {
            File("/proc/self/maps").readText().contains("frida", ignoreCase = true)
        }.getOrDefault(false)
        return maps
    }

    fun isXposedDetected(): Boolean {
        val indicators = listOf(
            "de.robv.android.xposed.XposedBridge",
            "de.robv.android.xposed.XC_MethodHook",
            "de.robv.android.xposed.XposedHelpers"
        )
        return indicators.any { cls ->
            runCatching { Class.forName(cls); true }.getOrDefault(false)
        } || runCatching {
            File("/system/framework/XposedBridge.jar").exists()
        }.getOrDefault(false)
    }

    fun isMockLocationEnabled(): Boolean = runCatching {
        android.provider.Settings.Secure.getInt(
            context.contentResolver,
            android.provider.Settings.Secure.ALLOW_MOCK_LOCATION, 0
        ) != 0
    }.getOrDefault(false)

    fun isDeveloperOptionsOn(): Boolean = runCatching {
        android.provider.Settings.Global.getInt(
            context.contentResolver,
            android.provider.Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0
        ) != 0
    }.getOrDefault(false)

    fun isAdbEnabled(): Boolean = runCatching {
        android.provider.Settings.Global.getInt(
            context.contentResolver,
            android.provider.Settings.Global.ADB_ENABLED, 0
        ) != 0
    }.getOrDefault(false)

    fun isScreenLockSet(): Boolean = runCatching {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as android.app.KeyguardManager
        km.isDeviceSecure
    }.getOrDefault(false)

    /** Compare the running signature against the expected release certificate hash. */
    fun isSignatureValid(): Boolean {
        val expected = EXPECTED_SIGNATURE_SHA256
        if (expected.isBlank()) return true // not configured yet
        return runCatching {
            val pm = context.packageManager
            val pkg = context.packageName
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo
                    ?.apkContentsSigners
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES).signatures
            } ?: return false

            signatures.any { sig ->
                val digest = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(sig.toByteArray())
                digest.joinToString("") { "%02x".format(it) } == expected
            }
        }.getOrDefault(false)
    }

    fun isInstalledFromPlayStore(): Boolean = runCatching {
        val pm = context.packageManager
        val installer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            pm.getInstallSourceInfo(context.packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            pm.getInstallerPackageName(context.packageName)
        }
        installer == "com.android.vending"
    }.getOrDefault(false)

    companion object {
        /** Set at build time via BuildConfig injection. Empty = skip check. */
        var EXPECTED_SIGNATURE_SHA256: String = ""
    }
}

