package com.tiffin.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = TiffinBrandRed,
    onPrimary = Color.White,
    primaryContainer = TiffinBrandSoft,
    onPrimaryContainer = TiffinBrandOnSoft,
    inversePrimary = Color(0xFFFFB3BC),
    secondary = SuccessGreen,
    onSecondary = Color.White,
    secondaryContainer = SuccessContainer,
    onSecondaryContainer = SuccessOnContainer,
    tertiary = WarmAmber,
    onTertiary = Color.White,
    tertiaryContainer = WarmAmberContainer,
    onTertiaryContainer = WarmAmberOnContainer,
    background = NeutralBackground,
    onBackground = NeutralInk,
    surface = NeutralSurface,
    onSurface = NeutralInk,
    surfaceVariant = NeutralSurfaceSubtle,
    onSurfaceVariant = NeutralMuted,
    surfaceTint = TiffinBrandRed,
    inverseSurface = NeutralInk,
    inverseOnSurface = Color.White,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = ErrorOnContainer,
    outline = NeutralOutline,
    outlineVariant = NeutralOutlineVariant,
    scrim = Color(0xFF000000),
    surfaceBright = Color.White,
    surfaceDim = NeutralSurfaceHigh,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAFAFC),
    surfaceContainer = NeutralSurfaceSubtle,
    surfaceContainerHigh = NeutralSurfaceHigh,
    surfaceContainerHighest = Color(0xFFE3E3E8),
)

private val DarkColors = darkColorScheme(
    primary = NightPrimary,
    onPrimary = NightOnPrimary,
    primaryContainer = NightPrimaryContainer,
    onPrimaryContainer = NightOnPrimaryContainer,
    inversePrimary = TiffinBrandRedPressed,
    secondary = NightSecondary,
    onSecondary = NightOnSecondary,
    secondaryContainer = NightSecondaryContainer,
    onSecondaryContainer = NightOnSecondaryContainer,
    tertiary = NightTertiary,
    onTertiary = NightOnTertiary,
    tertiaryContainer = NightTertiaryContainer,
    onTertiaryContainer = NightOnTertiaryContainer,
    background = NightBackground,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceSubtle,
    onSurfaceVariant = NightMuted,
    surfaceTint = NightPrimary,
    inverseSurface = NightInk,
    inverseOnSurface = NightBackground,
    error = NightError,
    onError = NightOnError,
    errorContainer = NightErrorContainer,
    onErrorContainer = NightOnErrorContainer,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF34343C),
    surfaceDim = NightBackground,
    surfaceContainerLowest = Color(0xFF0A0A0C),
    surfaceContainerLow = Color(0xFF151518),
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceSubtle,
    surfaceContainerHighest = NightSurfaceHigh,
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
