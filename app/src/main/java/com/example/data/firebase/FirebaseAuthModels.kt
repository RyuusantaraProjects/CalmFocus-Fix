package com.example.data.firebase

data class FirebaseUserSession(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val isLoggedIn: Boolean = false,
    val provider: String = "Firebase Auth"
)

sealed class FirebaseAuthResult {
    data class Success(val session: FirebaseUserSession, val message: String) : FirebaseAuthResult()
    data class Error(val message: String) : FirebaseAuthResult()
}
