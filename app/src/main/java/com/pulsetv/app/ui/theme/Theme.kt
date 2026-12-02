package com.pulsetv.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Violet = Color(0xFF7C5CFF)
val Teal = Color(0xFF00D1B2)
val LiveRed = Color(0xFFFF3B5C)
val Bg = Color(0xFF0B0D12)
val Surface1 = Color(0xFF141821)
val Surface2 = Color(0xFF1D2230)

private val scheme = darkColorScheme(
    primary = Violet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2C2366),
    onPrimaryContainer = Color(0xFFE2DBFF),
    secondary = Teal,
    onSecondary = Color(0xFF00201A),
    background = Bg,
    onBackground = Color(0xFFE8EAF0),
    surface = Bg,
    onSurface = Color(0xFFE8EAF0),
    surfaceVariant = Surface2,
    onSurfaceVariant = Color(0xFF9BA3B4),
    surfaceContainer = Surface1,
    surfaceContainerHigh = Surface2,
    surfaceContainerLow = Surface1,
    surfaceContainerHighest = Color(0xFF252B3B),
    outline = Color(0xFF353C4E),
    outlineVariant = Color(0xFF252B3B),
    error = LiveRed,
)

private val typography = Typography().run {
    copy(
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.Bold),
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp),
    )
}

/** Deterministic gradient per string, used for category tiles and logo placeholders. */
fun gradientFor(key: String): Brush {
    val palettes = listOf(
        Color(0xFF7C5CFF) to Color(0xFF4A2FD1),
        Color(0xFF00D1B2) to Color(0xFF00897B),
        Color(0xFFFF6B6B) to Color(0xFFC2185B),
        Color(0xFFFFA94D) to Color(0xFFE8590C),
        Color(0xFF4DABF7) to Color(0xFF1864AB),
        Color(0xFFDA77F2) to Color(0xFF862E9C),
        Color(0xFF69DB7C) to Color(0xFF2B8A3E),
        Color(0xFFF783AC) to Color(0xFFA61E4D),
    )
    val (a, b) = palettes[Math.floorMod(key.hashCode(), palettes.size)]
    return Brush.linearGradient(listOf(a, b))
}

@Composable
fun PulseTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = typography, content = content)
}
