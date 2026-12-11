package com.mainpintar.core.domain.shareddevice

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "shared_tablet_info",
    indices = [Index(value = ["device_id"], unique = true)]
)
data class SharedTabletInfoEntity(
    @PrimaryKey
    @ColumnInfo(name = "device_id")
    val deviceId: String,

    @ColumnInfo(name = "family_id")
    val familyId: String,

    @ColumnInfo(name = "tablet_name")
    val tabletName: String,

    @ColumnInfo(name = "pin_hash")
    val pinHash: String,

    @ColumnInfo(name = "biometric_enabled")
    val biometricEnabled: Boolean = false,

    @ColumnInfo(name = "require_pin_for_switch")
    val requirePinForSwitch: Boolean = true,

    @ColumnInfo(name = "active_child_id")
    val activeChildId: String? = null,

    @ColumnInfo(name = "child_ids_json")
    val childIdsJson: String, // JSON array of child IDs

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "last_switch_at")
    val lastSwitchAt: Long? = null
)

@Serializable
data class SharedTabletInfo(
    val deviceId: String,
    val familyId: String,
    val tabletName: String,
    val pinHash: String,
    val biometricEnabled: Boolean = false,
    val requirePinForSwitch: Boolean = true,
    val activeChildId: String? = null,
    val childIds: List<String>
) {
    fun toEntity(createdAt: Long = System.currentTimeMillis()): SharedTabletInfoEntity = SharedTabletInfoEntity(
        deviceId = deviceId,
        familyId = familyId,
        tabletName = tabletName,
        pinHash = pinHash,
        biometricEnabled = biometricEnabled,
        requirePinForSwitch = requirePinForSwitch,
        activeChildId = activeChildId,
        childIdsJson = kotlinx.serialization.json.Json.encodeToString(childIds),
        createdAt = createdAt,
        updatedAt = System.currentTimeMillis()
    )
}

@Serializable
data class SharedDevicePolicy(
    val deviceId: String,
    val familyId: String,
    val requirePinForSwitch: Boolean,
    val biometricEnabled: Boolean,
    val allowedChildIds: List<String>,
    val maxChildren: Int = 5
)

enum class SharedAppKind {
    EARNING, SPENDING, FREE, ESSENTIAL, BLOCKED
}

enum class SharedGate {
    NONE, PIN, BIOMETRIC, PARENT_APPROVAL
}

enum class PinOutcome {
    SUCCESS, WRONG_PIN, TOO_MANY_ATTEMPTS, NO_PIN_SET, BIOMETRIC_REQUIRED
}

enum class SharedPickState {
    NO_CHILD_PICKED, CHILD_PICKED, SWITCHING, LOCKED
}

@Serializable
data class SharedPick(
    val deviceId: String,
    val childId: String,
    val pickedAt: Long,
    val pickedBy: String // parent or child user ID
)

@Serializable
data class SignOutRequest(
    val deviceId: String,
    val childId: String,
    val requestedBy: String,
    val requestedAt: Long,
    val approved: Boolean? = null,
    val approvedAt: Long? = null,
    val approvedBy: String? = null
)

@Serializable
data class SignOutApproval(
    val requestId: String,
    val approved: Boolean,
    val approvedBy: String,
    val approvedAt: Long
)

