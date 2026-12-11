package com.mainpintar.core.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import com.mainpintar.core.domain.model.AppRuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppRuleDao {

    @Query("SELECT * FROM app_rules ORDER BY app_name ASC")
    fun getAllRules(): Flow<List<AppRuleEntity>>

    @Query("SELECT * FROM app_rules ORDER BY app_name ASC")
    suspend fun getAllRulesSnapshot(): List<AppRuleEntity>

    @Query("SELECT * FROM app_rules WHERE package_name = :packageName")
    fun getRule(packageName: String): Flow<AppRuleEntity?>

    @Query("SELECT * FROM app_rules WHERE package_name = :packageName")
    suspend fun getRuleSync(packageName: String): AppRuleEntity?

    @Query("SELECT COUNT(*) FROM app_rules")
    suspend fun getRuleCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: AppRuleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRules(rules: List<AppRuleEntity>): List<Long>

    @Update
    suspend fun updateRule(rule: AppRuleEntity): Int

    @Delete
    suspend fun deleteRule(rule: AppRuleEntity): Int

    @Query("DELETE FROM app_rules WHERE package_name = :packageName")
    suspend fun deleteRuleByPackage(packageName: String): Int

    @Query("DELETE FROM app_rules")
    suspend fun clearAllRules(): Int

    @Query("SELECT * FROM app_rules WHERE type = :type")
    fun getRulesByType(type: com.earnedclone.core.domain.model.RuleType): Flow<List<AppRuleEntity>>

    @Query("SELECT * FROM app_rules WHERE is_blocked = 1")
    fun getBlockedRules(): Flow<List<AppRuleEntity>>
}

