package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.ui.components.NumericKeypad
import com.example.ui.components.PinDotIndicator
import com.example.ui.components.SereneCard
import com.example.ui.theme.ColorBorderSubtle
import com.example.ui.theme.ColorDangerMuted
import com.example.ui.theme.ColorPrimary
import com.example.ui.theme.ColorPrimaryLight
import com.example.ui.theme.ColorSuccessSage
import com.example.ui.theme.ColorSurfaceBg
import com.example.ui.theme.ColorTextPrimary
import com.example.ui.theme.ColorTextSecondary
import com.example.ui.theme.ColorTextTertiary
import com.example.ui.viewmodel.CalmViewModel

@Composable
fun SetupPinScreen(
    viewModel: CalmViewModel,
    onPinSetupComplete: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) } // 1=Create PIN, 2=Confirm PIN
    var firstPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var biometricEnabled by remember { mutableStateOf(true) }

    val currentEnteredPin = if (step == 1) firstPin else confirmPin

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorSurfaceBg)
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .verticalScroll(rememberScrollState())
            .testTag("setup_pin_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(ColorPrimaryLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = ColorPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (step == 1) "Buat PIN Proteksi Blokir 6-Digit" else "Konfirmasi PIN Proteksi Blokir",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 24.sp),
                color = ColorTextPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (step == 1)
                    "PIN ini menjaga agar aturan blokir dan batas aplikasi tidak diubah secara impulsif."
                else
                    "Ketik ulang 6 digit PIN untuk memastikan tidak ada salah ketik.",
                style = MaterialTheme.typography.bodyMedium,
                color = ColorTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // PIN Dots
            PinDotIndicator(
                enteredCount = currentEnteredPin.length,
                modifier = Modifier.testTag("setup_pin_dots")
            )

            if (errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage,
                    color = ColorDangerMuted,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Numeric Keypad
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
                                onPinSetupComplete()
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
    }
}
