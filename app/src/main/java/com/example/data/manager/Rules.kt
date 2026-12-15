package com.example.data.manager

import com.example.data.db.RuleEntity
import java.net.IDN
import java.net.URI
import java.util.Calendar

fun domainOf(input: String): String? = runCatching {
    val text = input.trim().lowercase().removePrefix("https://").removePrefix("http://")
    val uri = URI("https://$text")
    require(uri.userInfo == null && uri.port <= 65535)
    val host = IDN.toASCII(uri.host ?: return null).removeSuffix(".").removePrefix("www.")
    host.takeIf { '.' in it && it.length <= 253 }
}.getOrNull()

fun matchesDomain(domain: String, host: String): Boolean {
    val target = domainOf(domain) ?: return false
    val actual = domainOf(host) ?: return false
    return actual == target || actual.endsWith(".$target")
}

fun minuteOfDay(value: String): Int? {
    if (!value.matches(Regex("([01]?[0-9]|2[0-3]):[0-5][0-9]"))) return null
    return value.substringBefore(':').toInt() * 60 + value.takeLast(2).toInt()
}

data class Window(val start: Int, val end: Int, val days: Set<Int>) {
    fun elapsed(now: Calendar): Int? {
        val minute = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val day = (now.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1
        val previous = start > end && minute < end
        val startDay = if (previous) (day + 5) % 7 + 1 else day
        val elapsed = (minute - start + 1440) % 1440
        return elapsed.takeIf { startDay in days && it < duration }
    }
    val duration get() = (end - start + 1440) % 1440
}

val routines = mapOf(
    "work" to Window(510, 990, (1..5).toSet()),
    "sleep" to Window(1320, 360, (1..7).toSet()),
    "weekend" to Window(600, 840, setOf(6, 7))
)

val RuleEntity.isQuota get() = dailyLimitMinutes > 0 && (packageName.isNotBlank() ||
    (startHour == "00:00" && endHour == "23:59" && activeDays == "1,2,3,4,5,6,7"))

fun RuleEntity.blocks(now: Calendar, minutes: Int, enabledRoutines: Set<String>): Boolean {
    if (!isActive) return false
    if (isQuota) return minutes >= dailyLimitMinutes
    if (type == "PERMANENT") return true
    val window = Window(minuteOfDay(startHour) ?: return false, minuteOfDay(endHour) ?: return false,
        activeDays.split(',').mapNotNull { it.trim().toIntOrNull() }.toSet())
    return window.elapsed(now) != null || enabledRoutines.any { routines[it]?.elapsed(now) != null }
}
