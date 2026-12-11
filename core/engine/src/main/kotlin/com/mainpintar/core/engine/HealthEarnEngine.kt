package com.mainpintar.core.engine

import com.mainpintar.core.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * HealthEarnEngine - Converts Health Connect data to tokens
 * Based on Earned's HealthEarnEngine and HealthConnectProvider
 */
class HealthEarnEngine(
    private val healthEarnRule: HealthEarnRule = HealthEarnRule()
) {

    private val _healthEarnRule = MutableStateFlow(healthEarnRule)
    val healthEarnRuleFlow: StateFlow<HealthEarnRule> = _healthEarnRule.asStateFlow()

    data class HealthEarnResult(
        val tokensEarned: Int,
        val stepsUsed: Int,
        val activeMinutesUsed: Int,
        val activeCaloriesUsed: Int,
        val remainingDailyCap: Int
    )

    /**
     * Calculate tokens earned from health data
     */
    fun calculateHealthEarnings(
        snapshot: HealthSnapshot,
        alreadyEarnedToday: Int = 0
    ): HealthEarnResult {
        if (!healthEarnRule.enabled) {
            return HealthEarnResult(0, 0, 0, 0, healthEarnRule.maxHealthTokensPerDay)
        }

        val remainingCap = maxOf(0, healthEarnRule.maxHealthTokensPerDay - alreadyEarnedToday)
        if (remainingCap <= 0) {
            return HealthEarnResult(0, 0, 0, 0, 0)
        }

        var tokensFromSteps = 0
        var tokensFromActiveMinutes = 0
        var tokensFromCalories = 0

        if (healthEarnRule.stepsPerToken > 0) {
            tokensFromSteps = snapshot.steps / healthEarnRule.stepsPerToken
        }

        if (healthEarnRule.activeMinutesPerToken > 0) {
            tokensFromActiveMinutes = snapshot.activeMinutes / healthEarnRule.activeMinutesPerToken
        }

        if (healthEarnRule.activeCaloriesPerToken > 0) {
            tokensFromCalories = snapshot.activeCalories / healthEarnRule.activeCaloriesPerToken
        }

        // Use the maximum of the three metrics (not sum) to avoid double counting
        val totalTokens = maxOf(tokensFromSteps, tokensFromActiveMinutes, tokensFromCalories)
        val cappedTokens = minOf(totalTokens, remainingCap)

        return HealthEarnResult(
            tokensEarned = cappedTokens,
            stepsUsed = cappedTokens * healthEarnRule.stepsPerToken,
            activeMinutesUsed = cappedTokens * healthEarnRule.activeMinutesPerToken,
            activeCaloriesUsed = cappedTokens * healthEarnRule.activeCaloriesPerToken,
            remainingDailyCap = remainingCap - cappedTokens
        )
    }

    fun updateHealthEarnRule(newRule: HealthEarnRule) {
        _healthEarnRule.value = newRule
    }

    fun getCurrentRule(): HealthEarnRule = _healthEarnRule.value
}

