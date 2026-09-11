package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import java.util.Locale

data class TopAppUsage(
    val appName: String,
    val category: String,
    val minutes: Int,
    val fraction: Float,
    val iconEmoji: String
)

@Composable
fun ReportsScreen(
    viewModel: CalmViewModel,
    onNavigateToAuth: () -> Unit = {}
) {
    val isGuest by viewModel.isGuestMode.collectAsState()
    val isUserLoggedIn = viewModel.isUserLoggedIn()
    val isRestricted = isGuest || !isUserLoggedIn

    var selectedTimeframe by remember { mutableIntStateOf(1) } // 0=Harian, 1=Mingguan, 2=Bulanan
    val settings by viewModel.settings.collectAsState()
    val rules by viewModel.rules.collectAsState()

    if (isRestricted) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ColorSurfaceBg)
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .testTag("reports_restricted_view"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Statistik & Wawasan Digital",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 24.sp),
                color = ColorTextPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Evaluasi kebiasaan layar secara sadar dan seimbang",
                style = MaterialTheme.typography.bodyMedium,
                color = ColorTextSecondary,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(48.dp))

            SereneCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(ColorPrimaryLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = ColorPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Untuk melihat statistik harus login / daftar",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Fitur pelacakan durasi layar, perbandingan mingguan, dan wawasan mindful memerlukan akun yang terverifikasi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColorTextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = onNavigateToAuth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("restricted_login_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "Masuk / Daftar Akun",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
        return
    }

    val currentMinutes = settings.currentScreenTimeMinutes
    val todayHours = currentMinutes / 60f

    val daysData = if (currentMinutes == 0) {
        listOf(
            Triple("Sen", 0f, "0j"),
            Triple("Sel", 0f, "0j"),
            Triple("Rab", 0f, "0j"),
            Triple("Kam", 0f, "0j"),
            Triple("Jum", 0f, "0j"),
            Triple("Sab", 0f, "0j"),
            Triple("Min", 0f, "0j")
        )
    } else {
        listOf(
            Triple("Sen", 0f, "0j"),
            Triple("Sel", 0f, "0j"),
            Triple("Rab", 0f, "0j"),
            Triple("Kam", todayHours, String.format(Locale.US, "%.1fj", todayHours)),
            Triple("Jum", 0f, "0j"),
            Triple("Sab", 0f, "0j"),
            Triple("Min", 0f, "0j")
        )
    }

    val topApps = rules.filter { it.dailyLimitMinutes > 0 || it.usedMinutesToday > 0 }.map { rule ->
        TopAppUsage(
            appName = rule.domain,
            category = rule.category,
            minutes = rule.usedMinutesToday,
            fraction = if (rule.dailyLimitMinutes > 0) (rule.usedMinutesToday.toFloat() / rule.dailyLimitMinutes).coerceIn(0f, 1f) else 0f,
            iconEmoji = when (rule.category) {
                "Media Sosial" -> "👥"
                "Video" -> "▶️"
                "Game" -> "🎮"
                "Berita" -> "📰"
                "Belanja" -> "🛍️"
                else -> "🌐"
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorSurfaceBg)
            .padding(horizontal = 18.dp)
            .testTag("reports_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Statistik & Wawasan Digital",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 24.sp),
                color = ColorTextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Evaluasi kebiasaan layar secara sadar dan seimbang",
                style = MaterialTheme.typography.bodyMedium,
                color = ColorTextSecondary
            )
        }

        // Timeframe Tabs
        item {
            TabRow(
                selectedTabIndex = selectedTimeframe,
                containerColor = ColorSurfaceContainer,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTimeframe]),
                        color = ColorPrimary
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
            ) {
                listOf("Harian", "Mingguan", "Bulanan").forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTimeframe == index,
                        onClick = { selectedTimeframe = index },
                        text = {
                            Text(
                                title,
                                fontWeight = if (selectedTimeframe == index) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTimeframe == index) ColorPrimary else ColorTextSecondary
                            )
                        }
                    )
                }
            }
        }

        // Timeframe Card
        item {
            SereneCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Waktu Layar Mingguan",
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                                fontWeight = FontWeight.Bold,
                                color = ColorTextPrimary
                            )
                            Text(
                                text = if (currentMinutes == 0) "Total 0 jam • Terdata di perangkat" else String.format(Locale.US, "Total %.1f jam • Terdata di perangkat", todayHours),
                                style = MaterialTheme.typography.labelSmall,
                                color = ColorSuccessSage,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ColorSuccessSageLight)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.TrendingDown, contentDescription = null, tint = ColorSuccessSage, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (currentMinutes == 0) "0%" else "-18%", color = ColorSuccessSage, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        daysData.forEach { (day, hours, label) ->
                            val isPeak = day == "Sel" && hours > 0f
                            val isToday = day == "Kam"
                            val barHeightDp = if (hours > 0f) (90 * (hours / 4.0f).coerceIn(0.12f, 1f)).dp else 4.dp

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Text(
                                    text = if (hours > 0f) String.format(Locale.US, "%.1fj", hours) else "0j",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = ColorTextTertiary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(28.dp)
                                        .height(barHeightDp)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(
                                            when {
                                                hours == 0f -> ColorBorderSubtle.copy(alpha = 0.55f)
                                                isToday -> ColorPrimary
                                                isPeak -> ColorAccentCoral
                                                else -> ColorSuccessSage.copy(alpha = 0.75f)
                                            }
                                        )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = day,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isToday) ColorPrimary else ColorTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Distraction Savings Highlight Card
        item {
            SereneCard(
                backgroundColor = Color(0xFFF0F7F0),
                borderColor = ColorSuccessSage.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🌱", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Penghematan Waktu Sadar",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                            fontWeight = FontWeight.Bold,
                            color = ColorSuccessSage
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (currentMinutes == 0) "Mulai hari ini dengan 0 distraksi. Waktu produktif Anda tersimpan aman secara offline di perangkat."
                        else "Kamu berhasil menghemat ~${String.format(Locale.US, "%.1f", todayHours)} jam minggu ini dari distraksi media sosial impulsif.",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = ColorTextPrimary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Data disimpan dan disinkronkan langsung di memori perangkat secara privat 🌿",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColorTextSecondary
                    )
                }
            }
        }

        // Top Apps Breakdown
        item {
            Text(
                text = "Aplikasi Paling Bermanfaat Hari Ini",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                fontWeight = FontWeight.Bold,
                color = ColorTextPrimary
            )
        }

        if (topApps.isEmpty()) {
            item {
                SereneCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Belum ada aplikasi dibatasi (0 aplikasi)",
                            fontWeight = FontWeight.Bold,
                            color = ColorTextPrimary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Aplikasi yang Anda batasi akan tersinkronisasi otomatis di sini.",
                            color = ColorTextSecondary,
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(topApps) { app ->
            SereneCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(app.iconEmoji, fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = app.appName,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = ColorTextPrimary
                                )
                                Text(
                                    text = app.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ColorTextSecondary
                                )
                            }
                        }

                        Text(
                            text = "${app.minutes} menit",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = ColorPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { app.fraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = ColorPrimary,
                        trackColor = ColorBorderSubtle,
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }
        }

        // Share Card Button
        item {
            Button(
                onClick = { /* Share report */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("share_report_button"),
                colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Bagikan Capaian Ketenangan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
