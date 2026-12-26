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

private val LightColorScheme = lightColorScheme(
    primary = Navy900,
    onPrimary = Color.White,
    primaryContainer = Navy50,
    onPrimaryContainer = Navy900,
    secondary = Gold500,
    onSecondary = Navy950,
    secondaryContainer = Gold100,
    onSecondaryContainer = Gold700,
    tertiary = Navy600,
    onTertiary = Color.White,
    tertiaryContainer = InfoBlueBg,
    onTertiaryContainer = InfoBlue,
    background = IvoryBg,
    onBackground = InkDark,
    surface = SurfaceWhite,
    onSurface = InkDark,
    surfaceVariant = Navy50,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = Color(0xFFFBFBFD),
    surfaceContainer = Color(0xFFF2F5FA),
    surfaceContainerHigh = Color(0xFFEAEEF5),
    surfaceContainerHighest = Color(0xFFE2E8F0),
    outline = SlateBorderStrong,
    outlineVariant = SlateBorder,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRedBg,
    onErrorContainer = ErrorRed
)

private val DarkColorScheme = darkColorScheme(
    primary = Gold400,
    onPrimary = Navy950,
    primaryContainer = Navy800,
    onPrimaryContainer = Gold200,
    secondary = Gold500,
    onSecondary = Navy950,
    secondaryContainer = Color(0xFF3B2F0E),
    onSecondaryContainer = Gold200,
    tertiary = Navy200,
    onTertiary = Navy950,
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkTextMuted,
    surfaceContainerLowest = DarkBg,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceHigh,
    surfaceContainerHigh = Color(0xFF1A3256),
    surfaceContainerHighest = Color(0xFF223E68),
    outline = DarkOutline,
    outlineVariant = Color(0xFF1A2F4E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

val GlobalPathShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun GlobalPathTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GlobalPathTypography,
        shapes = GlobalPathShapes,
        content = content
    )
}
