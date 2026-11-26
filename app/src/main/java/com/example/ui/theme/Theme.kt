package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CivicDaylightColorScheme = lightColorScheme(
    primary = CivicTeal,
    onPrimary = DaylightPureWhite,
    primaryContainer = EmeraldSoftBg,
    onPrimaryContainer = DeepSlateInk,
    secondary = SkyBluePrimary,
    onSecondary = DaylightPureWhite,
    secondaryContainer = SkySoftBg,
    onSecondaryContainer = DeepSlateInk,
    tertiary = PoliceIndigo,
    onTertiary = DaylightPureWhite,
    tertiaryContainer = PoliceSoftBg,
    onTertiaryContainer = PoliceRoyalNavy,
    background = DaylightSkyWash,
    onBackground = DeepSlateInk,
    surface = DaylightPureWhite,
    onSurface = DeepSlateInk,
    surfaceVariant = SoftSlateSurface,
    onSurfaceVariant = MutedSlateInk,
    outline = CardBorderSlate,
    outlineVariant = DividerSlate,
    error = CriticalRose,
    onError = DaylightPureWhite,
    errorContainer = CriticalSoftBg,
    onErrorContainer = CriticalRose
)

val CivicShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CivicTriageTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CivicDaylightColorScheme,
        typography = CivicTypography,
        shapes = CivicShapes,
        content = content
    )
}
