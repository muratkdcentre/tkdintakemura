package com.wiracaks.tkdintake.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SportBg = Color(0xFF0D1117)
val SportSurface = Color(0xFF161B22)
val SportSurfaceVariant = Color(0xFF1F2937)
val SportBorder = Color(0xFF2D3748)

val SportCyan = Color(0xFF00E5FF)
val SportEmerald = Color(0xFF00E676)
val SportAmber = Color(0xFFFFB300)
val SportRed = Color(0xFFFF5252)
val SportPurple = Color(0xFFB388FF)
val SportBlue = Color(0xFF40C4FF)

val TextPrimary = Color(0xFFF3F4F6)
val TextSecondary = Color(0xFF9CA3AF)
val TextMuted = Color(0xFF6B7280)

private val SportDarkScheme = darkColorScheme(
    primary = SportCyan,
    onPrimary = Color(0xFF061317),
    secondary = SportEmerald,
    onSecondary = Color(0xFF041A0F),
    tertiary = SportAmber,
    onTertiary = Color(0xFF1F1600),
    background = SportBg,
    onBackground = TextPrimary,
    surface = SportSurface,
    onSurface = TextPrimary,
    surfaceVariant = SportSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    error = SportRed,
    onError = Color(0xFF2B0000),
    outline = SportBorder
)

@Composable
fun TkdIntakeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SportDarkScheme,
        content = content
    )
}
