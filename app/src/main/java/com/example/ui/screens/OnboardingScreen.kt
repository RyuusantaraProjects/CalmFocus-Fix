package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ColorAccentCoral
import com.example.ui.theme.ColorBorderSubtle
import com.example.ui.theme.ColorPrimary
import com.example.ui.theme.ColorPrimaryLight
import com.example.ui.theme.ColorSuccessSage
import com.example.ui.theme.ColorSurfaceBg
import com.example.ui.theme.ColorTextPrimary
import com.example.ui.theme.ColorTextSecondary
import com.example.ui.theme.ColorTextTertiary

data class OnboardingStep(
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val iconBgColor: Color
)

@Composable
fun OnboardingScreen(
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    onGuestModeClick: () -> Unit
) {
    val steps = listOf(
        OnboardingStep(
            title = "Mindful, Bukan Menghukum",
            subtitle = "Pendekatan digital wellbeing yang mendukungmu menumbuhkan kendali diri secara sadar tanpa rasa bersalah.",
            badge = "FILOSOFI TENANG",
            icon = Icons.Default.SelfImprovement,
            iconBgColor = ColorPrimaryLight
        ),
        OnboardingStep(
            title = "Proteksi Terjadwal & Cerdas",
            subtitle = "Atur batasan aplikasi dan blokir domain distraksi secara otomatis saat jam kerja maupun waktu tidur.",
            badge = "FOKUS CERDAS",
            icon = Icons.Default.LockClock,
            iconBgColor = Color(0xFFFFF0EB)
        ),
        OnboardingStep(
            title = "100% Privat & Mandiri",
            subtitle = "Seluruh data aturan dan log tersimpan rapi di ponselmu. Akun cloud menjaga profilmu tetap terhubung.",
            badge = "PRIVASI MUTLAK",
            icon = Icons.Default.Shield,
            iconBgColor = Color(0xFFEDF7ED)
        )
    )

    var currentStep by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorSurfaceBg)
            .padding(horizontal = 24.dp, vertical = 32.dp)
            .verticalScroll(rememberScrollState())
            .testTag("onboarding_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top row: Skip button directly redirects to Register
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = onRegisterClick,
                modifier = Modifier.testTag("onboarding_skip_button")
            ) {
                Text(
                    text = "Lewati",
                    color = ColorTextSecondary,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        // Animated Content Card
        AnimatedContent(targetState = currentStep, label = "onboarding_cards") { stepIndex ->
            val step = steps[stepIndex]
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Icon Illustration Container
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                        .background(step.iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = step.icon,
                        contentDescription = null,
                        tint = when (stepIndex) {
                            0 -> ColorPrimary
                            1 -> ColorAccentCoral
                            else -> ColorSuccessSage
                        },
                        modifier = Modifier.size(68.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Pill Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(ColorPrimaryLight)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = step.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = step.title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = ColorTextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = step.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ColorTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Bottom Controls
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Pagination Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                steps.indices.forEach { index ->
                    val isSelected = index == currentStep
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 24.dp else 8.dp, 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isSelected) ColorPrimary else ColorBorderSubtle)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Primary Next / Finish Button
            Button(
                onClick = {
                    if (currentStep < steps.size - 1) {
                        currentStep++
                    } else {
                        onRegisterClick()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_next_button"),
                colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (currentStep < steps.size - 1) "Mulai Melangkah (Lanjut)" else "Mulai Melangkah (Daftar)",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Already have account or Guest Mode links
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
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
                        .clickable { onLoginClick() }
                        .padding(4.dp)
                        .testTag("onboarding_login_link")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Guest Mode Link
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onGuestModeClick() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("onboarding_guest_link")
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
