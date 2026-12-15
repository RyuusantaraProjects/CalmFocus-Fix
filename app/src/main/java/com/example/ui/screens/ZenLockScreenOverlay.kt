package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.collectAsState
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
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.EmergencyShare
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SereneCard
import com.example.ui.theme.ColorAccentCoral
import com.example.ui.theme.ColorAccentCoralSubtle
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

enum class LockType {
    APP_BLOCK,      // Pemblokiran Aplikasi
    WEBSITE_BLOCK,  // Pemblokiran Situs Web
    APP_LIMIT       // Pembatasan Waktu Harian
}

@Composable
fun ZenLockScreenOverlay(
    viewModel: CalmViewModel,
    targetName: String = "TikTok",
    initialLockType: String = "AUTO",
    onClose: () -> Unit,
    onNavigateToEmergencyBypass: () -> Unit
) {
    if (viewModel.isBreathingActive.collectAsState().value) {
        com.example.ui.components.MindfulBreathingDialog(
            phase = viewModel.breathingPhase.collectAsState().value,
            secondsLeft = viewModel.breathingSecondsLeft.collectAsState().value,
            onDismiss = viewModel::stopBreathingBreak
        )
    }
    val currentLockType = when {
        initialLockType.equals("APP_BLOCK", ignoreCase = true) -> LockType.APP_BLOCK
        initialLockType.equals("WEBSITE_BLOCK", ignoreCase = true) -> LockType.WEBSITE_BLOCK
        initialLockType.equals("APP_LIMIT", ignoreCase = true) -> LockType.APP_LIMIT
        targetName.contains(".") -> LockType.WEBSITE_BLOCK
        else -> LockType.APP_BLOCK
    }

    val transition = rememberInfiniteTransition(label = "zenAura")
    val pulseScale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "zenPulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorSurfaceBg)
            .padding(horizontal = 22.dp, vertical = 28.dp)
            .verticalScroll(rememberScrollState())
            .testTag("zen_lock_overlay"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Theme colors and icons according to lock type
            val (auraBgColor, innerBgColor, iconColor, iconVector, badgeText, badgeBg, badgeTextColor) = when (currentLockType) {
                LockType.APP_BLOCK -> LockVisualTheme(
                    auraBg = Color(0xFFE3EBF4),
                    innerBg = Color(0xFFD0E1F3),
                    iconColor = Color(0xFF1E5B94),
                    icon = Icons.Default.Shield,
                    badgeText = "🛡️ APLIKASI TERBLOKIR",
                    badgeBg = Color(0xFFE3EBF4),
                    badgeTextColor = Color(0xFF1E5B94)
                )
                LockType.WEBSITE_BLOCK -> LockVisualTheme(
                    auraBg = ColorSuccessSageLight,
                    innerBg = Color(0xFFD6EBE4),
                    iconColor = ColorSuccessSage,
                    icon = Icons.Default.Language,
                    badgeText = "🌐 SITUS WEB DIBATASI",
                    badgeBg = ColorSuccessSageLight,
                    badgeTextColor = ColorSuccessSage
                )
                LockType.APP_LIMIT -> LockVisualTheme(
                    auraBg = ColorAccentCoralSubtle,
                    innerBg = Color(0xFFFFDCD7),
                    iconColor = ColorAccentCoral,
                    icon = Icons.Default.HourglassBottom,
                    badgeText = "⏳ BATAS WAKTU TERCAPAI",
                    badgeBg = ColorAccentCoralSubtle,
                    badgeTextColor = ColorAccentCoral
                )
            }

            // Pulsing Hero Visual Badge
            Box(
                modifier = Modifier
                    .size(126.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(auraBgColor),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(innerBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(46.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Badge Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(badgeBg)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = badgeTextColor
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Distinct Headers & Descriptions
            when (currentLockType) {
                LockType.APP_BLOCK -> {
                    Text(
                        text = "Aplikasi Sedang Dinonaktifkan",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 22.sp),
                        color = ColorTextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Aplikasi $targetName ditahan sementara oleh Mode Fokus CalmFocus untuk melindungi produktivitas dan menjaga perhatianmu tetap jernih.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColorTextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    AppBlockInsightsCard(appName = targetName)
                }
                LockType.WEBSITE_BLOCK -> {
                    Text(
                        text = "Situs Web Masuk Daftar Blokir",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 22.sp),
                        color = ColorTextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Akses ke domain $targetName telah dicegah secara sadar agar aktivitas browsing tetap terarah tanpa gangguan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColorTextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    WebsiteBlockAlternativesCard(domainName = targetName)
                }
                LockType.APP_LIMIT -> {
                    Text(
                        text = "Waktunya Mengistirahatkan Pikiran",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 22.sp),
                        color = ColorTextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Batas harian penggunaan $targetName telah tercapai.\nBukan sebagai hukuman, tetapi pengingat lembut untuk merawat kejernihan pikiranmu.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColorTextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    DailyLimitRestCard()
                }
            }
        }

        // Action Buttons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Button 1: Breathing Exercise
            Button(
                onClick = { viewModel.startBreathingBreak() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("zen_breathing_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (currentLockType) {
                        LockType.APP_BLOCK -> Color(0xFF1E5B94)
                        LockType.WEBSITE_BLOCK -> ColorSuccessSage
                        LockType.APP_LIMIT -> ColorPrimary
                    }
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (currentLockType) {
                            LockType.APP_BLOCK -> "Latihan Fokus & Napas 1 Menit"
                            LockType.WEBSITE_BLOCK -> "Jeda Napas Mindful 1 Menit"
                            LockType.APP_LIMIT -> "Istirahat Napas 1 Menit"
                        },
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Button 2: Emergency Bypass
            OutlinedButton(
                onClick = onNavigateToEmergencyBypass,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("zen_emergency_bypass_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorAccentCoral),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = androidx.compose.ui.graphics.SolidColor(ColorAccentCoral.copy(alpha = 0.5f))
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.EmergencyShare, contentDescription = null, tint = ColorAccentCoral)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Ajukan Akses Sementara (Bypass)",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Button 3: Close & Return Home
            TextButton(
                onClick = onClose,
                modifier = Modifier.testTag("zen_close_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Home,
                        contentDescription = null,
                        tint = ColorTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Kembali ke Beranda CalmFocus",
                        color = ColorTextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

private data class LockVisualTheme(
    val auraBg: Color,
    val innerBg: Color,
    val iconColor: Color,
    val icon: ImageVector,
    val badgeText: String,
    val badgeBg: Color,
    val badgeTextColor: Color
)

// 1. Kartu Khusus Pemblokiran Aplikasi
@Composable
private fun AppBlockInsightsCard(appName: String) {
    SereneCard(
        backgroundColor = Color(0xFFF6F9FD),
        borderColor = Color(0xFF1E5B94).copy(alpha = 0.2f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE3EBF4)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = Color(0xFF1E5B94),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Refleksi Perlindungan Fokus",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = ColorTextPrimary
                    )
                    Text(
                        text = "Mencegah distraksi otomatis di $appName",
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            InsightRowItem(
                badge = "⚡ 90 Detik",
                title = "Dorongan impulsif membuka app biasanya reda dalam 90 detik jika diberi jeda."
            )

            Spacer(modifier = Modifier.height(10.dp))

            InsightRowItem(
                badge = "🎯 Prioritas",
                title = "Fokuskan energi mental pada tugas terpenting yang sedang Anda kerjakan."
            )

            Spacer(modifier = Modifier.height(10.dp))

            InsightRowItem(
                badge = "✨ Hemat Waktu",
                title = "Menahan 1 pembukaan refleks menghemat rata-rata 15-30 menit waktu layar."
            )
        }
    }
}

// 2. Kartu Khusus Pemblokiran Situs Web
@Composable
private fun WebsiteBlockAlternativesCard(domainName: String) {
    SereneCard(
        backgroundColor = Color(0xFFF4FAF7),
        borderColor = ColorSuccessSage.copy(alpha = 0.2f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ColorSuccessSageLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Spa,
                        contentDescription = null,
                        tint = ColorSuccessSage,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Alternatif Berselancar Tenang",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = ColorTextPrimary
                    )
                    Text(
                        text = "Navigasi ke $domainName berhasil dialihkan",
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            InsightRowItem(
                badge = "💧 Hidrasi",
                title = "Minum segelas air putih hangat dan regangkan bahu dari posisi duduk."
            )

            Spacer(modifier = Modifier.height(10.dp))

            InsightRowItem(
                badge = "📖 Buku / Catatan",
                title = "Beralih ke membaca buku fisik atau mencatat ide di buku jurnal."
            )

            Spacer(modifier = Modifier.height(10.dp))

            InsightRowItem(
                badge = "🌿 Udara Segar",
                title = "Tengok keluar jendela selama 30 detik untuk mengistirahatkan mata."
            )
        }
    }
}

// 3. Kartu Khusus Batas Harian Waktu
@Composable
private fun DailyLimitRestCard() {
    SereneCard(
        backgroundColor = Color(0xFFFFF7F5),
        borderColor = ColorAccentCoral.copy(alpha = 0.2f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = "Aktivitas Menenangkan Sejenak",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = ColorTextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            AlternativeItem(
                icon = "💧",
                title = "Minum segelas air putih hangat",
                desc = "Segarkan hidrasi tubuh dan rilekskan tenggorokan"
            )

            Spacer(modifier = Modifier.height(10.dp))

            AlternativeItem(
                icon = "🚶",
                title = "Jalan santai 5 menit",
                desc = "Regangkan mata dan bahu dari paparan layar"
            )

            Spacer(modifier = Modifier.height(10.dp))

            AlternativeItem(
                icon = "📖",
                title = "Tulis 3 hal yang kamu syukuri",
                desc = "Latih perhatian penuh pada momen saat ini"
            )
        }
    }
}

@Composable
private fun InsightRowItem(badge: String, title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(ColorSurfaceContainer)
                .padding(horizontal = 6.dp, vertical = 3.dp)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = ColorTextPrimary
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = ColorTextSecondary,
            lineHeight = 18.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun AlternativeItem(
    icon: String,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = icon, fontSize = 24.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ColorTextPrimary
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.labelSmall,
                color = ColorTextSecondary
            )
        }
    }
}
