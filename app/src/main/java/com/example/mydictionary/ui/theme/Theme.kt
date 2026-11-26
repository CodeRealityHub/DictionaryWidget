package com.example.mydictionary.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Warm "paper" look, like a printed dictionary
private val LightColors = lightColorScheme(
    primary = Color(0xFF1F3A5F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6F5),
    onPrimaryContainer = Color(0xFF0B1B33),
    secondary = Color(0xFF8C2F39),
    onSecondary = Color.White,
    background = Color(0xFFFBF8F1),
    onBackground = Color(0xFF1C1B1A),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF1C1B1A),
    surfaceVariant = Color(0xFFF0EADD),
    onSurfaceVariant = Color(0xFF5B5547),
    outline = Color(0xFFB9AF98),
    outlineVariant = Color(0xFFE0D9C7)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9DB8E0),
    onPrimary = Color(0xFF0B1B33),
    primaryContainer = Color(0xFF2A4670),
    onPrimaryContainer = Color(0xFFDCE6F5),
    secondary = Color(0xFFE8A0A6),
    onSecondary = Color(0xFF3B0D12),
    background = Color(0xFF15171B),
    onBackground = Color(0xFFE8E4DA),
    surface = Color(0xFF1C1F24),
    onSurface = Color(0xFFE8E4DA),
    surfaceVariant = Color(0xFF262A31),
    onSurfaceVariant = Color(0xFFB7B2A4),
    outline = Color(0xFF6E6A5E),
    outlineVariant = Color(0xFF34373E)
)

@Composable
fun MyDictionaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
