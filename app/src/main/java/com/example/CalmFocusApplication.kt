package com.example

import android.app.Application
import com.example.data.db.AppDatabase
import com.example.data.repository.CalmRepository

class CalmFocusApplication : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy {
        CalmRepository(
            database.ruleDao(),
            database.accessLogDao(),
            database.appSettingsDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
        com.example.service.NotificationHelper.createNotificationChannel(this)
    }
}
