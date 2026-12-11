package com.mainpintar.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mainpintar.core.domain.model.ChildModeSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChildModeSessionDao {

    @Query("SELECT * FROM child_mode_sessions WHERE parent_user_id = :parentId AND is_active = 1 ORDER BY started_at DESC LIMIT 1")
    fun getActiveSession(parentId: String): Flow<ChildModeSessionEntity?>

    @Query("SELECT * FROM child_mode_sessions WHERE parent_user_id = :parentId AND is_active = 1 ORDER BY started_at DESC LIMIT 1")
    suspend fun getActiveSessionSync(parentId: String): ChildModeSessionEntity?

    @Query("SELECT * FROM child_mode_sessions WHERE child_id = :childId AND is_active = 1 ORDER BY started_at DESC LIMIT 1")
    suspend fun getActiveSessionForChildSync(childId: String): ChildModeSessionEntity?

    @Query("SELECT * FROM child_mode_sessions WHERE parent_user_id = :parentId ORDER BY started_at DESC LIMIT :limit")
    fun getSessionHistory(parentId: String, limit: Int = 50): Flow<List<ChildModeSessionEntity>>

    @Query("SELECT * FROM child_mode_sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): ChildModeSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChildModeSessionEntity): Long

    @Update
    suspend fun updateSession(session: ChildModeSessionEntity): Int

    @Query("UPDATE child_mode_sessions SET is_active = 0, ended_at = :endedAt, ended_by = :endedBy WHERE id = :id")
    suspend fun endSession(id: Long, endedAt: Long, endedBy: String): Int

    @Query("UPDATE child_mode_sessions SET tokens_used = tokens_used + :amount WHERE id = :id")
    suspend fun addTokensUsed(id: Long, amount: Long): Int

    @Query("SELECT * FROM child_mode_sessions WHERE is_active = 1 AND ends_at <= :now")
    suspend fun getExpiredSessions(now: Long): List<ChildModeSessionEntity>

    @Query("DELETE FROM child_mode_sessions WHERE parent_user_id = :parentId AND created_at < :beforeTimestamp")
    suspend fun deleteOldSessions(parentId: String, beforeTimestamp: Long): Int
}

