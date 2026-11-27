package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DeepTirangaColorScheme = darkColorScheme(
    primary = TirangaSaffron,
    onPrimary = AshokaNavyDeep,
    primaryContainer = TirangaSaffronSoft,
    onPrimaryContainer = TirangaSaffron,
    secondary = TirangaGreenBright,
    onSecondary = AshokaNavyDeep,
    secondaryContainer = TirangaGreenSoft,
    onSecondaryContainer = TirangaGreenBright,
    tertiary = AshokaChakraBlue,
    onTertiary = AshokaNavyDeep,
    tertiaryContainer = AshokaChakraSoft,
    onTertiaryContainer = AshokaChakraBlue,
    background = AshokaNavyDeep,
    onBackground = TextPrimary,
    surface = AshokaNavyMid,
    onSurface = TextPrimary,
    surfaceVariant = GlassCardElevated,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassBorderBright,
    error = VerdictRed,
    onError = TirangaWhite
)

@Composable
fun SatyadharTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DeepTirangaColorScheme,
        typography = SatyadharTypography,
        content = content
    )
}
