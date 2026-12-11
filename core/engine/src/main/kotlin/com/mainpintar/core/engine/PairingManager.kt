package com.mainpintar.core.engine

import com.mainpintar.core.data.repository.PairingCodeRepository
import com.mainpintar.core.domain.model.PairingCode
import com.mainpintar.core.domain.model.PairingQrPayload
import com.mainpintar.core.domain.model.PairingRequest
import com.mainpintar.core.domain.model.PairingResult
import com.mainpintar.core.domain.model.PairingStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import java.security.SecureRandom

@Singleton
class PairingManager @Inject constructor(
    private val pairingCodeRepository: PairingCodeRepository,
    private val scope: CoroutineScope
) {

    private val _pendingPairing = MutableStateFlow<PairingCode?>(null)
    val pendingPairing: StateFlow<PairingCode?> = _pendingPairing.asStateFlow()

    private val _pairingResult = MutableStateFlow<PairingResult?>(null)
    val pairingResult: StateFlow<PairingResult?> = _pairingResult.asStateFlow()

    private val random = SecureRandom()
    private val codeChars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray() // No confusing chars

    /**
     * Generate a new pairing code for a child device.
     * Returns the PairingCode with QR payload ready to display.
     */
    suspend fun generatePairingCode(
        familyId: String,
        parentUserId: String,
        deviceName: String,
        deviceModel: String? = null,
        childId: String? = null,
        validityMinutes: Int = 10
    ): PairingCode {
        val code = generateUniqueCode()
        val now = System.currentTimeMillis()
        val expiresAt = now + (validityMinutes * 60_000L)

        val qrPayload = PairingQrPayload(
            pairingCode = code,
            familyId = familyId,
            parentUserId = parentUserId,
            deviceName = deviceName,
            timestamp = now
        )

        val qrDataJson = kotlinx.serialization.json.Json.encodeToString(qrPayload)

        val pairingCode = PairingCode(
            pairingCode = code,
            familyId = familyId,
            childId = childId,
            parentUserId = parentUserId,
            deviceName = deviceName,
            deviceModel = deviceModel,
            status = PairingStatus.PENDING,
            createdAt = now,
            expiresAt = expiresAt,
            qrDataJson = qrDataJson
        )

        pairingCodeRepository.createPairingCode(pairingCode)
        _pendingPairing.value = pairingCode

        // Auto-expire after validity period
        scope.launch(Dispatchers.IO) {
            kotlinx.coroutines.delay(validityMinutes * 60_000L)
            val current = _pendingPairing.value
            if (current != null && current.pairingCode == code && current.status == PairingStatus.PENDING) {
                pairingCodeRepository.cancelPairing(code)
                _pendingPairing.value = null
            }
        }

        return pairingCode
    }

    /**
     * Parent scans the QR code from child device.
     * Validates and marks as scanned.
     */
    suspend fun scanPairingCode(
        qrDataJson: String,
        parentUserId: String
    ): PairingResult {
        val qrPayload = try {
            kotlinx.serialization.json.Json.decodeFromString<PairingQrPayload>(qrDataJson)
        } catch (e: Exception) {
            return PairingResult(false, errorMessage = "Invalid QR code format")
        }

        // Verify the QR code belongs to this parent
        if (qrPayload.parentUserId != parentUserId) {
            return PairingResult(false, errorMessage = "QR code not for this account")
        }

        val existingCode = pairingCodeRepository.getByCode(qrPayload.pairingCode)
            ?: return PairingResult(false, errorMessage = "Pairing code not found")

        if (!existingCode.isUsable) {
            return PairingResult(false, errorMessage = "Pairing code expired or already used")
        }

        // Mark as scanned
        pairingCodeRepository.markScanned(qrPayload.pairingCode, parentUserId)
        _pairingResult.value = PairingResult(
            success = true,
            familyId = existingCode.familyId,
            childId = existingCode.childId
        )

        return _pairingResult.value!!
    }

    /**
     * Complete pairing by assigning child name (if new child) or linking existing child.
     */
    suspend fun completePairing(
        pairingCode: String,
        request: PairingRequest
    ): PairingResult {
        val existingCode = pairingCodeRepository.getByCode(pairingCode)
            ?: return PairingResult(false, errorMessage = "Pairing code not found")

        if (existingCode.status != PairingStatus.SCANNED) {
            return PairingResult(false, errorMessage = "Pairing code not scanned yet")
        }

        // In a real app, this would call a Cloud Function to create/link child
        // For now, we simulate success
        pairingCodeRepository.completePairing(pairingCode, request.childName) // childId would be returned

        _pairingResult.value = PairingResult(
            success = true,
            childId = "new_child_id", // Would come from backend
            familyId = existingCode.familyId
        )

        _pendingPairing.value = null
        return _pairingResult.value!!
    }

    /**
     * Cancel a pending pairing.
     */
    suspend fun cancelPairing(pairingCode: String) {
        pairingCodeRepository.cancelPairing(pairingCode)
        val current = _pendingPairing.value
        if (current?.pairingCode == pairingCode) {
            _pendingPairing.value = null
        }
    }

    /**
     * Get pending pairing codes for a family (for parent dashboard).
     */
    fun observePendingCodes(familyId: String) = pairingCodeRepository.observePendingCodes(familyId)

    /**
     * Get all pairing codes for a parent.
     */
    fun observeParentCodes(parentId: String) = pairingCodeRepository.observeByParent(parentId)

    private fun generateUniqueCode(): String {
        val length = 8
        val sb = StringBuilder(length)
        repeat(length) {
            sb.append(codeChars[random.nextInt(codeChars.size)])
        }
        return sb.toString()
    }

    fun clearPending() {
        _pendingPairing.value = null
        _pairingResult.value = null
    }
}

