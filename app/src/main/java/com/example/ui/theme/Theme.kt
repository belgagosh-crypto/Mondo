package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = WorkshopNavy,
    onPrimary = Color.White,
    primaryContainer = WorkshopNavyContainer,
    onPrimaryContainer = WorkshopNavyDark,
    secondary = AmberGold,
    onSecondary = Color.White,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = OnAmberContainer,
    tertiary = TerracottaAccent,
    onTertiary = Color.White,
    tertiaryContainer = TerracottaContainer,
    onTertiaryContainer = OnTerracottaContainer,
    background = SandstoneBackground,
    onBackground = InkPrimary,
    surface = WarmCardSurface,
    onSurface = InkPrimary,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAF8F5),
    surfaceContainer = Color(0xFFF3F0EA),
    surfaceContainerHigh = Color(0xFFECE8E0),
    outline = WarmOutline,
    outlineVariant = Color(0xFFE5E0D6),
    error = DangerCrimson,
    onError = Color.White,
    errorContainer = DangerCrimsonContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF0A1B30),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = Color(0xFFD6E4F5),
    secondary = DarkSecondary,
    onSecondary = Color(0xFF2E1A00),
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = Color(0xFFFEF3C7),
    tertiary = Color(0xFFFDBA74),
    onTertiary = Color(0xFF3D1700),
    background = DarkBackground,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLowest = Color(0xFF0B1120),
    surfaceContainerLow = Color(0xFF162032),
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = Color(0xFF263348),
    outline = DarkOutline,
    outlineVariant = Color(0xFF2D3B50),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val FazaaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FazaaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FazaaTypography,
            shapes = FazaaShapes,
            content = content
        )
    }
}
