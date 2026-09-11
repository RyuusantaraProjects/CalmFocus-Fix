package com.example.ui.viewmodel

import android.app.Application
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

    val rules: StateFlow<List<RuleEntity>> = repository.allRules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<AccessLogEntity>> = repository.recentLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSettingsEntity> = repository.settingsFlow
        .combine(MutableStateFlow(AppSettingsEntity())) { s, default -> s ?: default }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsEntity())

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
    private val _bypassSecondsLeft = MutableStateFlow(868) // 14:28 as in screenshot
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

    // Interactive toggle to simulate granted permissions for testing inside emulator
    fun togglePermissionSimulated(type: String) {
        val current = _permissionsState.value
        _permissionsState.value = when (type) {
            "accessibility" -> current.copy(hasAccessibility = !current.hasAccessibility)
            "overlay" -> current.copy(hasOverlay = !current.hasOverlay)
            "usage" -> current.copy(hasUsageStats = !current.hasUsageStats)
            else -> current
        }
    }

    fun toggleFocusMode() {
        viewModelScope.launch {
            val current = settings.value
            val updated = current.copy(isFocusModeActive = !current.isFocusModeActive)
            repository.updateSettings(updated)
            repository.logAccess(
                target = if (updated.isFocusModeActive) "Mode Fokus Diaktifkan" else "Mode Fokus Dinonaktifkan",
                category = "Sistem",
                wasBlocked = false,
                savedMinutes = if (updated.isFocusModeActive) 60 else 0,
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
            // Regex clean domain: remove https://, http://, www., trailing slash & paths
            val cleanDomain = rawDomain.trim()
                .replace(Regex("^https?://", RegexOption.IGNORE_CASE), "")
                .replace(Regex("^www\\.", RegexOption.IGNORE_CASE), "")
                .split("/")[0]

            val newRule = RuleEntity(
                id = UUID.randomUUID().toString(),
                domain = cleanDomain.ifEmpty { "custom-site.com" },
                type = type,
                category = category,
                startHour = startHour,
                endHour = endHour,
                activeDays = activeDays,
                dailyLimitMinutes = if (type == "PERMANENT") 0 else 45,
                requiresAdminPin = true,
                isActive = true
            )
            repository.insertRule(newRule)
            repository.logAccess(
                target = "$cleanDomain ditambahkan ke proteksi",
                category = category,
                wasBlocked = false,
                savedMinutes = 30,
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
            val cleanName = appName.trim().lowercase(Locale.ROOT)
            val domainKey = if (cleanName.contains(".")) cleanName else "$cleanName.app"

            // Check if rule already exists for this app
            val existing = rules.value.firstOrNull { it.domain.equals(domainKey, ignoreCase = true) || it.domain.equals(cleanName, ignoreCase = true) }
            if (existing != null) {
                repository.insertRule(
                    existing.copy(
                        dailyLimitMinutes = limitMinutes,
                        isActive = true
                    )
                )
            } else {
                val newRule = RuleEntity(
                    id = UUID.randomUUID().toString(),
                    domain = domainKey,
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
                savedMinutes = limitMinutes,
                note = "Batas waktu aplikasi diaktifkan"
            )
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        if (_pinLockoutSeconds.value > 0) return false

        val valid = repository.verifyPin(pin)
        if (valid) {
            _pinAttempts.value = 0
            return true
        } else {
            _pinAttempts.value += 1
            if (_pinAttempts.value >= 3) {
                startPinLockout(900) // 15 mins
            }
            return false
        }
    }

    private fun startPinLockout(seconds: Int) {
        lockoutJob?.cancel()
        _pinLockoutSeconds.value = seconds
        lockoutJob = viewModelScope.launch {
            while (_pinLockoutSeconds.value > 0) {
                delay(1000)
                _pinLockoutSeconds.value -= 1
            }
            _pinAttempts.value = 0
        }
    }

    fun saveNewPin(newPin: String) {
        viewModelScope.launch {
            val current = settings.value
            repository.updateSettings(
                current.copy(
                    pinHash = newPin,
                    hasSetupPin = true
                )
            )
        }
    }

    fun updateUserSettings(fullName: String, email: String, partnerName: String, partnerEmail: String) {
        viewModelScope.launch {
            val current = settings.value
            repository.updateSettings(
                current.copy(
                    userFullName = fullName,
                    userEmail = email,
                    partnerName = partnerName,
                    partnerEmail = partnerEmail,
                    isRegistered = true
                )
            )
        }
    }

    fun toggleBiometric(enabled: Boolean) {
        viewModelScope.launch {
            val current = settings.value
            repository.updateSettings(current.copy(biometricEnabled = enabled))
        }
    }

    fun toggleNotification(type: String, enabled: Boolean) {
        viewModelScope.launch {
            val current = settings.value
            val updated = when (type) {
                "weekly" -> current.copy(weeklyReportsNotification = enabled)
                "limit" -> current.copy(limitWarningNotification = enabled)
                "pause" -> current.copy(mindfulPauseNotification = enabled)
                else -> current
            }
            repository.updateSettings(updated)
        }
    }

    fun setAppearanceMode(mode: String) {
        viewModelScope.launch {
            val current = settings.value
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
                val cycle = sec % 12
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
        bypassJob?.cancel()
        bypassJob = viewModelScope.launch {
            while (_bypassSecondsLeft.value > 0) {
                delay(1000)
                _bypassSecondsLeft.value -= 1
            }
        }
    }

    fun cancelEmergencyBypass() {
        bypassJob?.cancel()
        _bypassSecondsLeft.value = 900
        viewModelScope.launch {
            repository.logAccess(
                target = "Permintaan Bypass Dibatalkan",
                category = "Pikiran Sadar",
                wasBlocked = true,
                savedMinutes = 30,
                note = "Memilih disiplin mandiri demi fokus"
            )
        }
    }

    fun setGuestMode(enabled: Boolean) {
        _isGuestMode.value = enabled
        if (enabled) {
            viewModelScope.launch {
                val current = settings.value
                repository.updateSettings(
                    current.copy(
                        userFullName = "Tamu",
                        userEmail = "tamu@calmfocus.local",
                        isRegistered = false
                    )
                )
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
            _isGuestMode.value = false
            val result = firebaseAuthManager.register(email, password, fullName)
            _authLoading.value = false
            when (result) {
                is FirebaseAuthResult.Success -> {
                    val current = settings.value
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
            _isGuestMode.value = false
            val result = firebaseAuthManager.login(email, password)
            _authLoading.value = false
            when (result) {
                is FirebaseAuthResult.Success -> {
                    val current = settings.value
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
            val current = settings.value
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
        return !_isGuestMode.value && (firebaseAuthManager.isUserLoggedIn() || settings.value.isRegistered)
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.updateSettings(
                AppSettingsEntity(
                    userFullName = "Pengguna Baru",
                    userEmail = "",
                    pinHash = "123456",
                    isRegistered = false,
                    hasCompletedOnboarding = false,
                    hasGrantedPermissions = false,
                    hasSetupPin = false,
                    weeklyReportsNotification = false,
                    limitWarningNotification = false,
                    mindfulPauseNotification = false
                )
            )
            repository.logAccess(
                target = "Data & Riwayat Direset",
                category = "Sistem",
                wasBlocked = false,
                savedMinutes = 0,
                note = "Penyimpanan lokal dibersihkan"
            )
        }
    }
}
