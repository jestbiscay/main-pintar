package com.mainpintar.core.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index
import kotlinx.serialization.Serializable
import java.time.Instant

/**
 * Core domain entities - matching the original Earned app data model
 * Based on static analysis of com.busymonkeys.earned v1.0
 */

@Serializable
@Entity(
    tableName = "app_rules",
    indices = [Index(value = ["package_name"], unique = true)]
)
data class AppRuleEntity(
    @PrimaryKey
    @ColumnInfo(name = "package_name")
    val packageName: String,

    @ColumnInfo(name = "app_name")
    val appName: String,

    @ColumnInfo(name = "category")
    val category: AppCategory,

    @ColumnInfo(name = "type")
    val type: RuleType,

    @ColumnInfo(name = "tokens_per_minute")
    val tokensPerMinute: Int,

    @ColumnInfo(name = "is_blocked")
    val isBlocked: Boolean,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,

    @ColumnInfo(name = "daily_cap_tokens")
    val dailyCapTokens: Int = 0,

    @ColumnInfo(name = "diminishing_returns_minutes")
    val diminishingReturnsMinutes: Int = 30,

    @ColumnInfo(name = "reduced_rate_multiplier")
    val reducedRateMultiplier: Float = 0.5f
)

@Serializable
@Entity(
    tableName = "usage_sessions",
    indices = [
        Index(value = ["device_id"]),
        Index(value = ["is_synced"]),
        Index(value = ["session_id"], unique = true)
    ]
)
data class UsageSessionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "session_id")
    val sessionId: String,

    @ColumnInfo(name = "device_id")
    val deviceId: String,

    @ColumnInfo(name = "package_name")
    val packageName: String,

    @ColumnInfo(name = "start_time_millis")
    val startTimeMillis: Long,

    @ColumnInfo(name = "duration_millis")
    val durationMillis: Long,

    @ColumnInfo(name = "rule_version")
    val ruleVersion: String,

    @ColumnInfo(name = "end_reason")
    val endReason: SessionEndReason,

    @ColumnInfo(name = "is_synced")
    val isSynced: Boolean,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "wall_end_millis")
    val wallEndMillis: Long? = null,

    @ColumnInfo(name = "tokens_earned")
    val tokensEarned: Int = 0
)

@Serializable
@Entity(
    tableName = "health_snapshots",
    indices = [
        Index(value = ["child_id", "date"], unique = true),
        Index(value = ["is_synced"])
    ]
)
data class HealthSnapshotEntity(
    @PrimaryKey
    @ColumnInfo(name = "snapshot_id")
    val snapshotId: String,

    @ColumnInfo(name = "child_id")
    val childId: String,

    @ColumnInfo(name = "device_id")
    val deviceId: String,

    @ColumnInfo(name = "date")
    val date: String, // YYYY-MM-DD

    @ColumnInfo(name = "steps")
    val steps: Int,

    @ColumnInfo(name = "active_minutes")
    val activeMinutes: Int,

    @ColumnInfo(name = "active_calories")
    val activeCalories: Int,

    @ColumnInfo(name = "provider_name")
    val providerName: String,

    @ColumnInfo(name = "is_synced")
    val isSynced: Boolean,

    @ColumnInfo(name = "captured_at_ms")
    val capturedAtMs: Long,

    @ColumnInfo(name = "tokens_earned")
    val tokensEarned: Int = 0
)

@Serializable
data class AppRule(
    val packageName: String,
    val appName: String,
    val category: AppCategory,
    val type: RuleType,
    val tokensPerMinute: Int,
    val isBlocked: Boolean,
    val dailyCapTokens: Int = 0,
    val diminishingReturnsMinutes: Int = 30,
    val reducedRateMultiplier: Float = 0.5f
) {
    fun toEntity(updatedAt: Long = System.currentTimeMillis()): AppRuleEntity = AppRuleEntity(
        packageName = packageName,
        appName = appName,
        category = category,
        type = type,
        tokensPerMinute = tokensPerMinute,
        isBlocked = isBlocked,
        updatedAt = updatedAt,
        dailyCapTokens = dailyCapTokens,
        diminishingReturnsMinutes = diminishingReturnsMinutes,
        reducedRateMultiplier = reducedRateMultiplier
    )
}

@Serializable
data class UsageSession(
    val sessionId: String,
    val deviceId: String,
    val packageName: String,
    val startTimeMillis: Long,
    val durationMillis: Long,
    val ruleVersion: String,
    val endReason: SessionEndReason,
    val tokensEarned: Int = 0,
    val wallEndMillis: Long? = null
) {
    fun toEntity(createdAt: Long = System.currentTimeMillis()): UsageSessionEntity = UsageSessionEntity(
        sessionId = sessionId,
        deviceId = deviceId,
        packageName = packageName,
        startTimeMillis = startTimeMillis,
        durationMillis = durationMillis,
        ruleVersion = ruleVersion,
        endReason = endReason,
        isSynced = false,
        createdAt = createdAt,
        wallEndMillis = wallEndMillis,
        tokensEarned = tokensEarned
    )
}

@Serializable
data class HealthSnapshot(
    val snapshotId: String,
    val childId: String,
    val deviceId: String,
    val date: String,
    val steps: Int,
    val activeMinutes: Int,
    val activeCalories: Int,
    val providerName: String,
    val tokensEarned: Int = 0
) {
    fun toEntity(capturedAtMs: Long = System.currentTimeMillis()): HealthSnapshotEntity = HealthSnapshotEntity(
        snapshotId = snapshotId,
        childId = childId,
        deviceId = deviceId,
        date = date,
        steps = steps,
        activeMinutes = activeMinutes,
        activeCalories = activeCalories,
        providerName = providerName,
        isSynced = false,
        capturedAtMs = capturedAtMs,
        tokensEarned = tokensEarned
    )
}

