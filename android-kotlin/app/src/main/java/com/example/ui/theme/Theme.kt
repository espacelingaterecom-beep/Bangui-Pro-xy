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

private val BanguiLightColorScheme = lightColorScheme(
    primary = OubanguiBlue,
    onPrimary = Color.White,
    primaryContainer = OubanguiBlueSoft,
    onPrimaryContainer = OubanguiBlueDark,
    secondary = SavannaGreen,
    onSecondary = Color.White,
    secondaryContainer = SavannaGreenSoft,
    onSecondaryContainer = SavannaGreenDark,
    tertiary = LateriteRed,
    onTertiary = Color.White,
    tertiaryContainer = LateriteRedSoft,
    onTertiaryContainer = LateriteRedDark,
    background = LightBackground,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceLow,
    onSurfaceVariant = LightMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightSurfaceLow,
    surfaceContainer = Color(0xFFE9EEF9),
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = Color(0xFFDCE3F2),
    outline = LightOutline,
    outlineVariant = Color(0xFFE5EAF5),
    error = LateriteRed,
    onError = Color.White,
    errorContainer = LateriteRedSoft,
    onErrorContainer = LateriteRedDark,
)

private val BanguiDarkColorScheme = darkColorScheme(
    primary = OubanguiBlueLight,
    onPrimary = DarkOnPrimary,
    primaryContainer = OubanguiBlueContainerDark,
    onPrimaryContainer = OubanguiBlueSoft,
    secondary = SavannaGreenLight,
    onSecondary = Color(0xFF062806),
    secondaryContainer = SavannaGreenContainerDark,
    onSecondaryContainer = SavannaGreenSoft,
    tertiary = LateriteRedLight,
    onTertiary = Color(0xFF42000E),
    tertiaryContainer = LateriteRedContainerDark,
    onTertiaryContainer = Color(0xFFFFD9DF),
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkMuted,
    surfaceContainerLowest = Color(0xFF080D1D),
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = Color(0xFF23325C),
    outline = DarkOutline,
    outlineVariant = Color(0xFF1F2B4D),
    error = LateriteRedLight,
    onError = Color(0xFF42000E),
    errorContainer = LateriteRedContainerDark,
    onErrorContainer = Color(0xFFFFD9DF),
)

val BanguiShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BanguiProxyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) BanguiDarkColorScheme else BanguiLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BanguiTypography,
        shapes = BanguiShapes,
        content = content,
    )
}
