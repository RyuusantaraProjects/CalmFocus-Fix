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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import com.example.data.manager.routines
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SereneCard
import com.example.ui.theme.ColorAccentCoral
import com.example.ui.theme.ColorAccentCoralSubtle
import com.example.ui.theme.ColorBorderSubtle
import com.example.ui.theme.ColorPrimary
import com.example.ui.theme.ColorPrimaryLight
import com.example.ui.theme.ColorSuccessSage
import com.example.ui.theme.ColorSuccessSageLight
import com.example.ui.theme.ColorSurfaceBg
import com.example.ui.theme.ColorTextPrimary
import com.example.ui.theme.ColorTextSecondary
import com.example.ui.theme.ColorTextTertiary
import com.example.ui.viewmodel.CalmViewModel

data class SchedulePreset(
    val id: String,
    val title: String,
    val timeRange: String,
    val daysLabel: String,
    val icon: ImageVector,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchedulerScreen(
    viewModel: CalmViewModel,
    onBack: () -> Unit
) {
    val presets = remember {
        listOf(
            SchedulePreset(
                "work",
                "Jam Kerja Produktif",
                "08:30 - 16:30",
                "Sen, Sel, Rab, Kam, Jum",
                Icons.Default.BusinessCenter
            ),
            SchedulePreset(
                "sleep",
                "Deep Sleep & Rest Malam",
                "22:00 - 06:00",
                "Setiap Hari (Sen - Min)",
                Icons.Default.Bedtime
            ),
            SchedulePreset(
                "weekend",
                "Sesi Belajar & Baca Akhir Pekan",
                "10:00 - 14:00",
                "Sabtu & Minggu",
                Icons.Default.MenuBook
            )
        )
    }

    val guard = rememberPinGuard(viewModel)
    val enabled by viewModel.schedules.collectAsState()
    var now by remember { mutableStateOf(java.util.Calendar.getInstance()) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        while (true) {
            now = java.util.Calendar.getInstance()
            kotlinx.coroutines.delay(15000)
        }
    }
    val active = presets.firstOrNull { it.id in enabled && routines.getValue(it.id).elapsed(now) != null }
    val window = active?.let { routines.getValue(it.id) }
    val elapsed = window?.elapsed(now) ?: 0
    val progress = elapsed.toFloat() / (window?.duration ?: 1)

    Scaffold(
        containerColor = ColorSurfaceBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Jadwal Rutinitas Fokus",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = ColorPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ColorSurfaceBg)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 18.dp)
                .testTag("scheduler_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                // Active Session Banner
                SereneCard(
                    backgroundColor = ColorPrimaryLight,
                    borderColor = ColorPrimary.copy(alpha = 0.2f),
                    modifier = Modifier.fillMaxWidth()
                ) {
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(ColorPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Sesi Aktif Saat Ini",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ColorPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = active?.title ?: "Tidak ada sesi rutin",
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                        color = ColorTextPrimary
                                    )
                                }
                            }
                            Text(
                                text = if (window == null) "" else "Sisa " + (window.duration - elapsed) + " mnt",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ColorSuccessSage
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = ColorPrimary,
                            trackColor = ColorBorderSubtle,
                            strokeCap = StrokeCap.Round
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = (progress * 100).toInt().toString() + "% durasi sesi berjalan",
                            style = MaterialTheme.typography.labelSmall,
                            color = ColorTextSecondary
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Jadwal Rutin Tersimpan",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                    fontWeight = FontWeight.Bold,
                    color = ColorTextPrimary
                )
                Text(
                    text = "Rutinitas aktif menambah jam blokir untuk situs terjadwal saat Mode Fokus menyala.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ColorTextSecondary
                )
            }

            items(presets) { preset ->
                SchedulePresetCard(preset, preset.id in enabled) { checked ->
                    if (checked) viewModel.setSchedule(preset.id, true)
                    else guard { viewModel.setSchedule(preset.id, false) }
                }
            }

            item {
                // Mindfulness Tip Card
                SereneCard(
                    backgroundColor = Color(0xFFF7FAF7),
                    borderColor = ColorSuccessSage.copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "💡 Tips Ritme Sirkadian",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = ColorSuccessSage
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Menghentikan stimulasi cahaya biru dan media sosial 1 jam sebelum tidur meningkatkan kualitas gelombang tidur dalam hingga 38%.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ColorTextSecondary
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun SchedulePresetCard(preset: SchedulePreset, isActive: Boolean, onChange: (Boolean) -> Unit) {

    SereneCard(modifier = Modifier.fillMaxWidth()) {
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
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (isActive) ColorPrimaryLight else ColorBorderSubtle),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = preset.icon,
                        contentDescription = null,
                        tint = if (isActive) ColorPrimary else ColorTextTertiary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = preset.title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = ColorTextPrimary
                    )
                    Text(
                        text = preset.timeRange,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isActive) ColorPrimary else ColorTextTertiary
                    )
                    Text(
                        text = preset.daysLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorTextSecondary
                    )
                }
            }

            Switch(
                checked = isActive,
                onCheckedChange = onChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = ColorPrimary
                )
            )
        }
    }
}
