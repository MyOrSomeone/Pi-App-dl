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
data class ObservatoryPalette(
    val isDark: Boolean,
    val goldHighlight: Color,
    val correct: Color,
    val mistake: Color,
    val nasaTeal: Color,
    val copper: Color,
    val hairline: Color,
    val hairlineBrass: Color,
    val keypadSurface: Color,
    val keypadPressed: Color,
    val heartActive: Color,
    val heartEmpty: Color,
    val inkMuted: Color,
)

private val DarkEditorialPalette = ObservatoryPalette(
    isDark = true,
    goldHighlight = ChampagneBright,
    correct = MutedSage,
    mistake = VermilionAccent,
    nasaTeal = MineralTeal,
    copper = VermilionAccent,
    hairline = CharcoalHairline,
    hairlineBrass = CharcoalHairlineGold,
    keypadSurface = CharcoalSurface,
    keypadPressed = CharcoalSurfaceHigh,
    heartActive = VermilionAccent,
    heartEmpty = Color(0xFF3A342D),
    inkMuted = StoneDim,
)

private val LightEditorialPalette = ObservatoryPalette(
    isDark = false,
    goldHighlight = DeepGold,
    correct = ForestSage,
    mistake = BrickVermilion,
    nasaTeal = DeepMineralTeal,
    copper = BrickVermilion,
    hairline = PaperHairline,
    hairlineBrass = PaperHairlineGold,
    keypadSurface = PaperSurfaceElevated,
    keypadPressed = PaperSurfaceHigh,
    heartActive = BrickVermilion,
    heartEmpty = Color(0xFFCFC6B7),
    inkMuted = DimOnPaper,
)

val LocalObservatoryPalette = staticCompositionLocalOf { DarkEditorialPalette }

private val DarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = CharcoalBg,
    primaryContainer = Color(0xFF2B2418),
    onPrimaryContainer = ChampagneBright,
    secondary = VermilionAccent,
    onSecondary = IvoryInk,
    secondaryContainer = Color(0xFF2E1D19),
    onSecondaryContainer = Color(0xFFEBA092),
    tertiary = MineralTeal,
    onTertiary = CharcoalBg,
    background = CharcoalBg,
    onBackground = IvoryInk,
    surface = CharcoalSurface,
    onSurface = IvoryInk,
    surfaceVariant = CharcoalSurfaceElevated,
    onSurfaceVariant = StoneMuted,
    surfaceContainerLowest = Color(0xFF100F0D),
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = CharcoalSurfaceElevated,
    surfaceContainerHigh = CharcoalSurfaceHigh,
    surfaceContainerHighest = Color(0xFF35302A),
    outline = CharcoalHairline,
    outlineVariant = Color(0xFF26231F),
    error = VermilionAccent,
    onError = CharcoalBg,
)

private val LightColorScheme = lightColorScheme(
    primary = AntiqueGold,
    onPrimary = PaperSurfaceElevated,
    primaryContainer = Color(0xFFEBE2CE),
    onPrimaryContainer = DeepGold,
    secondary = BrickVermilion,
    onSecondary = PaperSurfaceElevated,
    secondaryContainer = Color(0xFFF2DDD8),
    onSecondaryContainer = BrickVermilion,
    tertiary = DeepMineralTeal,
    onTertiary = PaperSurfaceElevated,
    background = PaperBg,
    onBackground = CharcoalOnPaper,
    surface = PaperSurface,
    onSurface = CharcoalOnPaper,
    surfaceVariant = PaperSurfaceElevated,
    onSurfaceVariant = MutedOnPaper,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = PaperSurfaceElevated,
    surfaceContainer = PaperSurface,
    surfaceContainerHigh = PaperSurfaceHigh,
    surfaceContainerHighest = Color(0xFFDAD0BF),
    outline = PaperHairline,
    outlineVariant = Color(0xFFE4DDD0),
    error = BrickVermilion,
    onError = Color(0xFFFFFFFF),
)

// Crisp editorial corners — restrained, architectural, never bubbly
private val EditorialShapes = Shapes(
    extraSmall = RoundedCornerShape(3.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp),
)

@Composable
fun PiMeridianTheme(
    themeMode: String = "SYSTEM",
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val observatoryPalette = if (darkTheme) DarkEditorialPalette else LightEditorialPalette

    CompositionLocalProvider(LocalObservatoryPalette provides observatoryPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ObservatoryTypography,
            shapes = EditorialShapes,
            content = content,
        )
    }
}
