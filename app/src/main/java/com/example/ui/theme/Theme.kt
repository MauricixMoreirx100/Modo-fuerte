package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ModoFuerteExtendedColors(
    val slateBackdrop: Color = Slate950,
    val slateChrome: Color = Slate900,
    val slateChromeElevated: Color = Slate800,
    val slateChromeBorder: Color = Slate700,
    val slateOnChrome: Color = Slate50,
    val slateOnChromeMuted: Color = Slate400,
    val emeraldPrimary: Color = Emerald600,
    val emeraldBright: Color = Emerald500,
    val emeraldSoftGlow: Color = Emerald400,
    val emeraldContainer: Color = Emerald100,
    val emeraldSubtle: Color = Emerald50,
    val onEmeraldContainer: Color = Emerald900,
    val amberPrimary: Color = Amber600,
    val amberBright: Color = Amber500,
    val amberSoftGlow: Color = Amber400,
    val amberContainer: Color = Amber100,
    val amberSubtle: Color = Amber50,
    val onAmberContainer: Color = Amber900,
    val blueSoft: Color = Blue50,
    val roseAccent: Color = Rose600,
    val roseContainer: Color = Rose100,
    val cardBorder: Color = Slate200
)

val LocalModoFuerteColors = staticCompositionLocalOf { ModoFuerteExtendedColors() }

private val ModoFuerteLightColorScheme = lightColorScheme(
    primary = Blue600,
    onPrimary = PureWhite,
    primaryContainer = Blue100,
    onPrimaryContainer = Blue900,
    secondary = Emerald600,
    onSecondary = PureWhite,
    secondaryContainer = Emerald100,
    onSecondaryContainer = Emerald900,
    tertiary = Amber600,
    onTertiary = PureWhite,
    tertiaryContainer = Amber100,
    onTertiaryContainer = Amber900,
    background = Slate100,
    onBackground = Slate900,
    surface = PureWhite,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate300,
    outlineVariant = Slate200,
    error = Rose600,
    onError = PureWhite,
    errorContainer = Rose100,
    onErrorContainer = Slate900
)

private val ModoFuerteShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

object ModoFuerteTheme {
    val extendedColors: ModoFuerteExtendedColors
        @Composable get() = LocalModoFuerteColors.current
}

@Composable
fun ModoFuerteAppTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalModoFuerteColors provides ModoFuerteExtendedColors()) {
        MaterialTheme(
            colorScheme = ModoFuerteLightColorScheme,
            typography = AppTypography,
            shapes = ModoFuerteShapes,
            content = content
        )
    }
}
