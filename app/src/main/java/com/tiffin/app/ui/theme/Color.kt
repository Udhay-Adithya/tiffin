package com.tiffin.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import java.security.MessageDigest

// Brand constants shared by poster blocks, artwork, and the launcher icon.
val TiffinInk = Color(0xFF151311)
val TiffinCream = Color(0xFFFFF4E4)
val TiffinRedBright = Color(0xFFFF5138)
val TiffinSaffron = Color(0xFFFFB629)

// Light scheme tokens.
val PaperBackground = Color(0xFFF7F4F0)
val PaperSurface = Color(0xFFFFFFFF)
val InkText = Color(0xFF151311)
val MutedText = Color(0xFF5A5048)

val ChilliRed = Color(0xFFCE2B1F)
val ChilliOn = Color(0xFFFFFFFF)
val ChilliSoft = Color(0xFFFFDAD2)
val ChilliOnSoft = Color(0xFF3B0A04)
val ChilliInverse = Color(0xFFFFB1A1)

val HerbGreen = Color(0xFF157A4B)
val HerbOn = Color(0xFFFFFFFF)
val HerbSoft = Color(0xFFCDEFD9)
val HerbOnSoft = Color(0xFF052E1B)

val SaffronDeep = Color(0xFFA66A00)
val SaffronOn = Color(0xFFFFFFFF)
val SaffronSoft = Color(0xFFFFE3A8)
val SaffronOnSoft = Color(0xFF2C1B00)

val OutlineWarm = Color(0xFF857970)
val OutlineSoft = Color(0xFFDAD1C8)
val ErrorRed = Color(0xFFB3261E)
val ErrorOn = Color(0xFFFFFFFF)
val ErrorSoft = Color(0xFFFFDAD6)
val ErrorOnSoft = Color(0xFF410002)

// Dark scheme tokens.
val NightBackground = Color(0xFF12100E)
val NightSurface = Color(0xFF1A1613)
val NightSurfaceVariant = Color(0xFF2E2722)
val NightOnBackground = Color(0xFFF6EDE4)
val NightOnSurfaceVariant = Color(0xFFCFC2B6)

val NightPrimary = Color(0xFFFF8F7A)
val NightOnPrimary = Color(0xFF4A0D05)
val NightPrimaryContainer = Color(0xFF7A1F14)
val NightOnPrimaryContainer = Color(0xFFFFDAD2)
val NightInversePrimary = Color(0xFFA32215)

val NightSecondary = Color(0xFF8ADFB2)
val NightOnSecondary = Color(0xFF06351F)
val NightSecondaryContainer = Color(0xFF1B4E35)
val NightOnSecondaryContainer = Color(0xFFC6F2D9)

val NightTertiary = Color(0xFFFFC85C)
val NightOnTertiary = Color(0xFF3A2500)
val NightTertiaryContainer = Color(0xFF5A3A00)
val NightOnTertiaryContainer = Color(0xFFFFE0A6)

val NightOutline = Color(0xFF9E9084)
val NightOutlineVariant = Color(0xFF4A4038)
val NightError = Color(0xFFFFB4AB)
val NightOnError = Color(0xFF690005)
val NightErrorContainer = Color(0xFF93000A)
val NightOnErrorContainer = Color(0xFFFFDAD6)

@Immutable
data class TiffinAccentColors(
    val veg: Color,
    val nonVeg: Color,
    val star: Color,
)

val LightAccents = TiffinAccentColors(
    veg = Color(0xFF146C43),
    nonVeg = Color(0xFFA62B20),
    star = Color(0xFFB45309),
)

val DarkAccents = TiffinAccentColors(
    veg = Color(0xFF8ADFB2),
    nonVeg = Color(0xFFFFB0A4),
    star = Color(0xFFFFC24B),
)

val LocalTiffinAccents = staticCompositionLocalOf { LightAccents }

@Immutable
data class TiffinArtworkPalette(
    val background: Color,
    val foreground: Color,
    val accent: Color,
    val detail: Color,
)

val KitchenArtworkPalettes: List<TiffinArtworkPalette> = listOf(
    TiffinArtworkPalette(
        background = Color(0xFFD92D20),
        foreground = TiffinCream,
        accent = TiffinSaffron,
        detail = TiffinInk,
    ),
    TiffinArtworkPalette(
        background = Color(0xFFFFB629),
        foreground = TiffinInk,
        accent = ChilliRed,
        detail = TiffinCream,
    ),
    TiffinArtworkPalette(
        background = Color(0xFF176B45),
        foreground = TiffinCream,
        accent = TiffinSaffron,
        detail = TiffinInk,
    ),
    TiffinArtworkPalette(
        background = TiffinInk,
        foreground = TiffinCream,
        accent = TiffinRedBright,
        detail = TiffinSaffron,
    ),
    TiffinArtworkPalette(
        background = Color(0xFF7A2146),
        foreground = TiffinCream,
        accent = TiffinSaffron,
        detail = Color(0xFFFF9EBE),
    ),
    TiffinArtworkPalette(
        background = Color(0xFF0D666A),
        foreground = TiffinCream,
        accent = TiffinSaffron,
        detail = TiffinInk,
    ),
    TiffinArtworkPalette(
        background = Color(0xFFF04E8A),
        foreground = TiffinInk,
        accent = TiffinCream,
        detail = ChilliRed,
    ),
    TiffinArtworkPalette(
        background = Color(0xFFE6A100),
        foreground = TiffinInk,
        accent = ChilliRed,
        detail = TiffinCream,
    ),
)

fun artworkPaletteFor(kitchenId: String): TiffinArtworkPalette {
    val digest = MessageDigest.getInstance("SHA-256")
        .digest("${kitchenId}29".toByteArray(Charsets.UTF_8))
    val index = (digest[0].toInt() and 0xFF) % KitchenArtworkPalettes.size
    return KitchenArtworkPalettes[index]
}
