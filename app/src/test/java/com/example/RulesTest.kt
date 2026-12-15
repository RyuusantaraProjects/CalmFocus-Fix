package com.example

import com.example.data.db.RuleEntity
import com.example.data.manager.*
import com.example.data.repository.Pin
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

class RulesTest {
    private fun time(day: Int, hour: Int, minute: Int = 0) =
        Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, day, hour, minute) }
    private val rule = RuleEntity("1", "example.org", type = "SCHEDULED")

    @Test fun hostsAreComparedAtLabelBoundaries() {
        assertEquals("example.org", domainOf(" HTTPS://www.Example.org:443/path?q=1 "))
        assertTrue(matchesDomain(rule.domain, "https://a.example.org"))
        assertFalse(matchesDomain(rule.domain, "example.org.evil.org"))
        assertFalse(matchesDomain(rule.domain, "notexample.org"))
        assertFalse(matchesDomain(rule.domain, "https://example.org@elsewhere.org"))
        assertNull(domainOf("invalid"))
        assertNull(domainOf("http://"))
    }

    @Test fun scheduleIncludesStartButExcludesEnd() {
        assertTrue(rule.blocks(time(14, 9), 0, emptySet()))
        assertFalse(rule.blocks(time(14, 17), 0, emptySet()))
        assertFalse(rule.blocks(time(13, 10), 0, emptySet()))
        assertTrue(rule.blocks(time(13, 10), 0, setOf("weekend")))
        assertFalse(rule.copy(isActive = false).blocks(time(13, 10), 0, setOf("weekend")))
        assertNull(minuteOfDay("24:00"))
        assertNull(minuteOfDay("12:60"))
    }

    @Test fun overnightUsesWeekdayOfStart() {
        val overnight = rule.copy(startHour = "22:00", endHour = "06:00", activeDays = "7")
        assertTrue(overnight.blocks(time(13, 22), 0, emptySet()))
        assertTrue(overnight.blocks(time(14, 5, 59), 0, emptySet()))
        assertFalse(overnight.blocks(time(14, 6), 0, emptySet()))
        assertFalse(overnight.blocks(time(13, 2), 0, emptySet()))
    }

    @Test fun legacySitesAndAppQuotasAreDistinct() {
        val site = rule.copy(dailyLimitMinutes = 45)
        assertFalse(site.isQuota)
        val app = site.copy(startHour = "00:00", endHour = "23:59", activeDays = "1,2,3,4,5,6,7")
        assertTrue(app.isQuota)
        assertFalse(app.blocks(time(14, 10), 44, setOf("work")))
        assertTrue(app.blocks(time(14, 23, 59), 45, emptySet()))
        assertFalse(app.blocks(time(15, 0), 0, emptySet()))
        assertTrue(rule.copy(type = "PERMANENT").blocks(time(13, 1), 0, emptySet()))
    }

    @Test fun onlyConfiguredPinWorks() {
        val hash = Pin.hash("000042")
        assertNotEquals(hash, Pin.hash("000042"))
        assertTrue(Pin.matches("000042", hash))
        assertFalse(Pin.matches("123456", hash))
        assertFalse(Pin.matches("", ""))
        assertTrue(Pin.matches("123457", "123457"))
    }
}
