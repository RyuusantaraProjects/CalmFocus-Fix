package com.example.data.manager

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import com.example.service.PermissionUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class UsageDay(val label: String, val minutes: Map<String, Int>) {
    val total get() = minutes.values.sum()
}

class DeviceScreenTimeManager(private val context: Context) {
    private val manager = context.getSystemService(UsageStatsManager::class.java)
    private val aliases = mapOf("x (twitter)" to "com.twitter.android", "tiktok" to "com.zhiliaoapp.musically",
        "mobile legends" to "com.mobile.legends")

    fun installedApps(): Map<String, String> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0).associate {
            it.activityInfo.packageName to it.loadLabel(pm).toString()
        } - context.packageName
    }

    fun resolve(name: String, apps: Map<String, String>): String? {
        if (name in apps) return name
        val key = name.lowercase().removeSuffix(".app")
        return apps.keys.firstOrNull { it == key || apps[it].equals(key, true) }
            ?: aliases[key]?.takeIf { it in apps }
    }

    fun snapshot(count: Int): List<UsageDay> {
        val now = System.currentTimeMillis()
        val day = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DATE, 1 - count)
        }
        val allowed = PermissionUtils.hasUsageStatsPermission(context)
        val labels = SimpleDateFormat("dd/MM", Locale.US)
        val daily = if (allowed && count > 1) {
            manager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, day.timeInMillis, now).orEmpty()
        } else emptyList()
        return List(count) {
            val start = day.timeInMillis
            val label = labels.format(day.time)
            day.add(Calendar.DATE, 1)
            val end = minOf(now, day.timeInMillis)
            val minutes = if (!allowed) emptyMap() else if (end == now) today(start, end)
                else daily
                    .filter { it.lastTimeUsed in start until end }
                    .groupBy { it.packageName }.mapValues { (_, stats) ->
                        (stats.sumOf { it.totalTimeInForeground } / 60000).toInt()
                    }
            UsageDay(label, minutes)
        }
    }

    // Include the current foreground session even before Android aggregates it.
    private fun today(start: Long, end: Long): Map<String, Int> {
        val events = manager.queryEvents(start - 86_400_000L, end) ?: return emptyMap()
        val event = UsageEvents.Event()
        val totals = mutableMapOf<String, Long>()
        var active: String? = null
        var since = start
        fun close(at: Long) {
            active?.let { totals[it] = (totals[it] ?: 0L) + (at - since).coerceAtLeast(0) }
            active = null
        }
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                    close(event.timeStamp)
                    active = event.packageName
                    since = maxOf(event.timeStamp, start)
                }
                UsageEvents.Event.MOVE_TO_BACKGROUND -> if (event.packageName == active) close(event.timeStamp)
                UsageEvents.Event.SCREEN_NON_INTERACTIVE, UsageEvents.Event.DEVICE_SHUTDOWN -> close(event.timeStamp)
            }
        }
        close(end)
        return totals.mapValues { (it.value / 60000).toInt() }
    }
}
