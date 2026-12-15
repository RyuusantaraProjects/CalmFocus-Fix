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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Security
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.theme.ColorSurfaceContainer
import com.example.ui.theme.ColorTextPrimary
import com.example.ui.theme.ColorTextSecondary
import com.example.ui.theme.ColorTextTertiary
import com.example.ui.theme.ColorWarningAmber
import com.example.ui.viewmodel.CalmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyBypassScreen(
    viewModel: CalmViewModel,
    onBack: () -> Unit,
    onBypassApproved: (Int) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val secondsLeft by viewModel.bypassSecondsLeft.collectAsState()

    var selectedReason by remember { mutableStateOf("Kebutuhan Pekerjaan / Bisnis Mendesak") }
    var selectedDuration by remember { mutableStateOf("15 Menit") }

    fun cancel() {
        viewModel.cancelEmergencyBypass()
        onBack()
    }
    androidx.activity.compose.BackHandler { cancel() }
    LaunchedEffect(Unit) {
        viewModel.startBypassCountdown()
    }

    val minutes = secondsLeft / 60
    val seconds = secondsLeft % 60
    val formattedCountdown = String.format("%02d:%02d", minutes, seconds)

    val reasons = listOf(
        "Kebutuhan Pekerjaan / Bisnis Mendesak",
        "Komunikasi Penting Keluarga",
        "Riset Belajar / Perkuliahan",
        "Lainnya"
    )

    val durations = listOf("15 Menit", "30 Menit", "1 Jam")

    Scaffold(
        containerColor = ColorSurfaceBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Akses Darurat (Bypass)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ColorTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { cancel() }) {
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .testTag("emergency_bypass_screen"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Cooling Period Card
                SereneCard(
                    backgroundColor = Color(0xFFFFF9F5),
                    borderColor = ColorAccentCoral.copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ColorAccentCoralSubtle),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.HourglassTop,
                                contentDescription = null,
                                tint = ColorAccentCoral,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Masa Pendingin Mindful (15 Menit)",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = ColorTextPrimary
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = formattedCountdown,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            ),
                            color = ColorAccentCoral
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Jeda ini dirancang untuk mencegah keputusan impulsif dan memberi ruang jeda pada dorongan alam bawah sadar.",
                            style = MaterialTheme.typography.labelSmall,
                            color = ColorTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Reason Selection
                Text(
                    text = "Alasan Membutuhkan Akses",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = ColorTextPrimary,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    reasons.forEach { reason ->
                        val isSelected = selectedReason == reason
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) ColorPrimaryLight else ColorSurfaceContainer)
                                .border(
                                    1.dp,
                                    if (isSelected) ColorPrimary else ColorBorderSubtle,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedReason = reason }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, if (isSelected) ColorPrimary else ColorTextTertiary, CircleShape)
                                    .background(if (isSelected) ColorPrimary else Color.Transparent)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = reason,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) ColorPrimary else ColorTextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Duration Picker
                Text(
                    text = "Durasi Akses Sementara",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = ColorTextPrimary,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    durations.forEach { duration ->
                        val isSelected = selectedDuration == duration
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) ColorPrimary else ColorSurfaceContainer)
                                .clickable { selectedDuration = duration }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = duration,
                                color = if (isSelected) Color.White else ColorTextSecondary,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Partner Accountability Notice
                SereneCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ColorSuccessSageLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.People,
                                contentDescription = null,
                                tint = ColorSuccessSage,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Mitra Akuntabilitas: ${settings.partnerName}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = ColorTextPrimary
                            )
                            Text(
                                text = if (settings.partnerEmail.isBlank()) "Mitra belum diatur." else "Konfirmasikan pengiriman di aplikasi email.",
                                style = MaterialTheme.typography.labelSmall,
                                color = ColorTextSecondary
                            )
                        }
                    }
                }
            }

            // Bottom Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp)
            ) {
                Button(
                    enabled = secondsLeft == 0,
                    onClick = {
                        if (settings.partnerEmail.isNotBlank()) {
                            val mail = android.content.Intent(android.content.Intent.ACTION_SENDTO,
                                android.net.Uri.fromParts("mailto", settings.partnerEmail, null)).apply {
                                putExtra(android.content.Intent.EXTRA_SUBJECT, "Akses darurat CalmFocus")
                                putExtra(android.content.Intent.EXTRA_TEXT, "$selectedReason • $selectedDuration")
                            }
                            try {
                                context.startActivity(mail)
                            } catch (_: android.content.ActivityNotFoundException) {
                                android.widget.Toast.makeText(context, "Aplikasi email tidak ditemukan.", android.widget.Toast.LENGTH_LONG).show()
                            }
                        }
                        onBypassApproved(when (selectedDuration) {
                        "1 Jam" -> 60
                        "30 Menit" -> 30
                        else -> 15
                    }) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_bypass_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        "Konfirmasi & Buka Akses Sementara",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        viewModel.cancelEmergencyBypass()
                        onBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("cancel_bypass_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorSuccessSage),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ColorSuccessSage)
                    )
                ) {
                    Text(
                        "Batalkan Permintaan (Saya Memilih Fokus 🌿)",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
