package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = IeltsDarkPrimary,
    secondary = IeltsDarkSecondary,
    background = IeltsDarkBackground,
    surface = IeltsDarkSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = IeltsDarkTextPrimary,
    onSurface = IeltsDarkTextPrimary,
    primaryContainer = Color(0xFF1E1B4B),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondaryContainer = Color(0xFF312E81),
    onSecondaryContainer = Color(0xFFE0E7FF),
    error = IeltsDanger
)

private val LightColorScheme = lightColorScheme(
    primary = IeltsPrimary,
    secondary = IeltsSecondary,
    background = IeltsBackground,
    surface = IeltsSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = IeltsTextPrimary,
    onSurface = IeltsTextPrimary,
    primaryContainer = Color(0xFFEFF6FF),
    onPrimaryContainer = Color(0xFF1E40AF),
    secondaryContainer = Color(0xFFEEF2FF),
    onSecondaryContainer = Color(0xFF3730A3),
    error = IeltsDanger
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
