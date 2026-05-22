package com.antigravity.os.remote.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import com.google.accompanist.systemuicontroller.rememberSystemUiController

/**
 * Anti-Gravity OS Material 3 Dark Color Scheme
 * Cyberpunk holographic glassmorphism aesthetic
 */
private val CyberDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = BlackVoid,
    primaryContainer = NeonCyanDim,
    onPrimaryContainer = NeonCyanBright,

    secondary = ElectricBlue,
    onSecondary = BlackVoid,
    secondaryContainer = ElectricBlueDim,
    onSecondaryContainer = ElectricBlueBright,

    tertiary = PurpleGlow,
    onTertiary = BlackVoid,
    tertiaryContainer = PurpleGlowDim,
    onTertiaryContainer = PurpleGlowNeon,

    error = AccentRedAlert,
    onError = BlackVoid,
    errorContainer = AccentRedAlert.copy(alpha = 0.2f),
    onErrorContainer = AccentRedAlert,

    background = BlackVoid,
    onBackground = TextPrimary,
    surface = BlackSurface,
    onSurface = TextPrimary,
    surfaceVariant = GlassSurface,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassBorderActive,
    inverseSurface = TextPrimary,
    inverseOnSurface = BlackVoid,
    inversePrimary = NeonCyan,
    scrim = BlackVoid.copy(alpha = 0.6f),
)

@Composable
fun AntiGravityOSTheme(
    content: @Composable () -> Unit
) {
    val systemUiController = rememberSystemUiController()
    val useDarkIcons = !isSystemInDarkTheme()

    SideEffect {
        // Set system bar colors to match our cyberpunk aesthetic
        systemUiController.setSystemBarsColor(
            color = Color.Transparent,
            darkIcons = useDarkIcons
        )
        systemUiController.setNavigationBarColor(
            color = BlackVoid.copy(alpha = 0.8f)
        )
    }

    MaterialTheme(
        colorScheme = CyberDarkColorScheme,
        typography = CyberTypography,
        content = content
    )
}