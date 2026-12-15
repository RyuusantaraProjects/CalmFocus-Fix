package com.example.ui.screens

import android.util.Patterns
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SereneCard
import com.example.ui.theme.ColorAccentCoral
import com.example.ui.theme.ColorBorderSubtle
import com.example.ui.theme.ColorPrimary
import com.example.ui.theme.ColorPrimaryLight
import com.example.ui.theme.ColorSuccessSage
import com.example.ui.theme.ColorSuccessSageLight
import com.example.ui.theme.ColorSurfaceBg
import com.example.ui.theme.ColorSurfaceContainer
import com.example.ui.theme.ColorTextPrimary
import com.example.ui.theme.ColorTextSecondary
import com.example.ui.theme.ColorTextTertiary
import com.example.ui.viewmodel.CalmViewModel

enum class AuthMode {
    REGISTER,
    VERIFY_EMAIL,
    LOGIN
}

@Composable
fun RegisterLoginScreen(
    viewModel: CalmViewModel,
    initialTabIsLogin: Boolean = false,
    onAuthSuccess: () -> Unit,
    onGuestSuccess: () -> Unit = onAuthSuccess
) {
    var authMode by remember {
        mutableStateOf(if (initialTabIsLogin) AuthMode.LOGIN else AuthMode.REGISTER)
    }

    // Form fields
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var registeredEmailForVerification by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var agreePrivacy by remember { mutableStateOf(true) }
    var localError by remember { mutableStateOf("") }
    var resendSuccessMessage by remember { mutableStateOf("") }

    val isAuthLoading by viewModel.authLoading.collectAsState()
    val scrollState = rememberScrollState()

    fun isValidEmail(target: String): Boolean {
        return target.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(target.trim()).matches()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorSurfaceBg)
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .verticalScroll(scrollState)
            .testTag("auth_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App header
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(ColorPrimaryLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Spa,
                contentDescription = null,
                tint = ColorPrimary,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "CalmFocus",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 24.sp),
            color = ColorPrimary,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Gerbang ketenangan dan kontrol diri mindful",
            style = MaterialTheme.typography.bodyMedium,
            color = ColorTextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (authMode != AuthMode.VERIFY_EMAIL) {
            // Dual Tab Bar (Daftar / Masuk)
            val selectedTabIndex = if (authMode == AuthMode.REGISTER) 0 else 1
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = ColorSurfaceContainer,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = ColorPrimary
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = authMode == AuthMode.REGISTER,
                    onClick = {
                        authMode = AuthMode.REGISTER
                        localError = ""
                    },
                    text = {
                        Text(
                            "Daftar",
                            fontWeight = if (authMode == AuthMode.REGISTER) FontWeight.Bold else FontWeight.Medium,
                            color = if (authMode == AuthMode.REGISTER) ColorPrimary else ColorTextSecondary
                        )
                    },
                    modifier = Modifier.testTag("tab_register")
                )
                Tab(
                    selected = authMode == AuthMode.LOGIN,
                    onClick = {
                        authMode = AuthMode.LOGIN
                        localError = ""
                    },
                    text = {
                        Text(
                            "Masuk",
                            fontWeight = if (authMode == AuthMode.LOGIN) FontWeight.Bold else FontWeight.Medium,
                            color = if (authMode == AuthMode.LOGIN) ColorPrimary else ColorTextSecondary
                        )
                    },
                    modifier = Modifier.testTag("tab_login")
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        when (authMode) {
            AuthMode.REGISTER -> {
                // REGISTER FORM
                SereneCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Buat Akun Baru",
                            style = MaterialTheme.typography.titleLarge,
                            color = ColorTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Gunakan email aktif untuk verifikasi akun Anda",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ColorTextSecondary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                localError = ""
                            },
                            label = { Text("Nama Lengkap") },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null, tint = ColorPrimary)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_fullname"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ColorPrimary,
                                unfocusedBorderColor = ColorBorderSubtle
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                localError = ""
                            },
                            label = { Text("Email Asli (Aktif)") },
                            placeholder = { Text("nama@email.com") },
                            leadingIcon = {
                                Icon(Icons.Default.Email, contentDescription = null, tint = ColorPrimary)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_email"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ColorPrimary,
                                unfocusedBorderColor = ColorBorderSubtle
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                localError = ""
                            },
                            label = { Text("Kata Sandi (Minimal 6 karakter)") },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = ColorPrimary)
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (passwordVisible) "Sembunyikan" else "Tampilkan",
                                        tint = ColorTextTertiary
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_password"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ColorPrimary,
                                unfocusedBorderColor = ColorBorderSubtle
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = agreePrivacy,
                                onCheckedChange = { agreePrivacy = it },
                                colors = CheckboxDefaults.colors(checkedColor = ColorPrimary),
                                modifier = Modifier.testTag("checkbox_privacy")
                            )
                            Text(
                                text = "Saya menyetujui akun disimpan di server dan aturan blokir tersimpan aman di HP ini.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ColorTextSecondary
                            )
                        }

                        if (localError.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = localError,
                                color = ColorAccentCoral,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {
                                if (fullName.isBlank()) {
                                    localError = "Silakan masukkan nama lengkap Anda"
                                    return@Button
                                }
                                if (!isValidEmail(email)) {
                                    localError = "Format email tidak valid. Masukkan email asli yang aktif."
                                    return@Button
                                }
                                if (password.length < 6) {
                                    localError = "Kata sandi minimal 6 karakter."
                                    return@Button
                                }
                                if (!agreePrivacy) {
                                    localError = "Harap setujui ketentuan privasi."
                                    return@Button
                                }

                                localError = ""
                                val targetEmail = email.trim()
                                viewModel.registerWithFirebase(
                                    email = targetEmail,
                                    password = password,
                                    fullName = fullName.trim(),
                                    onSuccess = {
                                        registeredEmailForVerification = targetEmail
                                        authMode = AuthMode.VERIFY_EMAIL
                                    },
                                    onError = { err ->
                                        if (viewModel.firebaseAuthManager.pendingVerification(email)) {
                                            registeredEmailForVerification = email.trim()
                                            authMode = AuthMode.VERIFY_EMAIL
                                        }
                                        localError = err
                                    }
                                )
                            },
                            enabled = !isAuthLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("register_submit_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isAuthLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    "Daftar",
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Sudah punya akun? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColorTextSecondary
                    )
                    Text(
                        text = "Masuk",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = ColorPrimary,
                        modifier = Modifier
                            .clickable {
                                authMode = AuthMode.LOGIN
                                localError = ""
                            }
                            .padding(4.dp)
                    )
                }
            }

            AuthMode.VERIFY_EMAIL -> {
                // EMAIL VERIFICATION CONFIRMATION SCREEN
                SereneCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(ColorPrimaryLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MarkEmailRead,
                                contentDescription = null,
                                tint = ColorPrimary,
                                modifier = Modifier.size(38.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "Verifikasi Email Anda",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                            fontWeight = FontWeight.Bold,
                            color = ColorTextPrimary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Alamat email untuk verifikasi",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ColorTextSecondary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = registeredEmailForVerification.ifBlank { email },
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = ColorPrimary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ColorSurfaceContainer)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Silakan buka kotak masuk atau folder spam email Anda, lalu klik tautan verifikasi untuk mengaktifkan akun secara resmi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ColorTextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (resendSuccessMessage.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = resendSuccessMessage,
                                color = ColorSuccessSage,
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (localError.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = localError,
                                color = ColorAccentCoral,
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Kirim Ulang Email Button
                        OutlinedButton(
                            onClick = {
                                localError = ""
                                resendSuccessMessage = ""
                                val target = registeredEmailForVerification.ifBlank { email }
                                viewModel.resendVerificationEmail(
                                    email = target,
                                    onSuccess = {
                                        resendSuccessMessage = "Link verifikasi baru berhasil dikirim ulang!"
                                    },
                                    onError = { err ->
                                        if (viewModel.firebaseAuthManager.pendingVerification(email)) {
                                            registeredEmailForVerification = email.trim()
                                            authMode = AuthMode.VERIFY_EMAIL
                                        }
                                        localError = err
                                    }
                                )
                            },
                            enabled = !isAuthLoading,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = ColorPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Kirim Ulang Email Verifikasi",
                                color = ColorPrimary,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Bottom Action: Direct to Login
                        Button(
                            onClick = {
                                authMode = AuthMode.LOGIN
                                localError = ""
                                resendSuccessMessage = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("verify_goto_login_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Masuk",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            AuthMode.LOGIN -> {
                // LOGIN FORM (PURE EMAIL & PASSWORD)
                SereneCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Selamat Datang Kembali",
                            style = MaterialTheme.typography.titleLarge,
                            color = ColorTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Masuk untuk mengakses akun Anda",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ColorTextSecondary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                localError = ""
                            },
                            label = { Text("Email") },
                            leadingIcon = {
                                Icon(Icons.Default.Email, contentDescription = null, tint = ColorPrimary)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_login_email"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ColorPrimary,
                                unfocusedBorderColor = ColorBorderSubtle
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                localError = ""
                            },
                            label = { Text("Kata Sandi") },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = ColorPrimary)
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (passwordVisible) "Sembunyikan" else "Tampilkan",
                                        tint = ColorTextTertiary
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_login_password"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ColorPrimary,
                                unfocusedBorderColor = ColorBorderSubtle
                            ),
                            singleLine = true
                        )

                        if (localError.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = localError,
                                color = ColorAccentCoral,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {
                                if (!isValidEmail(email)) {
                                    localError = "Masukkan format email yang valid."
                                    return@Button
                                }
                                if (password.isBlank()) {
                                    localError = "Masukkan kata sandi Anda."
                                    return@Button
                                }

                                localError = ""
                                viewModel.loginWithFirebase(
                                    email = email.trim(),
                                    password = password,
                                    onSuccess = onAuthSuccess,
                                    onError = { err ->
                                        if (viewModel.firebaseAuthManager.pendingVerification(email)) {
                                            registeredEmailForVerification = email.trim()
                                            authMode = AuthMode.VERIFY_EMAIL
                                        }
                                        localError = err
                                    }
                                )
                            },
                            enabled = !isAuthLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("email_login_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isAuthLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    "Masuk",
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Belum punya akun? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColorTextSecondary
                    )
                    Text(
                        text = "Daftar",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = ColorPrimary,
                        modifier = Modifier
                            .clickable {
                                authMode = AuthMode.REGISTER
                                localError = ""
                            }
                            .padding(4.dp)
                            .testTag("auth_switch_to_register")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Guest Mode Option Link
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onGuestSuccess()
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("auth_guest_mode_link")
                ) {
                    Text(
                        text = "atau Lanjutkan sebagai Tamu (Mode Tamu)",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = ColorTextSecondary
                    )
                }
            }
        }
    }
}
