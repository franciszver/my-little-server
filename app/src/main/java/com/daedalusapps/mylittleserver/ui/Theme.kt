package com.daedalusapps.mylittleserver.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.daedalusapps.mylittleserver.sim.GameMode
import kotlinx.serialization.Serializable

@Serializable
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

fun resolveIsDark(mode: GameMode, themeMode: ThemeMode, systemDark: Boolean): Boolean = when (themeMode) {
    ThemeMode.SYSTEM -> if (mode == GameMode.HARDCORE) true else systemDark
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Immutable
data class RackPalette(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val accent: Color,
    val healthy: Color,
    val warning: Color,
    val critical: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val blush: Color,
    val isDark: Boolean,
)

private val CozyPalette = RackPalette(
    background = Color(0xFFFDF8F0),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF5EDE0),
    border = Color(0xFFEAE0D0),
    accent = Color(0xFF4CAF82),
    healthy = Color(0xFF4CAF82),
    warning = Color(0xFFF59E0B),
    critical = Color(0xFFF06272),
    textPrimary = Color(0xFF3E342D),
    textSecondary = Color(0xFF7D6E63),
    blush = Color(0xFFF472B6),
    isDark = false,
)

private val CozyDarkPalette = RackPalette(
    background = Color(0xFF1A1614),
    surface = Color(0xFF241F1C),
    surfaceElevated = Color(0xFF2E2824),
    border = Color(0xFF3F3731),
    accent = Color(0xFF4CAF82),
    healthy = Color(0xFF4CAF82),
    warning = Color(0xFFF59E0B),
    critical = Color(0xFFF06272),
    textPrimary = Color(0xFFF5EFE6),
    textSecondary = Color(0xFFB5A89B),
    blush = Color(0xFFF472B6),
    isDark = true,
)

private val HardcorePalette = RackPalette(
    background = Color(0xFF0B1014),
    surface = Color(0xFF141D24),
    surfaceElevated = Color(0xFF1C2730),
    border = Color(0xFF263542),
    accent = Color(0xFF22C55E),
    healthy = Color(0xFF22C55E),
    warning = Color(0xFFF59E0B),
    critical = Color(0xFFEF4444),
    textPrimary = Color(0xFFE2E8F0),
    textSecondary = Color(0xFF94A3B8),
    blush = Color(0xFFF472B6),
    isDark = true,
)

val LocalRackPalette = staticCompositionLocalOf { CozyPalette }

@Composable
fun MyLittleServerTheme(
    mode: GameMode = GameMode.COZY,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val isDark = resolveIsDark(mode, themeMode, isSystemInDarkTheme())
    val palette = when {
        mode == GameMode.HARDCORE && isDark -> HardcorePalette
        isDark -> CozyDarkPalette
        else -> CozyPalette
    }
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = Color(0xFF05130A),
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            error = palette.critical,
            outline = palette.border,
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            error = palette.critical,
            outline = palette.border,
        )
    }

    CompositionLocalProvider(LocalRackPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
        )
    }
}
