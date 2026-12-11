package com.mainpintar.core.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "child_mode_sessions",
    indices = [
        Index(value = ["parent_user_id"]),
        Index(value = ["child_id"]),
        Index(value = ["is_active"])
    ]
)
data class ChildModeSessionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "parent_user_id")
    val parentUserId: String,

    @ColumnInfo(name = "child_id")
    val childId: String,

    @ColumnInfo(name = "started_at")
    val startedAt: Long,

    @ColumnInfo(name = "duration_minutes")
    val durationMinutes: Int,

    @ColumnInfo(name = "ends_at")
    val endsAt: Long,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,

    @ColumnInfo(name = "allowed_apps_json")
    val allowedAppsJson: String = "[]", // JSON array of package names

    @ColumnInfo(name = "blocked_apps_json")
    val blockedAppsJson: String = "[]",

    @ColumnInfo(name = "token_budget")
    val tokenBudget: Long = 0,

    @ColumnInfo(name = "tokens_used")
    val tokensUsed: Long = 0,

    @ColumnInfo(name = "ended_at")
    val endedAt: Long? = null,

    @ColumnInfo(name = "ended_by")
    val endedBy: String? = null, // parent_user_id or "AUTO_EXPIRY"

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class ChildModeSession(
    val id: Long = 0,
    val parentUserId: String,
    val childId: String,
    val startedAt: Long,
    val durationMinutes: Int,
    val endsAt: Long,
    val isActive: Boolean = true,
    val allowedApps: List<String> = emptyList(),
    val blockedApps: List<String> = emptyList(),
    val tokenBudget: Long = 0,
    val tokensUsed: Long = 0,
    val endedAt: Long? = null,
    val endedBy: String? = null
) {
    fun toEntity(createdAt: Long = System.currentTimeMillis()): ChildModeSessionEntity = ChildModeSessionEntity(
        id = id,
        parentUserId = parentUserId,
        childId = childId,
        startedAt = startedAt,
        durationMinutes = durationMinutes,
        endsAt = endsAt,
        isActive = isActive,
        allowedAppsJson = kotlinx.serialization.json.Json.encodeToString(allowedApps),
        blockedAppsJson = kotlinx.serialization.json.Json.encodeToString(blockedApps),
        tokenBudget = tokenBudget,
        tokensUsed = tokensUsed,
        endedAt = endedAt,
        endedBy = endedBy,
        createdAt = createdAt
    )

    val remainingMinutes: Long
        get() = maxOf(0, (endsAt - System.currentTimeMillis()) / 60000)

    val isExpired: Boolean
        get() = System.currentTimeMillis() >= endsAt

    val progress: Float
        get() {
            val total = (endsAt - startedAt).toFloat()
            val elapsed = (System.currentTimeMillis() - startedAt).toFloat()
            return if (total > 0) minOf(1f, elapsed / total) else 1f
        }
}

@Serializable
data class ChildModeConfig(
    val childId: String,
    val durationMinutes: Int,
    val allowedApps: List<String> = emptyList(),
    val blockedApps: List<String> = emptyList(),
    val tokenBudget: Long = 0,
    val requirePinToExit: Boolean = true,
    val pinHash: String? = null
)

