package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = ColorSuccessSage,
    onPrimary = ColorPrimaryDark,
    primaryContainer = ColorPrimaryDark,
    onPrimaryContainer = ColorPrimaryLight,
    secondary = ColorAccentCoral,
    onSecondary = ColorDarkSurfaceBg,
    secondaryContainer = ColorDarkSurfaceContainer,
    onSecondaryContainer = ColorAccentCoralSubtle,
    tertiary = ColorSuccessSage,
    background = ColorDarkSurfaceBg,
    onBackground = ColorDarkTextPrimary,
    surface = ColorDarkSurfaceCard,
    onSurface = ColorDarkTextPrimary,
    surfaceVariant = ColorDarkSurfaceContainer,
    onSurfaceVariant = ColorDarkTextSecondary,
    outline = ColorDarkBorderSubtle
)

private val LightColorScheme = lightColorScheme(
    primary = ColorPrimary,
    onPrimary = ColorSurfaceCard,
    primaryContainer = ColorPrimaryLight,
    onPrimaryContainer = ColorPrimaryDark,
    secondary = ColorAccentCoral,
    onSecondary = ColorSurfaceCard,
    secondaryContainer = ColorAccentCoralSubtle,
    onSecondaryContainer = ColorPrimaryDark,
    tertiary = ColorSuccessSage,
    onTertiary = ColorSurfaceCard,
    tertiaryContainer = ColorSuccessSageLight,
    onTertiaryContainer = ColorPrimaryDark,
    background = ColorSurfaceBg,
    onBackground = ColorTextPrimary,
    surface = ColorSurfaceCard,
    onSurface = ColorTextPrimary,
    surfaceVariant = ColorSurfaceContainer,
    onSurfaceVariant = ColorTextSecondary,
    outline = ColorBorderSubtle,
    error = ColorDangerMuted
)

@Composable
fun CalmFocusTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Backward compatibility alias
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) = CalmFocusTheme(darkTheme = darkTheme, content = content)

