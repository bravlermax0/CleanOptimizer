package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CyberCyan,
    secondary = TechMint,
    tertiary = EnergyOrange,
    background = SlateDark,
    surface = CardDark,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF1B1B1F),
    onSurface = Color(0xFF001D35),
    outline = SurfaceBorder
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF00ADB5),
    secondary = Color(0xFF393E46),
    tertiary = Color(0xFFEEEEEE),
    background = Color(0xFFF4F7F6),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF222831),
    onSurface = Color(0xFF222831)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force Dark mode as it fits the clean technical optimizer brand and saves battery
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
