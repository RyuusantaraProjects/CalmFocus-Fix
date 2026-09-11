package com.example.data.supabase

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SupabaseAuthManager(
    private val context: Context,
    private val service: SupabaseAuthService = SupabaseAuthService()
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("supabase_session_prefs", Context.MODE_PRIVATE)

    private val _session = MutableStateFlow(loadSessionFromPrefs())
    val session: StateFlow<SupabaseSession> = _session.asStateFlow()

    private fun loadSessionFromPrefs(): SupabaseSession {
        val isLoggedIn = prefs.getBoolean("is_logged_in", false)
        if (!isLoggedIn) {
            return SupabaseSession(isLoggedIn = false)
        }
        return SupabaseSession(
            userId = prefs.getString("user_id", "") ?: "",
            email = prefs.getString("email", "") ?: "",
            fullName = prefs.getString("full_name", "") ?: "",
            accessToken = prefs.getString("access_token", "") ?: "",
            refreshToken = prefs.getString("refresh_token", "") ?: "",
            isLoggedIn = true,
            createdAt = prefs.getLong("created_at", System.currentTimeMillis()),
            serverUrl = prefs.getString("server_url", SupabaseConfig.getSupabaseUrl(context)) ?: ""
        )
    }

    private fun saveSessionToPrefs(session: SupabaseSession) {
        prefs.edit()
            .putBoolean("is_logged_in", session.isLoggedIn)
            .putString("user_id", session.userId)
            .putString("email", session.email)
            .putString("full_name", session.fullName)
            .putString("access_token", session.accessToken)
            .putString("refresh_token", session.refreshToken)
            .putLong("created_at", session.createdAt)
            .putString("server_url", session.serverUrl)
            .apply()
    }

    private fun clearSessionFromPrefs() {
        prefs.edit().clear().apply()
    }

    suspend fun register(
        email: String,
        password: String,
        fullName: String
    ): SupabaseAuthResult {
        val url = SupabaseConfig.getSupabaseUrl(context)
        val key = SupabaseConfig.getAnonKey(context)

        val result = service.signUp(
            email = email,
            password = password,
            fullName = fullName,
            supabaseUrl = url,
            anonKey = key
        )

        if (result is SupabaseAuthResult.Success) {
            saveSessionToPrefs(result.session)
            _session.value = result.session
        }
        return result
    }

    suspend fun login(
        email: String,
        password: String
    ): SupabaseAuthResult {
        val url = SupabaseConfig.getSupabaseUrl(context)
        val key = SupabaseConfig.getAnonKey(context)

        val result = service.signIn(
            email = email,
            password = password,
            supabaseUrl = url,
            anonKey = key
        )

        if (result is SupabaseAuthResult.Success) {
            saveSessionToPrefs(result.session)
            _session.value = result.session
        }
        return result
    }

    suspend fun logout(): Boolean {
        val current = _session.value
        val url = SupabaseConfig.getSupabaseUrl(context)
        val key = SupabaseConfig.getAnonKey(context)

        service.signOut(current.accessToken, url, key)

        clearSessionFromPrefs()
        _session.value = SupabaseSession(isLoggedIn = false)
        return true
    }

    fun isUserLoggedIn(): Boolean {
        return _session.value.isLoggedIn && _session.value.email.isNotBlank()
    }
}
