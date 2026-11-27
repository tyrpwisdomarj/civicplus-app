package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

enum class AppThemeMode(val label: String) {
    DEFAULT("Light"),
    DARK("Dark")
}

data class CivicColorPalette(
    val isDark: Boolean,
    val skyWash: Color,
    val canvasCenter: Color,
    val emeraldWash: Color,
    val surfaceElevated: Color,
    val frostedCard: Color,
    val cardBorder: Color,
    val divider: Color,
    val deepInk: Color,
    val mutedInk: Color,
    val subtleInk: Color,
    val disabledSlate: Color,
    val softSlateSurface: Color,
    val ctaContainer: Color,
    val ctaContent: Color,
    val periwinkleSoftBg: Color,
    val periwinkleAuraTop: Color,
    val periwinkleAuraBottom: Color,
    val criticalSoftBg: Color,
    val criticalBorder: Color,
    val highSoftBg: Color,
    val highBorder: Color,
    val skySoftBg: Color,
    val skyBorder: Color,
    val emeraldSoftBg: Color,
    val emeraldBorder: Color,
    val policeSoftBg: Color,
    val policeBorder: Color,
    val bookedSoftBg: Color
)

// Sunlit Alabaster Liquid Glass Light Mode
val DaylightCivicPalette = CivicColorPalette(
    isDark = false,
    skyWash = Color(0xFFEAE8E4),
    canvasCenter = Color(0xFFF5F4F0),
    emeraldWash = Color(0xFFEEECE7),
    surfaceElevated = Color(0xFFFAF9F6),
    frostedCard = Color.White.copy(alpha = 0.65f),
    cardBorder = Color.White.copy(alpha = 0.85f),
    divider = Color(0xFFDCD8D0),
    deepInk = Color(0xFF111315),
    mutedInk = Color(0xFF47505A),
    subtleInk = Color(0xFF6B7280),
    disabledSlate = Color(0xFF9CA3AF),
    softSlateSurface = Color(0xFFEBE8E1),
    ctaContainer = Color(0xFF111315),
    ctaContent = Color(0xFFFFFFFF),
    periwinkleSoftBg = Color(0x2E7B83EB),
    periwinkleAuraTop = Color(0x3D7B83EB), // 24% alpha
    periwinkleAuraBottom = Color(0x1F4F5BD5),
    criticalSoftBg = Color(0xFFFFF1F2),
    criticalBorder = Color(0xFFFECDD3),
    highSoftBg = Color(0xFFFFFBEB),
    highBorder = Color(0xFFFDE68A),
    skySoftBg = Color(0xFFF0F9FF),
    skyBorder = Color(0xFFBAE6FD),
    emeraldSoftBg = Color(0xFFECFDF5),
    emeraldBorder = Color(0xFFA7F3D0),
    policeSoftBg = Color(0xFFEEF2FF),
    policeBorder = Color(0xFFC7D2FE),
    bookedSoftBg = Color(0xFFE6E3DC)
)

// Obsidian Spatial Liquid Glass Dark Mode
val DarkCivicPalette = CivicColorPalette(
    isDark = true,
    skyWash = Color(0xFF0A0D14),
    canvasCenter = Color(0xFF121724),
    emeraldWash = Color(0xFF0E1320),
    surfaceElevated = Color(0xFF141926),
    frostedCard = Color(0xFF141926).copy(alpha = 0.68f),
    cardBorder = Color.White.copy(alpha = 0.14f),
    divider = Color(0xFF252D40),
    deepInk = Color(0xFFF8FAFC),
    mutedInk = Color(0xFFCBD5E1),
    subtleInk = Color(0xFF94A3B8),
    disabledSlate = Color(0xFF64748B),
    softSlateSurface = Color(0xFF1B2234),
    ctaContainer = Color(0xFF5D67E8),
    ctaContent = Color(0xFFFFFFFF),
    periwinkleSoftBg = Color(0x3D7B83EB),
    periwinkleAuraTop = Color(0x3D7B83EB), // 24% alpha
    periwinkleAuraBottom = Color(0x284F5BD5),
    criticalSoftBg = Color(0xFF2E121B),
    criticalBorder = Color(0xFF881337),
    highSoftBg = Color(0xFF2C1E0B),
    highBorder = Color(0xFF854D0E),
    skySoftBg = Color(0xFF0B2239),
    skyBorder = Color(0xFF075985),
    emeraldSoftBg = Color(0xFF092A22),
    emeraldBorder = Color(0xFF0F766E),
    policeSoftBg = Color(0xFF171A3C),
    policeBorder = Color(0xFF4F5BD5),
    bookedSoftBg = Color(0xFF1E2538)
)

internal var activeCivicColors by mutableStateOf(DaylightCivicPalette)

// Pure invariants (never invert: white text on accent buttons, QR paper & dark ink)
val DaylightPureWhite = Color(0xFFFFFFFF)
val StaticDarkSlate = Color(0xFF111315)

// Signature Periwinkle-Indigo Active Liquid Glass Aura
val PeriwinklePrimary = Color(0xFF7B83EB)
val PeriwinkleBorder = Color(0xFF4F5BD5)
val PeriwinkleDeepText = Color(0xFF3F4BC4)
val PeriwinkleSoftBg: Color get() = activeCivicColors.periwinkleSoftBg
val PeriwinkleInk: Color get() = if (activeCivicColors.isDark) Color(0xFFC7CDFF) else PeriwinkleDeepText
val PeriwinkleAuraBrush: Brush
    get() = Brush.linearGradient(
        colors = listOf(
            activeCivicColors.periwinkleAuraTop,
            activeCivicColors.periwinkleAuraBottom
        )
    )

// Primary Obsidian / Luminous Periwinkle CTA Pills
val ObsidianCtaContainer: Color get() = activeCivicColors.ctaContainer
val ObsidianCtaContent: Color get() = activeCivicColors.ctaContent

// Adaptive Canvas & Liquid Glass Surface Tokens
val DaylightSkyWash: Color get() = activeCivicColors.skyWash
val CivicCanvasCenter: Color get() = activeCivicColors.canvasCenter
val DaylightEmeraldWash: Color get() = activeCivicColors.emeraldWash
val CivicSurfaceElevated: Color get() = activeCivicColors.surfaceElevated
val FrostedCardWhite: Color get() = activeCivicColors.frostedCard
val CardBorderSlate: Color get() = activeCivicColors.cardBorder
val DividerSlate: Color get() = activeCivicColors.divider

// Adaptive Ink Hierarchy
val DeepSlateInk: Color get() = activeCivicColors.deepInk
val MutedSlateInk: Color get() = activeCivicColors.mutedInk
val SubtleSlateInk: Color get() = activeCivicColors.subtleInk
val DisabledSlate: Color get() = activeCivicColors.disabledSlate
val SoftSlateSurface: Color get() = activeCivicColors.softSlateSurface

// Semantic Tokens: Critical / Emergency / KSEB / Spam Rejection / Active Hazard
val CriticalRose = Color(0xFFE11D48)
val CriticalCrimson = Color(0xFFEF4444)
val CriticalSoftBg: Color get() = activeCivicColors.criticalSoftBg
val CriticalBorder: Color get() = activeCivicColors.criticalBorder

// Semantic Tokens: High Priority / PWD / Selected 3D Seat / Demo Mode
val HighAmber = Color(0xFFF59E0B)
val HighOrange = Color(0xFFF97316)
val HighSoftBg: Color get() = activeCivicColors.highSoftBg
val HighBorder: Color get() = activeCivicColors.highBorder

// Semantic Tokens: Medium Priority / KWA / IRCTC / Dispatched / Focus
val SkyBluePrimary = Color(0xFF0284C7)
val SkyCyanBright = Color(0xFF0EA5E9)
val SkySoftBg: Color get() = activeCivicColors.skySoftBg
val SkyBorder: Color get() = activeCivicColors.skyBorder

// Semantic Tokens: Low Priority / Resolved / Sanitation / Available 3D Seat / Origin
val EmeraldPrimary = Color(0xFF10B981)
val EmeraldGreen = Color(0xFF16A34A)
val CivicTeal = Color(0xFF0D9488)
val EmeraldSoftBg: Color get() = activeCivicColors.emeraldSoftBg
val EmeraldBorder: Color get() = activeCivicColors.emeraldBorder

// Semantic Tokens: Police & Safety / Public Safety Dept / Cyber Crime
val PoliceIndigo = Color(0xFF4F5BD5)
val PoliceRoyalNavy = Color(0xFF1E3A8A)
val PoliceDeepNavy = Color(0xFF0F1F4D)
val PoliceSoftBg: Color get() = activeCivicColors.policeSoftBg
val PoliceBorder: Color get() = activeCivicColors.policeBorder

// Booked / Disabled / Secondary
val BookedSlate = Color(0xFF64748B)
val BookedSoftBg: Color get() = activeCivicColors.bookedSoftBg
