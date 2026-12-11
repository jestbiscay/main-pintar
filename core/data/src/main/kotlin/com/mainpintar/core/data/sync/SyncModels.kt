package com.mainpintar.core.data.sync

import com.mainpintar.core.domain.model.UsageSession
import kotlinx.serialization.Serializable

@Serializable
data class IngestDeviceEventsRequest(
    val deviceId: String,
    val childId: String,
    val sessions: List<UsageSessionInput>,
    val clientTimestamp: Long,
    val schemaVersion: Int = 1
)

@Serializable
data class UsageSessionInput(
    val sessionId: String,
    val packageName: String,
    val startTimeMillis: Long,
    val durationMillis: Long,
    val ruleVersion: String,
    val endReason: String,
    val tokensEarned: Int
)

@Serializable
data class IngestDeviceEventsResponse(
    val success: Boolean,
    val acceptedSessionIds: List<String> = emptyList(),
    val rejectedSessionIds: List<String> = emptyList(),
    val serverTimestamp: Long = 0,
    val walletBalance: Long = 0,
    val errorCode: String? = null
)

@Serializable
data class SessionResultDto(
    val sessionId: String,
    val accepted: Boolean,
    val tokensCredited: Int = 0,
    val reason: String? = null
)

@Serializable
data class BatchSettlement(
    val settled: Int,
    val failed: Int,
    val tokensCredited: Long
)

@Serializable
data class BatchOutcome(
    val synced: Boolean,
    val settlement: BatchSettlement? = null,
    val error: String? = null
)

@Serializable
data class SyncRulesRequest(
    val deviceId: String,
    val childId: String,
    val lastRuleVersion: String? = null
)

@Serializable
data class SyncRulesResponse(
    val success: Boolean,
    val ruleVersion: String,
    val rules: List<RemoteAppRule> = emptyList(),
    val familyConfig: RemoteFamilyConfig? = null,
    val errorCode: String? = null
)

@Serializable
data class RemoteAppRule(
    val packageName: String,
    val appName: String,
    val category: String,
    val type: String,
    val tokensPerMinute: Int,
    val isBlocked: Boolean,
    val dailyCapTokens: Int = 0
)

@Serializable
data class RemoteFamilyConfig(
    val tokensPerUnit: Int = 100,
    val defaultSpendRate: Int = 1,
    val defaultDailyCapTokens: Int = 0,
    val defaultDiminishingReturnsMinutes: Int = 30,
    val defaultReducedRateMultiplier: Float = 0.5f,
    val timezone: String = "UTC"
)

/**
 * SyncManager - orchestrates offline-first sync of sessions, rules, and wallet.
 * Mirrors the original app's SyncManager/SyncWorker design.
 */
interface SyncManager {
    suspend fun syncPendingSessions(deviceId: String, childId: String): BatchOutcome
    suspend fun pullRules(deviceId: String, childId: String): SyncRulesResponse
    suspend fun fullSync(deviceId: String, childId: String): SyncResult
}

data class SyncResult(
    val sessionsSynced: Int,
    val rulesUpdated: Boolean,
    val walletBalance: Long,
    val error: String? = null
) {
    val isSuccess: Boolean get() = error == null
}

/**
 * SessionSyncFilter - decides which sessions are eligible for upload.
 * Sessions shorter than MIN_SYNC_SESSION_MILLIS are dropped to reduce noise.
 */
object SessionSyncFilter {
    const val MIN_SYNC_SESSION_MILLIS = 5_000L
    const val MAX_BATCH_SIZE = 100

    fun isEligible(session: UsageSession): Boolean =
        session.durationMillis >= MIN_SYNC_SESSION_MILLIS

    fun filterEligible(sessions: List<UsageSession>): List<UsageSession> =
        sessions.filter(::isEligible).take(MAX_BATCH_SIZE)

    fun toInput(session: UsageSession): UsageSessionInput = UsageSessionInput(
        sessionId = session.sessionId,
        packageName = session.packageName,
        startTimeMillis = session.startTimeMillis,
        durationMillis = session.durationMillis,
        ruleVersion = session.ruleVersion,
        endReason = session.endReason.name,
        tokensEarned = session.tokensEarned
    )
}

