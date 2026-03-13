package com.inventario.religioso.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Pastel purple palette
val PurpleLight = Color(0xFF9370DB)
val PurpleMedium = Color(0xFF7B5CB8)
val PurpleDark = Color(0xFF5C3D99)
val LavenderLight = Color(0xFFE8DEFF)
val LavenderSurface = Color(0xFFF5F0FF)
val RoseAccent = Color(0xFFE8A0BF)
val GreenSuccess = Color(0xFF81C784)
val OrangeWarning = Color(0xFFFFB74D)
val RedAlert = Color(0xFFE57373)
val TextPrimary = Color(0xFF2D1B69)
val TextSecondary = Color(0xFF6B5B9E)
val CardBackground = Color(0xFFFAF8FF)
val DividerColor = Color(0xFFEAE0FF)

private val LightColorScheme = lightColorScheme(
    primary = PurpleMedium,
    onPrimary = Color.White,
    primaryContainer = LavenderLight,
    onPrimaryContainer = PurpleDark,
    secondary = RoseAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE4F0),
    onSecondaryContainer = Color(0xFF8B4060),
    tertiary = GreenSuccess,
    background = Color(0xFFFBF8FF),
    surface = CardBackground,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = LavenderSurface,
    outline = Color(0xFFCCC0E8)
)

@Composable
fun InventarioReligiosoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Force light theme for consistent pastel look
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = AppTypography,
        content = content
    )
}
