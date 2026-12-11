package com.mainpintar.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import com.mainpintar.core.domain.model.HealthSnapshotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthSnapshotDao {

    @Query("SELECT * FROM health_snapshots WHERE child_id = :childId AND date = :date LIMIT 1")
    suspend fun getSnapshot(childId: String, date: String): HealthSnapshotEntity?

    @Query("SELECT * FROM health_snapshots WHERE child_id = :childId ORDER BY date DESC LIMIT :limit")
    fun getSnapshotsByChild(childId: String, limit: Int = 30): Flow<List<HealthSnapshotEntity>>

    @Query("SELECT * FROM health_snapshots WHERE child_id = :childId AND is_synced = 0 ORDER BY captured_at_ms ASC")
    fun getUnsyncedSnapshots(childId: String): Flow<List<HealthSnapshotEntity>>

    @Query("SELECT COUNT(*) FROM health_snapshots WHERE child_id = :childId AND is_synced = 0")
    suspend fun getUnsyncedCount(childId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: HealthSnapshotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshots(snapshots: List<HealthSnapshotEntity>): List<Long>

    @Update
    suspend fun updateSnapshot(snapshot: HealthSnapshotEntity): Int

    @Query("UPDATE health_snapshots SET is_synced = 1 WHERE snapshot_id = :snapshotId")
    suspend fun markSynced(snapshotId: String): Int

    @Query("UPDATE health_snapshots SET is_synced = 1 WHERE child_id = :childId AND captured_at_ms < :beforeTimestamp")
    suspend fun markSyncedBefore(childId: String, beforeTimestamp: Long): Int

    @Query("DELETE FROM health_snapshots WHERE child_id = :childId AND date < :beforeDate")
    suspend fun deleteOldSnapshots(childId: String, beforeDate: String): Int

    @Query("SELECT SUM(tokens_earned) FROM health_snapshots WHERE child_id = :childId AND date = :date")
    suspend fun getDayTokensEarned(childId: String, date: String): Long?

    @Query("SELECT * FROM health_snapshots WHERE is_synced = 0 ORDER BY captured_at_ms ASC LIMIT :limit")
    fun getAllUnsyncedSnapshots(limit: Int = 100): Flow<List<HealthSnapshotEntity>>
}

