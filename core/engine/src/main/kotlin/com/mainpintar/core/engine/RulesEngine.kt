package com.mainpintar.core.engine

import com.mainpintar.core.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap

/**
 * RulesEngine - Core token earning/spending calculation engine
 * Based on Earned app mechanics from static analysis
 */
class RulesEngine(
    private val appRules: Map<String, AppRule> = emptyMap(),
    private val familyConfig: FamilyConfig = FamilyConfig()
) {

    private val _rulesCache = MutableStateFlow(appRules)
    val rulesCache: StateFlow<Map<String, AppRule>> = _rulesCache.asStateFlow()

    data class FamilyConfig(
        val tokensPerUnit: Int = 100,
        val defaultSpendRate: Int = 1,
        val defaultDailyCapTokens: Int = 0,
        val defaultDiminishingReturnsMinutes: Int = 30,
        val defaultReducedRateMultiplier: Float = 0.5f,
        val maxFamilyChildren: Int = 5,
        val maxSharedChildren: Int = 3
    )

    data class EarningCalculationResult(
        val tokensEarned: Int,
        val rateUsed: Int,
        val minutesAtFullRate: Int,
        val minutesAtReducedRate: Int,
        val dailyCapApplied: Boolean,
        val remainingDailyCap: Int
    )

    data class SpendingCalculationResult(
        val tokensSpent: Long,
        val remainingBalance: Long,
        val enforcementDecision: EnforcementDecision,
        val blockReason: BlockReason? = null
    )

    /**
     * Calculate tokens earned for a session based on app rules and diminishing returns
     */
    fun calculateEarnings(
        packageName: String,
        durationMinutes: Int,
        alreadyEarnedToday: Int = 0,
        childDailyCap: Int = 0
    ): EarningCalculationResult {
        val rule = appRules[packageName]
            ?: return EarningCalculationResult(0, 0, 0, 0, false, childDailyCap)

        if (rule.type == RuleType.BLOCKED || rule.isBlocked) {
            return EarningCalculationResult(0, 0, 0, 0, false, childDailyCap)
        }

        if (rule.type == RuleType.FREE || rule.type == RuleType.ESSENTIAL) {
            return EarningCalculationResult(0, 0, 0, 0, false, childDailyCap)
        }

        val effectiveDailyCap = if (childDailyCap > 0) childDailyCap else rule.dailyCapTokens
        val remainingCap = if (effectiveDailyCap > 0) maxOf(0, effectiveDailyCap - alreadyEarnedToday) else Int.MAX_VALUE

        if (remainingCap <= 0) {
            return EarningCalculationResult(0, rule.tokensPerMinute, 0, 0, true, 0)
        }

        val fullRateMinutes = minOf(durationMinutes, rule.diminishingReturnsMinutes, remainingCap / rule.tokensPerMinute)
        val fullRateTokens = fullRateMinutes * rule.tokensPerMinute

        val remainingMinutes = durationMinutes - fullRateMinutes
        val reducedRate = (rule.tokensPerMinute * rule.reducedRateMultiplier).toInt()
        val reducedRateMinutes = if (reducedRate > 0) minOf(remainingMinutes, remainingCap / reducedRate) else 0
        val reducedRateTokens = reducedRateMinutes * reducedRate

        val totalTokens = minOf(fullRateTokens + reducedRateTokens, remainingCap)
        val dailyCapApplied = effectiveDailyCap > 0 && totalTokens >= remainingCap

        return EarningCalculationResult(
            tokensEarned = totalTokens,
            rateUsed = rule.tokensPerMinute,
            minutesAtFullRate = fullRateMinutes,
            minutesAtReducedRate = reducedRateMinutes,
            dailyCapApplied = dailyCapApplied,
            remainingDailyCap = maxOf(0, remainingCap - totalTokens)
        )
    }

    /**
     * Calculate spending tokens for a spending app session
     */
    fun calculateSpending(
        packageName: String,
        durationMinutes: Int,
        currentBalance: Long,
        walletState: WalletState
    ): SpendingCalculationResult {
        val rule = appRules[packageName]
        val spendRate = rule?.tokensPerMinute ?: familyConfig.defaultSpendRate

        val tokensNeeded = (durationMinutes * spendRate).toLong()

        if (walletState != WalletState.ACTIVE) {
            return SpendingCalculationResult(
                tokensSpent = 0,
                remainingBalance = currentBalance,
                enforcementDecision = EnforcementDecision.BLOCK,
                blockReason = BlockReason.PROTECTION_OFF
            )
        }

        if (currentBalance < tokensNeeded) {
            return SpendingCalculationResult(
                tokensSpent = 0,
                remainingBalance = currentBalance,
                enforcementDecision = EnforcementDecision.BLOCK,
                blockReason = BlockReason.SPENDING_LIMIT
            )
        }

        return SpendingCalculationResult(
            tokensSpent = tokensNeeded,
            remainingBalance = currentBalance - tokensNeeded,
            enforcementDecision = EnforcementDecision.ALLOW
        )
    }

    /**
     * Check if an app should be blocked based on rules and wallet state
     */
    fun checkEnforcement(
        packageName: String,
        wallet: Wallet,
        protectionStatus: ProtectionStatus
    ): EnforcementResult {
        val rule = appRules[packageName]

        // Protection off checks
        if (!protectionStatus.monitoringUp) {
            return EnforcementResult(
                decision = EnforcementDecision.BLOCK,
                blockReason = BlockReason.PROTECTION_OFF,
                message = "Protection is off: ${protectionStatus.reason}"
            )
        }

        // No rule = blocked by default (safe default)
        if (rule == null) {
            return EnforcementResult(
                decision = EnforcementDecision.BLOCK,
                blockReason = BlockReason.PARENTAL_BLOCK,
                message = "No rule configured for this app"
            )
        }

        // Explicitly blocked
        if (rule.isBlocked || rule.type == RuleType.BLOCKED) {
            return EnforcementResult(
                decision = EnforcementDecision.BLOCK,
                blockReason = BlockReason.PARENTAL_BLOCK,
                message = "This app is blocked by your parent"
            )
        }

        // Free/essential apps always allowed
        if (rule.type == RuleType.FREE || rule.type == RuleType.ESSENTIAL) {
            return EnforcementResult(
                decision = EnforcementDecision.ALLOW,
                blockReason = null,
                message = null
            )
        }

        // Earning apps - check daily cap
        if (rule.type == RuleType.EARNING) {
            val dailyCap = if (wallet.nextResetAtMs > 0) wallet.nextResetAtMs else 0
            // Daily cap check would need wallet daily earned tracking
            return EnforcementResult(
                decision = EnforcementDecision.ALLOW,
                blockReason = null,
                message = null
            )
        }

        // Spending apps - check balance
        if (rule.type == RuleType.SPENDING) {
            val spendRate = rule.tokensPerMinute
            val estimatedCost = spendRate.toLong() // per minute

            if (!wallet.canSpend(estimatedCost)) {
                return EnforcementResult(
                    decision = EnforcementDecision.BLOCK,
                    blockReason = BlockReason.SPENDING_LIMIT,
                    message = "Insufficient tokens for this app"
                )
            }
            return EnforcementResult(
                decision = EnforcementDecision.ALLOW,
                blockReason = null,
                message = null
            )
        }

        return EnforcementResult(
            decision = EnforcementDecision.BLOCK,
            blockReason = BlockReason.PARENTAL_BLOCK,
            message = "Unknown rule type"
        )
    }

    fun updateRules(newRules: Map<String, AppRule>) {
        _rulesCache.value = newRules
    }

    fun getRule(packageName: String): AppRule? = appRules[packageName]
}

data class EnforcementResult(
    val decision: EnforcementDecision,
    val blockReason: BlockReason?,
    val message: String?
)

