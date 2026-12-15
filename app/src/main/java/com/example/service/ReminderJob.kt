package com.example.service

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import com.example.CalmFocusApplication
import com.example.data.db.AppSettingsEntity
import com.example.data.manager.DeviceScreenTimeManager
import kotlinx.coroutines.*
import java.util.Calendar

class ReminderJob : JobService() {
    private var work: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        work = CoroutineScope(Dispatchers.Main).launch {
            try {
                val settings = (application as CalmFocusApplication).repository.getSettings()
                val now = Calendar.getInstance()
                val prefs = getSharedPreferences("protection", MODE_PRIVATE)
                val date = now.get(Calendar.YEAR) * 1000 + now.get(Calendar.DAY_OF_YEAR)
                if (settings.weeklyReportsNotification && now.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY &&
                    now.get(Calendar.HOUR_OF_DAY) >= 16 && prefs.getInt("weekly", 0) != date &&
                    PermissionUtils.hasUsageStatsPermission(this@ReminderJob)) {
                    val minutes = withContext(Dispatchers.IO) {
                        DeviceScreenTimeManager(this@ReminderJob).snapshot(7).sumOf { it.total }
                    }
                    NotificationHelper.sendNotification(this@ReminderJob, 101, "Laporan Mingguan",
                        "Waktu layar selama 7 hari terakhir sekitar $minutes menit.")
                    prefs.edit().putInt("weekly", date).apply()
                }
                if (settings.mindfulPauseNotification &&
                    now.timeInMillis - prefs.getLong("pause", 0L) >= 7200000L) {
                    NotificationHelper.sendNotification(this@ReminderJob, 103, "Jeda Napas Mindful",
                        "Istirahatkan mata dan atur napas selama satu menit.")
                    prefs.edit().putLong("pause", now.timeInMillis).apply()
                }
            } finally {
                if (isActive) jobFinished(params, false)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        work?.cancel()
        return true
    }

    companion object {
        fun sync(context: Context, settings: AppSettingsEntity) {
            val scheduler = context.getSystemService(JobScheduler::class.java)
            if (!settings.mindfulPauseNotification && !settings.weeklyReportsNotification) {
                scheduler.cancel(201)
                return
            }
            if (scheduler.getPendingJob(201) == null) {
                scheduler.schedule(JobInfo.Builder(201, ComponentName(context, ReminderJob::class.java))
                    .setPersisted(true).setPeriodic(2 * 60 * 60 * 1000L).build())
            }
        }
    }
}
