package com.mainpintar.core.data.sync

import com.mainpintar.core.data.repository.RulesRepository
import com.mainpintar.core.data.repository.SessionRepository
import com.mainpintar.core.data.repository.WalletRepository
import com.mainpintar.core.domain.model.UsageSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncManagerImpl @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val rulesRepository: RulesRepository,
    private val walletRepository: WalletRepository,
    private val scope: CoroutineScope
) : SyncManager {

    override suspend fun syncPendingSessions(deviceId: String, childId: String): BatchOutcome {
        val unsynced = sessionRepository.observeUnsynced(deviceId).first()
        val eligible = SessionSyncFilter.filterEligible(unsynced)
        if (eligible.isEmpty()) return BatchOutcome(synced = true, settlement = BatchSettlement(0, 0, 0))

        val inputs = eligible.map(SessionSyncFilter::toInput)
        val request = IngestDeviceEventsRequest(
            deviceId = deviceId,
            childId = childId,
            sessions = inputs,
            clientTimestamp = System.currentTimeMillis()
        )

        // TODO: call Cloud Function `ingestDeviceEvents`
        // val response = functionsClient.ingestDeviceEvents(request)
        // For now, simulate success
        val accepted = inputs.map { it.sessionId }
        val settlement = BatchSettlement(
            settled = accepted.size,
            failed = 0,
            tokensCredited = inputs.sumOf { it.tokensEarned.toLong() }
        )

        // Mark synced locally
        for (sessionId in accepted) {
            sessionRepository.markSynced(sessionId)
        }

        return BatchOutcome(synced = true, settlement = settlement)
    }

    override suspend fun pullRules(deviceId: String, childId: String): SyncRulesResponse {
        // TODO: call Cloud Function `syncRules`
        // val response = functionsClient.syncRules(SyncRulesRequest(deviceId, childId))
        return SyncRulesResponse(
            success = true,
            ruleVersion = "1",
            rules = emptyList(),
            familyConfig = RemoteFamilyConfig()
        )
    }

    override suspend fun fullSync(deviceId: String, childId: String): SyncResult {
        val sessionResult = syncPendingSessions(deviceId, childId)
        val rulesResult = pullRules(deviceId, childId)
        val wallet = walletRepository.getWallet(childId)

        return SyncResult(
            sessionsSynced = sessionResult.settlement?.settled ?: 0,
            rulesUpdated = rulesResult.success,
            walletBalance = wallet?.totalTokens ?: 0,
            error = if (sessionResult.synced && rulesResult.success) null else "Partial sync failure"
        )
    }
}

/**
 * SyncWorker - WorkManager periodic worker for background sync.
 * Runs every 15 minutes when constraints are met (network, charging optional).
 */
class SyncWorker(
    context: android.content.Context,
    params: androidx.work.WorkerParameters
) : androidx.work.CoroutineWorker(context, params) {

    private val syncManager: SyncManager by lazy {
        // In real app: Hilt entry point
        throw UnsupportedOperationException("Hilt not wired yet")
    }

    override suspend fun doWork(): androidx.work.Result {
        val deviceId = inputData.getString("deviceId") ?: return androidx.work.Result.failure()
        val childId = inputData.getString("childId") ?: return androidx.work.Result.failure()

        return try {
            val result = syncManager.fullSync(deviceId, childId)
            if (result.isSuccess) androidx.work.Result.success() else androidx.work.Result.retry()
        } catch (e: Exception) {
            androidx.work.Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "EarnedSyncWorker"
        const val INTERVAL_MINUTES = 15
        const val FLEX_MINUTES = 5

        fun enqueuePeriodic(context: android.content.Context) {
            val request = androidx.work.PeriodicWorkRequestBuilder<SyncWorker>(
                INTERVAL_MINUTES, androidx.work.TimeUnit.MINUTES,
                FLEX_MINUTES, androidx.work.TimeUnit.MINUTES
            )
                .setConstraints(
                    androidx.work.Constraints.Builder()
                        .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                        .build()
                )
                .setInputData(
                    androidx.work.Data.Builder()
                        .putString("deviceId", getDeviceId(context))
                        .putString("childId", getChildId(context))
                        .build()
                )
                .build()

            androidx.work.WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    WORK_NAME,
                    androidx.work.ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
        }

        private fun getDeviceId(context: android.content.Context): String =
            android.provider.Settings.Secure.getString(
                context.contentResolver,
                android.provider.Settings.Secure.ANDROID_ID
            ) ?: "unknown"

        private fun getChildId(context: android.content.Context): String =
            context.getSharedPreferences("earned_prefs", Context.MODE_PRIVATE)
                .getString("current_child_id", "") ?: ""
    }
}

