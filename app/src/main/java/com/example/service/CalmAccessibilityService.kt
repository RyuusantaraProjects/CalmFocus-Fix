package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.CalmFocusApplication
import com.example.MainActivity
import com.example.data.manager.*
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.isActive
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class CalmAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO)
    private val changes = Channel<Unit>(Channel.CONFLATED)

    // Known browser packages across Android
    private val knownBrowserPackages = setOf(
        "com.android.chrome",
        "com.chrome.beta",
        "com.chrome.dev",
        "com.chrome.canary",
        "org.chromium.chrome",
        "org.mozilla.firefox",
        "org.mozilla.firefox_beta",
        "org.mozilla.focus",
        "org.mozilla.klar",
        "com.sec.android.app.sbrowser",
        "com.sec.android.app.sbrowser.beta",
        "com.microsoft.emmx",
        "com.microsoft.emmx.beta",
        "com.opera.browser",
        "com.opera.mini.native",
        "com.opera.gx",
        "com.opera.touch",
        "com.brave.browser",
        "com.brave.browser_beta",
        "com.brave.browser_nightly",
        "com.duckduckgo.mobile.android",
        "com.UCMobile.intl",
        "com.uc.browser.en",
        "com.mi.globalbrowser",
        "com.android.browser",
        "com.vivaldi.browser",
        "com.vivaldi.browser.snapshot",
        "com.yandex.browser"
    )

    // Resource IDs specifically for URL / Omnibox / Address bars
    private val addressBarResourceIds = listOf(
        "url_bar",
        "search_box_text",
        "location_bar",
        "location_bar_edit_text",
        "url_bar_title",
        "toolbar_title",
        "mozac_browser_toolbar_url_view",
        "omnibarTextInput",
        "omnibar",
        "url_field",
        "address_bar",
        "search_widget_text",
        "url"
    )

    override fun onServiceConnected() {
        serviceScope.launch {
            val app = application as CalmFocusApplication
            val prefs = getSharedPreferences("protection", MODE_PRIVATE)
            val tracker = DeviceScreenTimeManager(app)
            var lastCheck = 0L
            var usage = emptyMap<String, Int>()
            var blockedAt = 0L
            while (isActive) {
                withTimeoutOrNull(10000) { changes.receive() }
                try {
                    val root = rootInActiveWindow ?: continue
                    val pkg = root.packageName?.toString() ?: continue
                    if (pkg == packageName || pkg == "com.android.systemui") continue
                    val now = System.currentTimeMillis()
                    if (now - blockedAt in 0..1500) continue
                    val settings = app.repository.getSettings()
                    if (!settings.isFocusModeActive || !settings.hasCompletedOnboarding) continue
                    val active = app.repository.getAllRulesList().filter { it.isActive }
                    if (active.isEmpty()) continue
                    val sites = if (pkg in knownBrowserPackages) browserAddresses(root) else emptySet()
                    val schedules = prefs.getStringSet("schedules", null).orEmpty()
                    val cal = Calendar.getInstance()
                    val apps by lazy { tracker.installedApps() }
                    val rule = active.firstOrNull { rule ->
                        if (prefs.getLong("until:" + rule.domain, 0) > now) return@firstOrNull false
                        if (rule.isQuota) {
                            val target = rule.packageName.ifBlank { tracker.resolve(rule.domain, apps).orEmpty() }
                            if (target != pkg) return@firstOrNull false
                            if (now - lastCheck !in 0..9999) {
                                usage = tracker.snapshot(1).last().minutes
                                lastCheck = now
                            }
                            val used = usage[pkg] ?: 0
                            if (settings.limitWarningNotification && rule.dailyLimitMinutes - used in 1..5) {
                                val key = "warn:" + rule.id
                                val date = cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
                                if (prefs.getInt(key, 0) != date) {
                                    NotificationHelper.sendNotification(this@CalmAccessibilityService, pkg.hashCode(),
                                        "Batas waktu hampir habis", rule.domain + " tersisa " + (rule.dailyLimitMinutes - used) + " menit.")
                                    prefs.edit().putInt(key, date).apply()
                                }
                            }
                            rule.blocks(cal, used, schedules)
                        } else {
                            sites.any { matchesDomain(rule.domain, it) } && rule.blocks(cal, 0, schedules)
                        }
                    } ?: continue
                    if (rootInActiveWindow?.packageName?.toString() != pkg) continue
                    blockedAt = now
                    performGlobalAction(GLOBAL_ACTION_HOME)
                    startActivity(Intent(this@CalmAccessibilityService, MainActivity::class.java).apply {
                        putExtra("SHOW_ZEN_LOCK", true)
                        putExtra("TARGET_NAME", rule.domain)
                        putExtra("LOCK_TYPE", if (rule.isQuota) "APP_LIMIT" else "WEBSITE_BLOCK")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    })
                    app.database.ruleDao().incrementBlockedCount(rule.id)
                    app.repository.logAccess(rule.domain, rule.category, true, 0,
                        if (rule.isQuota) "Batas waktu harian tercapai" else "Akses situs dicegah")
                } catch (e: RuntimeException) {
                    Log.w("CalmFocus", "Gagal memeriksa jendela aktif", e)
                }
            }
        }
    }

    private fun browserAddresses(root: AccessibilityNodeInfo): Set<String> {
        val urls = mutableSetOf<String>()
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        var visited = 0
        while (queue.isNotEmpty() && visited++ < 250) {
            val node = queue.removeFirst()
            if (node.className == "android.webkit.WebView") continue
            val id = node.viewIdResourceName?.substringAfterLast('/')
            if (node.isVisibleToUser && addressBarResourceIds.any { it.equals(id, true) }) {
                node.text?.toString()?.let(urls::add)
                node.contentDescription?.toString()?.let(urls::add)
            }
            for (i in 0 until minOf(node.childCount, 250)) {
                node.getChild(i)?.let(queue::add)
            }
        }
        return urls
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName != packageName) changes.trySend(Unit)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
