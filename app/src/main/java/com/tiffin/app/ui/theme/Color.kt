package com.tiffin.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand crimson header accent (paired with white ink in light and deep header in dark).
val TiffinBrandRed = Color(0xFFD62839)
val TiffinBrandRedPressed = Color(0xFFC41E32)
val TiffinBrandHeaderDark = Color(0xFF8F1626)
val TiffinBrandSoft = Color(0xFFFFF1F3)
val TiffinBrandOnSoft = Color(0xFF8C1322)
val TiffinBrandStroke = Color(0xFFF6C6CC)

// Light neutral surfaces.
val NeutralBackground = Color(0xFFF6F6F7)
val NeutralSurface = Color(0xFFFFFFFF)
val NeutralSurfaceSubtle = Color(0xFFF4F4F6)
val NeutralSurfaceHigh = Color(0xFFECECEF)
val NeutralOutline = Color(0xFFC8C8D0)
val NeutralOutlineVariant = Color(0xFFEAEAEF)
val NeutralInk = Color(0xFF18181B)
val NeutralMuted = Color(0xFF5E5E66)

// Light semantic accents.
val SuccessGreen = Color(0xFF146C43)
val SuccessContainer = Color(0xFFECFDF3)
val SuccessOnContainer = Color(0xFF0A4D2E)

val WarmAmber = Color(0xFFB45309)
val WarmAmberContainer = Color(0xFFFEF3C7)
val WarmAmberOnContainer = Color(0xFF6B3200)

val ErrorRed = Color(0xFFB42318)
val ErrorContainer = Color(0xFFFEF3F2)
val ErrorOnContainer = Color(0xFF7A1410)

// Dark neutral surfaces.
val NightBackground = Color(0xFF0F0F11)
val NightSurface = Color(0xFF1A1A1E)
val NightSurfaceSubtle = Color(0xFF232328)
val NightSurfaceHigh = Color(0xFF2C2C32)
val NightOutline = Color(0xFF6E6E78)
val NightOutlineVariant = Color(0xFF2E2E35)
val NightInk = Color(0xFFF4F4F5)
val NightMuted = Color(0xFFA6A6B0)

// Dark semantic accents.
val NightPrimary = Color(0xFFFF6B78)
val NightOnPrimary = Color(0xFF3B080E)
val NightPrimaryContainer = Color(0xFF3A161C)
val NightOnPrimaryContainer = Color(0xFFFFD6DA)

val NightSecondary = Color(0xFF6EE7A8)
val NightOnSecondary = Color(0xFF05331E)
val NightSecondaryContainer = Color(0xFF112A1F)
val NightOnSecondaryContainer = Color(0xFFA7F3D0)

val NightTertiary = Color(0xFFFBBF24)
val NightOnTertiary = Color(0xFF3B2400)
val NightTertiaryContainer = Color(0xFF36280B)
val NightOnTertiaryContainer = Color(0xFFFDE68A)

val NightError = Color(0xFFFF8A80)
val NightOnError = Color(0xFF4B0905)
val NightErrorContainer = Color(0xFF381614)
val NightOnErrorContainer = Color(0xFFFFDAD6)

@Immutable
data class TiffinAccentColors(
    val heroBackground: Color,
    val heroContent: Color,
    val heroMutedContent: Color,
    val heroControlContainer: Color,
    val veg: Color,
    val nonVeg: Color,
    val star: Color,
    val selectedSurface: Color,
    val selectedBorder: Color,
)

val LightAccents = TiffinAccentColors(
    heroBackground = TiffinBrandRed,
    heroContent = Color(0xFFFFFFFF),
    heroMutedContent = Color(0xFFFDE8EB),
    heroControlContainer = Color(0x33FFFFFF),
    veg = Color(0xFF157347),
    nonVeg = Color(0xFFB42318),
    star = Color(0xFFB45309),
    selectedSurface = TiffinBrandSoft,
    selectedBorder = TiffinBrandRed,
)

val DarkAccents = TiffinAccentColors(
    heroBackground = TiffinBrandHeaderDark,
    heroContent = Color(0xFFF9F4F5),
    heroMutedContent = Color(0xFFE8C8CD),
    heroControlContainer = Color(0x2EFFFFFF),
    veg = Color(0xFF6EE7A8),
    nonVeg = Color(0xFFFF8A80),
    star = Color(0xFFFBBF24),
    selectedSurface = NightPrimaryContainer,
    selectedBorder = NightPrimary,
)

val LocalTiffinAccents = staticCompositionLocalOf { LightAccents }
