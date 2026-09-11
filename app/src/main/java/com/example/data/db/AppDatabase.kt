package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

@Database(
    entities = [RuleEntity::class, AccessLogEntity::class, AppSettingsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun ruleDao(): RuleDao
    abstract fun accessLogDao(): AccessLogDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "calm_focus_local.db"
                ).fallbackToDestructiveMigration()
                 .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedInitialData(getInstance(context))
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun seedInitialData(database: AppDatabase) {
            val ruleDao = database.ruleDao()
            val logDao = database.accessLogDao()
            val settingsDao = database.appSettingsDao()

            // 1. Initial App Settings for New User (0 screen time)
            settingsDao.saveSettings(
                AppSettingsEntity(
                    id = 1,
                    userFullName = "Pengguna",
                    userEmail = "pengguna@perangkat.local",
                    pinHash = "123456",
                    isRegistered = true,
                    hasCompletedOnboarding = true,
                    hasGrantedPermissions = true,
                    hasSetupPin = true,
                    biometricEnabled = true,
                    partnerName = "",
                    partnerEmail = "",
                    isFocusModeActive = true,
                    dailyScreenTimeGoalMinutes = 240, // 4 Jam target
                    currentScreenTimeMinutes = 0, // Default 0 menit untuk pengguna baru
                    weeklyReportsNotification = false,
                    limitWarningNotification = false,
                    mindfulPauseNotification = false
                )
            )

            // 2. Initial Rules: 0 for new user (empty list)
            val defaultRules = emptyList<RuleEntity>()
            ruleDao.insertRules(defaultRules)

            // 3. Initial Logs: 0 for new user (empty list)
            val defaultLogs = emptyList<AccessLogEntity>()
            logDao.insertLogs(defaultLogs)
        }
    }
}
