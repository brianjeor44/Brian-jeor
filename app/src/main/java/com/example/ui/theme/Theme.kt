package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BrianMovieColorScheme = darkColorScheme(
    primary = CinemaGold,
    onPrimary = ObsidianBg,
    primaryContainer = CinemaGoldContainer,
    onPrimaryContainer = CinemaGoldBright,
    secondary = CinemaCrimson,
    onSecondary = InkPrimary,
    secondaryContainer = CinemaCrimsonContainer,
    onSecondaryContainer = InkPrimary,
    tertiary = ConfirmedGreen,
    onTertiary = ObsidianBg,
    tertiaryContainer = ConfirmedGreenContainer,
    onTertiaryContainer = ConfirmedGreen,
    background = ObsidianBg,
    onBackground = InkPrimary,
    surface = SurfaceDark,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceElevated,
    surfaceContainerHigh = SurfaceCard,
    surfaceContainerHighest = SurfaceOutline,
    outline = SurfaceOutline,
    outlineVariant = SurfaceCard,
    error = FailedRed,
    onError = InkPrimary,
    errorContainer = FailedRedContainer,
    onErrorContainer = InkPrimary,
)

private val BrianMovieShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BrianMovieHubTheme(
    content: @Composable () -> Unit,
) {
    // Always render our intentional luxury dark cinema aesthetic
    MaterialTheme(
        colorScheme = BrianMovieColorScheme,
        typography = BrianMovieTypography,
        shapes = BrianMovieShapes,
        content = content,
    )
}
