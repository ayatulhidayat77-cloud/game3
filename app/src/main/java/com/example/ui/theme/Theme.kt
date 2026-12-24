package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = BrandIndigo,
    onPrimary = Color.White,
    primaryContainer = BrandIndigoSoft,
    onPrimaryContainer = BrandIndigoDark,
    secondary = PlayfulPink,
    onSecondary = Color.White,
    secondaryContainer = PlayfulPinkSoft,
    onSecondaryContainer = PlayfulPinkDark,
    tertiary = SunnyAmber,
    onTertiary = InkPrimary,
    tertiaryContainer = SunnyAmberLight,
    onTertiaryContainer = SunnyAmberDark,
    background = CanvasLight,
    onBackground = InkPrimary,
    surface = CardLight,
    onSurface = InkPrimary,
    surfaceVariant = CardMutedLight,
    onSurfaceVariant = InkSecondary,
    outline = OutlineLight,
    error = ErrorCoral,
    onError = Color.White,
    errorContainer = ErrorSoft,
    onErrorContainer = Color(0xFF991B1B)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFFF472B6),
    onSecondary = Color(0xFF500724),
    secondaryContainer = Color(0xFF831843),
    onSecondaryContainer = Color(0xFFFCE7F3),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = CanvasDark,
    onBackground = InkDarkPrimary,
    surface = CardDark,
    onSurface = InkDarkPrimary,
    surfaceVariant = CardElevatedDark,
    onSurfaceVariant = InkDarkSecondary,
    outline = OutlineDark,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val PlayfulShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AliDilaSyifaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = PlayfulShapes,
        content = content
    )
}
