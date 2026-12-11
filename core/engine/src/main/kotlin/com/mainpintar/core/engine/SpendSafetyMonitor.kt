package com.mainpintar.core.engine

import com.mainpintar.core.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * SpendSafetyMonitor - Tracks spending debt and safety limits
 * Based on Earned's SpendDebtLedger and SpendSafetyMonitor
 */
class SpendSafetyMonitor(
    private val familyConfig: FamilyConfig = FamilyConfig()
) {

    private val _spendSafetyState = MutableStateFlow(SpendSafetyState())
    val spendSafetyState: StateFlow<SpendSafetyState> = _spendSafetyState.asStateFlow()

    private val spendDebtLedger = SpendDebtLedger()

    data class FamilyConfig(
        val dailySpendCapTokens: Long = 0, // 0 = no limit
        val weeklySpendCapTokens: Long = 0,
        val monthlySpendCapTokens: Long = 0,
        val maxDebtTokens: Long = 10000,
        val gracePeriodMinutes: Int = 30
    )

    data class SpendSafetyState(
        val authoritative: Boolean = true,
        val dailySpentTokens: Long = 0,
        val weeklySpentTokens: Long = 0,
        val monthlySpentTokens: Long = 0,
        val currentDebtTokens: Long = 0,
        val isInGracePeriod: Boolean = false,
        val gracePeriodEndsAt: Long = 0,
        val lastResetDaily: Long = 0,
        val lastResetWeekly: Long = 0,
        val lastResetMonthly: Long = 0
    )

    /**
     * Record spending and check safety limits
     */
    fun recordSpending(
        childId: String,
        tokensSpent: Long,
        timestamp: Long = System.currentTimeMillis()
    ): SpendSafetyResult {
        val state = _spendSafetyState.value
        val now = timestamp

        // Check reset periods
        val updatedState = checkAndResetPeriods(state, now)

        val newDailySpent = updatedState.dailySpentTokens + tokensSpent
        val newWeeklySpent = updatedState.weeklySpentTokens + tokensSpent
        val newMonthlySpent = updatedState.monthlySpentTokens + tokensSpent

        // Check caps
        val dailyCapExceeded = familyConfig.dailySpendCapTokens > 0 && newDailySpent > familyConfig.dailySpendCapTokens
        val weeklyCapExceeded = familyConfig.weeklySpendCapTokens > 0 && newWeeklySpent > familyConfig.weeklySpendCapTokens
        val monthlyCapExceeded = familyConfig.monthlySpendCapTokens > 0 && newMonthlySpent > familyConfig.monthlySpendCapTokens

        var newDebt = updatedState.currentDebtTokens
        var inGracePeriod = updatedState.isInGracePeriod
        var graceEndsAt = updatedState.gracePeriodEndsAt

        if (dailyCapExceeded || weeklyCapExceeded || monthlyCapExceeded) {
            // Enter grace period if not already in one
            if (!inGracePeriod) {
                inGracePeriod = true
                graceEndsAt = now + (familyConfig.gracePeriodMinutes * 60 * 1000L)
            }
            // Accumulate debt
            newDebt += tokensSpent
        } else if (inGracePeriod && now >= graceEndsAt) {
            // Grace period ended
            inGracePeriod = false
            graceEndsAt = 0
        }

        // Check max debt
        val debtExceeded = newDebt > familyConfig.maxDebtTokens

        val newState = SpendSafetyState(
            authoritative = true,
            dailySpentTokens = newDailySpent,
            weeklySpentTokens = newWeeklySpent,
            monthlySpentTokens = newMonthlySpent,
            currentDebtTokens = newDebt,
            isInGracePeriod = inGracePeriod,
            gracePeriodEndsAt = graceEndsAt,
            lastResetDaily = updatedState.lastResetDaily,
            lastResetWeekly = updatedState.lastResetWeekly,
            lastResetMonthly = updatedState.lastResetMonthly
        )

        _spendSafetyState.value = newState

        // Record in ledger
        spendDebtLedger.recordEntry(
            childId = childId,
            tokensSpent = tokensSpent,
            debtAfter = newDebt,
            timestamp = now,
            inGracePeriod = inGracePeriod
        )

        return SpendSafetyResult(
            allowed = !debtExceeded,
            dailySpent = newDailySpent,
            weeklySpent = newWeeklySpent,
            monthlySpent = newMonthlySpent,
            currentDebt = newDebt,
            inGracePeriod = inGracePeriod,
            gracePeriodEndsAt = graceEndsAt,
            debtExceeded = debtExceeded,
            dailyCapExceeded = dailyCapExceeded,
            weeklyCapExceeded = weeklyCapExceeded,
            monthlyCapExceeded = monthlyCapExceeded
        )
    }

    private fun checkAndResetPeriods(state: SpendSafetyState, now: Long): SpendSafetyState {
        var newState = state
        val dayMs = 24 * 60 * 60 * 1000L
        val weekMs = 7 * dayMs
        val monthMs = 30 * dayMs // Approximate

        if (now - state.lastResetDaily >= dayMs) {
            newState = newState.copy(dailySpentTokens = 0, lastResetDaily = now)
        }
        if (now - state.lastResetWeekly >= weekMs) {
            newState = newState.copy(weeklySpentTokens = 0, lastResetWeekly = now)
        }
        if (now - state.lastResetMonthly >= monthMs) {
            newState = newState.copy(monthlySpentTokens = 0, lastResetMonthly = now)
        }
        return newState
    }

    fun getCurrentState(): SpendSafetyState = _spendSafetyState.value

    fun resetDebt(childId: String) {
        _spendSafetyState.value = _spendSafetyState.value.copy(currentDebtTokens = 0, isInGracePeriod = false, gracePeriodEndsAt = 0)
        spendDebtLedger.clearDebt(childId)
    }

    fun getDebtHistory(childId: String): List<SpendDebtEntry> = spendDebtLedger.getHistory(childId)
}

data class SpendSafetyResult(
    val allowed: Boolean,
    val dailySpent: Long,
    val weeklySpent: Long,
    val monthlySpent: Long,
    val currentDebt: Long,
    val inGracePeriod: Boolean,
    val gracePeriodEndsAt: Long,
    val debtExceeded: Boolean,
    val dailyCapExceeded: Boolean,
    val weeklyCapExceeded: Boolean,
    val monthlyCapExceeded: Boolean
)

class SpendDebtLedger {
    private val entries = mutableMapOf<String, MutableList<SpendDebtEntry>>()

    fun recordEntry(
        childId: String,
        tokensSpent: Long,
        debtAfter: Long,
        timestamp: Long,
        inGracePeriod: Boolean
    ) {
        val entry = SpendDebtEntry(
            entryId = "debt_${System.currentTimeMillis()}_${childId.hashCode()}",
            childId = childId,
            tokensSpent = tokensSpent,
            debtAfter = debtAfter,
            timestamp = timestamp,
            inGracePeriod = inGracePeriod
        )
        entries.getOrPut(childId) { mutableListOf() }.add(entry)
    }

    fun getHistory(childId: String): List<SpendDebtEntry> = entries[childId]?.toList() ?: emptyList()

    fun clearDebt(childId: String) {
        entries[childId]?.clear()
    }
}

data class SpendDebtEntry(
    val entryId: String,
    val childId: String,
    val tokensSpent: Long,
    val debtAfter: Long,
    val timestamp: Long,
    val inGracePeriod: Boolean
)

