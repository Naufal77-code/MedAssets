package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class MedAssetExtraColors(
    val surfaceCard: Color,
    val greenContainer: Color,
    val onGreenContainer: Color,
    val greenSolid: Color,
    val yellowContainer: Color,
    val onYellowContainer: Color,
    val yellowSolid: Color,
    val redContainer: Color,
    val onRedContainer: Color,
    val redSolid: Color,
    val blueContainer: Color,
    val onBlueContainer: Color,
    val blueSolid: Color,
    val heroNavy: Color,
    val heroTeal: Color,
    val onHero: Color,
)

private val LightExtraColors = MedAssetExtraColors(
    surfaceCard = LightSurfaceCard,
    greenContainer = LightGreenContainer,
    onGreenContainer = LightOnGreenContainer,
    greenSolid = StatusGreen,
    yellowContainer = LightYellowContainer,
    onYellowContainer = LightOnYellowContainer,
    yellowSolid = StatusYellow,
    redContainer = LightRedContainer,
    onRedContainer = LightOnRedContainer,
    redSolid = StatusRed,
    blueContainer = LightBlueContainer,
    onBlueContainer = LightOnBlueContainer,
    blueSolid = StatusBlue,
    heroNavy = NavyPrimary,
    heroTeal = TealSecondary,
    onHero = Color.White
)

private val DarkExtraColors = MedAssetExtraColors(
    surfaceCard = DarkSurfaceCard,
    greenContainer = DarkGreenContainer,
    onGreenContainer = DarkOnGreenContainer,
    greenSolid = StatusGreen,
    yellowContainer = DarkYellowContainer,
    onYellowContainer = DarkOnYellowContainer,
    yellowSolid = StatusYellow,
    redContainer = DarkRedContainer,
    onRedContainer = DarkOnRedContainer,
    redSolid = StatusRed,
    blueContainer = DarkBlueContainer,
    onBlueContainer = DarkOnBlueContainer,
    blueSolid = StatusBlue,
    heroNavy = Color(0xFF102A40),
    heroTeal = TealSecondary,
    onHero = Color.White
)

val LocalMedAssetColors = staticCompositionLocalOf { LightExtraColors }

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    background = LightSurface,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceCard,
    surfaceContainerLow = LightSurfaceCard,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = Color(0xFFE5EAF3),
    surfaceContainerHighest = Color(0xFFDDE3EE),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = StatusRed,
    onError = Color.White,
    errorContainer = LightRedContainer,
    onErrorContainer = LightOnRedContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceCard,
    surfaceContainerLow = DarkSurfaceCard,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = Color(0xFF26313E),
    surfaceContainerHighest = Color(0xFF2F3B4A),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFFF8A8A),
    onError = Color(0xFF5A0A10),
    errorContainer = DarkRedContainer,
    onErrorContainer = DarkOnRedContainer
)

val MedAssetShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

object MedAssetTheme {
    val colors: MedAssetExtraColors
        @Composable get() = LocalMedAssetColors.current
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalMedAssetColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = MedAssetShapes,
            content = content
        )
    }
}
