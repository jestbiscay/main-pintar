package com.mainpintar.core.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "gift_card_purchases",
    indices = [
        Index(value = ["child_id"]),
        Index(value = ["status"]),
        Index(value = ["family_id"]),
        Index(value = ["purchase_id"], unique = true)
    ]
)
data class GiftCardPurchaseEntity(
    @PrimaryKey
    @ColumnInfo(name = "purchase_id")
    val purchaseId: String,

    @ColumnInfo(name = "child_id")
    val childId: String,

    @ColumnInfo(name = "family_id")
    val familyId: String,

    @ColumnInfo(name = "goal_id")
    val goalId: String?,

    @ColumnInfo(name = "gift_card_brand")
    val giftCardBrand: String,

    @ColumnInfo(name = "face_value_minor")
    val faceValueMinor: Long,

    @ColumnInfo(name = "fee_minor")
    val feeMinor: Long,

    @ColumnInfo(name = "total_minor")
    val totalMinor: Long,

    @ColumnInfo(name = "currency")
    val currency: String = "IDR",

    @ColumnInfo(name = "status")
    val status: GiftCardPurchaseStatus,

    @ColumnInfo(name = "redemption_code")
    val redemptionCode: String? = null,

    @ColumnInfo(name = "redemption_url")
    val redemptionUrl: String? = null,

    @ColumnInfo(name = "payment_method_id")
    val paymentMethodId: String? = null,

    @ColumnInfo(name = "stripe_payment_intent_id")
    val stripePaymentIntentId: String? = null,

    @ColumnInfo(name = "approved_by")
    val approvedBy: String? = null,

    @ColumnInfo(name = "approved_at")
    val approvedAt: Long? = null,

    @ColumnInfo(name = "delivered_at")
    val deliveredAt: Long? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "error_message")
    val errorMessage: String? = null
)

@Serializable
data class GiftCardPurchase(
    val purchaseId: String,
    val childId: String,
    val familyId: String,
    val goalId: String? = null,
    val giftCardBrand: String,
    val faceValueMinor: Long,
    val feeMinor: Long,
    val totalMinor: Long,
    val currency: String = "IDR",
    val status: GiftCardPurchaseStatus = GiftCardPurchaseStatus.REQUESTED,
    val redemptionCode: String? = null,
    val redemptionUrl: String? = null,
    val paymentMethodId: String? = null
) {
    fun toEntity(createdAt: Long = System.currentTimeMillis()): GiftCardPurchaseEntity = GiftCardPurchaseEntity(
        purchaseId = purchaseId,
        childId = childId,
        familyId = familyId,
        goalId = goalId,
        giftCardBrand = giftCardBrand,
        faceValueMinor = faceValueMinor,
        feeMinor = feeMinor,
        totalMinor = totalMinor,
        currency = currency,
        status = status,
        redemptionCode = redemptionCode,
        redemptionUrl = redemptionUrl,
        paymentMethodId = paymentMethodId,
        createdAt = createdAt,
        updatedAt = System.currentTimeMillis()
    )
}

@Serializable
data class GiftCardConfig(
    val mode: GiftCardMode,
    val availableBrands: List<String>,
    val minFaceValueMinor: Long,
    val maxFaceValueMinor: Long,
    val serviceFeePercent: Float = 0.05f,
    val serviceFeeMinMinor: Long = 500,
    val serviceFeeMaxMinor: Long = 50000
)

@Serializable
data class GiftCardProduct(
    val productId: String,
    val brand: String,
    val displayName: String,
    val logoUrl: String,
    val minFaceValueMinor: Long,
    val maxFaceValueMinor: Long,
    val currency: String = "IDR",
    val isActive: Boolean = true,
    val regionCodes: List<String> = listOf("ID")
)

@Serializable
data class PossibleBrands(
    val brands: List<GiftCardProduct>
)

@Serializable
data class CreateGiftCardReward(
    val familyId: String,
    val childId: String,
    val goalId: String,
    val brand: String,
    val faceValueMinor: Long,
    val mode: GiftCardMode
)

