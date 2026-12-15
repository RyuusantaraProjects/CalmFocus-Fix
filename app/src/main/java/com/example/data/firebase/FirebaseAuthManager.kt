package com.example.data.firebase

import android.content.Context

import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext


class FirebaseAuthManager(private val context: Context) {

    private val _session = MutableStateFlow(loadSession())
    val session: StateFlow<FirebaseUserSession> = _session.asStateFlow()

    private fun getFirebaseAuth(): FirebaseAuth? {
        return try {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseAuth.getInstance()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun pendingVerification(email: String): Boolean {
        val user = getFirebaseAuth()?.currentUser ?: return false
        return !user.isEmailVerified && user.email.equals(email.trim(), true)
    }

    private fun loadSession(): FirebaseUserSession {
        // First check native Firebase Auth if initialized
        val auth = getFirebaseAuth()
        val currentUser = auth?.currentUser
        if (currentUser?.isEmailVerified == true && !currentUser.email.isNullOrBlank()) {
            return FirebaseUserSession(
                uid = currentUser.uid,
                email = currentUser.email ?: "",
                displayName = currentUser.displayName ?: currentUser.email?.substringBefore("@") ?: "",
                isLoggedIn = true,
                provider = "Firebase Auth (Cloud)"
            )
        }

        return FirebaseUserSession()
    }

    suspend fun register(
        email: String,
        password: String,
        displayName: String
    ): FirebaseAuthResult = withContext(Dispatchers.IO) {
        val auth = getFirebaseAuth()
        if (auth != null) {
            try {
                val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
                val user = result.user ?: return@withContext FirebaseAuthResult.Error("Sesi Firebase tidak ditemukan.")

                if (displayName.isNotBlank()) {
                    try {
                        val profileUpdates = UserProfileChangeRequest.Builder()
                            .setDisplayName(displayName.trim())
                            .build()
                        user.updateProfile(profileUpdates).await()
                    } catch (_: Exception) {
                    }
                }

                // Send email verification link to the user's real email
                user.sendEmailVerification().await()

                val session = FirebaseUserSession(
                    uid = user.uid,
                    email = user.email ?: email,
                    displayName = displayName.ifBlank { user.email?.substringBefore("@") ?: "Pengguna" },
                    isLoggedIn = false, // Keep false until verified & logged in
                    provider = "Firebase Cloud Auth"
                )
                _session.value = session
                return@withContext FirebaseAuthResult.Success(
                    session,
                    "Tautan verifikasi telah dikirim ke email $email. Silakan periksa kotak masuk Anda."
                )
            } catch (e: Exception) {

                return@withContext FirebaseAuthResult.Error(e.localizedMessage ?: "Autentikasi gagal. Periksa koneksi dan data akun.")
            }
        } else {

            return@withContext FirebaseAuthResult.Error("Firebase belum dikonfigurasi. Gunakan mode tamu.")
        }
    }

    suspend fun sendVerificationEmail(email: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val auth = getFirebaseAuth()
            val user = auth?.currentUser
            if (user != null && user.email.equals(email.trim(), true)) {
                user.sendEmailVerification().await()
                return@withContext true
            }
            false
        } catch (e: Exception) {
            false
        }
    }

    suspend fun login(
        email: String,
        password: String
    ): FirebaseAuthResult = withContext(Dispatchers.IO) {
        val auth = getFirebaseAuth()
        if (auth != null) {
            try {
                val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
                val user = result.user ?: return@withContext FirebaseAuthResult.Error("Sesi Firebase tidak ditemukan.")

                if (!user.isEmailVerified) {
                    return@withContext FirebaseAuthResult.Error("Verifikasi email sebelum masuk. Periksa kotak masuk atau spam.")
                }
                val resolvedName = user.displayName?.ifBlank { null }
                    ?: user.email?.substringBefore("@")?.replace(".", " ")?.capitalizeWords()
                    ?: "Pengguna"

                val session = FirebaseUserSession(
                    uid = user.uid,
                    email = user.email ?: email,
                    displayName = resolvedName,
                    isLoggedIn = true,
                    provider = "Firebase Cloud Auth"
                )
                _session.value = session
                return@withContext FirebaseAuthResult.Success(session, "Login ke server Firebase berhasil")
            } catch (e: Exception) {
                return@withContext FirebaseAuthResult.Error(e.localizedMessage ?: "Autentikasi gagal. Periksa koneksi dan data akun.")
            }
        } else {
            return@withContext FirebaseAuthResult.Error("Firebase belum dikonfigurasi. Gunakan mode tamu.")
        }
    }

    suspend fun logout(): Boolean = withContext(Dispatchers.IO) {
        try {
            getFirebaseAuth()?.signOut()
        } catch (_: Exception) {
        }
        context.getSharedPreferences("firebase_auth_session_prefs", Context.MODE_PRIVATE).edit().clear().apply()
        _session.value = FirebaseUserSession(isLoggedIn = false)
        true
    }

    fun isUserLoggedIn(): Boolean {
        return _session.value.isLoggedIn && _session.value.email.isNotBlank()
    }

    private fun String.capitalizeWords(): String =
        split(" ").joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
}
