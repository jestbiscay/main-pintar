package com.mainpintar.core.data.repository

import com.mainpintar.core.data.dao.AppRuleDao
import com.mainpintar.core.data.dao.ChildModeSessionDao
import com.mainpintar.core.data.dao.HealthSnapshotDao
import com.mainpintar.core.data.dao.KeywordBlockDao
import com.mainpintar.core.data.dao.PairingCodeDao
import com.mainpintar.core.data.dao.UsageSessionDao
import com.mainpintar.core.data.dao.WalletDao
import com.mainpintar.core.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RulesRepository @Inject constructor(
    private val appRuleDao: AppRuleDao
) {
    fun observeRules(): Flow<List<AppRule>> =
        appRuleDao.getAllRules().map { list -> list.map { it.toDomain() } }

    fun observeRule(packageName: String): Flow<AppRule?> =
        appRuleDao.getRule(packageName).map { it?.toDomain() }

    suspend fun getRule(packageName: String): AppRule? =
        appRuleDao.getRuleSync(packageName)?.toDomain()

    suspend fun getRuleMap(): Map<String, AppRule> =
        appRuleDao.getAllRulesSnapshot().associate { it.packageName to it.toDomain() }

    suspend fun upsertRule(rule: AppRule) = appRuleDao.insertRule(rule.toEntity())

    suspend fun upsertRules(rules: List<AppRule>) = appRuleDao.insertRules(rules.map { it.toEntity() })

    suspend fun deleteRule(packageName: String) = appRuleDao.deleteRuleByPackage(packageName)

    suspend fun clearAll() = appRuleDao.clearAllRules()

    suspend fun ruleCount(): Int = appRuleDao.getRuleCount()

    private fun AppRuleEntity.toDomain() = AppRule(
        packageName = packageName,
        appName = appName,
        category = category,
        type = type,
        tokensPerMinute = tokensPerMinute,
        isBlocked = isBlocked,
        dailyCapTokens = dailyCapTokens,
        diminishingReturnsMinutes = diminishingReturnsMinutes,
        reducedRateMultiplier = reducedRateMultiplier
    )
}

@Singleton
class WalletRepository @Inject constructor(
    private val walletDao: WalletDao
) {
    fun observeWallet(childId: String): Flow<Wallet?> =
        walletDao.getWallet(childId).map { it?.toDomain() }

    suspend fun getWallet(childId: String): Wallet? =
        walletDao.getWalletSync(childId)?.toDomain()

    suspend fun ensureWallet(childId: String): Wallet {
        val existing = walletDao.getWalletSync(childId)
        if (existing != null) return existing.toDomain()
        val fresh = WalletEntity(childId = childId)
        walletDao.insertWallet(fresh)
        return fresh.toDomain()
    }

    suspend fun credit(
        childId: String,
        amount: Long,
        type: LedgerEntryType,
        source: EntrySource,
        referenceId: String? = null,
        description: String? = null
    ) = walletDao.recordEarning(childId, amount, type, source, referenceId, description)

    fun observeLedger(childId: String, limit: Int = 100): Flow<List<LedgerEntry>> =
        walletDao.getLedgerEntries(childId, limit).map { list -> list.map { it.toDomain() } }

    suspend fun setState(childId: String, state: WalletState) =
        walletDao.updateWalletState(childId, state)

    private fun WalletEntity.toDomain() = Wallet(
        childId = childId,
        screenTimeTokens = screenTimeTokens,
        rewardTokens = rewardTokens,
        savedTokens = savedTokens,
        tokensSetAside = tokensSetAside,
        rewardTokensReserved = rewardTokensReserved,
        state = state,
        lastCreditEntryId = lastCreditEntryId,
        nextResetAtMs = nextResetAtMs
    )

    private fun LedgerEntryEntity.toDomain() = LedgerEntry(
        entryId = entryId,
        childId = childId,
        entryType = entryType,
        amountTokens = amountTokens,
        balanceAfterTokens = balanceAfterTokens,
        source = source,
        referenceId = referenceId,
        description = description,
        metadataJson = metadataJson
    )
}

@Singleton
class SessionRepository @Inject constructor(
    private val usageSessionDao: UsageSessionDao
) {
    fun observeSessions(deviceId: String, limit: Int = 100): Flow<List<UsageSession>> =
        usageSessionDao.getSessionsByDevice(deviceId, limit).map { list -> list.map { it.toDomain() } }

    fun observeUnsynced(deviceId: String): Flow<List<UsageSession>> =
        usageSessionDao.getUnsyncedSessions(deviceId).map { list -> list.map { it.toDomain() } }

    suspend fun record(session: UsageSession) = usageSessionDao.insertSession(session.toEntity())

    suspend fun markSynced(sessionId: String) = usageSessionDao.markSynced(sessionId)

    suspend fun unsyncedCount(deviceId: String): Int = usageSessionDao.getUnsyncedCount(deviceId)

    suspend fun todayTokens(deviceId: String): Long = usageSessionDao.getTodayTokensEarned(deviceId) ?: 0

    suspend fun todayAppMillis(deviceId: String, packageName: String): Long =
        usageSessionDao.getTodayAppUsageMillis(deviceId, packageName) ?: 0

    suspend fun pruneSynced(beforeTimestamp: Long) =
        usageSessionDao.deleteOldSyncedSessions(beforeTimestamp)

    private fun UsageSessionEntity.toDomain() = UsageSession(
        sessionId = sessionId,
        deviceId = deviceId,
        packageName = packageName,
        startTimeMillis = startTimeMillis,
        durationMillis = durationMillis,
        ruleVersion = ruleVersion,
        endReason = endReason,
        tokensEarned = tokensEarned,
        wallEndMillis = wallEndMillis
    )
}

@Singleton
class HealthRepository @Inject constructor(
    private val healthSnapshotDao: HealthSnapshotDao
) {
    fun observeSnapshots(childId: String, limit: Int = 30): Flow<List<HealthSnapshot>> =
        healthSnapshotDao.getSnapshotsByChild(childId, limit).map { list -> list.map { it.toDomain() } }

    suspend fun getSnapshot(childId: String, date: String): HealthSnapshot? =
        healthSnapshotDao.getSnapshot(childId, date)?.toDomain()

    suspend fun record(snapshot: HealthSnapshot) = healthSnapshotDao.insertSnapshot(snapshot.toEntity())

    suspend fun dayTokens(childId: String, date: String): Long =
        healthSnapshotDao.getDayTokensEarned(childId, date) ?: 0

    suspend fun markSynced(snapshotId: String) = healthSnapshotDao.markSynced(snapshotId)

    private fun HealthSnapshotEntity.toDomain() = HealthSnapshot(
        snapshotId = snapshotId,
        childId = childId,
        deviceId = deviceId,
        date = date,
        steps = steps,
        activeMinutes = activeMinutes,
        activeCalories = activeCalories,
        providerName = providerName,
        tokensEarned = tokensEarned
    )
}

@Singleton
class KeywordBlockRepository @Inject constructor(
    private val keywordBlockDao: KeywordBlockDao
) {
    fun observeActiveBlocks(familyId: String): Flow<List<KeywordBlock>> =
        keywordBlockDao.getActiveBlocks(familyId).map { list -> list.map { it.toDomain() } }

    suspend fun getActiveBlocks(familyId: String): List<KeywordBlock> =
        keywordBlockDao.getActiveBlocksSync(familyId).map { it.toDomain() }

    suspend fun addBlock(block: KeywordBlock) = keywordBlockDao.insertBlock(block.toEntity())

    suspend fun updateBlock(block: KeywordBlock) = keywordBlockDao.updateBlock(block.toEntity())

    suspend fun deleteBlock(id: Long) = keywordBlockDao.deleteBlockById(id)

    suspend fun deactivateBlock(id: Long) = keywordBlockDao.deactivateBlock(id)

    private fun KeywordBlockEntity.toDomain() = KeywordBlock(
        id = id,
        familyId = familyId,
        keyword = keyword,
        action = action,
        lockDurationMinutes = lockDurationMinutes,
        isCaseSensitive = isCaseSensitive,
        isRegex = isRegex,
        createdBy = createdBy,
        isActive = isActive
    )
}

@Singleton
class ChildModeSessionRepository @Inject constructor(
    private val childModeSessionDao: ChildModeSessionDao
) {
    fun observeActiveSession(parentId: String): Flow<ChildModeSession?> =
        childModeSessionDao.getActiveSession(parentId).map { it?.toDomain() }

    suspend fun getActiveSession(parentId: String): ChildModeSession? =
        childModeSessionDao.getActiveSessionSync(parentId)?.toDomain()

    suspend fun getActiveSessionForChild(childId: String): ChildModeSession? =
        childModeSessionDao.getActiveSessionForChildSync(childId)?.toDomain()

    fun observeSessionHistory(parentId: String, limit: Int = 50): Flow<List<ChildModeSession>> =
        childModeSessionDao.getSessionHistory(parentId, limit).map { list -> list.map { it.toDomain() } }

    suspend fun startSession(session: ChildModeSession) = childModeSessionDao.insertSession(session.toEntity())

    suspend fun endSession(id: Long, endedBy: String) =
        childModeSessionDao.endSession(id, System.currentTimeMillis(), endedBy)

    suspend fun addTokensUsed(id: Long, amount: Long) = childModeSessionDao.addTokensUsed(id, amount)

    suspend fun getExpiredSessions(): List<ChildModeSession> =
        childModeSessionDao.getExpiredSessions(System.currentTimeMillis()).map { it.toDomain() }

    suspend fun cleanupOldSessions(parentId: String, beforeTimestamp: Long) =
        childModeSessionDao.deleteOldSessions(parentId, beforeTimestamp)

    private fun ChildModeSessionEntity.toDomain() = ChildModeSession(
        id = id,
        parentUserId = parentUserId,
        childId = childId,
        startedAt = startedAt,
        durationMinutes = durationMinutes,
        endsAt = endsAt,
        isActive = isActive,
        allowedApps = kotlinx.serialization.json.Json.decodeFromString(allowedAppsJson),
        blockedApps = kotlinx.serialization.json.Json.decodeFromString(blockedAppsJson),
        tokenBudget = tokenBudget,
        tokensUsed = tokensUsed,
        endedAt = endedAt,
        endedBy = endedBy
    )
}

@Singleton
class PairingCodeRepository @Inject constructor(
    private val pairingCodeDao: PairingCodeDao
) {
    suspend fun getByCode(code: String): PairingCode? =
        pairingCodeDao.getByCode(code)?.toDomain()

    fun observeByFamily(familyId: String): Flow<List<PairingCode>> =
        pairingCodeDao.getByFamily(familyId).map { list -> list.map { it.toDomain() } }

    fun observePendingByFamily(familyId: String): Flow<List<PairingCode>> =
        pairingCodeDao.getByFamilyAndStatus(familyId, PairingStatus.PENDING).map { list -> list.map { it.toDomain() } }

    fun observeByParent(parentId: String): Flow<List<PairingCode>> =
        pairingCodeDao.getByParent(parentId).map { list -> list.map { it.toDomain() } }

    suspend fun createPairingCode(code: PairingCode) = pairingCodeDao.insertCode(code.toEntity())

    suspend fun markScanned(code: String, scannedBy: String) =
        pairingCodeDao.markScanned(code, PairingStatus.SCANNED, System.currentTimeMillis(), scannedBy)

    suspend fun completePairing(code: String, childId: String) {
        pairingCodeDao.updateStatus(code, PairingStatus.COMPLETED)
        // Child ID would be set via a separate update if needed
    }

    suspend fun cancelPairing(code: String) = pairingCodeDao.updateStatus(code, PairingStatus.CANCELLED)

    suspend fun cleanupExpired() = pairingCodeDao.deleteExpired(System.currentTimeMillis())

    private fun PairingCodeEntity.toDomain() = PairingCode(
        id = id,
        pairingCode = pairingCode,
        familyId = familyId,
        childId = childId,
        parentUserId = parentUserId,
        deviceName = deviceName,
        deviceModel = deviceModel,
        status = status,
        createdAt = createdAt,
        expiresAt = expiresAt,
        scannedAt = scannedAt,
        scannedBy = scannedBy,
        qrDataJson = qrDataJson
    )
}

