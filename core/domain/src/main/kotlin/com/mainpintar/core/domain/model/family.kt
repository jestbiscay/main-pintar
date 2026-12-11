package com.mainpintar.core.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "families",
    indices = [
        Index(value = ["owner_uid"], unique = true),
        Index(value = ["invite_code"], unique = true)
    ]
)
data class FamilyEntity(
    @PrimaryKey
    @ColumnInfo(name = "family_id")
    val familyId: String,

    @ColumnInfo(name = "owner_uid")
    val ownerUid: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "timezone")
    val timezone: String = "UTC",

    @ColumnInfo(name = "subscription_tier")
    val subscriptionTier: SubscriptionTier = SubscriptionTier.FREE,

    @ColumnInfo(name = "subscription_status")
    val subscriptionStatus: SubscriptionStatus = SubscriptionStatus.ACTIVE,

    @ColumnInfo(name = "seat_limit")
    val seatLimit: Int = 1,

    @ColumnInfo(name = "seats_used")
    val seatsUsed: Int = 0,

    @ColumnInfo(name = "monthly_voucher_budget_minor")
    val monthlyVoucherBudgetMinor: Long = 0,

    @ColumnInfo(name = "max_voucher_minor")
    val maxVoucherMinor: Long = 0,

    @ColumnInfo(name = "min_voucher_minor")
    val minVoucherMinor: Long = 0,

    @ColumnInfo(name = "monetary_earning_available")
    val monetaryEarningAvailable: Boolean = false,

    @ColumnInfo(name = "default_daily_cap_tokens")
    val defaultDailyCapTokens: Int = 0,

    @ColumnInfo(name = "default_diminishing_returns_minutes")
    val defaultDiminishingReturnsMinutes: Int = 30,

    @ColumnInfo(name = "default_reduced_rate_multiplier")
    val defaultReducedRateMultiplier: Float = 0.5f,

    @ColumnInfo(name = "tokens_per_unit")
    val tokensPerUnit: Int = 100,

    @ColumnInfo(name = "default_spend_rate")
    val defaultSpendRate: Int = 1,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "rule_version")
    val ruleVersion: String = "1",

    @ColumnInfo(name = "schema_version")
    val schemaVersion: Int = 1
)

@Serializable
data class Family(
    val familyId: String,
    val ownerUid: String,
    val name: String,
    val timezone: String = "UTC",
    val subscriptionTier: SubscriptionTier = SubscriptionTier.FREE,
    val subscriptionStatus: SubscriptionStatus = SubscriptionStatus.ACTIVE,
    val seatLimit: Int = 1,
    val seatsUsed: Int = 0,
    val monthlyVoucherBudgetMinor: Long = 0,
    val maxVoucherMinor: Long = 0,
    val minVoucherMinor: Long = 0,
    val monetaryEarningAvailable: Boolean = false,
    val defaultDailyCapTokens: Int = 0,
    val defaultDiminishingReturnsMinutes: Int = 30,
    val defaultReducedRateMultiplier: Float = 0.5f,
    val tokensPerUnit: Int = 100,
    val defaultSpendRate: Int = 1
) {
    fun toEntity(createdAt: Long = System.currentTimeMillis()): FamilyEntity = FamilyEntity(
        familyId = familyId,
        ownerUid = ownerUid,
        name = name,
        timezone = timezone,
        subscriptionTier = subscriptionTier,
        subscriptionStatus = subscriptionStatus,
        seatLimit = seatLimit,
        seatsUsed = seatsUsed,
        monthlyVoucherBudgetMinor = monthlyVoucherBudgetMinor,
        maxVoucherMinor = maxVoucherMinor,
        minVoucherMinor = minVoucherMinor,
        monetaryEarningAvailable = monetaryEarningAvailable,
        defaultDailyCapTokens = defaultDailyCapTokens,
        defaultDiminishingReturnsMinutes = defaultDiminishingReturnsMinutes,
        defaultReducedRateMultiplier = defaultReducedRateMultiplier,
        tokensPerUnit = tokensPerUnit,
        defaultSpendRate = defaultSpendRate,
        createdAt = createdAt,
        updatedAt = System.currentTimeMillis()
    )

    val hasAvailableSeat: Boolean
        get() = seatsUsed < seatLimit

    val availableSeats: Int
        get() = maxOf(0, seatLimit - seatsUsed)
}

@Serializable
data class FamilyInvite(
    val inviteId: String,
    val familyId: String,
    val inviteCode: String,
    val invitedBy: String,
    val role: UserRole,
    val expiresAt: Long,
    val isUsed: Boolean = false,
    val usedBy: String? = null
)

@Serializable
data class PairingDetail(
    val pairingId: String,
    val familyId: String,
    val childId: String,
    val deviceId: String,
    val state: PairingState,
    val inviteCode: String? = null,
    val expiresAt: Long? = null
)

enum class PairingState {
    PENDING, AWAITING_CHILD, CHILD_CONFIRMED, PARENT_CONFIRMED, COMPLETED, EXPIRED, REVOKED, FAILED
}

