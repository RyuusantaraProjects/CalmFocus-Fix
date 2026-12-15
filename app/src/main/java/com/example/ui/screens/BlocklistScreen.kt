package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.window.Dialog
import com.example.data.db.RuleEntity
import com.example.ui.components.NumericKeypad
import com.example.ui.components.PinDotIndicator
import com.example.ui.components.SereneCard
import com.example.ui.theme.ColorAccentCoral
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
import com.example.data.manager.minuteOfDay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlocklistScreen(
    viewModel: CalmViewModel
) {
    val guard = rememberPinGuard(viewModel)
    val rules by viewModel.rules.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterPill by viewModel.ruleFilter.collectAsState()

    var showAddSheet by remember { mutableStateOf(false) }
    var showSetupPinDialog by remember { mutableStateOf(false) }
    val settings by viewModel.settings.collectAsState()

    val filteredRules = rules.filter { rule ->
        val matchesSearch = rule.domain.contains(searchQuery, ignoreCase = true) ||
                rule.category.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (filterPill) {
            "Permanen" -> rule.type == "PERMANENT"
            "Terjadwal" -> rule.type == "SCHEDULED"
            else -> true
        }
        matchesSearch && matchesFilter
    }

    val permanentCount = rules.count { it.type == "PERMANENT" }
    val scheduledCount = rules.count { it.type == "SCHEDULED" }

    Scaffold(
        containerColor = ColorSurfaceBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = ColorPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("fab_add_rule")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Tambah Aturan",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 18.dp)
                .testTag("blocklist_screen")
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Daftar Perlindungan Website",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 24.sp),
                color = ColorTextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Kelola domain yang diblokir untuk memulihkan fokus",
                style = MaterialTheme.typography.bodyMedium,
                color = ColorTextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            // PIN Protection Card for Blocking
            SereneCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (settings.hasSetupPin) ColorSuccessSageLight else ColorPrimaryLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (settings.hasSetupPin) ColorSuccessSage else ColorPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (settings.hasSetupPin) "PIN Proteksi Blokir Aktif" else "Atur PIN Blokir",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = ColorTextPrimary
                            )
                            Text(
                                text = if (settings.hasSetupPin) "Aturan terjaga dari perubahan impulsif" else "Kunci perubahan aturan dengan PIN 6-digit",
                                style = MaterialTheme.typography.labelSmall,
                                color = ColorTextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = { guard { showSetupPinDialog = true } },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (settings.hasSetupPin) ColorSurfaceContainer else ColorPrimary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (settings.hasSetupPin) "Ubah PIN" else "Atur PIN",
                            color = if (settings.hasSetupPin) ColorTextPrimary else Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Cari website atau aplikasi...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = ColorTextTertiary
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("blocklist_search_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ColorPrimary,
                    unfocusedBorderColor = ColorBorderSubtle,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Filter Pills
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val filterItems = listOf(
                    "Semua" to "Semua (${rules.size})",
                    "Permanen" to "Permanen ($permanentCount)",
                    "Terjadwal" to "Terjadwal ($scheduledCount)"
                )
                items(filterItems) { (key, label) ->
                    val isSelected = filterPill == key
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) ColorPrimary else Color.White)
                            .border(1.dp, if (isSelected) ColorPrimary else ColorBorderSubtle, RoundedCornerShape(20.dp))
                            .clickable { viewModel.setRuleFilter(key) }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                            .testTag("filter_pill_$key")
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else ColorTextSecondary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Rule List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (filteredRules.isEmpty()) {
                    item {
                        SereneCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(ColorPrimaryLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = ColorPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (searchQuery.isNotEmpty()) "Tidak ada aturan yang cocok" else "Daftar blokir masih kosong (0 aturan)",
                                    fontWeight = FontWeight.Bold,
                                    color = ColorTextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (searchQuery.isNotEmpty()) "Coba kata kunci pencarian lain" else "Tekan tombol + Tambah Aturan di bawah untuk membatasi website atau aplikasi.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ColorTextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                items(filteredRules, key = { it.id }) { rule ->
                    RuleCard(
                        rule = rule,
                        onToggle = { guard { viewModel.toggleRule(rule) } },
                        onDeleteClick = {
                            guard { viewModel.deleteRule(rule.id) }
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }

    // Modal Bottom Sheet to Add Website
    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ColorSurfaceBg
        ) {
            AddWebsiteSheetContent(
                onSave = { rawDomain, type, category, start, end, days ->
                    viewModel.addRule(rawDomain, type, category, start, end, days)
                    showAddSheet = false
                },
                onCancel = { showAddSheet = false }
            )
        }
    }

    if (showSetupPinDialog) {
        SetupBlockPinDialog(
            viewModel = viewModel,
            onDismiss = { showSetupPinDialog = false }
        )
    }
}

@Composable
fun SetupBlockPinDialog(
    viewModel: CalmViewModel,
    onDismiss: () -> Unit
) {
    var step by remember { mutableStateOf(1) } // 1=Create PIN, 2=Confirm PIN
    var firstPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val currentEnteredPin = if (step == 1) firstPin else confirmPin

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier.padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ColorPrimaryLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = ColorPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (step == 1) "Atur PIN Blokir 6-Digit" else "Konfirmasi PIN Blokir",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ColorTextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (step == 1)
                        "PIN ini digunakan untuk mengamankan aturan blokir agar tidak diubah secara impulsif."
                    else
                        "Masukkan ulang 6 digit PIN untuk konfirmasi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColorTextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                PinDotIndicator(enteredCount = currentEnteredPin.length)

                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage,
                        color = ColorDangerMuted,
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                NumericKeypad(
                    onDigitClick = { digit ->
                        if (step == 1) {
                            if (firstPin.length < 6) {
                                firstPin += digit
                                errorMessage = ""
                                if (firstPin.length == 6) {
                                    step = 2
                                }
                            }
                        } else {
                            if (confirmPin.length < 6) {
                                confirmPin += digit
                                errorMessage = ""
                                if (confirmPin.length == 6) {
                                    if (confirmPin == firstPin) {
                                        viewModel.saveNewPin(confirmPin)
                                        onDismiss()
                                    } else {
                                        errorMessage = "PIN tidak cocok. Silakan coba lagi."
                                        confirmPin = ""
                                        step = 1
                                        firstPin = ""
                                    }
                                }
                            }
                        }
                    },
                    onBackspaceClick = {
                        if (step == 1) {
                            if (firstPin.isNotEmpty()) firstPin = firstPin.dropLast(1)
                        } else {
                            if (confirmPin.isNotEmpty()) {
                                confirmPin = confirmPin.dropLast(1)
                            } else {
                                step = 1
                            }
                        }
                        errorMessage = ""
                    },
                    onBiometricClick = null
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = ColorSurfaceContainer)
                ) {
                    Text("Tutup", color = ColorTextPrimary)
                }
            }
        }
    }
}

@Composable
fun RuleCard(
    rule: RuleEntity,
    onToggle: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val categoryIcon = when (rule.category) {
        "Media Sosial" -> Icons.Default.People
        "Video" -> Icons.Default.Movie
        "Game" -> Icons.Default.Gamepad
        "Berita" -> Icons.Default.Newspaper
        "Belanja" -> Icons.Default.ShoppingBag
        else -> Icons.Default.Language
    }

    SereneCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Icon
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(ColorPrimaryLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = null,
                    tint = ColorPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = rule.domain,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 15.sp),
                        fontWeight = FontWeight.Bold,
                        color = ColorTextPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    // Type Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (rule.type == "PERMANENT") ColorPrimaryLight else ColorSuccessSageLight)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (rule.dailyLimitMinutes > 0) "Kuota" else if (rule.type == "PERMANENT") "Permanen" else "Terjadwal",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (rule.type == "PERMANENT") ColorPrimary else ColorSuccessSage,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (rule.dailyLimitMinutes > 0) rule.dailyLimitMinutes.toString() + " menit / hari" else if (rule.type == "SCHEDULED") "${rule.startHour} - ${rule.endHour} (Sen-Jum)" else "Blokir 24 Jam",
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorTextSecondary
                    )
                    if (rule.blockedAttemptsCount > 0) {
                        Text(
                            text = " • ${rule.blockedAttemptsCount}x dicegah",
                            style = MaterialTheme.typography.labelSmall,
                            color = ColorAccentCoral,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Switch(
                checked = rule.isActive,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = ColorPrimary
                ),
                modifier = Modifier.testTag("switch_rule_${rule.domain}")
            )

            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus",
                    tint = ColorDangerMuted.copy(alpha = 0.75f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AddWebsiteSheetContent(
    onSave: (domain: String, type: String, category: String, start: String, end: String, days: String) -> Unit,
    onCancel: () -> Unit
) {
    var rawDomain by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("PERMANENT") } // "PERMANENT" or "SCHEDULED"
    var selectedCategory by remember { mutableStateOf("Media Sosial") }
    var startHour by remember { mutableStateOf("09:00") }
    var endHour by remember { mutableStateOf("17:00") }

    val categories = listOf("Media Sosial", "Video", "Game", "Berita", "Belanja", "Lainnya")
    val quickSuggestions = listOf("tiktok.com", "instagram.com", "youtube.com", "facebook.com", "reddit.com", "x.com", "shopee.co.id")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .testTag("add_website_sheet")
    ) {
        Text(
            text = "Tambah Proteksi Website / Domain",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = ColorTextPrimary
        )
        Text(
            text = "Masukkan domain yang ingin dibatasi secara offline di perangkat",
            style = MaterialTheme.typography.bodyMedium,
            color = ColorTextSecondary
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Quick suggestions
        Text(
            text = "Pilihan Populer:",
            style = MaterialTheme.typography.labelSmall,
            color = ColorTextTertiary
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(quickSuggestions) { s ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (rawDomain == s) ColorPrimaryLight else ColorSurfaceContainer)
                        .clickable {
                            rawDomain = s
                            selectedCategory = when {
                                s.contains("youtube") -> "Video"
                                s.contains("shopee") -> "Belanja"
                                else -> "Media Sosial"
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = s,
                        fontSize = 11.sp,
                        color = if (rawDomain == s) ColorPrimary else ColorTextPrimary,
                        fontWeight = if (rawDomain == s) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = rawDomain,
            onValueChange = { rawDomain = it },
            label = { Text("URL / Domain Website") },
            placeholder = { Text("contoh: tiktok.com, x.com, reddit.com") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_new_domain"),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Tipe Blokir",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = ColorTextPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ColorSurfaceContainer)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selectedType == "PERMANENT") ColorPrimary else Color.Transparent)
                    .clickable { selectedType = "PERMANENT" }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Blokir Permanen (24 Jam)",
                    color = if (selectedType == "PERMANENT") Color.White else ColorTextSecondary,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selectedType == "SCHEDULED") ColorPrimary else Color.Transparent)
                    .clickable { selectedType = "SCHEDULED" }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Terjadwal (Jam Kerja)",
                    color = if (selectedType == "SCHEDULED") Color.White else ColorTextSecondary,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (selectedType == "SCHEDULED") {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = startHour,
                    onValueChange = { startHour = it },
                    label = { Text("Mulai (HH:mm)") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = endHour,
                    onValueChange = { endHour = it },
                    label = { Text("Selesai (HH:mm)") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Kategori",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = ColorTextPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories) { cat ->
                val isSelected = selectedCategory == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) ColorPrimary else ColorSurfaceContainer)
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.White else ColorTextSecondary,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                onSave(rawDomain, selectedType, selectedCategory, startHour, endHour, "1,2,3,4,5")
            },
            enabled = com.example.data.manager.domainOf(rawDomain) != null &&
                (selectedType != "SCHEDULED" || (minuteOfDay(startHour) != null &&
                    minuteOfDay(endHour) != null && minuteOfDay(startHour) != minuteOfDay(endHour))),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_rule_button"),
            colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Simpan & Aktifkan Aturan", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun PinVerificationDialog(
    title: String,
    subtitle: String,
    onPinValid: () -> Unit,
    onDismiss: () -> Unit,
    viewModel: CalmViewModel
) {
    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    val lockoutSeconds by viewModel.pinLockoutSeconds.collectAsState()
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier.padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ColorTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ColorTextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (lockoutSeconds > 0) {
                    Text(
                        text = "Terkunci sementara karena 3x salah.\nTunggu $lockoutSeconds detik.",
                        color = ColorDangerMuted,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    PinDotIndicator(enteredCount = enteredPin.length)

                    if (isError) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMsg.ifEmpty { "PIN salah. Coba lagi." },
                            color = ColorDangerMuted,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    NumericKeypad(
                        onDigitClick = { digit ->
                            if (enteredPin.length < 6) {
                                val next = enteredPin + digit
                                enteredPin = next
                                if (next.length == 6) {
                                    scope.launch(kotlinx.coroutines.Dispatchers.Main.immediate) {
                                        val ok = viewModel.verifyPin(next)
                                        if (ok) {
                                            onPinValid()
                                        } else {
                                            isError = true
                                            errorMsg = "PIN salah"
                                            enteredPin = ""
                                        }
                                    }
                                }
                            }
                        },
                        onBackspaceClick = {
                            if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
                            isError = false
                        },
                        onBiometricClick = null
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = ColorSurfaceContainer)
                ) {
                    Text("Batal", color = ColorTextPrimary)
                }
            }
        }
    }
}

@Composable
fun rememberPinGuard(viewModel: CalmViewModel): (() -> Unit) -> Unit {
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    if (pending != null) {
        PinVerificationDialog(
            title = "Verifikasi PIN",
            subtitle = "Masukkan PIN untuk melanjutkan perubahan.",
            onPinValid = {
                val action = pending
                pending = null
                action?.invoke()
            },
            onDismiss = { pending = null },
            viewModel = viewModel
        )
    }
    return { action -> pending = action }
}
