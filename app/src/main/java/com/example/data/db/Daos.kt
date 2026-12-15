package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RuleDao {
    @Query("DELETE FROM rules")
    suspend fun clearRules()

    @Query("SELECT * FROM rules ORDER BY createdAt DESC")
    fun getAllRules(): Flow<List<RuleEntity>>

    @Query("SELECT * FROM rules ORDER BY createdAt DESC")
    suspend fun getAllRulesList(): List<RuleEntity>

    @Query("SELECT * FROM rules WHERE id = :id")
    suspend fun getRuleById(id: String): RuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: RuleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRules(rules: List<RuleEntity>)

    @Update
    suspend fun updateRule(rule: RuleEntity)

    @Delete
    suspend fun deleteRule(rule: RuleEntity)

    @Query("DELETE FROM rules WHERE id = :id")
    suspend fun deleteRuleById(id: String)

    @Query("UPDATE rules SET blockedAttemptsCount = blockedAttemptsCount + 1 WHERE id = :id")
    suspend fun incrementBlockedCount(id: String)

    @Query("UPDATE rules SET isActive = :isActive WHERE id = :id")
    suspend fun toggleRuleActive(id: String, isActive: Boolean)

    @Query("UPDATE rules SET dailyLimitMinutes = :limitMinutes WHERE id = :id")
    suspend fun updateDailyLimit(id: String, limitMinutes: Int)
}

@Dao
interface AccessLogDao {
    @Query("SELECT * FROM access_logs ORDER BY timestamp DESC LIMIT 50")
    fun getRecentLogs(): Flow<List<AccessLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AccessLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<AccessLogEntity>)

    @Query("DELETE FROM access_logs")
    suspend fun clearLogs()
}

@Dao
interface AppSettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun getSettingsFlow(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettings(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: AppSettingsEntity)
}
