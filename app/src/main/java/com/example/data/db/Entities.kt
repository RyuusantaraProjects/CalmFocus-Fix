package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rules")
data class RuleEntity(
    @PrimaryKey val id: String,
    val domain: String,
    val packageName: String = "",
    val type: String, // "PERMANENT" or "SCHEDULED"
    val category: String = "Media Sosial",
    val startHour: String = "09:00",
    val endHour: String = "17:00",
    val activeDays: String = "1,2,3,4,5", // 1=Sen, 7=Min
    val dailyLimitMinutes: Int = 0, // 0 = unlimited or pure domain blocker
    val usedMinutesToday: Int = 0,
    val blockedAttemptsCount: Int = 0,
    val requiresAdminPin: Boolean = true,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "access_logs")
data class AccessLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val target: String,
    val category: String = "Website",
    val wasBlocked: Boolean = true,
    val savedMinutes: Int = 15,
    val note: String = ""
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val userFullName: String = "Pengguna",
    val userEmail: String = "pengguna@perangkat.local",
    val pinHash: String = "123456",
    val isRegistered: Boolean = true,
    val hasCompletedOnboarding: Boolean = true,
    val hasGrantedPermissions: Boolean = false,
    val hasSetupPin: Boolean = true,
    val biometricEnabled: Boolean = true,
    val partnerName: String = "",
    val partnerEmail: String = "",
    val isFocusModeActive: Boolean = true,
    val dailyScreenTimeGoalMinutes: Int = 240, // 4 Jam
    val currentScreenTimeMinutes: Int = 0, // 0 Menit untuk pengguna baru
    val weeklyReportsNotification: Boolean = false,
    val limitWarningNotification: Boolean = false,
    val mindfulPauseNotification: Boolean = false,
    val themeMode: String = "LIGHT", // "LIGHT", "DARK", "SYSTEM"
    val language: String = "id", // "id", "en"
    val isOfflineGuardActive: Boolean = true
)
