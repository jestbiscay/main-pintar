package com.mainpintar.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import com.mainpintar.core.domain.model.WalletEntity
import com.mainpintar.core.domain.model.LedgerEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {

    @Query("SELECT * FROM wallets WHERE child_id = :childId")
    fun getWallet(childId: String): Flow<WalletEntity?>

    @Query("SELECT * FROM wallets WHERE child_id = :childId")
    suspend fun getWalletSync(childId: String): WalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallet(wallet: WalletEntity): Long

    @Update
    suspend fun updateWallet(wallet: WalletEntity): Int

    @Query("UPDATE wallets SET screen_time_tokens = screen_time_tokens + :amount WHERE child_id = :childId")
    suspend fun addScreenTimeTokens(childId: String, amount: Long): Int

    @Query("UPDATE wallets SET reward_tokens = reward_tokens + :amount WHERE child_id = :childId")
    suspend fun addRewardTokens(childId: String, amount: Long): Int

    @Query("UPDATE wallets SET saved_tokens = saved_tokens + :amount WHERE child_id = :childId")
    suspend fun addSavedTokens(childId: String, amount: Long): Int

    @Query("UPDATE wallets SET tokens_set_aside = tokens_set_aside + :amount WHERE child_id = :childId")
    suspend fun addTokensSetAside(childId: String, amount: Long): Int

    @Query("UPDATE wallets SET reward_tokens_reserved = reward_tokens_reserved + :amount WHERE child_id = :childId")
    suspend fun addRewardTokensReserved(childId: String, amount: Long): Int

    @Query("UPDATE wallets SET state = :state WHERE child_id = :childId")
    suspend fun updateWalletState(childId: String, state: com.earnedclone.core.domain.model.WalletState): Int

    @Query("UPDATE wallets SET last_credit_entry_id = :entryId, updated_at = :updatedAt WHERE child_id = :childId")
    suspend fun updateLastCredit(childId: String, entryId: String, updatedAt: Long): Int

    @Query("UPDATE wallets SET next_reset_at_ms = :nextReset WHERE child_id = :childId")
    suspend fun updateNextReset(childId: String, nextReset: Long): Int

    // Ledger operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerEntry(entry: LedgerEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerEntries(entries: List<LedgerEntryEntity>): List<Long>

    @Query("SELECT * FROM ledger_entries WHERE child_id = :childId ORDER BY created_at DESC LIMIT :limit")
    fun getLedgerEntries(childId: String, limit: Int = 100): Flow<List<LedgerEntryEntity>>

    @Query("SELECT * FROM ledger_entries WHERE child_id = :childId AND is_synced = 0 ORDER BY created_at ASC")
    fun getUnsyncedLedgerEntries(childId: String): Flow<List<LedgerEntryEntity>>

    @Query("SELECT COUNT(*) FROM ledger_entries WHERE child_id = :childId AND is_synced = 0")
    suspend fun getUnsyncedLedgerCount(childId: String): Int

    @Query("UPDATE ledger_entries SET is_synced = 1 WHERE entry_id = :entryId")
    suspend fun markLedgerSynced(entryId: String): Int

    @Query("UPDATE ledger_entries SET is_synced = 1 WHERE child_id = :childId AND created_at < :beforeTimestamp")
    suspend fun markLedgerSyncedBefore(childId: String, beforeTimestamp: Long): Int

    @Query("SELECT * FROM ledger_entries WHERE entry_id = :entryId")
    suspend fun getLedgerEntry(entryId: String): LedgerEntryEntity?

    @Transaction
    suspend fun recordEarning(
        childId: String,
        amount: Long,
        entryType: com.earnedclone.core.domain.model.LedgerEntryType,
        source: com.earnedclone.core.domain.model.EntrySource,
        referenceId: String? = null,
        description: String? = null
    ) {
        val wallet = getWalletSync(childId) ?: WalletEntity(childId = childId)
        val newBalance = when (entryType) {
            com.earnedclone.core.domain.model.LedgerEntryType.EARN -> wallet.screenTimeTokens + amount
            com.earnedclone.core.domain.model.LedgerEntryType.SPEND -> wallet.screenTimeTokens - amount
            com.earnedclone.core.domain.model.LedgerEntryType.BONUS -> wallet.screenTimeTokens + amount
            com.earnedclone.core.domain.model.LedgerEntryType.VOUCHER -> wallet.rewardTokens - amount
            com.earnedclone.core.domain.model.LedgerEntryType.TOP_UP -> wallet.screenTimeTokens + amount
            com.earnedclone.core.domain.model.LedgerEntryType.ADJUSTMENT -> wallet.screenTimeTokens + amount
            else -> wallet.screenTimeTokens
        }

        val updatedWallet = wallet.copy(
            screenTimeTokens = if (entryType == com.earnedclone.core.domain.model.LedgerEntryType.VOUCHER) wallet.rewardTokens else newBalance,
            rewardTokens = if (entryType == com.earnedclone.core.domain.model.LedgerEntryType.VOUCHER) newBalance else wallet.rewardTokens,
            updatedAt = System.currentTimeMillis()
        )

        insertWallet(updatedWallet)

        val entry = LedgerEntryEntity(
            entryId = "ledger_${System.currentTimeMillis()}_${childId.hashCode()}",
            childId = childId,
            entryType = entryType,
            amountTokens = amount,
            balanceAfterTokens = newBalance,
            source = source,
            referenceId = referenceId,
            description = description,
            isSynced = false,
            createdAt = System.currentTimeMillis()
        )
        insertLedgerEntry(entry)
    }
}

