package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.AccessLogEntity
import com.example.ui.components.CircularScreenTimeRing
import com.example.ui.components.MindfulBreathingDialog
import com.example.ui.components.SereneCard
import com.example.ui.theme.ColorAccentCoral
import com.example.ui.theme.ColorAccentCoralSubtle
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: CalmViewModel,
    onNavigateToBlocklist: () -> Unit,
    onNavigateToLimiter: () -> Unit,
    onNavigateToScheduler: () -> Unit,
    onNavigateToSystemState: () -> Unit,
    onPreviewLockScreen: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val rules by viewModel.rules.collectAsState()
    val logs by viewModel.logs.collectAsState()

    val isBreathingActive by viewModel.isBreathingActive.collectAsState()
    val breathingPhase by viewModel.breathingPhase.collectAsState()
    val breathingSeconds by viewModel.breathingSecondsLeft.collectAsState()

    val guard = rememberPinGuard(viewModel)
    val history by viewModel.history.collectAsState()
    val week = history.takeLast(7)
    val today = week.lastOrNull()?.total ?: 0
    val permissions by viewModel.permissionsState.collectAsState()
    val routines by viewModel.schedules.collectAsState()
    val protectedSitesCount = rules.count { it.isActive && it.dailyLimitMinutes == 0 }
    val activeAppsCount = rules.count { it.isActive && it.dailyLimitMinutes > 0 }

    if (isBreathingActive) {
        MindfulBreathingDialog(
            phase = breathingPhase,
            secondsLeft = breathingSeconds,
            onDismiss = { viewModel.stopBreathingBreak() }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorSurfaceBg)
            .padding(horizontal = 18.dp)
            .testTag("dashboard_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))

            // Dynamic Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Halo, ${settings.userFullName.split(" ").firstOrNull() ?: "Teman"} 🌿",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = ColorTextPrimary
                    )
                    Text(
                        text = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID")).format(Date()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColorTextSecondary
                    )
                }

                // 100% Offline Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(ColorPrimaryLight)
                        .clickable { onNavigateToSystemState() }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = ColorPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "100% Lokal",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ColorPrimary
                        )
                    }
                }
            }
        }

        // Focus Mode Switch Card
        item {
            SereneCard(
                backgroundColor = if (settings.isFocusModeActive) ColorPrimaryLight else ColorSurfaceContainer,
                borderColor = if (settings.isFocusModeActive) ColorPrimary.copy(alpha = 0.2f) else ColorBorderSubtle
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (settings.isFocusModeActive) ColorPrimary else ColorTextTertiary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Spa,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (settings.isFocusModeActive) "Mode Fokus Aktif" else "Mode Fokus Nonaktif",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = ColorTextPrimary
                            )
                            Text(
                                text = when {
                                    !permissions.hasAccessibility -> "Aksesibilitas belum aktif"
                                    !permissions.hasUsageStats -> "Izin penggunaan belum aktif"
                                    else -> (protectedSitesCount + activeAppsCount).toString() + " aturan aktif"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = ColorTextSecondary
                            )
                        }
                    }

                    Switch(
                        checked = settings.isFocusModeActive,
                        onCheckedChange = { if (settings.isFocusModeActive) guard(viewModel::toggleFocusMode) else viewModel.toggleFocusMode() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ColorPrimary
                        ),
                        modifier = Modifier.testTag("dashboard_focus_toggle")
                    )
                }
            }
        }

        // Main Screen Time Ring Card
        item {
            SereneCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (permissions.hasUsageStats) "Waktu Layar Hari Ini" else "Izin penggunaan diperlukan",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                            fontWeight = FontWeight.Bold,
                            color = ColorTextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ColorSuccessSageLight)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Target: 4 Jam",
                                style = MaterialTheme.typography.labelSmall,
                                color = ColorSuccessSage,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    CircularScreenTimeRing(
                        usedMinutes = today,
                        goalMinutes = settings.dailyScreenTimeGoalMinutes,
                        size = 200.dp,
                        strokeWidth = 16.dp,
                        modifier = Modifier.testTag("dashboard_time_ring")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ColorSuccessSageLight.copy(alpha = 0.6f))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        val focusHours = today / 60
                        val focusMin = today % 60
                        Text(
                            text = if (today == 0) {
                                "Awal yang tenang! Mulai harimu dengan penuh kesadaran 🌿"
                            } else {
                                "Kamu sudah ${if (focusHours > 0) "${focusHours} jam " else ""}${focusMin} mnt aktif hari ini 🌿"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = ColorPrimary,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // 3 Status Stats Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Website",
                    count = "$protectedSitesCount Dilindungi",
                    icon = Icons.Default.Shield,
                    color = ColorPrimary,
                    bgColor = ColorPrimaryLight,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToBlocklist() }
                        .testTag("stat_websites")
                )
                StatCard(
                    title = "Aplikasi",
                    count = "$activeAppsCount Dibatasi",
                    icon = Icons.Default.Apps,
                    color = ColorAccentCoral,
                    bgColor = ColorAccentCoralSubtle,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToLimiter() }
                        .testTag("stat_apps")
                )
                StatCard(
                    title = "Ritme",
                    count = routines.size.toString() + " Jadwal",
                    icon = Icons.Default.CheckCircle,
                    color = ColorSuccessSage,
                    bgColor = ColorSuccessSageLight,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToScheduler() }
                        .testTag("stat_streak")
                )
            }
        }

        // 7-Day Mini Bar Chart
        item {
            SereneCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tren Waktu Layar (7 Hari)",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                            fontWeight = FontWeight.Bold,
                            color = ColorTextPrimary
                        )
                        Text(
                            text = "Rata-rata " + week.sumOf { it.total } / 7 + " mnt/hari",
                            style = MaterialTheme.typography.labelSmall,
                            color = ColorSuccessSage,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 7 Bar Rows
                    val days = week.map { it.label.take(2) to (it.total / 240f).coerceIn(0f, 1f) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        days.forEach { (day, fraction) ->
                            val isToday = day == days.last().first
                            val isPeak = day == days.maxByOrNull { it.second }?.first
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(26.dp)
                                        .height((70 * fraction).dp)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(
                                            when {
                                                isToday -> ColorPrimary
                                                isPeak -> ColorAccentCoral
                                                else -> ColorSuccessSage.copy(alpha = 0.7f)
                                            }
                                        )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = day,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isToday) ColorPrimary else ColorTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Mindful 1-Minute Breathing Break Card
        item {
            SereneCard(
                backgroundColor = Color(0xFFF0F7F7),
                borderColor = ColorPrimary.copy(alpha = 0.2f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ColorPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SelfImprovement,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Jeda Napas Mindful 1 Menit",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = ColorPrimary
                            )
                            Text(
                                text = "Tarik napas sadar untuk menjernihkan pikiran",
                                style = MaterialTheme.typography.labelSmall,
                                color = ColorTextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.startBreathingBreak() },
                        colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("dashboard_breathing_btn")
                    ) {
                        Text("Mulai", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Interactive Quick Actions (includes Zen Lock Screen Preview!)
        item {
            Text(
                text = "Aksi Cepat",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                fontWeight = FontWeight.Bold,
                color = ColorTextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionButton(
                    title = "Pratinjau Kunci",
                    icon = Icons.Default.Visibility,
                    onClick = onPreviewLockScreen,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_preview_lock")
                )
                QuickActionButton(
                    title = "Jadwal Jam",
                    icon = Icons.Default.LockClock,
                    onClick = onNavigateToScheduler,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_scheduler")
                )
                QuickActionButton(
                    title = "Batas App",
                    icon = Icons.Default.HourglassBottom,
                    onClick = onNavigateToLimiter,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_limiter")
                )
            }
        }

        // Recent Activity / Logs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Aktivitas & Log Perlindungan",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                    fontWeight = FontWeight.Bold,
                    color = ColorTextPrimary
                )
                Text(
                    text = "${logs.size} Catatan",
                    style = MaterialTheme.typography.labelSmall,
                    color = ColorTextTertiary
                )
            }
        }

        items(logs.take(5)) { log ->
            LogItemCard(log = log)
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun StatCard(
    title: String,
    count: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    SereneCard(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = ColorTextSecondary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = count,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                color = ColorTextPrimary
            )
        }
    }
}

@Composable
fun QuickActionButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SereneCard(
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ColorPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = ColorTextPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LogItemCard(log: AccessLogEntity) {
    SereneCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (log.wasBlocked) ColorAccentCoralSubtle else ColorSuccessSageLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (log.wasBlocked) Icons.Default.Shield else Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (log.wasBlocked) ColorAccentCoral else ColorSuccessSage,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = log.target,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                    color = ColorTextPrimary
                )
                Text(
                    text = "${log.note} • ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(log.timestamp))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ColorTextSecondary
                )
            }

            if (log.savedMinutes > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ColorSuccessSageLight)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "+${log.savedMinutes}m",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ColorSuccessSage
                    )
                }
            }
        }
    }
}
