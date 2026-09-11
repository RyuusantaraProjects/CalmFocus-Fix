package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.CalmFocusApplication
import com.example.MainActivity
import com.example.data.db.RuleEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class CalmAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO)
    private var lastBlockedTimestamp: Long = 0L
    private var lastBlockedTarget: String = ""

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

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val packageName = event.packageName?.toString() ?: return

        // Avoid checking our own package
        if (packageName == this.packageName) return

        serviceScope.launch {
            try {
                val app = application as? CalmFocusApplication ?: return@launch
                val repository = app.repository

                // Rules are enforced independently of focus mode switch state
                val allRules = repository.getAllRulesList()
                val activeRules = allRules.filter { it.isActive }
                if (activeRules.isEmpty()) return@launch

                var matchedRule: RuleEntity? = null
                var isFromBrowser = false

                val isBrowser = knownBrowserPackages.contains(packageName) ||
                        packageName.contains("browser") ||
                        packageName.contains("chrome")

                if (isBrowser) {
                    val nodesToInspect = mutableListOf<AccessibilityNodeInfo>()
                    rootInActiveWindow?.let { nodesToInspect.add(it) }
                    event.source?.let { nodesToInspect.add(it) }

                    // 1. First Pass: Search for active rules matching any URL or domain node in browser
                    for (rule in activeRules) {
                        val targetDomain = cleanDomain(rule.domain)
                        if (targetDomain.isBlank()) continue

                        for (root in nodesToInspect) {
                            if (hasDomainInHierarchy(root, targetDomain)) {
                                matchedRule = rule
                                isFromBrowser = true
                                break
                            }
                        }
                        if (matchedRule != null) break
                    }

                    // 2. Second Pass: Extract candidate URLs from address bars
                    if (matchedRule == null) {
                        val candidateUrls = mutableSetOf<String>()
                        for (root in nodesToInspect) {
                            extractBrowserUrls(root, candidateUrls)
                        }

                        if (candidateUrls.isNotEmpty()) {
                            matchedRule = activeRules.firstOrNull { rule ->
                                candidateUrls.any { candidate ->
                                    isUrlMatch(rule.domain, candidate)
                                }
                            }
                            if (matchedRule != null) {
                                isFromBrowser = true
                            }
                        }
                    }
                } else {
                    // 3. Direct App Package match (when not in a browser)
                    matchedRule = activeRules.firstOrNull { rule ->
                        rule.packageName.isNotBlank() && rule.packageName.equals(packageName, ignoreCase = true)
                    }

                    // Known popular apps package mappings for rules without explicit package
                    if (matchedRule == null) {
                        val pkgLower = packageName.lowercase(Locale.ROOT)
                        matchedRule = activeRules.firstOrNull { rule ->
                            val d = cleanDomain(rule.domain)
                            (d == "youtube.com" && pkgLower.contains("youtube")) ||
                            (d == "tiktok.com" && (pkgLower.contains("musically") || pkgLower.contains("tiktok"))) ||
                            (d == "instagram.com" && pkgLower.contains("instagram")) ||
                            (d == "twitter.com" && (pkgLower.contains("twitter") || pkgLower.contains("x.android"))) ||
                            (d == "x.com" && (pkgLower.contains("twitter") || pkgLower.contains("x.android"))) ||
                            (d == "facebook.com" && (pkgLower.contains("facebook") || pkgLower.contains("katana") || pkgLower.contains("lite"))) ||
                            (d == "reddit.com" && pkgLower.contains("reddit")) ||
                            (d == "netflix.com" && pkgLower.contains("netflix")) ||
                            (d == "pinterest.com" && pkgLower.contains("pinterest")) ||
                            (d == "threads.net" && pkgLower.contains("threads")) ||
                            (d == "mobilelegends" && pkgLower.contains("mobile.legends"))
                        }
                    }
                }

                if (matchedRule != null) {
                    val isCurrentlyBlocked = isRuleCurrentlyActive(matchedRule)
                    if (isCurrentlyBlocked) {
                        val now = System.currentTimeMillis()
                        // Debounce repeated blocks within 1.5 seconds for the same target
                        if (now - lastBlockedTimestamp > 1500 || lastBlockedTarget != matchedRule.domain) {
                            lastBlockedTimestamp = now
                            lastBlockedTarget = matchedRule.domain

                            val isLimitExceeded = matchedRule.dailyLimitMinutes > 0 && matchedRule.usedMinutesToday >= matchedRule.dailyLimitMinutes
                            val lockType = when {
                                isLimitExceeded -> "APP_LIMIT"
                                isFromBrowser || matchedRule.domain.contains(".") -> "WEBSITE_BLOCK"
                                else -> "APP_BLOCK"
                            }

                            // Increment blocked attempts counter in Room SQLite
                            app.database.ruleDao().incrementBlockedCount(matchedRule.id)

                            // Record access log in Room SQLite
                            repository.logAccess(
                                target = matchedRule.domain,
                                category = matchedRule.category,
                                wasBlocked = true,
                                savedMinutes = 15,
                                note = when (lockType) {
                                    "WEBSITE_BLOCK" -> "Akses situs dicegah real-time oleh CalmFocus"
                                    "APP_LIMIT" -> "Batas waktu harian aplikasi tercapai"
                                    else -> "Aplikasi diblokir sesuai aturan aktif"
                                }
                            )

                            // Launch Zen Lock Screen Overlay cleanly in foreground
                            val intent = Intent(applicationContext, MainActivity::class.java).apply {
                                putExtra("SHOW_ZEN_LOCK", true)
                                putExtra("TARGET_NAME", matchedRule.domain)
                                putExtra("LOCK_TYPE", lockType)
                                addFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                                )
                            }
                            startActivity(intent)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("CalmAccessibility", "Error checking blocking rules: ${e.message}")
            }
        }
    }

    /**
     * Recursively checks if any node in the browser hierarchy contains the target blocked domain.
     */
    private fun hasDomainInHierarchy(node: AccessibilityNodeInfo?, targetDomain: String): Boolean {
        if (node == null) return false
        try {
            val text = node.text?.toString()?.trim() ?: ""
            val contentDesc = node.contentDescription?.toString()?.trim() ?: ""
            val viewId = node.viewIdResourceName?.lowercase(Locale.ROOT) ?: ""

            if (text.isNotBlank() && isUrlMatch(targetDomain, text)) return true
            if (contentDesc.isNotBlank() && isUrlMatch(targetDomain, contentDesc)) return true

            // If it's a known address bar, check its text explicitly
            if (addressBarResourceIds.any { viewId.contains(it) }) {
                if (text.isNotBlank() && isUrlMatch(targetDomain, text)) return true
                if (contentDesc.isNotBlank() && isUrlMatch(targetDomain, contentDesc)) return true
            }

            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue
                if (hasDomainInHierarchy(child, targetDomain)) return true
            }
        } catch (_: Exception) {}
        return false
    }

    /**
     * Extracts candidate URLs and domain texts from address bar and URL nodes.
     */
    private fun extractBrowserUrls(node: AccessibilityNodeInfo?, results: MutableSet<String>) {
        if (node == null) return
        try {
            val viewId = node.viewIdResourceName?.lowercase(Locale.ROOT) ?: ""
            val text = node.text?.toString()?.trim() ?: ""
            val contentDesc = node.contentDescription?.toString()?.trim() ?: ""

            val isKnownAddressBar = addressBarResourceIds.any { viewId.contains(it) }
            if (isKnownAddressBar) {
                if (text.isNotBlank()) results.add(text)
                if (contentDesc.isNotBlank()) results.add(contentDesc)
            }

            // Detect domain-like strings without whitespace
            if (text.isNotBlank() && !text.contains(" ") && !text.contains("\n") && (text.contains(".") || text.startsWith("http"))) {
                results.add(text)
            }
            if (contentDesc.isNotBlank() && !contentDesc.contains(" ") && !contentDesc.contains("\n") && (contentDesc.contains(".") || contentDesc.startsWith("http"))) {
                results.add(contentDesc)
            }

            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue
                extractBrowserUrls(child, results)
            }
        } catch (_: Exception) {}
    }

    private fun cleanDomain(raw: String): String {
        var d = raw.trim().lowercase(Locale.ROOT)
        if (d.startsWith("https://")) d = d.removePrefix("https://")
        if (d.startsWith("http://")) d = d.removePrefix("http://")
        if (d.startsWith("www.")) d = d.removePrefix("www.")
        return d.trimEnd('/')
    }

    /**
     * Matches a rule's domain against inspected URL or host string.
     */
    private fun isUrlMatch(ruleDomain: String, inspectedText: String): Boolean {
        val cleanRule = cleanDomain(ruleDomain)
        if (cleanRule.isBlank()) return false

        val cleanInspected = cleanDomain(inspectedText)
        if (cleanInspected.isBlank()) return false

        // Extract host from inspected text
        val inspectedHost = cleanInspected
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
            .substringBefore(':')
            .trim()

        // 1. Exact host match (e.g. "duckduckgo.com" == "duckduckgo.com")
        if (inspectedHost == cleanRule) return true

        // 2. Subdomain match (e.g. "m.duckduckgo.com" ends with ".duckduckgo.com")
        if (inspectedHost.endsWith(".$cleanRule")) return true

        // 3. Rule is a subdomain (e.g. "m.youtube.com" == "m.youtube.com")
        if (cleanRule == inspectedHost) return true

        // 4. Inspected text starts with rule (e.g. "duckduckgo.com/about" starts with "duckduckgo.com")
        if (cleanInspected.startsWith(cleanRule)) return true

        return false
    }

    private fun isRuleCurrentlyActive(rule: RuleEntity): Boolean {
        if (!rule.isActive) return false
        if (rule.type == "PERMANENT") return true

        if (rule.type == "SCHEDULED") {
            val cal = Calendar.getInstance()
            val hour = cal.get(Calendar.HOUR_OF_DAY)
            val min = cal.get(Calendar.MINUTE)
            val currentTime = String.format(Locale.US, "%02d:%02d", hour, min)

            val day = cal.get(Calendar.DAY_OF_WEEK)
            val mappedDay = if (day == Calendar.SUNDAY) "7" else (day - 1).toString()

            val activeDays = rule.activeDays.split(",").map { it.trim() }
            val isDay = activeDays.contains(mappedDay)
            val isTime = currentTime >= rule.startHour && currentTime <= rule.endHour

            return isDay && isTime
        }

        if (rule.dailyLimitMinutes > 0 && rule.usedMinutesToday >= rule.dailyLimitMinutes) {
            return true
        }

        return false
    }

    override fun onInterrupt() {
        Log.d("CalmAccessibility", "Service interrupted")
    }
}
