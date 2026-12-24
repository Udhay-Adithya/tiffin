package com.tiffin.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val CreamBackground = Color(0xFFFFF8EF)
val CreamSurface = Color(0xFFFFFCF7)
val CreamSurfaceVariant = Color(0xFFF4E6D8)
val EspressoText = Color(0xFF241A14)
val MochaText = Color(0xFF5D4B3F)

val Terracotta = Color(0xFFB8431F)
val TerracottaOn = Color(0xFFFFFFFF)
val TerracottaSoft = Color(0xFFFFDCCF)
val TerracottaOnSoft = Color(0xFF3F1104)

val Herb = Color(0xFF2E6B4E)
val HerbOn = Color(0xFFFFFFFF)
val HerbSoft = Color(0xFFD5F0DE)
val HerbOnSoft = Color(0xFF0C2A1B)

val Amber = Color(0xFF8A5A1F)
val AmberOn = Color(0xFFFFFFFF)
val AmberSoft = Color(0xFFFFE2BC)
val AmberOnSoft = Color(0xFF321C02)

val OutlineWarm = Color(0xFF8E7A6C)
val OutlineSoft = Color(0xFFE2D2C3)
val ErrorRed = Color(0xFFB3261E)
val ErrorOn = Color(0xFFFFFFFF)
val ErrorSoft = Color(0xFFF9DEDC)
val ErrorOnSoft = Color(0xFF410E0B)

val DarkBackground = Color(0xFF1A1410)
val DarkSurface = Color(0xFF211A15)
val DarkSurfaceVariant = Color(0xFF3A2E26)
val DarkOnBackground = Color(0xFFF4E9DE)
val DarkOnSurfaceVariant = Color(0xFFD6C5B7)

val DarkPrimary = Color(0xFFFFB59E)
val DarkOnPrimary = Color(0xFF5A1906)
val DarkPrimaryContainer = Color(0xFF8C3117)
val DarkOnPrimaryContainer = Color(0xFFFFDCCF)

val DarkSecondary = Color(0xFF9DD8B5)
val DarkOnSecondary = Color(0xFF0B3A24)
val DarkSecondaryContainer = Color(0xFF1F5238)
val DarkOnSecondaryContainer = Color(0xFFC8F3DA)

val DarkTertiary = Color(0xFFF3C17A)
val DarkOnTertiary = Color(0xFF442C06)
val DarkTertiaryContainer = Color(0xFF62400F)
val DarkOnTertiaryContainer = Color(0xFFFFE2BC)

val DarkOutline = Color(0xFFA89585)
val DarkOutlineVariant = Color(0xFF514238)
val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)

val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFFFFCF7)
val LightSurfaceContainer = Color(0xFFFBF1E7)
val LightSurfaceContainerHigh = Color(0xFFF5E9DD)
val LightSurfaceContainerHighest = Color(0xFFEFE1D3)

val DarkSurfaceContainerLowest = Color(0xFF150F0B)
val DarkSurfaceContainerLow = Color(0xFF221A15)
val DarkSurfaceContainer = Color(0xFF2B211B)
val DarkSurfaceContainerHigh = Color(0xFF362A23)
val DarkSurfaceContainerHighest = Color(0xFF42342C)

@Immutable
data class TiffinAccentColors(
    val veg: Color,
    val vegContainer: Color,
    val nonVeg: Color,
    val nonVegContainer: Color,
    val star: Color,
    val starContainer: Color,
)

val LightAccents = TiffinAccentColors(
    veg = Color(0xFF18794E),
    vegContainer = Color(0xFFDDF3E4),
    nonVeg = Color(0xFFB23A2E),
    nonVegContainer = Color(0xFFFBE3DF),
    star = Color(0xFF8F5500),
    starContainer = Color(0xFFFFECC7),
)

val DarkAccents = TiffinAccentColors(
    veg = Color(0xFF7FDCAA),
    vegContainer = Color(0xFF173D2B),
    nonVeg = Color(0xFFFFA294),
    nonVegContainer = Color(0xFF4D201C),
    star = Color(0xFFFFC266),
    starContainer = Color(0xFF47320F),
)

val LocalTiffinAccents = staticCompositionLocalOf { LightAccents }
