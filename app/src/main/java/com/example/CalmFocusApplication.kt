package com.example

import android.app.Application
import com.example.data.db.AppDatabase
import com.example.data.repository.CalmRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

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
        // Ensure initial data seeded
        CoroutineScope(Dispatchers.IO).launch {
            val settings = database.appSettingsDao().getSettings()
            if (settings == null) {
                AppDatabase.seedInitialData(database)
            }
        }
    }
}
