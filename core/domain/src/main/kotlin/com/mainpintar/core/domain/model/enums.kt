package com.mainpintar.core.domain.model

/**
 * Enum classes matching the original Earned app domain model.
 * Based on static analysis of com.busymonkeys.earned v1.0 (versionCode 17)
 */

enum class LedgerEntryType {
    EARN, SPEND, BONUS, VOUCHER, ADJUSTMENT, TOP_UP
}

enum class RuleType {
    EARNING, SPENDING, BLOCKED, FREE, ESSENTIAL
}

enum class MilestoneType {
    APP_TIME, EARN, STREAK
}

enum class AppCategory {
    EDUCATION, GAMES, PRODUCTIVITY, READING, SOCIAL, VIDEO, OTHER
}

enum class SessionEndReason {
    SCREEN_OFF, CANCELLED, TIMEOUT, APP_SWITCH, FORCE_STOP,
    USAGE_ACCESS, NOTIFICATIONS, BACKGROUND
}

enum class BlockReason {
    DAILY_LIMIT, SPENDING_LIMIT, PARENTAL_BLOCK, PROTECTION_OFF,
    DEVICE_NOT_PAIRED, BATTERY_OPTIMIZATION, OVERLAY_DISABLED,
    USAGE_ACCESS_OFF, NOTIFICATIONS_OFF, SIGNED_OUT
}

enum class GoalStatus {
    ACTIVE, COMPLETED, CANCELLED, EXPIRED
}

enum class RewardType {
    VOUCHER, GIFT_CARD, CASH_TOP_UP, ALLOWANCE
}

enum class GiftCardMode {
    CHILD_PICKS_BRAND, PARENT_PICKS_EXACT
}

enum class EntrySource {
    APP_USAGE, HEALTH, MILESTONE, MANUAL, VOUCHER_REDEMPTION, TOP_UP
}

enum class UserRole {
    PARENT, CHILD
}

enum class BillingStore {
    PLAY_STORE, REVENUECAT, WEB_DASHBOARD
}

enum class ProtectionOff {
    BACKGROUND, BATTERY, MONITORING_STOPPED, NOT_PAIRED,
    NOTIFICATIONS, OVERLAY, SIGNED_OUT, USAGE_ACCESS
}

enum class SubscriptionTier {
    FREE, PLUS_BASIC, PLUS_PREMIUM
}

enum class SubscriptionStatus {
    ACTIVE, CANCELLED, EXPIRED, PAST_DUE, GRACE_PERIOD
}

enum class PurchaseStatus {
    PENDING, PURCHASED, FAILED, REFUNDED, CANCELLED, RESTORED
}

enum class GiftCardPurchaseStatus {
    REQUESTED, READY, DELIVERED, FAILED, PAYMENT_FAILED
}

enum class PaymentMethod {
    GOOGLE_PLAY, STRIPE_CARD, STRIPE_BANK, STRIPE_WALLET, CASH
}

enum class WalletState {
    ACTIVE, FROZEN, DEPLETED, PENDING_SYNC
}

enum class EnforcementDecision {
    ALLOW, BLOCK, WARN, GRACE_PERIOD, KEYWORD_BLOCK
}

enum class KeywordBlockAction {
    BLOCK_APP, LOCK_SCREEN, SHOW_WARNING
}

