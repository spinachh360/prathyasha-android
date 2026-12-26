package com.prathyasha.prayer.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = OnForestPrimary,
    primaryContainer = ForestPrimaryContainer,
    onPrimaryContainer = OnForestPrimaryContainer,
    secondary = MossSecondary,
    onSecondary = OnMossSecondary,
    secondaryContainer = MossSecondaryContainer,
    onSecondaryContainer = OnMossSecondaryContainer,
    tertiary = SacredGold,
    onTertiary = OnSacredGold,
    tertiaryContainer = SacredGoldContainer,
    onTertiaryContainer = OnSacredGoldContainer,
    background = CreamBackground,
    onBackground = OnCreamBackground,
    surface = CreamSurface,
    onSurface = OnCreamSurface,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = OnCreamSurfaceVariant,
    surfaceContainerLowest = CardSurface,
    surfaceContainerLow = CreamBackground,
    surfaceContainer = CreamSurfaceVariant,
    outline = CreamOutline,
    outlineVariant = CreamOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkForestPrimary,
    onPrimary = OnDarkForestPrimary,
    primaryContainer = DarkForestPrimaryContainer,
    onPrimaryContainer = OnDarkForestPrimaryContainer,
    secondary = DarkMossSecondary,
    onSecondary = OnDarkMossSecondary,
    secondaryContainer = DarkMossSecondaryContainer,
    onSecondaryContainer = OnDarkMossSecondaryContainer,
    tertiary = DarkSacredGold,
    onTertiary = OnDarkSacredGold,
    tertiaryContainer = DarkSacredGoldContainer,
    onTertiaryContainer = OnDarkSacredGoldContainer,
    background = DarkPineBackground,
    onBackground = OnDarkPineBackground,
    surface = DarkPineSurface,
    onSurface = OnDarkPineSurface,
    surfaceVariant = DarkPineSurfaceVariant,
    onSurfaceVariant = OnDarkPineSurfaceVariant,
    surfaceContainerLowest = DarkCardSurface,
    surfaceContainerLow = DarkPineBackground,
    surfaceContainer = DarkPineSurfaceVariant,
    outline = DarkPineOutline,
    outlineVariant = DarkPineOutlineVariant
)

/**
 * Crossfades every scheme colour over 350 ms when Light/Dark toggles,
 * so the whole UI melts between modes with no flash and no layout
 * shift (only colours animate; sizes never change). First composition
 * starts at the target scheme, so app start does not animate.
 */
@Composable
private fun animatedColorScheme(target: ColorScheme): ColorScheme {
    val spec = tween<androidx.compose.ui.graphics.Color>(durationMillis = 350)
    @Composable fun c(color: androidx.compose.ui.graphics.Color, label: String) =
        animateColorAsState(targetValue = color, animationSpec = spec, label = label).value
    return target.copy(
        primary = c(target.primary, "primary"),
        onPrimary = c(target.onPrimary, "onPrimary"),
        primaryContainer = c(target.primaryContainer, "primaryContainer"),
        onPrimaryContainer = c(target.onPrimaryContainer, "onPrimaryContainer"),
        inversePrimary = c(target.inversePrimary, "inversePrimary"),
        secondary = c(target.secondary, "secondary"),
        onSecondary = c(target.onSecondary, "onSecondary"),
        secondaryContainer = c(target.secondaryContainer, "secondaryContainer"),
        onSecondaryContainer = c(target.onSecondaryContainer, "onSecondaryContainer"),
        tertiary = c(target.tertiary, "tertiary"),
        onTertiary = c(target.onTertiary, "onTertiary"),
        tertiaryContainer = c(target.tertiaryContainer, "tertiaryContainer"),
        onTertiaryContainer = c(target.onTertiaryContainer, "onTertiaryContainer"),
        background = c(target.background, "background"),
        onBackground = c(target.onBackground, "onBackground"),
        surface = c(target.surface, "surface"),
        onSurface = c(target.onSurface, "onSurface"),
        surfaceVariant = c(target.surfaceVariant, "surfaceVariant"),
        onSurfaceVariant = c(target.onSurfaceVariant, "onSurfaceVariant"),
        surfaceTint = c(target.surfaceTint, "surfaceTint"),
        inverseSurface = c(target.inverseSurface, "inverseSurface"),
        inverseOnSurface = c(target.inverseOnSurface, "inverseOnSurface"),
        error = c(target.error, "error"),
        onError = c(target.onError, "onError"),
        errorContainer = c(target.errorContainer, "errorContainer"),
        onErrorContainer = c(target.onErrorContainer, "onErrorContainer"),
        outline = c(target.outline, "outline"),
        outlineVariant = c(target.outlineVariant, "outlineVariant"),
        scrim = c(target.scrim, "scrim"),
        surfaceBright = c(target.surfaceBright, "surfaceBright"),
        surfaceDim = c(target.surfaceDim, "surfaceDim"),
        surfaceContainer = c(target.surfaceContainer, "surfaceContainer"),
        surfaceContainerHigh = c(target.surfaceContainerHigh, "surfaceContainerHigh"),
        surfaceContainerHighest = c(target.surfaceContainerHighest, "surfaceContainerHighest"),
        surfaceContainerLow = c(target.surfaceContainerLow, "surfaceContainerLow"),
        surfaceContainerLowest = c(target.surfaceContainerLowest, "surfaceContainerLowest")
    )
}

@Composable
fun PrathyashaTheme(
    // Light by default (Robin 2026-12-26); dark only by explicit choice.
    darkTheme: Boolean = false,
    malayalam: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = animatedColorScheme(if (darkTheme) DarkColorScheme else LightColorScheme)
    val context = LocalContext.current
    // Bundled Noto Sans Malayalam when the font pack is present in
    // assets/fonts/; null (device fallback) until the owner uploads it.
    val malayalamFamily = remember(malayalam) {
        if (malayalam) MalayalamFont.family(context) else null
    }
    val typography = remember(malayalam, malayalamFamily) {
        typographyFor(malayalam, malayalamFamily)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
