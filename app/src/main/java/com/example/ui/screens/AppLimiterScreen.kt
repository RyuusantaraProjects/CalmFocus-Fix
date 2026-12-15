package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.RuleEntity
import com.example.ui.components.SereneCard
import com.example.ui.theme.ColorAccentCoral
import com.example.ui.theme.ColorAccentCoralSubtle
import com.example.ui.theme.ColorBorderSubtle
import com.example.ui.theme.ColorDangerMuted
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLimiterScreen(
    viewModel: CalmViewModel,
    onBack: () -> Unit,
    onPreviewLockScreen: () -> Unit = {}
) {
    val guard = rememberPinGuard(viewModel)
    val apps by viewModel.installed.collectAsState()
    val rules by viewModel.rules.collectAsState()
    val limitedApps = rules.filter { it.dailyLimitMinutes > 0 }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ColorSurfaceBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Batas Waktu Aplikasi",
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
                actions = {
                    IconButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("btn_top_add_app_limit")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah Batas Waktu",
                            tint = ColorPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ColorSurfaceBg)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = ColorPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tambah Batas App", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("fab_add_app_limit")
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 18.dp)
                .testTag("app_limiter_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Aplikasi Dibatasi (${limitedApps.size})",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                            fontWeight = FontWeight.Bold,
                            color = ColorTextPrimary
                        )
                        Text(
                            text = "Batas diperbarui otomatis setiap tengah malam (00:00)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ColorTextSecondary
                        )
                    }
                }
            }

            if (limitedApps.isEmpty()) {
                item {
                    SereneCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(ColorPrimaryLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HourglassBottom,
                                    contentDescription = null,
                                    tint = ColorPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Belum Ada Aplikasi Dibatasi",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = ColorTextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tekan tombol + di bawah untuk menetapkan kuota waktu harian pada aplikasi seperti Instagram, TikTok, Game, dll.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ColorTextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { showAddDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tambah Batas Pertama", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            items(limitedApps, key = { it.id }) { appRule ->
                AppLimitCard(
                    rule = appRule,
                    onDelete = { guard { viewModel.deleteRule(appRule.id) } }
                )
            }

            item {
                Spacer(modifier = Modifier.height(88.dp))
            }
        }
    }

    if (showAddDialog) {
        AddAppLimitDialog(
            apps = apps,
            onDismiss = { showAddDialog = false },
            onConfirm = { appName, minutes, category ->
                val save = { viewModel.addAppLimitRule(appName, minutes, category) }
                if (limitedApps.any { it.packageName == appName }) guard(save) else save()
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AppLimitCard(
    rule: RuleEntity,
    onDelete: () -> Unit
) {
    val used = rule.usedMinutesToday
    val total = rule.dailyLimitMinutes
    val fraction = (used.toFloat() / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val isLocked = used >= total

    val progressColor = when {
        fraction < 0.7f -> ColorSuccessSage
        fraction < 0.95f -> ColorAccentCoral
        else -> ColorDangerMuted
    }

    val displayName = rule.domain
        .replace(".com", "")
        .replace(".app", "")
        .replaceFirstChar { it.uppercase() }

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
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (isLocked) ColorAccentCoralSubtle else ColorPrimaryLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.HourglassBottom,
                            contentDescription = null,
                            tint = if (isLocked) ColorAccentCoral else ColorPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = ColorTextPrimary
                        )
                        Text(
                            text = "Batas: ${total} menit / hari • ${rule.category}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ColorTextSecondary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isLocked) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(ColorAccentCoralSubtle)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Terkunci 🌿",
                                color = ColorAccentCoral,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    } else {
                        val remaining = (total - used).coerceAtLeast(0)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(ColorSuccessSageLight)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Sisa ${remaining}m",
                                color = ColorSuccessSage,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Hapus Batas",
                            tint = ColorTextTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = progressColor,
                trackColor = ColorBorderSubtle,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${used}m terpakai (${(fraction * 100).toInt()}%)",
                    style = MaterialTheme.typography.labelSmall,
                    color = ColorTextTertiary
                )
                Text(
                    text = "Maks ${total}m",
                    style = MaterialTheme.typography.labelSmall,
                    color = ColorTextTertiary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddAppLimitDialog(
    apps: Map<String, String>,
    onDismiss: () -> Unit,
    onConfirm: (appName: String, minutes: Int, category: String) -> Unit
) {
    var appName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Sosial") }
    var limitMinutes by remember { mutableFloatStateOf(45f) }

    val popularApps = apps.values.distinct().sorted().take(12)
    val selectedPackage = apps.entries.firstOrNull {
        it.value.equals(appName.trim(), true) || it.key.equals(appName.trim(), true)
    }?.key

    val presetDurations = listOf(15, 30, 45, 60, 90, 120)
    val categories = listOf("Sosial", "Hiburan", "Game", "Produktivitas")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = ColorPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Batas Waktu Aplikasi",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = ColorTextPrimary
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup", tint = ColorTextTertiary)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Quick App Selection Chips
                Text(
                    "Pilih Aplikasi:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ColorTextPrimary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    popularApps.forEach { app ->
                        val isSelected = appName.equals(app, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                appName = app
                                if (app == "Netflix" || app == "YouTube") selectedCategory = "Hiburan"
                                if (app == "Mobile Legends" || app == "Game") selectedCategory = "Game"
                            },
                            label = { Text(app, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ColorPrimaryLight,
                                selectedLabelColor = ColorPrimary
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = appName,
                    onValueChange = { appName = it },
                    label = { Text("Nama Aplikasi atau Paket") },
                    placeholder = { Text("Nama aplikasi atau paket terpasang") },
                    isError = appName.isNotBlank() && selectedPackage == null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ColorPrimary,
                        focusedLabelColor = ColorPrimary
                    )
                )

                // Limit Duration Selector
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Batas Kuota Harian:",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ColorTextPrimary
                        )
                        Text(
                            "${limitMinutes.toInt()} Menit",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ColorPrimary
                        )
                    }

                    Slider(
                        value = limitMinutes,
                        onValueChange = { limitMinutes = it },
                        valueRange = 5f..180f,
                        steps = 34, // every 5 mins
                        colors = SliderDefaults.colors(
                            thumbColor = ColorPrimary,
                            activeTrackColor = ColorPrimary
                        )
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presetDurations.forEach { duration ->
                            val isSelected = limitMinutes.toInt() == duration
                            FilterChip(
                                selected = isSelected,
                                onClick = { limitMinutes = duration.toFloat() },
                                label = { Text("${duration}m", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ColorPrimaryLight,
                                    selectedLabelColor = ColorPrimary
                                )
                            )
                        }
                    }
                }

                // Category Selector
                Column {
                    Text(
                        "Kategori:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ColorTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ColorPrimaryLight,
                                    selectedLabelColor = ColorPrimary
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedPackage != null) {
                        onConfirm(selectedPackage, limitMinutes.toInt(), selectedCategory)
                    }
                },
                enabled = selectedPackage != null,
                colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Simpan Batas", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = ColorTextSecondary)
            }
        },
        containerColor = ColorSurfaceContainer,
        shape = RoundedCornerShape(20.dp)
    )
}
