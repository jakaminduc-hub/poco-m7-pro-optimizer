package com.beryltune.optimizer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object BerylColors {
    val Background = Color(0xFF0D0F14)
    val Surface = Color(0xFF151921)
    val SurfaceElevated = Color(0xFF1D222D)
    val Border = Color(0xFF283040)

    val PocoYellow = Color(0xFFFFD600)
    val PocoYellowDim = Color(0xFF332B00)
    val TextPrimary = Color(0xFFF3F4F6)
    val TextSecondary = Color(0xFF9CA3AF)
    val TextMuted = Color(0xFF6B7280)

    val Balanced = Color(0xFF38BDF8)
    val BalancedBg = Color(0xFF0C2433)

    val Gaming = Color(0xFFFF6B35)
    val GamingBg = Color(0xFF33180E)

    val PowerSaver = Color(0xFF22C55E)
    val PowerSaverBg = Color(0xFF0E2A1A)

    val Danger = Color(0xFFEF4444)
    val DangerBg = Color(0xFF2E1214)

    val Warning = Color(0xFFF59E0B)
    val WarningBg = Color(0xFF2E220A)
}

private val BerylDarkScheme = darkColorScheme(
    primary = BerylColors.PocoYellow,
    onPrimary = Color(0xFF111318),
    primaryContainer = BerylColors.PocoYellowDim,
    onPrimaryContainer = BerylColors.PocoYellow,
    secondary = BerylColors.Balanced,
    onSecondary = Color(0xFF041421),
    background = BerylColors.Background,
    onBackground = BerylColors.TextPrimary,
    surface = BerylColors.Surface,
    onSurface = BerylColors.TextPrimary,
    surfaceVariant = BerylColors.SurfaceElevated,
    onSurfaceVariant = BerylColors.TextSecondary,
    outline = BerylColors.Border,
    error = BerylColors.Danger,
    onError = Color.White
)

@Composable
fun BerylTuneTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BerylDarkScheme,
        content = content
    )
}
