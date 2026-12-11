package com.mainpintar.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import com.mainpintar.core.domain.model.KeywordBlockEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KeywordBlockDao {

    @Query("SELECT * FROM keyword_blocks WHERE family_id = :familyId AND is_active = 1")
    fun getActiveBlocks(familyId: String): Flow<List<KeywordBlockEntity>>

    @Query("SELECT * FROM keyword_blocks WHERE family_id = :familyId AND is_active = 1")
    suspend fun getActiveBlocksSync(familyId: String): List<KeywordBlockEntity>

    @Query("SELECT * FROM keyword_blocks WHERE id = :id")
    suspend fun getBlockById(id: Long): KeywordBlockEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlock(block: KeywordBlockEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlocks(blocks: List<KeywordBlockEntity>): List<Long>

    @Update
    suspend fun updateBlock(block: KeywordBlockEntity): Int

    @Delete
    suspend fun deleteBlock(block: KeywordBlockEntity): Int

    @Query("DELETE FROM keyword_blocks WHERE id = :id")
    suspend fun deleteBlockById(id: Long): Int

    @Query("UPDATE keyword_blocks SET is_active = 0 WHERE id = :id")
    suspend fun deactivateBlock(id: Long): Int

    @Query("SELECT COUNT(*) FROM keyword_blocks WHERE family_id = :familyId AND is_active = 1")
    suspend fun getActiveCount(familyId: String): Int
}

