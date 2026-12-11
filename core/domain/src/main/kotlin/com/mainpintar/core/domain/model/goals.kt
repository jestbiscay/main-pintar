package com.mainpintar.core.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "goals",
    indices = [
        Index(value = ["child_id"]),
        Index(value = ["status"]),
        Index(value = ["family_id"])
    ]
)
data class GoalEntity(
    @PrimaryKey
    @ColumnInfo(name = "goal_id")
    val goalId: String,

    @ColumnInfo(name = "child_id")
    val childId: String,

    @ColumnInfo(name = "family_id")
    val familyId: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String?,

    @ColumnInfo(name = "target_amount_minor")
    val targetAmountMinor: Long,

    @ColumnInfo(name = "current_amount_minor")
    val currentAmountMinor: Long = 0,

    @ColumnInfo(name = "reward_type")
    val rewardType: RewardType,

    @ColumnInfo(name = "gift_card_mode")
    val giftCardMode: GiftCardMode? = null,

    @ColumnInfo(name = "gift_card_brand")
    val giftCardBrand: String? = null,

    @ColumnInfo(name = "gift_card_face_value_minor")
    val giftCardFaceValueMinor: Long? = null,

    @ColumnInfo(name = "status")
    val status: GoalStatus = GoalStatus.ACTIVE,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "completed_at")
    val completedAt: Long? = null,

    @ColumnInfo(name = "parent_approved")
    val parentApproved: Boolean = false,

    @ColumnInfo(name = "approved_at")
    val approvedAt: Long? = null,

    @ColumnInfo(name = "approved_by")
    val approvedBy: String? = null
)

@Serializable
data class Goal(
    val goalId: String,
    val childId: String,
    val familyId: String,
    val title: String,
    val description: String? = null,
    val targetAmountMinor: Long,
    val currentAmountMinor: Long = 0,
    val rewardType: RewardType,
    val giftCardMode: GiftCardMode? = null,
    val giftCardBrand: String? = null,
    val giftCardFaceValueMinor: Long? = null,
    val status: GoalStatus = GoalStatus.ACTIVE,
    val parentApproved: Boolean = false
) {
    fun toEntity(createdAt: Long = System.currentTimeMillis()): GoalEntity = GoalEntity(
        goalId = goalId,
        childId = childId,
        familyId = familyId,
        title = title,
        description = description,
        targetAmountMinor = targetAmountMinor,
        currentAmountMinor = currentAmountMinor,
        rewardType = rewardType,
        giftCardMode = giftCardMode,
        giftCardBrand = giftCardBrand,
        giftCardFaceValueMinor = giftCardFaceValueMinor,
        status = status,
        createdAt = createdAt,
        updatedAt = System.currentTimeMillis(),
        parentApproved = parentApproved
    )

    val progress: Float
        get() = if (targetAmountMinor > 0) currentAmountMinor.toFloat() / targetAmountMinor else 0f

    val isCompleted: Boolean
        get() = currentAmountMinor >= targetAmountMinor && status == GoalStatus.ACTIVE
}

@Serializable
data class RewardAllowance(
    val familyId: String,
    val childId: String,
    val monthlyBudgetMinor: Long,
    val maxVoucherMinor: Long,
    val minVoucherMinor: Long,
    val tokensPerUnit: Int = 100,
    val serviceFeePercent: Float = 0.05f
)

@Serializable
data class RewardGoal(
    val amountMinor: Long,
    val rewardType: RewardType,
    val giftCardMode: GiftCardMode? = null,
    val giftCardBrand: String? = null
)

@Serializable
data class TokenGoal(
    val amountTokens: Long,
    val rewardType: RewardType
)

@Serializable
data class RewardActivity(
    val activityId: String,
    val childId: String,
    val goalId: String,
    val type: RewardType,
    val amountMinor: Long,
    val status: RewardActivityStatus,
    val createdAt: Long,
    val completedAt: Long? = null
)

enum class RewardActivityStatus {
    PENDING, APPROVED, DECLINED, PROCESSING, COMPLETED, FAILED, EXPIRED
}

@Serializable
data class AllowancePurchaseQuote(
    val quoteId: String,
    val childId: String,
    val faceValueMinor: Long,
    val feeMinor: Long,
    val totalMinor: Long,
    val expiresAt: Long,
    val paymentMethodId: String? = null
)

@Serializable
data class ApprovedVoucherTerms(
    val faceValueMinor: Long,
    val feeMinor: Long,
    val totalMinor: Long,
    val paymentMethodId: String,
    val expiresAt: Long
)

