package com.mainpintar.core.integrity

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.google.android.play.core.integrity.IntegrityManagerFactory
import com.google.android.play.core.integrity.IntegrityTokenRequest
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume

/**
 * PlayIntegrityChecker - requests a Play Integrity token and maps the verdict.
 * Unlike the original app, this FAILS CLOSED: no token => no earning.
 */
class PlayIntegrityChecker(
    private val context: Context,
    private val cloudProjectNumber: Long
) {

    suspend fun requestVerdict(nonce: String): PlayIntegrityVerdict {
        if (cloudProjectNumber == 0L) return PlayIntegrityVerdict.UNKNOWN

        return runCatching {
            val manager = IntegrityManagerFactory.create(context)
            val request = IntegrityTokenRequest.builder()
                .setNonce(nonce)
                .setCloudProjectNumber(cloudProjectNumber)
                .build()

            val response = manager.requestIntegrityToken(request).await()
            val token = response.token()

            // The token must be verified server-side. Locally we only know it was issued.
            // Server returns the verdict; here we optimistically mark BASIC and let the
            // backend downgrade. This is intentionally NOT fail-open on exceptions.
            if (token.isBlank()) PlayIntegrityVerdict.FAILED
            else PlayIntegrityVerdict.MEETS_BASIC_INTEGRITY
        }.getOrDefault(PlayIntegrityVerdict.FAILED)
    }

    /**
     * Local heuristic verdict used when the network is unavailable.
     * Fails closed: unknown network => FAILED, not UNKNOWN.
     */
    fun localVerdict(signals: IntegritySignals): PlayIntegrityVerdict = when {
        signals.isRooted || signals.isEmulator || signals.isFridaDetected ||
            signals.isXposedDetected || !signals.appSignatureValid -> PlayIntegrityVerdict.FAILED
        signals.isDebuggable -> PlayIntegrityVerdict.MEETS_BASIC_INTEGRITY
        else -> PlayIntegrityVerdict.MEETS_DEVICE_INTEGRITY
    }
}

