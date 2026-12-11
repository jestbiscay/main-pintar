package com.mainpintar.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import com.mainpintar.core.domain.model.UsageSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageSessionDao {

    @Query("SELECT * FROM usage_sessions WHERE device_id = :deviceId ORDER BY created_at DESC LIMIT :limit")
    fun getSessionsByDevice(deviceId: String, limit: Int = 100): Flow<List<UsageSessionEntity>>

    @Query("SELECT * FROM usage_sessions WHERE device_id = :deviceId AND is_synced = 0 ORDER BY created_at ASC")
    fun getUnsyncedSessions(deviceId: String): Flow<List<UsageSessionEntity>>

    @Query("SELECT * FROM usage_sessions WHERE session_id = :sessionId AND is_synced = 0 LIMIT 1")
    suspend fun getUnsyncedSessionById(sessionId: String): UsageSessionEntity?

    @Query("SELECT * FROM usage_sessions WHERE session_id = :sessionId")
    suspend fun getSessionById(sessionId: String): UsageSessionEntity?

    @Query("SELECT COUNT(*) FROM usage_sessions WHERE device_id = :deviceId AND is_synced = 0")
    suspend fun getUnsyncedCount(deviceId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: UsageSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<UsageSessionEntity>): List<Long>

    @Update
    suspend fun updateSession(session: UsageSessionEntity): Int

    @Query("UPDATE usage_sessions SET is_synced = 1 WHERE session_id = :sessionId")
    suspend fun markSynced(sessionId: String): Int

    @Query("UPDATE usage_sessions SET is_synced = 1 WHERE device_id = :deviceId AND created_at < :beforeTimestamp")
    suspend fun markSyncedBefore(deviceId: String, beforeTimestamp: Long): Int

    @Query("DELETE FROM usage_sessions WHERE is_synced = 1 AND created_at < :beforeTimestamp")
    suspend fun deleteOldSyncedSessions(beforeTimestamp: Long): Int

    @Query("DELETE FROM usage_sessions WHERE device_id = :deviceId")
    suspend fun deleteSessionsByDevice(deviceId: String): Int

    @Query("SELECT * FROM usage_sessions WHERE package_name = :packageName AND device_id = :deviceId ORDER BY created_at DESC LIMIT :limit")
    fun getSessionsByApp(deviceId: String, packageName: String, limit: Int = 50): Flow<List<UsageSessionEntity>>

    @Query("SELECT SUM(tokens_earned) FROM usage_sessions WHERE device_id = :deviceId AND date(created_at/1000, 'unixepoch') = date('now')")
    suspend fun getTodayTokensEarned(deviceId: String): Long?

    @Query("SELECT SUM(duration_millis) FROM usage_sessions WHERE device_id = :deviceId AND package_name = :packageName AND date(created_at/1000, 'unixepoch') = date('now')")
    suspend fun getTodayAppUsageMillis(deviceId: String, packageName: String): Long?
}

