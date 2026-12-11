package com.mainpintar.core.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["role"])
    ]
)
data class UserEntity(
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    val userId: String,

    @ColumnInfo(name = "email")
    val email: String?,

    @ColumnInfo(name = "display_name")
    val displayName: String,

    @ColumnInfo(name = "photo_url")
    val photoUrl: String?,

    @ColumnInfo(name = "role")
    val role: UserRole,

    @ColumnInfo(name = "family_id")
    val familyId: String?,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "last_active_at")
    val lastActiveAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "fcm_token")
    val fcmToken: String? = null,

    @ColumnInfo(name = "app_check_token")
    val appCheckToken: String? = null,

    @ColumnInfo(name = "is_guest")
    val isGuest: Boolean = false
)

@Serializable
data class User(
    val userId: String,
    val email: String?,
    val displayName: String,
    val photoUrl: String?,
    val role: UserRole,
    val familyId: String?,
    val isGuest: Boolean = false
) {
    fun toEntity(createdAt: Long = System.currentTimeMillis()): UserEntity = UserEntity(
        userId = userId,
        email = email,
        displayName = displayName,
        photoUrl = photoUrl,
        role = role,
        familyId = familyId,
        createdAt = createdAt,
        lastActiveAt = System.currentTimeMillis(),
        isGuest = isGuest
    )
}

@Serializable
@Entity(
    tableName = "children",
    indices = [
        Index(value = ["family_id"]),
        Index(value = ["user_id"], unique = true)
    ]
)
data class ChildEntity(
    @PrimaryKey
    @ColumnInfo(name = "child_id")
    val childId: String,

    @ColumnInfo(name = "user_id")
    val userId: String,

    @ColumnInfo(name = "family_id")
    val familyId: String,

    @ColumnInfo(name = "display_name")
    val displayName: String,

    @ColumnInfo(name = "avatar_url")
    val avatarUrl: String?,

    @ColumnInfo(name = "birth_date")
    val birthDate: String? = null, // YYYY-MM-DD

    @ColumnInfo(name = "pin_hash")
    val pinHash: String? = null,

    @ColumnInfo(name = "biometric_enabled")
    val biometricEnabled: Boolean = false,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,

    @ColumnInfo(name = "seat_index")
    val seatIndex: Int = -1,

    @ColumnInfo(name = "included_in_paid_earning")
    val includedInPaidEarning: Boolean = false,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class Child(
    val childId: String,
    val userId: String,
    val familyId: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val birthDate: String? = null,
    val pinHash: String? = null,
    val biometricEnabled: Boolean = false,
    val isActive: Boolean = true,
    val seatIndex: Int = -1,
    val includedInPaidEarning: Boolean = false
) {
    fun toEntity(createdAt: Long = System.currentTimeMillis()): ChildEntity = ChildEntity(
        childId = childId,
        userId = userId,
        familyId = familyId,
        displayName = displayName,
        avatarUrl = avatarUrl,
        birthDate = birthDate,
        pinHash = pinHash,
        biometricEnabled = biometricEnabled,
        isActive = isActive,
        seatIndex = seatIndex,
        includedInPaidEarning = includedInPaidEarning,
        createdAt = createdAt,
        updatedAt = System.currentTimeMillis()
    )
}

@Serializable
data class SharedChild(
    val childId: String,
    val displayName: String,
    val avatarUrl: String?,
    val pinHash: String?,
    val isActive: Boolean
)

