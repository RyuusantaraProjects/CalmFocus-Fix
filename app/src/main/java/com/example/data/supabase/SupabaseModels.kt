package com.example.data.supabase

data class SupabaseSession(
    val userId: String = "",
    val email: String = "",
    val fullName: String = "",
    val accessToken: String = "",
    val refreshToken: String = "",
    val isLoggedIn: Boolean = false,
    val createdAt: Long = 0L,
    val serverUrl: String = ""
)

sealed class SupabaseAuthResult {
    data class Success(val session: SupabaseSession, val message: String) : SupabaseAuthResult()
    data class Error(val message: String, val code: Int? = null) : SupabaseAuthResult()
}
