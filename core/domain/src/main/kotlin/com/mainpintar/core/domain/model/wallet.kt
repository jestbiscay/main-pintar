package com.mainpintar.core.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
@Entity(
    tableName = "wallets",
    indices = [Index(value = ["child_id"], unique = true)]
)
data class WalletEntity(
    @PrimaryKey
    @ColumnInfo(name = "child_id")
    val childId: String,

    @ColumnInfo(name = "screen_time_tokens")
    val screenTimeTokens: Long = 0,

    @ColumnInfo(name = "reward_tokens")
    val rewardTokens: Long = 0,

    @ColumnInfo(name = "saved_tokens")
    val savedTokens: Long = 0,

    @ColumnInfo(name = "tokens_set_aside")
    val tokensSetAside: Long = 0,

    @ColumnInfo(name = "reward_tokens_reserved")
    val rewardTokensReserved: Long = 0,

    @ColumnInfo(name = "state")
    val state: WalletState = WalletState.ACTIVE,

    @ColumnInfo(name = "last_credit_entry_id")
    val lastCreditEntryId: String? = null,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "next_reset_at_ms")
    val nextResetAtMs: Long = 0
)

@Serializable
data class Wallet(
    val childId: String,
    val screenTimeTokens: Long = 0,
    val rewardTokens: Long = 0,
    val savedTokens: Long = 0,
    val tokensSetAside: Long = 0,
    val rewardTokensReserved: Long = 0,
    val state: WalletState = WalletState.ACTIVE,
    val lastCreditEntryId: String? = null,
    val nextResetAtMs: Long = 0
) {
    fun toEntity(updatedAt: Long = System.currentTimeMillis()): WalletEntity = WalletEntity(
        childId = childId,
        screenTimeTokens = screenTimeTokens,
        rewardTokens = rewardTokens,
        savedTokens = savedTokens,
        tokensSetAside = tokensSetAside,
        rewardTokensReserved = rewardTokensReserved,
        state = state,
        lastCreditEntryId = lastCreditEntryId,
        updatedAt = updatedAt,
        nextResetAtMs = nextResetAtMs
    )

    val totalTokens: Long
        get() = screenTimeTokens + rewardTokens + savedTokens

    val availableForSpending: Long
        get() = screenTimeTokens - tokensSetAside - rewardTokensReserved

    fun canSpend(amount: Long): Boolean = availableForSpending >= amount && state == WalletState.ACTIVE
}

@Serializable
@Entity(
    tableName = "ledger_entries",
    indices = [
        Index(value = ["child_id"]),
        Index(value = ["entry_type"]),
        Index(value = ["created_at"]),
        Index(value = ["is_synced"])
    ]
)
data class LedgerEntryEntity(
    @PrimaryKey
    @ColumnInfo(name = "entry_id")
    val entryId: String,

    @ColumnInfo(name = "child_id")
    val childId: String,

    @ColumnInfo(name = "entry_type")
    val entryType: LedgerEntryType,

    @ColumnInfo(name = "amount_tokens")
    val amountTokens: Long,

    @ColumnInfo(name = "balance_after_tokens")
    val balanceAfterTokens: Long,

    @ColumnInfo(name = "source")
    val source: EntrySource,

    @ColumnInfo(name = "reference_id")
    val referenceId: String? = null,

    @ColumnInfo(name = "description")
    val description: String? = null,

    @ColumnInfo(name = "is_synced")
    val isSynced: Boolean = false,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "metadata_json")
    val metadataJson: String? = null
)

@Serializable
data class LedgerEntry(
    val entryId: String,
    val childId: String,
    val entryType: LedgerEntryType,
    val amountTokens: Long,
    val balanceAfterTokens: Long,
    val source: EntrySource,
    val referenceId: String? = null,
    val description: String? = null,
    val metadataJson: String? = null
) {
    fun toEntity(createdAt: Long = System.currentTimeMillis()): LedgerEntryEntity = LedgerEntryEntity(
        entryId = entryId,
        childId = childId,
        entryType = entryType,
        amountTokens = amountTokens,
        balanceAfterTokens = balanceAfterTokens,
        source = source,
        referenceId = referenceId,
        description = description,
        isSynced = false,
        createdAt = createdAt,
        metadataJson = metadataJson
    )
}

@Serializable
data class WalletLastCredit(
    val entryId: String,
    val childId: String,
    val amountTokens: Long,
    val entryType: LedgerEntryType,
    val timestamp: Long
)

