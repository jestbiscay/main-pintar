package com.mainpintar.core.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.Index
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "keyword_blocks",
    indices = [
        Index(value = ["family_id", "keyword"], unique = true),
        Index(value = ["family_id"])
    ]
)
data class KeywordBlockEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "family_id")
    val familyId: String,

    @ColumnInfo(name = "keyword")
    val keyword: String,

    @ColumnInfo(name = "action")
    val action: KeywordBlockAction = KeywordBlockAction.LOCK_SCREEN,

    @ColumnInfo(name = "lock_duration_minutes")
    val lockDurationMinutes: Int = 1,

    @ColumnInfo(name = "is_case_sensitive")
    val isCaseSensitive: Boolean = false,

    @ColumnInfo(name = "is_regex")
    val isRegex: Boolean = false,

    @ColumnInfo(name = "created_by")
    val createdBy: String,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true
)

@Serializable
data class KeywordBlock(
    val id: Long = 0,
    val familyId: String,
    val keyword: String,
    val action: KeywordBlockAction = KeywordBlockAction.LOCK_SCREEN,
    val lockDurationMinutes: Int = 1,
    val isCaseSensitive: Boolean = false,
    val isRegex: Boolean = false,
    val createdBy: String,
    val isActive: Boolean = true
) {
    fun toEntity(createdAt: Long = System.currentTimeMillis()): KeywordBlockEntity = KeywordBlockEntity(
        id = id,
        familyId = familyId,
        keyword = keyword,
        action = action,
        lockDurationMinutes = lockDurationMinutes,
        isCaseSensitive = isCaseSensitive,
        isRegex = isRegex,
        createdBy = createdBy,
        createdAt = createdAt,
        isActive = isActive
    )

    fun matches(input: String): Boolean {
        val text = if (isCaseSensitive) input else input.lowercase()
        val kw = if (isCaseSensitive) keyword else keyword.lowercase()
        return if (isRegex) {
            kw.toRegex().containsMatchIn(text)
        } else {
            text.contains(kw)
        }
    }
}

