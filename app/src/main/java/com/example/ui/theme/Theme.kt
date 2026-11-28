package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SignalDarkColorScheme = darkColorScheme(
    primary = SignalOrange,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = SignalOrangeContainer,
    onPrimaryContainer = SignalOrangeLight,
    secondary = SignalOrangeLight,
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF2A1C14),
    onSecondaryContainer = SignalOrangeLight,
    tertiary = AccentProduct,
    onTertiary = Color(0xFF000000),
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassBorderSubtle,
    error = AccentBreaking,
    onError = Color.White
)

@Composable
fun SignalBriefTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SignalDarkColorScheme,
        typography = Typography,
        content = content
    )
}
