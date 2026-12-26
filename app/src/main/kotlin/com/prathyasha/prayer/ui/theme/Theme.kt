package com.prathyasha.prayer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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

@Composable
fun PrathyashaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    malayalam: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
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
