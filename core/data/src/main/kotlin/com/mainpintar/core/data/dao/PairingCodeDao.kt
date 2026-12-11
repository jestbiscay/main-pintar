package com.mainpintar.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mainpintar.core.domain.model.PairingCodeEntity
import com.mainpintar.core.domain.model.PairingStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface PairingCodeDao {

    @Query("SELECT * FROM pairing_codes WHERE pairing_code = :code")
    suspend fun getByCode(code: String): PairingCodeEntity?

    @Query("SELECT * FROM pairing_codes WHERE family_id = :familyId ORDER BY created_at DESC")
    fun getByFamily(familyId: String): Flow<List<PairingCodeEntity>>

    @Query("SELECT * FROM pairing_codes WHERE family_id = :familyId AND status = :status ORDER BY created_at DESC")
    fun getByFamilyAndStatus(familyId: String, status: PairingStatus): Flow<List<PairingCodeEntity>>

    @Query("SELECT * FROM pairing_codes WHERE parent_user_id = :parentId ORDER BY created_at DESC")
    fun getByParent(parentId: String): Flow<List<PairingCodeEntity>>

    @Query("SELECT * FROM pairing_codes WHERE child_id = :childId AND status = :status")
    suspend fun getByChildAndStatus(childId: String, status: PairingStatus): PairingCodeEntity?

    @Query("SELECT * FROM pairing_codes WHERE status = :status AND expires_at > :now")
    suspend fun getActivePendingCodes(now: Long, status: PairingStatus): List<PairingCodeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCode(code: PairingCodeEntity): Long

    @Update
    suspend fun updateCode(code: PairingCodeEntity): Int

    @Query("UPDATE pairing_codes SET status = :status, scanned_at = :scannedAt, scanned_by = :scannedBy WHERE pairing_code = :code")
    suspend fun markScanned(code: String, status: PairingStatus, scannedAt: Long, scannedBy: String): Int

    @Query("UPDATE pairing_codes SET status = :status WHERE pairing_code = :code")
    suspend fun updateStatus(code: String, status: PairingStatus): Int

    @Query("DELETE FROM pairing_codes WHERE expires_at < :beforeTimestamp")
    suspend fun deleteExpired(beforeTimestamp: Long): Int

    @Query("DELETE FROM pairing_codes WHERE family_id = :familyId AND status IN ('EXPIRED', 'CANCELLED')")
    suspend fun cleanupOldCodes(familyId: String): Int
}

