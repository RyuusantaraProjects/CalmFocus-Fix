package com.example.data.repository

import com.example.data.db.AccessLogDao
import com.example.data.db.AccessLogEntity
import com.example.data.db.AppSettingsDao
import com.example.data.db.AppSettingsEntity
import com.example.data.db.RuleDao
import com.example.data.db.RuleEntity
import kotlinx.coroutines.flow.Flow

class CalmRepository(
    private val ruleDao: RuleDao,
    private val accessLogDao: AccessLogDao,
    private val appSettingsDao: AppSettingsDao
) {
    val allRules: Flow<List<RuleEntity>> = ruleDao.getAllRules()
    val recentLogs: Flow<List<AccessLogEntity>> = accessLogDao.getRecentLogs()
    val settingsFlow: Flow<AppSettingsEntity?> = appSettingsDao.getSettingsFlow()

    suspend fun getSettings(): AppSettingsEntity {
        return appSettingsDao.getSettings() ?: AppSettingsEntity()
    }

    suspend fun updateSettings(settings: AppSettingsEntity) {
        appSettingsDao.saveSettings(settings)
    }

    suspend fun insertRule(rule: RuleEntity) {
        ruleDao.insertRule(rule)
    }

    suspend fun updateRule(rule: RuleEntity) {
        ruleDao.updateRule(rule)
    }

    suspend fun deleteRule(ruleId: String) {
        ruleDao.deleteRuleById(ruleId)
    }

    suspend fun getAllRulesList(): List<RuleEntity> {
        return ruleDao.getAllRulesList()
    }

    suspend fun updateDailyLimit(ruleId: String, limitMinutes: Int) {
        ruleDao.updateDailyLimit(ruleId, limitMinutes)
    }

    suspend fun toggleRuleActive(ruleId: String, isActive: Boolean) {
        ruleDao.toggleRuleActive(ruleId, isActive)
    }

    suspend fun logAccess(target: String, category: String, wasBlocked: Boolean, savedMinutes: Int, note: String) {
        accessLogDao.insertLog(
            AccessLogEntity(
                target = target,
                category = category,
                wasBlocked = wasBlocked,
                savedMinutes = savedMinutes,
                note = note
            )
        )
    }

    suspend fun verifyPin(enteredPin: String): Boolean {
        val currentSettings = getSettings()
        return currentSettings.hasSetupPin && Pin.matches(enteredPin, currentSettings.pinHash)
    }
}
