package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalIsDarkTheme = compositionLocalOf { false }

private val LightColors = lightColorScheme(
    primary = CoastalTeal,
    onPrimary = Color.White,
    primaryContainer = CoastalTealContainer,
    onPrimaryContainer = OnCoastalTealContainer,
    secondary = Terracotta,
    onSecondary = Color.White,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = OnTerracottaContainer,
    tertiary = DesertAmber,
    onTertiary = Color.White,
    tertiaryContainer = DesertAmberContainer,
    onTertiaryContainer = OnDesertAmberContainer,
    background = SandBackground,
    onBackground = OnSandPrimary,
    surface = SandSurface,
    onSurface = OnSandPrimary,
    surfaceVariant = SandSurfaceVariant,
    onSurfaceVariant = OnSandSecondary,
    outline = SandOutline,
    error = StatusError,
    onError = Color.White,
    errorContainer = StatusErrorContainer,
    onErrorContainer = Color(0xFF410002)
)

private val DarkColors = darkColorScheme(
    primary = DarkCoastalTeal,
    onPrimary = OnCoastalTealContainer,
    primaryContainer = DarkCoastalContainer,
    onPrimaryContainer = CoastalTealContainer,
    secondary = DarkTerracotta,
    onSecondary = OnTerracottaContainer,
    secondaryContainer = DarkTerracottaContainer,
    onSecondaryContainer = TerracottaContainer,
    tertiary = DarkAmber,
    onTertiary = OnDesertAmberContainer,
    tertiaryContainer = DesertAmberContainer,
    onTertiaryContainer = OnDesertAmberContainer,
    background = DarkNightTeal,
    onBackground = OnDarkPrimary,
    surface = DarkSurface,
    onSurface = OnDarkPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = OnDarkSecondary,
    outline = DarkOutline,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

val DabaaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DabaaGoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = DabaaTypography,
            shapes = DabaaShapes,
            content = content
        )
    }
}
