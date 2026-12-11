package com.mainpintar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2E7D32),      // Green
    primaryContainer = Color(0xFFC8E6C9),
    secondary = Color(0xFF1565C0),    // Blue
    secondaryContainer = Color(0xFFBBDEFB),
    tertiary = Color(0xFFE65100),     // Orange
    tertiaryContainer = Color(0xFFFFE0B2),
    surface = Color(0xFFFFFFFF),
    background = Color(0xFFF5F5F5),
    onPrimary = Color.White,
    onPrimaryContainer = Color(0xFF1B5E20),
    onSecondary = Color.White,
    onSecondaryContainer = Color(0xFF0D47A1),
    onTertiary = Color.White,
    onTertiaryContainer = Color(0xFFBF360C),
    error = Color(0xFFC62828),
    errorContainer = Color(0xFFFFCDD2),
    onError = Color.White,
    onErrorContainer = Color(0xFFB71C1C),
    outline = Color(0xFF757575),
    outlineVariant = Color(0xFFBDBDBD)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF81C784),
    primaryContainer = Color(0xFF1B5E20),
    secondary = Color(0xFF64B5F6),
    secondaryContainer = Color(0xFF0D47A1),
    tertiary = Color(0xFFFFB74D),
    tertiaryContainer = Color(0xFFBF360C),
    surface = Color(0xFF1E1E1E),
    background = Color(0xFF121212),
    onPrimary = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFC8E6C9),
    onSecondary = Color(0xFF0D47A1),
    onSecondaryContainer = Color(0xFFBBDEFB),
    onTertiary = Color(0xFFBF360C),
    onTertiaryContainer = Color(0xFFFFE0B2),
    error = Color(0xFFEF5350),
    errorContainer = Color(0xFFB71C1C),
    onError = Color(0xFF121212),
    onErrorContainer = Color(0xFFFFCDD2),
    outline = Color(0xFF9E9E9E),
    outlineVariant = Color(0xFF424242)
)

@Composable
fun EarnedTheme(
    darkTheme: Boolean = androidx.compose.material3.isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}

object Typography {
    val displayLarge = androidx.compose.material3.TypographyDefaults.displayLarge
    val displayMedium = androidx.compose.material3.TypographyDefaults.displayMedium
    val displaySmall = androidx.compose.material3.TypographyDefaults.displaySmall
    val headlineLarge = androidx.compose.material3.TypographyDefaults.headlineLarge
    val headlineMedium = androidx.compose.material3.TypographyDefaults.headlineMedium
    val headlineSmall = androidx.compose.material3.TypographyDefaults.headlineSmall
    val titleLarge = androidx.compose.material3.TypographyDefaults.titleLarge
    val titleMedium = androidx.compose.material3.TypographyDefaults.titleMedium
    val titleSmall = androidx.compose.material3.TypographyDefaults.titleSmall
    val bodyLarge = androidx.compose.material3.TypographyDefaults.bodyLarge
    val bodyMedium = androidx.compose.material3.TypographyDefaults.bodyMedium
    val bodySmall = androidx.compose.material3.TypographyDefaults.bodySmall
    val labelLarge = androidx.compose.material3.TypographyDefaults.labelLarge
    val labelMedium = androidx.compose.material3.TypographyDefaults.labelMedium
    val labelSmall = androidx.compose.material3.TypographyDefaults.labelSmall
}

object Shapes {
    val extraSmall = androidx.compose.material3.Shapes.default.extraSmall
    val small = androidx.compose.material3.Shapes.default.small
    val medium = androidx.compose.material3.Shapes.default.medium
    val large = androidx.compose.material3.Shapes.default.large
    val extraLarge = androidx.compose.material3.Shapes.default.extraLarge
}

