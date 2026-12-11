package com.mainpintar.core.engine

import com.mainpintar.core.domain.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * EnforcementManager - Real-time app blocking and monitoring
 * Based on Earned's UsageMonitorService and BlockingOverlayService
 */
class EnforcementManager(
    private val rulesEngine: RulesEngine,
    private val keywordBlockMonitor: KeywordBlockMonitor,
    private val scope: CoroutineScope
) {

    private val _enforcementState = MutableStateFlow<EnforcementState>(EnforcementState())
    val enforcementState: StateFlow<EnforcementState> = _enforcementState.asStateFlow()

    private val activeSessions = ConcurrentHashMap<String, ActiveSessionState>()
    private val blockedApps = ConcurrentHashMap<String, BlockReason>()
    private var currentForegroundApp: String? = null
    private var monitoringJob: Job? = null

    data class EnforcementState(
        val currentPackage: String? = null,
        val isBlocked: Boolean = false,
        val blockReason: BlockReason? = null,
        val protectionStatus: ProtectionStatus = ProtectionStatus(true),
        val activeSession: ActiveSessionState? = null,
        val spendingCapacityRemaining: Long = 0
    )

    data class ActiveSessionState(
        val sessionId: String,
        val packageName: String,
        val startTime: Long,
        val ruleType: RuleType,
        val tokensPerMinute: Int,
        var tokensEarned: Int = 0,
        var durationMinutes: Int = 0
    )

    /**
     * Start monitoring foreground app changes
     */
    fun startMonitoring() {
        monitoringJob = scope.launch(Dispatchers.IO) {
            // This would integrate with UsageStatsManager in real implementation
            // For now, we expose the API
        }
    }

    fun stopMonitoring() {
        monitoringJob?.cancel()
        monitoringJob = null
    }

    /**
     * Called when foreground app changes
     */
    fun onForegroundAppChanged(packageName: String?, timestamp: Long = System.currentTimeMillis()) {
        val previousApp = currentForegroundApp
        currentForegroundApp = packageName

        // End previous session
        previousApp?.let { prevPkg ->
            endSession(prevPkg, timestamp)
        }

        // Start new session
        packageName?.let { newPkg ->
            startSession(newPkg, timestamp)
        }

        updateEnforcementState()
    }

    private fun startSession(packageName: String, timestamp: Long) {
        val rule = rulesEngine.getRule(packageName)
        val ruleType = rule?.type ?: RuleType.BLOCKED
        val tokensPerMinute = rule?.tokensPerMinute ?: 0

        val sessionId = "session_${System.currentTimeMillis()}_${packageName.hashCode()}"
        val session = ActiveSessionState(
            sessionId = sessionId,
            packageName = packageName,
            startTime = timestamp,
            ruleType = ruleType,
            tokensPerMinute = tokensPerMinute
        )

        activeSessions[packageName] = session
    }

    private fun endSession(packageName: String, timestamp: Long): UsageSession? {
        val session = activeSessions.remove(packageName)
            ?: return null

        val durationMillis = timestamp - session.startTime
        val durationMinutes = (durationMillis / 60000).toInt()

        var tokensEarned = 0
        if (session.ruleType == RuleType.EARNING) {
            val result = rulesEngine.calculateEarnings(
                packageName = packageName,
                durationMinutes = durationMinutes,
                alreadyEarnedToday = 0 // Would need wallet daily tracking
            )
            tokensEarned = result.tokensEarned
        }

        val usageSession = UsageSession(
            sessionId = session.sessionId,
            deviceId = "current_device", // Would be injected
            packageName = packageName,
            startTimeMillis = session.startTime,
            durationMillis = durationMillis,
            ruleVersion = "1",
            endReason = SessionEndReason.APP_SWITCH,
            tokensEarned = tokensEarned
        )

        return usageSession
    }

    /**
     * Check if an app should be blocked right now
     */
    fun shouldBlockApp(packageName: String, wallet: Wallet, protectionStatus: ProtectionStatus): Boolean {
        val result = rulesEngine.checkEnforcement(packageName, wallet, protectionStatus)
        val blocked = result.decision == EnforcementDecision.BLOCK

        if (blocked) {
            blockedApps[packageName] = result.blockReason ?: BlockReason.PARENTAL_BLOCK
        } else {
            blockedApps.remove(packageName)
        }

        updateEnforcementState()
        return blocked
    }

    /**
     * Get the blocking overlay intent for a blocked app
     */
    fun getBlockingOverlayIntent(packageName: String, wallet: Wallet): BlockingOverlayData? {
        val blockReason = blockedApps[packageName]
            ?: return null

        return BlockingOverlayData(
            packageName = packageName,
            appName = rulesEngine.getRule(packageName)?.appName ?: packageName,
            blockReason = blockReason,
            balance = wallet.screenTimeTokens,
            tokensNeeded = rulesEngine.getRule(packageName)?.tokensPerMinute?.toLong() ?: 0
        )
    }

    private fun updateEnforcementState() {
        val currentPkg = currentForegroundApp
        val blocked = currentPkg?.let { shouldBlockApp(it, Wallet("temp", 0, 0), ProtectionStatus(true)) } ?: false
        val reason = currentPkg?.let { blockedApps[it] }

        _enforcementState.value = EnforcementState(
            currentPackage = currentPkg,
            isBlocked = blocked,
            blockReason = reason,
            protectionStatus = ProtectionStatus(true),
            activeSession = currentPkg?.let { activeSessions[it] },
            spendingCapacityRemaining = 0 // Would calculate from wallet
        )
    }

    fun getBlockedApps(): List<String> = blockedApps.keys.toList()

    fun isAppBlocked(packageName: String): Boolean = blockedApps.containsKey(packageName)

    fun getActiveSession(packageName: String): ActiveSessionState? = activeSessions[packageName]

    /**
     * Check text input against keyword blocks.
     * Returns a KeywordBlockMatch if any keyword is triggered.
     */
    suspend fun checkKeywordBlock(familyId: String, inputText: String): KeywordBlockMatch? {
        return keywordBlockMonitor.checkText(familyId, inputText)
    }

    /**
     * Execute the action for a keyword block match.
     * Returns true if action was executed (e.g., lock screen triggered).
     */
    suspend fun executeKeywordBlockAction(match: KeywordBlockMatch): Boolean {
        return when (match.action) {
            KeywordBlockAction.BLOCK_APP -> {
                // Block the current foreground app
                currentForegroundApp?.let { pkg ->
                    blockedApps[pkg] = BlockReason.PARENTAL_BLOCK
                    updateEnforcementState()
                }
                true
            }
            KeywordBlockAction.LOCK_SCREEN -> {
                // Trigger screen lock for configured duration
                // This would integrate with DevicePolicyManager.lockNow()
                scope.launch {
                    // Notify UI to show lock screen
                    // Actual lock would be via DeviceOwnerManager.lockDevice()
                }
                true
            }
            KeywordBlockAction.SHOW_WARNING -> {
                // Show warning notification/toast
                true
            }
        }
    }
}

data class BlockingOverlayData(
    val packageName: String,
    val appName: String,
    val blockReason: BlockReason,
    val balance: Long,
    val tokensNeeded: Long
)

