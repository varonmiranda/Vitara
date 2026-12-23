package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VitaraLightColorScheme = lightColorScheme(
    primary = ForestPrimaryLight,
    onPrimary = ForestOnPrimaryLight,
    primaryContainer = ForestContainerLight,
    onPrimaryContainer = ForestOnContainerLight,
    secondary = SecondaryMutedLight,
    onSecondary = PureSurfaceLight,
    secondaryContainer = SurfaceVariantLight,
    onSecondaryContainer = InkTextLight,
    tertiary = WarningAmber,
    onTertiary = PureSurfaceLight,
    tertiaryContainer = WarningAmberContainerLight,
    onTertiaryContainer = WarningAmberOnContainerLight,
    background = WarmBackgroundLight,
    onBackground = InkTextLight,
    surface = PureSurfaceLight,
    onSurface = InkTextLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = SecondaryMutedLight,
    outline = HairlineOutlineLight,
    outlineVariant = SubtleOutlineLight,
    error = ErrorRedLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
)

private val VitaraDarkColorScheme = darkColorScheme(
    primary = ForestPrimaryDark,
    onPrimary = ForestOnPrimaryDark,
    primaryContainer = ForestContainerDark,
    onPrimaryContainer = ForestOnContainerDark,
    secondary = SecondaryMutedDark,
    onSecondary = WarmBackgroundDark,
    secondaryContainer = SurfaceVariantDark,
    onSecondaryContainer = InkTextDark,
    tertiary = WarningAmber,
    onTertiary = InkTextLight,
    tertiaryContainer = WarningAmberContainerDark,
    onTertiaryContainer = WarningAmberOnContainerDark,
    background = WarmBackgroundDark,
    onBackground = InkTextDark,
    surface = PureSurfaceDark,
    onSurface = InkTextDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = SecondaryMutedDark,
    outline = HairlineOutlineDark,
    outlineVariant = SubtleOutlineDark,
    error = ErrorRedDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
)

// Native iOS inset grouped radii (4dp strict grid: 8, 12, 16, 20, 24)
val VitaraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun VitaraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) VitaraDarkColorScheme else VitaraLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VitaraTypography,
        shapes = VitaraShapes,
        content = content,
    )
}
