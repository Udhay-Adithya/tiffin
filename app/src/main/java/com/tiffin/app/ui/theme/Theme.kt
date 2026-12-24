package com.tiffin.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = ChilliRed,
    onPrimary = ChilliOn,
    primaryContainer = ChilliSoft,
    onPrimaryContainer = ChilliOnSoft,
    inversePrimary = ChilliInverse,
    secondary = HerbGreen,
    onSecondary = HerbOn,
    secondaryContainer = HerbSoft,
    onSecondaryContainer = HerbOnSoft,
    tertiary = SaffronDeep,
    onTertiary = SaffronOn,
    tertiaryContainer = SaffronSoft,
    onTertiaryContainer = SaffronOnSoft,
    background = PaperBackground,
    onBackground = InkText,
    surface = PaperSurface,
    onSurface = InkText,
    surfaceVariant = Color(0xFFEFEAE4),
    onSurfaceVariant = MutedText,
    surfaceTint = ChilliRed,
    inverseSurface = TiffinInk,
    inverseOnSurface = TiffinCream,
    error = ErrorRed,
    onError = ErrorOn,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorOnSoft,
    outline = OutlineWarm,
    outlineVariant = OutlineSoft,
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE4DDD5),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCFAF7),
    surfaceContainer = Color(0xFFF3EFEA),
    surfaceContainerHigh = Color(0xFFECE6DF),
    surfaceContainerHighest = Color(0xFFE4DDD5),
)

private val DarkColors = darkColorScheme(
    primary = NightPrimary,
    onPrimary = NightOnPrimary,
    primaryContainer = NightPrimaryContainer,
    onPrimaryContainer = NightOnPrimaryContainer,
    inversePrimary = NightInversePrimary,
    secondary = NightSecondary,
    onSecondary = NightOnSecondary,
    secondaryContainer = NightSecondaryContainer,
    onSecondaryContainer = NightOnSecondaryContainer,
    tertiary = NightTertiary,
    onTertiary = NightOnTertiary,
    tertiaryContainer = NightTertiaryContainer,
    onTertiaryContainer = NightOnTertiaryContainer,
    background = NightBackground,
    onBackground = NightOnBackground,
    surface = NightSurface,
    onSurface = NightOnBackground,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightOnSurfaceVariant,
    surfaceTint = NightPrimary,
    inverseSurface = NightOnBackground,
    inverseOnSurface = Color(0xFF2A221D),
    error = NightError,
    onError = NightOnError,
    errorContainer = NightErrorContainer,
    onErrorContainer = NightOnErrorContainer,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF3A322C),
    surfaceDim = NightBackground,
    surfaceContainerLowest = Color(0xFF0D0B09),
    surfaceContainerLow = Color(0xFF171311),
    surfaceContainer = Color(0xFF211B17),
    surfaceContainerHigh = Color(0xFF2B241F),
    surfaceContainerHighest = Color(0xFF352D27),
)

@Composable
fun TiffinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalTiffinAccents provides if (darkTheme) DarkAccents else LightAccents,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = TiffinTypography,
            shapes = TiffinShapes,
            content = content,
        )
    }
}
