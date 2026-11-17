package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FlikDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = PitchBlack,
    primaryContainer = DeepCyan,
    onPrimaryContainer = IceCyan,
    secondary = MistGrey,
    onSecondary = ObsidianBlack,
    secondaryContainer = GunmetalGrey,
    onSecondaryContainer = PureWhite,
    tertiary = IceCyan,
    onTertiary = PitchBlack,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = CarbonSurface,
    onSurface = PureWhite,
    surfaceVariant = SlatePanel,
    onSurfaceVariant = SilverGrey,
    outline = GunmetalGrey,
    outlineVariant = SteelGrey,
    error = AlertRed,
    onError = PureWhite,
)

@Composable
fun FlikTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FlikDarkColorScheme,
        typography = FlikTypography,
        content = content,
    )
}
