package com.example.data.supabase

import android.content.Context
import android.content.SharedPreferences

object SupabaseConfig {
    // Default Supabase project endpoints for CalmFocus Auth
    const val DEFAULT_SUPABASE_URL = "https://calmfocus-mindful.supabase.co"
    const val DEFAULT_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImNhbG1mb2N1cy1taW5kZnVsIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDIwNDQ4MDAsImV4cCI6MjA1NzYyMDgwMH0.placeholderKeyCalmFocusSecureAuth2026"

    private const val PREFS_NAME = "supabase_config_prefs"
    private const val KEY_CUSTOM_URL = "custom_supabase_url"
    private const val KEY_CUSTOM_KEY = "custom_supabase_key"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getSupabaseUrl(context: Context): String {
        val saved = getPrefs(context).getString(KEY_CUSTOM_URL, null)
        return if (!saved.isNullOrBlank()) saved else DEFAULT_SUPABASE_URL
    }

    fun getAnonKey(context: Context): String {
        val saved = getPrefs(context).getString(KEY_CUSTOM_KEY, null)
        return if (!saved.isNullOrBlank()) saved else DEFAULT_ANON_KEY
    }

    fun saveConfig(context: Context, url: String, key: String) {
        getPrefs(context).edit()
            .putString(KEY_CUSTOM_URL, url.trim().trimEnd('/'))
            .putString(KEY_CUSTOM_KEY, key.trim())
            .apply()
    }

    fun resetToDefault(context: Context) {
        getPrefs(context).edit().clear().apply()
    }
}
