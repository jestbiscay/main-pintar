package com.mainpintar.core.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "pairing_codes",
    indices = [
        Index(value = ["pairing_code"], unique = true),
        Index(value = ["family_id"]),
        Index(value = ["child_id"]),
        Index(value = ["status"]),
        Index(value = ["expires_at"])
    ]
)
data class PairingCodeEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "pairing_code")
    val pairingCode: String, // 8-char alphanumeric QR code

    @ColumnInfo(name = "family_id")
    val familyId: String,

    @ColumnInfo(name = "child_id")
    val childId: String? = null,

    @ColumnInfo(name = "parent_user_id")
    val parentUserId: String,

    @ColumnInfo(name = "device_name")
    val deviceName: String,

    @ColumnInfo(name = "device_model")
    val deviceModel: String? = null,

    @ColumnInfo(name = "status")
    val status: PairingStatus = PairingStatus.PENDING,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "expires_at")
    val expiresAt: Long,

    @ColumnInfo(name = "scanned_at")
    val scannedAt: Long? = null,

    @ColumnInfo(name = "scanned_by")
    val scannedBy: String? = null,

    @ColumnInfo(name = "qr_data_json")
    val qrDataJson: String // Full QR payload as JSON
)

@Serializable
data class PairingCode(
    val id: Long = 0,
    val pairingCode: String,
    val familyId: String,
    val childId: String? = null,
    val parentUserId: String,
    val deviceName: String,
    val deviceModel: String? = null,
    val status: PairingStatus = PairingStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long,
    val scannedAt: Long? = null,
    val scannedBy: String? = null,
    val qrDataJson: String
) {
    fun toEntity(createdAt: Long = System.currentTimeMillis()): PairingCodeEntity = PairingCodeEntity(
        id = id,
        pairingCode = pairingCode,
        familyId = familyId,
        childId = childId,
        parentUserId = parentUserId,
        deviceName = deviceName,
        deviceModel = deviceModel,
        status = status,
        createdAt = createdAt,
        expiresAt = expiresAt,
        scannedAt = scannedAt,
        scannedBy = scannedBy,
        qrDataJson = qrDataJson
    )

    val isExpired: Boolean
        get() = System.currentTimeMillis() > expiresAt

    val isUsable: Boolean
        get() = status == PairingStatus.PENDING && !isExpired
}

@Serializable
enum class PairingStatus {
    PENDING, SCANNED, COMPLETED, EXPIRED, CANCELLED
}

@Serializable
data class PairingQrPayload(
    val pairingCode: String,
    val familyId: String,
    val parentUserId: String,
    val deviceName: String,
    val timestamp: Long,
    val signature: String? = null // Optional HMAC for security
)

@Serializable
data class PairingRequest(
    val pairingCode: String,
    val parentUserId: String,
    val childName: String,
    val childAvatarUrl: String? = null
)

@Serializable
data class PairingResult(
    val success: Boolean,
    val childId: String? = null,
    val familyId: String? = null,
    val errorMessage: String? = null
)

