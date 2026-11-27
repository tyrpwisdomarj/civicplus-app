package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalCivicThemeMode = staticCompositionLocalOf { AppThemeMode.DEFAULT }

private val CivicDaylightColorScheme = lightColorScheme(
    primary = PeriwinkleBorder,
    onPrimary = DaylightPureWhite,
    primaryContainer = DaylightCivicPalette.periwinkleSoftBg,
    onPrimaryContainer = DaylightCivicPalette.deepInk,
    secondary = CivicTeal,
    onSecondary = DaylightPureWhite,
    secondaryContainer = DaylightCivicPalette.emeraldSoftBg,
    onSecondaryContainer = DaylightCivicPalette.deepInk,
    tertiary = SkyBluePrimary,
    onTertiary = DaylightPureWhite,
    tertiaryContainer = DaylightCivicPalette.skySoftBg,
    onTertiaryContainer = DaylightCivicPalette.deepInk,
    background = DaylightCivicPalette.skyWash,
    onBackground = DaylightCivicPalette.deepInk,
    surface = DaylightCivicPalette.surfaceElevated,
    onSurface = DaylightCivicPalette.deepInk,
    surfaceVariant = DaylightCivicPalette.softSlateSurface,
    onSurfaceVariant = DaylightCivicPalette.mutedInk,
    outline = DaylightCivicPalette.divider,
    outlineVariant = DaylightCivicPalette.cardBorder,
    error = CriticalRose,
    onError = DaylightPureWhite,
    errorContainer = DaylightCivicPalette.criticalSoftBg,
    onErrorContainer = CriticalRose
)

private val CivicDarkColorScheme = darkColorScheme(
    primary = PeriwinklePrimary,
    onPrimary = StaticDarkSlate,
    primaryContainer = DarkCivicPalette.periwinkleSoftBg,
    onPrimaryContainer = Color(0xFFE0E3FF),
    secondary = EmeraldPrimary,
    onSecondary = StaticDarkSlate,
    secondaryContainer = DarkCivicPalette.emeraldSoftBg,
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = SkyCyanBright,
    onTertiary = StaticDarkSlate,
    tertiaryContainer = DarkCivicPalette.skySoftBg,
    onTertiaryContainer = Color(0xFFBAE6FD),
    background = DarkCivicPalette.skyWash,
    onBackground = DarkCivicPalette.deepInk,
    surface = DarkCivicPalette.surfaceElevated,
    onSurface = DarkCivicPalette.deepInk,
    surfaceVariant = DarkCivicPalette.softSlateSurface,
    onSurfaceVariant = DarkCivicPalette.mutedInk,
    outline = DarkCivicPalette.cardBorder,
    outlineVariant = DarkCivicPalette.divider,
    error = Color(0xFFFB7185),
    onError = StaticDarkSlate,
    errorContainer = DarkCivicPalette.criticalSoftBg,
    onErrorContainer = Color(0xFFFECDD3)
)

val CivicShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CivicTriageTheme(
    themeMode: AppThemeMode = AppThemeMode.DEFAULT,
    content: @Composable () -> Unit
) {
    val isDark = themeMode == AppThemeMode.DARK
    val palette = if (isDark) DarkCivicPalette else DaylightCivicPalette

    if (activeCivicColors != palette) {
        activeCivicColors = palette
    }
    SideEffect {
        activeCivicColors = palette
    }

    val colorScheme = if (isDark) CivicDarkColorScheme else CivicDaylightColorScheme
    val typography = if (isDark) civicTypographyFor(DarkCivicPalette) else civicTypographyFor(DaylightCivicPalette)

    CompositionLocalProvider(LocalCivicThemeMode provides themeMode) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = CivicShapes,
            content = content
        )
    }
}
