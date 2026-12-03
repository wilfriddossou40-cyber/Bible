package com.example.bible.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = DeepGreen,
    onPrimary = PureWhite,
    primaryContainer = DeepGreen,
    onPrimaryContainer = SoftGold,
    secondary = SoftGold,
    onSecondary = PrimaryText,
    secondaryContainer = GoldLight,
    onSecondaryContainer = PrimaryText,
    background = IvoryBackground,
    onBackground = PrimaryText,
    surface = PureWhite,
    onSurface = PrimaryText,
    surfaceVariant = SurfaceVariantIvory,
    onSurfaceVariant = SecondaryText,
    outline = CardBorder,
)

private val DarkColorScheme = darkColorScheme(
    primary = SoftGold,
    onPrimary = DeepGreen,
    primaryContainer = DeepGreen,
    onPrimaryContainer = SoftGold,
    secondary = SoftGold,
    onSecondary = DeepGreen,
    background = PrimaryText,
    onBackground = IvoryBackground,
    surface = DeepGreen,
    onSurface = IvoryBackground,
)

@Composable
fun BibleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
