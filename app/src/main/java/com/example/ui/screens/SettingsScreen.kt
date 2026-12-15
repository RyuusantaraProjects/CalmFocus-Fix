package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.service.NotificationHelper
import com.example.service.PermissionUtils
import com.example.ui.components.SereneCard
import com.example.ui.theme.ColorAccentCoral
import com.example.ui.theme.ColorDangerMuted
import com.example.ui.theme.ColorPrimary
import com.example.ui.theme.ColorPrimaryLight
import com.example.ui.theme.ColorSuccessSage
import com.example.ui.theme.ColorSuccessSageLight
import com.example.ui.theme.ColorSurfaceBg
import com.example.ui.theme.ColorTextPrimary
import com.example.ui.theme.ColorTextSecondary
import com.example.ui.theme.ColorTextTertiary
import com.example.ui.viewmodel.CalmViewModel

@Composable
fun SettingsScreen(
    viewModel: CalmViewModel,
    onNavigateToSystemState: () -> Unit,
    onNavigateToSetupPin: () -> Unit,
    onResetCompleted: () -> Unit,
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val firebaseSession by viewModel.firebaseSession.collectAsState()
    val isGuestMode by viewModel.isGuestMode.collectAsState()

    val isGuest = isGuestMode || !firebaseSession.isLoggedIn || !settings.isRegistered
    val guard = rememberPinGuard(viewModel)
    var showPartner by remember { mutableStateOf(false) }
    if (showPartner) {
        var name by remember { mutableStateOf(settings.partnerName) }
        var email by remember { mutableStateOf(settings.partnerEmail) }
        AlertDialog(
            onDismissRequest = { showPartner = false },
            title = { Text("Mitra Akuntabilitas") },
            text = {
                Column {
                    androidx.compose.material3.OutlinedTextField(name, { name = it }, label = { Text("Nama") })
                    androidx.compose.material3.OutlinedTextField(email, { email = it }, label = { Text("Email") })
                }
            },
            confirmButton = {
                TextButton(enabled = email.isBlank() || android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches(),
                    onClick = {
                        viewModel.updatePartner(name.trim(), email.trim())
                        showPartner = false
                    }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showPartner = false }) { Text("Batal") } }
        )
    }

    var showResetDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showNotificationRationaleDialog by remember { mutableStateOf(false) }
    var pendingNotificationType by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val type = pendingNotificationType
        if (isGranted && type != null) {
            viewModel.toggleNotification(type, true)
            when (type) {
                "weekly" -> NotificationHelper.sendNotification(
                    context,
                    101,
                    "🌱 Laporan Digital Wellbeing Aktif",
                    "CalmFocus akan mengirimkan rangkuman mindful dan tren fokus setiap Minggu sore."
                )
                "limit" -> NotificationHelper.sendNotification(
                    context,
                    102,
                    "🛡️ Peringatan Kuota Siaga",
                    "Notifikasi halus akan muncul 5 menit sebelum batas harian aplikasi tercapai."
                )
                "pause" -> NotificationHelper.sendNotification(
                    context,
                    103,
                    "🌿 Pengingat Jeda Napas Mindful Aktif",
                    "Ajakan relaksasi 1 menit siap mendampingi fokus Anda secara berkala."
                )
            }
        }
        pendingNotificationType = null
    }

    fun handleNotificationToggle(type: String, enabled: Boolean) {
        if (!enabled) {
            viewModel.toggleNotification(type, false)
            return
        }

        val hasPermission = PermissionUtils.hasNotificationPermission(context)
        if (!hasPermission) {
            pendingNotificationType = type
            showNotificationRationaleDialog = true
            return
        }

        viewModel.toggleNotification(type, true)
        when (type) {
            "weekly" -> NotificationHelper.sendNotification(
                context,
                101,
                "🌱 Laporan Digital Wellbeing Aktif",
                "CalmFocus akan mengirimkan rangkuman mindful dan tren fokus setiap Minggu sore."
            )
            "limit" -> NotificationHelper.sendNotification(
                context,
                102,
                "🛡️ Peringatan Kuota Siaga",
                "Notifikasi halus akan muncul 5 menit sebelum batas harian aplikasi tercapai."
            )
            "pause" -> NotificationHelper.sendNotification(
                context,
                103,
                "🌿 Pengingat Jeda Napas Mindful Aktif",
                "Ajakan relaksasi 1 menit siap mendampingi fokus Anda secara berkala."
            )
        }
    }

    // Dialog Izin Notifikasi Pertama Kali
    if (showNotificationRationaleDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationRationaleDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = ColorPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Izinkan Notifikasi CalmFocus",
                        fontWeight = FontWeight.Bold,
                        color = ColorTextPrimary
                    )
                }
            },
            text = {
                Text(
                    "CalmFocus memerlukan izin notifikasi agar dapat memberikan pengingat jeda bernapas mindful, laporan wellbeing mingguan, dan peringatan sebelum kuota waktu habis.",
                    color = ColorTextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNotificationRationaleDialog = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            context.startActivity(android.content.Intent(
                                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                android.net.Uri.parse("package:" + context.packageName)
                            ))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary)
                ) {
                    Text("Izinkan Notifikasi", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNotificationRationaleDialog = false }) {
                    Text("Nanti Saja", color = ColorTextPrimary)
                }
            }
        )
    }

    // Dialog Konfirmasi Logout Akun
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    "Keluar dari Akun Firebase?",
                    fontWeight = FontWeight.Bold,
                    color = ColorTextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Sesi akun Anda di Firebase akan ditutup.",
                        color = ColorTextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ColorPrimaryLight)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "🔒 Semua aturan pemblokiran situs dan batas waktu aplikasi tetap aman tersimpan di HP ini.",
                            style = MaterialTheme.typography.labelSmall,
                            color = ColorPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logoutFirebase {
                            onLogout()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorAccentCoral),
                    modifier = Modifier.testTag("confirm_logout_button")
                ) {
                    Text("Ya, Keluar Akun", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = ColorTextPrimary)
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(
                    "Reset Semua Data & Aturan?",
                    fontWeight = FontWeight.Bold,
                    color = ColorDangerMuted
                )
            },
            text = {
                Text(
                    "Aturan, log, PIN dan pengaturan lokal akan dihapus. Statistik penggunaan Android dan akun Firebase tetap ada.",
                    color = ColorTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetAllData(onResetCompleted)
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorDangerMuted)
                ) {
                    Text("Hapus Semuanya", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Batal", color = ColorTextPrimary)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorSurfaceBg)
            .padding(horizontal = 18.dp)
            .testTag("settings_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Pengaturan & Akun",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 24.sp),
                color = ColorTextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Kelola privasi, keamanan PIN, dan preferensi mindful",
                style = MaterialTheme.typography.bodyMedium,
                color = ColorTextSecondary
            )
        }

        // Profile Card
        item {
            SereneCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(ColorPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isGuest) "T" else settings.userFullName.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString(""),
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isGuest) "Tamu" else settings.userFullName,
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                                fontWeight = FontWeight.Bold,
                                color = ColorTextPrimary
                            )
                            Text(
                                text = if (isGuest) "tamu@calmfocus.local" else (firebaseSession.email ?: settings.userEmail),
                                style = MaterialTheme.typography.labelSmall,
                                color = ColorTextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isGuest) ColorPrimaryLight else ColorSuccessSageLight)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isGuest) "🌿 Mode Tamu (Offline Lokal)" else "🔥 Firebase Auth Aktif",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = if (isGuest) ColorPrimary else ColorSuccessSage,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Tombol Aksi Akun: Login/Daftar jika mode tamu, Log Out jika sudah login
                    if (isGuest) {
                        Button(
                            onClick = {
                                onLogout()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("button_login_register_settings"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ColorPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Login,
                                contentDescription = "Login / Daftar",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Login / Daftar Akun",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = { showLogoutDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("button_logout_settings"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = ColorAccentCoral
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Keluar Akun",
                                tint = ColorAccentCoral,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Keluar dari Akun Firebase (Log Out)",
                                fontWeight = FontWeight.SemiBold,
                                color = ColorAccentCoral
                            )
                        }
                    }
                }
            }
        }

        // Keamanan & PIN
        item {
            Text(
                text = "Keamanan & PIN Blokir",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                fontWeight = FontWeight.Bold,
                color = ColorTextPrimary
            )
        }

        item {
            SereneCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    SettingItemClickable(
                        icon = Icons.Default.Lock,
                        title = "Ubah PIN Proteksi Blokir 6-Digit",
                        subtitle = "PIN untuk mengunci perubahan aturan di halaman Blokir",
                        onClick = { guard(onNavigateToSetupPin) }
                    )

                    SettingItemClickable(
                        icon = Icons.Default.People,
                        title = "Mitra Akuntabilitas",
                        subtitle = settings.partnerEmail.ifBlank { "Belum diatur" },
                        onClick = { showPartner = true }
                    )
                }
            }
        }

        // Notifikasi & Pengingat
        item {
            Text(
                text = "Notifikasi & Pengingat",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                fontWeight = FontWeight.Bold,
                color = ColorTextPrimary
            )
        }

        item {
            SereneCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    SettingItemSwitch(
                        icon = Icons.Default.Notifications,
                        title = "Laporan Mingguan Digital Wellbeing",
                        subtitle = "Rangkuman tren fokus setiap Minggu sore",
                        checked = settings.weeklyReportsNotification,
                        onCheckedChange = { handleNotificationToggle("weekly", it) }
                    )

                    SettingItemSwitch(
                        icon = Icons.Default.Shield,
                        title = "Peringatan 5 Menit Terakhir",
                        subtitle = "Notifikasi halus sebelum batas harian tercapai",
                        checked = settings.limitWarningNotification,
                        onCheckedChange = { handleNotificationToggle("limit", it) }
                    )

                    SettingItemSwitch(
                        icon = Icons.Default.Spa,
                        title = "Pengingat Jeda Napas Mindful",
                        subtitle = "Ajakan lembut meregangkan mata setiap 2 jam",
                        checked = settings.mindfulPauseNotification,
                        onCheckedChange = { handleNotificationToggle("pause", it) }
                    )
                }
            }
        }

        // Sistem & Privasi Lokal
        item {
            Text(
                text = "Privasi & Sistem Mandiri",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                fontWeight = FontWeight.Bold,
                color = ColorTextPrimary
            )
        }

        item {
            SereneCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    SettingItemClickable(
                        icon = Icons.Default.CloudDone,
                        title = "Penyimpanan 100% Lokal & Offline",
                        subtitle = "Tidak ada pelacak atau sinkronisasi cloud",
                        onClick = onNavigateToSystemState
                    )
                }
            }
        }

        // Danger Zone
        item {
            OutlinedButton(
                onClick = { guard { showResetDialog = true } },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_reset_all_data"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorDangerMuted),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = androidx.compose.ui.graphics.SolidColor(ColorDangerMuted)
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null, tint = ColorDangerMuted)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Hapus Semua Data & Aturan", color = ColorDangerMuted, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SettingItemClickable(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                    .background(ColorPrimaryLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = ColorPrimary, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = ColorTextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = ColorTextSecondary)
            }
        }
        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = ColorTextTertiary)
    }
}

@Composable
fun SettingItemSwitch(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                    .background(ColorPrimaryLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = ColorPrimary, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = ColorTextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = ColorTextSecondary)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ColorPrimary
            )
        )
    }
}
