package com.example.ui.viewmodel

import android.app.Application
import com.example.data.manager.*
import com.example.data.repository.Pin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.map
import androidx.room.withTransaction
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.CalmFocusApplication
import com.example.data.db.AccessLogEntity
import com.example.data.db.AppSettingsEntity
import com.example.data.db.RuleEntity
import com.example.data.firebase.FirebaseAuthManager
import com.example.data.firebase.FirebaseAuthResult
import com.example.data.firebase.FirebaseUserSession
import com.example.service.PermissionUtils
import com.example.service.ReminderJob
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

enum class MainTab(val label: String, val route: String) {
    HOME("Home", "dashboard"),
    BLOKIR("Blokir", "blocklist"),
    STATISTIK("Statistik", "reports"),
    PROFIL("Profil", "settings")
}

data class PermissionState(
    val hasAccessibility: Boolean = false,
    val hasOverlay: Boolean = false,
    val hasUsageStats: Boolean = false
) {
    val allGranted: Boolean get() = hasAccessibility && hasOverlay && hasUsageStats
}

class CalmViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as CalmFocusApplication).repository
    val firebaseAuthManager = FirebaseAuthManager(application.applicationContext)
    val firebaseSession: StateFlow<FirebaseUserSession> = firebaseAuthManager.session

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _isGuestMode = MutableStateFlow(false)
    val isGuestMode: StateFlow<Boolean> = _isGuestMode.asStateFlow()

    private val app = application as CalmFocusApplication
    private val tracker = DeviceScreenTimeManager(app)
    private val prefs = app.getSharedPreferences("protection", Context.MODE_PRIVATE)
    val history = MutableStateFlow<List<UsageDay>>(emptyList())
    val installed = MutableStateFlow<Map<String, String>>(emptyMap())
    val schedules = MutableStateFlow(prefs.getStringSet("schedules", null).orEmpty().toSet())

    fun setSchedule(id: String, enabled: Boolean) {
        val next = if (enabled) schedules.value + id else schedules.value - id
        prefs.edit().putStringSet("schedules", next).apply()
        schedules.value = next
    }

    suspend fun refreshStats() = withContext(Dispatchers.IO) {
        installed.value = tracker.installedApps()
        history.value = tracker.snapshot(30)
    }

    val rules = combine(repository.allRules, history, installed) { rules, days, apps ->
        rules.map { rule ->
            if (!rule.isQuota) rule.copy(dailyLimitMinutes = 0)
            else {
                val pkg = rule.packageName.ifBlank { tracker.resolve(rule.domain, apps).orEmpty() }
                rule.copy(packageName = pkg, usedMinutesToday = days.lastOrNull()?.minutes?.get(pkg) ?: 0)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val logs: StateFlow<List<AccessLogEntity>> = repository.recentLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSettingsEntity> = repository.settingsFlow
        .map { it ?: AppSettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettingsEntity())

    suspend fun resumeSession(): Boolean {
        val saved = repository.getSettings()
        ReminderJob.sync(app, saved)
        if (saved.pinHash == "123456") {
            repository.updateSettings(saved.copy(pinHash = "", hasSetupPin = false))
            return false
        }
        _isGuestMode.value = !saved.isRegistered
        return saved.hasCompletedOnboarding && saved.hasSetupPin &&
            (firebaseAuthManager.isUserLoggedIn() || saved.userEmail == "tamu@calmfocus.local")
    }

    fun finishSetup(done: () -> Unit) {
        viewModelScope.launch {
            repository.updateSettings(repository.getSettings().copy(
                hasCompletedOnboarding = true, hasGrantedPermissions = permissionsState.value.allGranted))
            done()
        }
    }

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _ruleFilter = MutableStateFlow("Semua") // "Semua", "Permanen", "Terjadwal"
    val ruleFilter: StateFlow<String> = _ruleFilter.asStateFlow()

    private val _permissionsState = MutableStateFlow(PermissionState())
    val permissionsState: StateFlow<PermissionState> = _permissionsState.asStateFlow()

    // Breathing Session in Dashboard / Lock screen
    private val _isBreathingActive = MutableStateFlow(false)
    val isBreathingActive: StateFlow<Boolean> = _isBreathingActive.asStateFlow()

    private val _breathingPhase = MutableStateFlow("Tarik Napas") // "Tarik Napas", "Tahan", "Hembuskan"
    val breathingPhase: StateFlow<String> = _breathingPhase.asStateFlow()

    private val _breathingSecondsLeft = MutableStateFlow(60)
    val breathingSecondsLeft: StateFlow<Int> = _breathingSecondsLeft.asStateFlow()

    private var breathingJob: Job? = null

    // Emergency Bypass Cooling Timer (15 mins = 900 seconds)
    private val _bypassSecondsLeft = MutableStateFlow(900)
    val bypassSecondsLeft: StateFlow<Int> = _bypassSecondsLeft.asStateFlow()
    private var bypassJob: Job? = null

    // Lockout countdown for 3 wrong PIN attempts (15 mins = 900s)
    private val _pinAttempts = MutableStateFlow(0)
    val pinAttempts: StateFlow<Int> = _pinAttempts.asStateFlow()
    private val _pinLockoutSeconds = MutableStateFlow(0)
    val pinLockoutSeconds: StateFlow<Int> = _pinLockoutSeconds.asStateFlow()
    private var lockoutJob: Job? = null

    init {
        refreshPermissions()
        val until = prefs.getLong("pinLockUntil", 0)
        if (until > System.currentTimeMillis()) startPinLockout(until)
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setRuleFilter(filter: String) {
        _ruleFilter.value = filter
    }

    fun refreshPermissions() {
        val context = getApplication<Application>().applicationContext
        _permissionsState.value = PermissionState(
            hasAccessibility = PermissionUtils.hasAccessibilityPermission(context),
            hasOverlay = PermissionUtils.hasOverlayPermission(context),
            hasUsageStats = PermissionUtils.hasUsageStatsPermission(context)
        )
    }

    fun toggleFocusMode() {
        viewModelScope.launch {
            val current = repository.getSettings()
            val updated = current.copy(isFocusModeActive = !current.isFocusModeActive)
            repository.updateSettings(updated)
            repository.logAccess(
                target = if (updated.isFocusModeActive) "Mode Fokus Diaktifkan" else "Mode Fokus Dinonaktifkan",
                category = "Sistem",
                wasBlocked = false,
                savedMinutes = 0,
                note = "Ritme ketenangan disesuaikan"
            )
        }
    }

    fun toggleRule(rule: RuleEntity) {
        viewModelScope.launch {
            repository.toggleRuleActive(rule.id, !rule.isActive)
        }
    }

    fun deleteRule(ruleId: String) {
        viewModelScope.launch {
            repository.deleteRule(ruleId)
            repository.logAccess(
                target = "Aturan Blokir Dihapus",
                category = "Website",
                wasBlocked = false,
                savedMinutes = 0,
                note = "Penghapusan dengan otentikasi aman"
            )
        }
    }

    fun addRule(
        rawDomain: String,
        type: String,
        category: String,
        startHour: String,
        endHour: String,
        activeDays: String
    ) {
        viewModelScope.launch {
            val cleanDomain = domainOf(rawDomain) ?: return@launch
            val newRule = RuleEntity(
                id = UUID.randomUUID().toString(),
                domain = cleanDomain,
                type = type,
                category = category,
                startHour = startHour,
                endHour = endHour,
                activeDays = activeDays,
                dailyLimitMinutes = 0,
                requiresAdminPin = true,
                isActive = true
            )
            repository.insertRule(newRule)
            repository.logAccess(
                target = "$cleanDomain ditambahkan ke proteksi",
                category = category,
                wasBlocked = false,
                savedMinutes = 0,
                note = "Aturan proteksi aktif"
            )
        }
    }

    fun addAppLimitRule(
        appName: String,
        limitMinutes: Int,
        category: String = "Sosial"
    ) {
        viewModelScope.launch {
            val pkg = tracker.resolve(appName.trim(), installed.value) ?: return@launch
            val domainKey = installed.value[pkg] ?: appName.trim()
            val existing = rules.value.firstOrNull { it.isQuota && it.packageName == pkg }
            if (existing != null) {
                repository.insertRule(
                    existing.copy(
                        packageName = pkg,
                        category = category,
                        dailyLimitMinutes = limitMinutes,
                        isActive = true
                    )
                )
            } else {
                val newRule = RuleEntity(
                    id = UUID.randomUUID().toString(),
                    domain = domainKey,
                    packageName = pkg,
                    type = "SCHEDULED",
                    category = category,
                    startHour = "00:00",
                    endHour = "23:59",
                    activeDays = "1,2,3,4,5,6,7",
                    dailyLimitMinutes = limitMinutes,
                    requiresAdminPin = true,
                    isActive = true
                )
                repository.insertRule(newRule)
            }

            repository.logAccess(
                target = "Batas Kuota $appName ($limitMinutes m/hari)",
                category = category,
                wasBlocked = false,
                savedMinutes = 0,
                note = "Batas waktu aplikasi diaktifkan"
            )
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        if (_pinLockoutSeconds.value > 0) return false

        val valid = withContext(Dispatchers.Default) { repository.verifyPin(pin) }
        if (valid) {
            _pinAttempts.value = 0
            return true
        } else {
            _pinAttempts.value += 1
            if (_pinAttempts.value >= 3) {
                startPinLockout(System.currentTimeMillis() + 900000L)
            }
            return false
        }
    }

    private fun startPinLockout(until: Long) {
        lockoutJob?.cancel()
        prefs.edit().putLong("pinLockUntil", until).apply()
        lockoutJob = viewModelScope.launch {
            while (true) {
                val remaining = (until - System.currentTimeMillis()).coerceIn(0L, 900000L)
                _pinLockoutSeconds.value = ((remaining + 999) / 1000).toInt()
                if (remaining == 0L) break
                delay(minOf(1000L, remaining))
            }
            _pinAttempts.value = 0
            prefs.edit().remove("pinLockUntil").apply()
        }
    }

    fun saveNewPin(newPin: String, done: () -> Unit = {}) {
        viewModelScope.launch {
            val hash = withContext(Dispatchers.Default) { Pin.hash(newPin) }
            repository.updateSettings(
                repository.getSettings().copy(
                    pinHash = hash,
                    hasSetupPin = true
                )
            )
            done()
        }
    }

    fun updatePartner(partnerName: String, partnerEmail: String) {
        viewModelScope.launch {
            val current = repository.getSettings()
            repository.updateSettings(
                current.copy(
                    partnerName = partnerName,
                    partnerEmail = partnerEmail
                )
            )
        }
    }

    fun toggleBiometric(enabled: Boolean) {
        viewModelScope.launch {
            val current = repository.getSettings()
            repository.updateSettings(current.copy(biometricEnabled = enabled))
        }
    }

    fun toggleNotification(type: String, enabled: Boolean) {
        viewModelScope.launch {
            val current = repository.getSettings()
            val updated = when (type) {
                "weekly" -> current.copy(weeklyReportsNotification = enabled)
                "limit" -> current.copy(limitWarningNotification = enabled)
                "pause" -> current.copy(mindfulPauseNotification = enabled)
                else -> current
            }
            repository.updateSettings(updated)
            ReminderJob.sync(app, updated)
        }
    }

    fun setAppearanceMode(mode: String) {
        viewModelScope.launch {
            val current = repository.getSettings()
            repository.updateSettings(current.copy(themeMode = mode))
        }
    }

    // Breathing Break Timer
    fun startBreathingBreak() {
        breathingJob?.cancel()
        _isBreathingActive.value = true
        _breathingSecondsLeft.value = 60
        breathingJob = viewModelScope.launch {
            while (_breathingSecondsLeft.value > 0) {
                val sec = _breathingSecondsLeft.value
                val cycle = (sec - 1) % 12
                _breathingPhase.value = when {
                    cycle in 8..11 -> "Tarik Napas"
                    cycle in 4..7 -> "Tahan & Sadari"
                    else -> "Hembuskan Perlahan"
                }
                delay(1000)
                _breathingSecondsLeft.value -= 1
            }
            _isBreathingActive.value = false
        }
    }

    fun stopBreathingBreak() {
        breathingJob?.cancel()
        _isBreathingActive.value = false
    }

    // Emergency Bypass Flow
    fun startBypassCountdown() {
        if (bypassJob?.isActive == true || _bypassSecondsLeft.value == 0) return
        val end = android.os.SystemClock.elapsedRealtime() + 900000L
        bypassJob = viewModelScope.launch {
            while (_bypassSecondsLeft.value > 0) {
                delay(1000)
                val remaining = (end - android.os.SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                _bypassSecondsLeft.value = ((remaining + 999) / 1000).toInt()
            }
        }
    }

    fun allowTemporaryAccess(target: String, minutes: Int) {
        if (_bypassSecondsLeft.value != 0) return
        prefs.edit().putLong("until:$target", System.currentTimeMillis() + minutes * 60000L).apply()
        _bypassSecondsLeft.value = 900
    }

    fun cancelEmergencyBypass() {
        bypassJob?.cancel()
        _bypassSecondsLeft.value = 900
        viewModelScope.launch {
            repository.logAccess(
                target = "Permintaan Bypass Dibatalkan",
                category = "Pikiran Sadar",
                wasBlocked = true,
                savedMinutes = 0,
                note = "Memilih disiplin mandiri demi fokus"
            )
        }
    }

    fun setGuestMode(enabled: Boolean, done: () -> Unit = {}) {
        _isGuestMode.value = enabled
        if (enabled) {
            viewModelScope.launch {
                firebaseAuthManager.logout()
                val current = repository.getSettings()
                repository.updateSettings(
                    current.copy(
                        userFullName = "Tamu",
                        userEmail = "tamu@calmfocus.local",
                        isRegistered = false
                    )
                )
                done()
            }
        }
    }

    fun resendVerificationEmail(
        email: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val sent = firebaseAuthManager.sendVerificationEmail(email)
            _authLoading.value = false
            if (sent) {
                onSuccess()
            } else {
                onError("Gagal mengirim ulang email verifikasi. Silakan coba sesaat lagi.")
            }
        }
    }

    fun registerWithFirebase(
        email: String,
        password: String,
        fullName: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val result = firebaseAuthManager.register(email, password, fullName)
            _authLoading.value = false
            when (result) {
                is FirebaseAuthResult.Success -> {
                    val current = repository.getSettings()
                    repository.updateSettings(
                        current.copy(
                            userFullName = fullName.ifBlank { result.session.displayName },
                            userEmail = email,
                            isRegistered = false // Registered but pending verification/login
                        )
                    )
                    repository.logAccess(
                        target = "Pendaftaran Akun Firebase",
                        category = "Autentikasi Server",
                        wasBlocked = false,
                        savedMinutes = 0,
                        note = "Akun dibuat di Firebase. Link verifikasi telah dikirim ke email."
                    )
                    onSuccess()
                }
                is FirebaseAuthResult.Error -> {
                    _authError.value = result.message
                    onError(result.message)
                }
            }
        }
    }

    fun loginWithFirebase(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val result = firebaseAuthManager.login(email, password)
            _authLoading.value = false
            when (result) {
                is FirebaseAuthResult.Success -> {
                    _isGuestMode.value = false
                    val current = repository.getSettings()
                    repository.updateSettings(
                        current.copy(
                            userFullName = result.session.displayName.ifBlank { current.userFullName },
                            userEmail = result.session.email.ifBlank { current.userEmail },
                            isRegistered = true
                        )
                    )
                    repository.logAccess(
                        target = "Masuk Akun Firebase",
                        category = "Autentikasi Server",
                        wasBlocked = false,
                        savedMinutes = 0,
                        note = "Sesi autentikasi aktif"
                    )
                    onSuccess()
                }
                is FirebaseAuthResult.Error -> {
                    _authError.value = result.message
                    onError(result.message)
                }
            }
        }
    }

    fun logoutFirebase(onComplete: () -> Unit) {
        viewModelScope.launch {
            _authLoading.value = true
            firebaseAuthManager.logout()
            _isGuestMode.value = false
            _authLoading.value = false

            // Update user registration status in local settings
            // KEEP rules, logs, and screen time intact in SQLite!
            val current = repository.getSettings()
            repository.updateSettings(
                current.copy(
                    isRegistered = false
                )
            )
            repository.logAccess(
                target = "Keluar dari Akun Firebase",
                category = "Autentikasi Server",
                wasBlocked = false,
                savedMinutes = 0,
                note = "Sesi cloud ditutup. Data offline di perangkat tetap tersimpan aman."
            )
            onComplete()
        }
    }

    fun isUserLoggedIn(): Boolean {
        return !_isGuestMode.value && firebaseAuthManager.isUserLoggedIn()
    }

    fun resetAllData(done: () -> Unit) {
        viewModelScope.launch {
            firebaseAuthManager.logout()
            app.database.withTransaction {
                app.database.ruleDao().clearRules()
                app.database.accessLogDao().clearLogs()
                repository.updateSettings(AppSettingsEntity())
            }
            prefs.edit().clear().apply()
            ReminderJob.sync(app, AppSettingsEntity())
            schedules.value = emptySet()
            _isGuestMode.value = false
            _searchQuery.value = ""
            _ruleFilter.value = "Semua"
            lockoutJob?.cancel()
            _pinLockoutSeconds.value = 0
            _pinAttempts.value = 0
            bypassJob?.cancel()
            _bypassSecondsLeft.value = 900
            stopBreathingBreak()
            done()
        }
    }
}
