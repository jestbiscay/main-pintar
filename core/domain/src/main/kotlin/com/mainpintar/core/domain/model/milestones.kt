package com.mainpintar.core.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "milestones",
    indices = [
        Index(value = ["child_id"]),
        Index(value = ["type"]),
        Index(value = ["status"])
    ]
)
data class MilestoneEntity(
    @PrimaryKey
    @ColumnInfo(name = "milestone_id")
    val milestoneId: String,

    @ColumnInfo(name = "child_id")
    val childId: String,

    @ColumnInfo(name = "family_id")
    val familyId: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String?,

    @ColumnInfo(name = "type")
    val type: MilestoneType,

    @ColumnInfo(name = "target_package_name")
    val targetPackageName: String? = null,

    @ColumnInfo(name = "target_value")
    val targetValue: Long,

    @ColumnInfo(name = "bonus_tokens")
    val bonusTokens: Long,

    @ColumnInfo(name = "unit")
    val unit: MilestoneUnit,

    @ColumnInfo(name = "status")
    val status: MilestoneStatus = MilestoneStatus.ACTIVE,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "completed_at")
    val completedAt: Long? = null
)

@Serializable
data class Milestone(
    val milestoneId: String,
    val childId: String,
    val familyId: String,
    val title: String,
    val description: String? = null,
    val type: MilestoneType,
    val targetPackageName: String? = null,
    val targetValue: Long,
    val bonusTokens: Long,
    val unit: MilestoneUnit,
    val status: MilestoneStatus = MilestoneStatus.ACTIVE
) {
    fun toEntity(createdAt: Long = System.currentTimeMillis()): MilestoneEntity = MilestoneEntity(
        milestoneId = milestoneId,
        childId = childId,
        familyId = familyId,
        title = title,
        description = description,
        type = type,
        targetPackageName = targetPackageName,
        targetValue = targetValue,
        bonusTokens = bonusTokens,
        unit = unit,
        status = status,
        createdAt = createdAt,
        updatedAt = System.currentTimeMillis()
    )
}

enum class MilestoneUnit {
    MINUTES, TOKENS, DAYS
}

enum class MilestoneStatus {
    ACTIVE, COMPLETED, CANCELLED, EXPIRED
}

@Serializable
@Entity(
    tableName = "milestone_progress",
    indices = [
        Index(value = ["child_id", "milestone_id"], unique = true),
        Index(value = ["milestone_id"])
    ]
)
data class MilestoneProgressEntity(
    @PrimaryKey
    @ColumnInfo(name = "progress_id")
    val progressId: String,

    @ColumnInfo(name = "child_id")
    val childId: String,

    @ColumnInfo(name = "milestone_id")
    val milestoneId: String,

    @ColumnInfo(name = "current_value")
    val currentValue: Long = 0,

    @ColumnInfo(name = "last_updated")
    val lastUpdated: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "streak_days")
    val streakDays: Int = 0,

    @ColumnInfo(name = "last_streak_date")
    val lastStreakDate: String? = null
)

@Serializable
data class MilestoneProgress(
    val progressId: String,
    val childId: String,
    val milestoneId: String,
    val currentValue: Long = 0,
    val streakDays: Int = 0,
    val lastStreakDate: String? = null
) {
    fun toEntity(lastUpdated: Long = System.currentTimeMillis()): MilestoneProgressEntity = MilestoneProgressEntity(
        progressId = progressId,
        childId = childId,
        milestoneId = milestoneId,
        currentValue = currentValue,
        lastUpdated = lastUpdated,
        streakDays = streakDays,
        lastStreakDate = lastStreakDate
    )
}

@Serializable
data class HealthEarnRule(
    val enabled: Boolean = false,
    val stepsPerToken: Int = 1000,
    val maxHealthTokensPerDay: Int = 500,
    val activeMinutesPerToken: Int = 10,
    val activeCaloriesPerToken: Int = 50
)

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
)

