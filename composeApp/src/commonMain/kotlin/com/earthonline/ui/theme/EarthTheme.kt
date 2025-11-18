package com.earthonline.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    secondary = Color(0xFF10B981),
    onSecondary = Color.Black,
    tertiary = Color(0xFFF97316),
    background = Color(0xFFF4F5F7),
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF93C5FD),
    onPrimary = Color(0xFF0F172A),
    secondary = Color(0xFF34D399),
    tertiary = Color(0xFFFFB86C),
    background = Color(0xFF0B1120),
    surface = Color(0xFF111827)
)

@Composable
fun EarthTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    SideEffect { /* placeholder for dynamic adjustments */ }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = MaterialTheme.typography,
        content = content
    )
}

