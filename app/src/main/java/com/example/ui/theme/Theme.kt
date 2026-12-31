package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val AcademyLightColorScheme = lightColorScheme(
    primary = Sapphire800,
    onPrimary = Color.White,
    primaryContainer = Sapphire100,
    onPrimaryContainer = Sapphire900,
    secondary = Teal600,
    onSecondary = Color.White,
    secondaryContainer = Teal100,
    onSecondaryContainer = Teal700,
    tertiary = Amber600,
    onTertiary = Color.White,
    tertiaryContainer = Amber100,
    onTertiaryContainer = Amber700,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightSurfaceVariant,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorCrimsonSoft,
    onErrorContainer = ErrorCrimson
)

private val AcademyDarkColorScheme = darkColorScheme(
    primary = EmeraldGlow,
    onPrimary = EmeraldDeep,
    primaryContainer = Color(0xFF22355C),
    onPrimaryContainer = Sapphire50,
    secondary = Teal500,
    onSecondary = Color(0xFF29180B),
    secondaryContainer = Color(0xFF3E2A1B),
    onSecondaryContainer = Teal100,
    tertiary = Amber500,
    onTertiary = Color(0xFF2B1E05),
    tertiaryContainer = Color(0xFF4B3712),
    onTertiaryContainer = Amber100,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceVariant,
    error = Color(0xFFF28B82),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF561B1B),
    onErrorContainer = Color(0xFFFEE2E2)
)

val AcademyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ManarAcademyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AcademyDarkColorScheme else AcademyLightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AcademyShapes,
            content = content
        )
    }
}
