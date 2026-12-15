package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
import com.example.ui.theme.ColorTextPrimary
import com.example.ui.theme.ColorTextSecondary
import com.example.ui.theme.ColorTextTertiary
import com.example.ui.viewmodel.CalmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemStateScreen(
    viewModel: CalmViewModel,
    onBack: () -> Unit
) {
    val permState by viewModel.permissionsState.collectAsState()
    val rules by viewModel.rules.collectAsState()
    val logs by viewModel.logs.collectAsState()

    var exportNotice by remember { mutableStateOf("") }

    val context = androidx.compose.ui.platform.LocalContext.current
    val session by viewModel.firebaseSession.collectAsState()
    val scope = rememberCoroutineScope()
    val export = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) scope.launch {
            val snapshot = rules
            exportNotice = withContext(Dispatchers.IO) {
                runCatching {
                    val array = org.json.JSONArray()
                    snapshot.forEach { rule ->
                        array.put(org.json.JSONObject().apply {
                            put("id", rule.id)
                            put("domain", rule.domain)
                            put("packageName", rule.packageName)
                            put("category", rule.category)
                            put("type", rule.type)
                            put("startHour", rule.startHour)
                            put("endHour", rule.endHour)
                            put("activeDays", rule.activeDays)
                            put("dailyLimitMinutes", rule.dailyLimitMinutes)
                            put("isActive", rule.isActive)
                        })
                    }
                    requireNotNull(context.contentResolver.openOutputStream(uri))
                        .bufferedWriter().use { it.write(array.toString(2)) }
                    "Aturan tersimpan di dokumen pilihan Anda."
                }.getOrElse { "Ekspor gagal. Periksa lokasi penyimpanan." }
            }
        }
    }

    Scaffold(
        containerColor = ColorSurfaceBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Status Sistem & Offline",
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
                .testTag("system_state_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Offline Guarantee Card
                SereneCard(
                    backgroundColor = ColorPrimaryLight,
                    borderColor = ColorPrimary.copy(alpha = 0.25f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(ColorPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudOff,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "100% Offline by Design",
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = ColorPrimary
                                )
                                Text(
                                    text = "Privasi Terjamin Tanpa Pelacak",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ColorTextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "CalmFocus beroperasi secara mandiri di perangkatmu. Tidak ada telemetri, analitik eksternal, atau sinkronisasi database ke cloud.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ColorTextPrimary
                        )
                    }
                }
            }

            // System Services Health
            item {
                Text(
                    text = "Status Layanan & Komponen",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                    fontWeight = FontWeight.Bold,
                    color = ColorTextPrimary
                )
            }

            item {
                SereneCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ServiceStatusRow(
                            name = "CalmAccessibilityService",
                            desc = "Pendeteksian aplikasi dan URL browser",
                            isActive = permState.hasAccessibility
                        )
                        ServiceStatusRow(
                            name = "System Alert Overlay",
                            desc = "Layar jeda reflektif & mindful",
                            isActive = permState.hasOverlay
                        )
                        ServiceStatusRow(
                            name = "Package Usage Tracker",
                            desc = "Penghitung durasi pemakaian layar harian",
                            isActive = permState.hasUsageStats
                        )
                        ServiceStatusRow(
                            name = "Firebase Auth",
                            desc = "Sesi akun terverifikasi",
                            isActive = session.isLoggedIn
                        )
                        ServiceStatusRow(
                            name = "Room SQLite Database",
                            desc = "Penyimpanan lokal (${rules.size} aturan, ${logs.size} log)",
                            isActive = true
                        )
                    }
                }
            }

            // Database Details
            item {
                Text(
                    text = "Penyimpanan & Integritas Data",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                    fontWeight = FontWeight.Bold,
                    color = ColorTextPrimary
                )
            }

            item {
                SereneCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Storage, contentDescription = null, tint = ColorPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SQLite Room Database",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = ColorTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = context.getDatabasePath("calm_focus_local.db").path,
                            style = MaterialTheme.typography.labelSmall,
                            color = ColorTextTertiary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Data aturan tersimpan di perangkat",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ColorSuccessSage
                        )
                    }
                }
            }

            if (exportNotice.isNotEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ColorSuccessSageLight)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = exportNotice,
                            color = ColorSuccessSage,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.refreshPermissions()
                            exportNotice = if (viewModel.permissionsState.value.allGranted) "Semua izin proteksi aktif" else "Sebagian izin belum aktif"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Verifikasi Sistem")
                    }

                    OutlinedButton(
                        onClick = {
                            export.launch("calmfocus-rules.json")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ekspor JSON")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun ServiceStatusRow(
    name: String,
    desc: String,
    isActive: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = ColorTextPrimary
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.labelSmall,
                color = ColorTextSecondary
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (isActive) ColorSuccessSageLight else Color(0xFFFFEBEE))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (isActive) ColorSuccessSage else ColorAccentCoral,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isActive) "Aktif" else "Siap",
                    color = if (isActive) ColorSuccessSage else ColorAccentCoral,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
