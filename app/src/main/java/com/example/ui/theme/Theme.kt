package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AppAccentPalette

private data class AccentColorSet(
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    val lightSecondary: Color,
    val lightSecondaryContainer: Color,
    val lightOnSecondaryContainer: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkOnPrimaryContainer: Color,
    val darkSecondary: Color,
    val darkSecondaryContainer: Color,
    val darkOnSecondaryContainer: Color
)

private fun accentSetFor(palette: AppAccentPalette): AccentColorSet = when (palette) {
    AppAccentPalette.EMERALD -> AccentColorSet(
        lightPrimary = EmeraldPrimaryLight,
        lightOnPrimary = Color.White,
        lightPrimaryContainer = EmeraldContainerLight,
        lightOnPrimaryContainer = EmeraldOnContainerLight,
        lightSecondary = CyanSecondaryLight,
        lightSecondaryContainer = CyanContainerLight,
        lightOnSecondaryContainer = CyanOnContainerLight,
        darkPrimary = EmeraldPrimaryDark,
        darkOnPrimary = EmeraldOnPrimaryDark,
        darkPrimaryContainer = EmeraldContainerDark,
        darkOnPrimaryContainer = EmeraldOnContainerDark,
        darkSecondary = CyanSecondaryDark,
        darkSecondaryContainer = CyanContainerDark,
        darkOnSecondaryContainer = CyanOnContainerDark
    )

    AppAccentPalette.OCEAN -> AccentColorSet(
        lightPrimary = Color(0xFF0284C7),
        lightOnPrimary = Color.White,
        lightPrimaryContainer = Color(0xFFE0F2FE),
        lightOnPrimaryContainer = Color(0xFF0C4A6E),
        lightSecondary = Color(0xFF0D9488),
        lightSecondaryContainer = Color(0xFFCCFBF1),
        lightOnSecondaryContainer = Color(0xFF134E4A),
        darkPrimary = Color(0xFF38BDF8),
        darkOnPrimary = Color(0xFF002438),
        darkPrimaryContainer = Color(0xFF0C4A6E),
        darkOnPrimaryContainer = Color(0xFFBAE6FD),
        darkSecondary = Color(0xFF2DD4BF),
        darkSecondaryContainer = Color(0xFF115E59),
        darkOnSecondaryContainer = Color(0xFF99F6E4)
    )

    AppAccentPalette.VIOLET -> AccentColorSet(
        lightPrimary = Color(0xFF7C3AED),
        lightOnPrimary = Color.White,
        lightPrimaryContainer = Color(0xFFEDE9FE),
        lightOnPrimaryContainer = Color(0xFF3B0764),
        lightSecondary = Color(0xFFDB2777),
        lightSecondaryContainer = Color(0xFFFCE7F3),
        lightOnSecondaryContainer = Color(0xFF831843),
        darkPrimary = Color(0xFFA78BFA),
        darkOnPrimary = Color(0xFF21074A),
        darkPrimaryContainer = Color(0xFF4C1D95),
        darkOnPrimaryContainer = Color(0xFFDDD6FE),
        darkSecondary = Color(0xFFF472B6),
        darkSecondaryContainer = Color(0xFF831843),
        darkOnSecondaryContainer = Color(0xFFFBCFE8)
    )

    AppAccentPalette.CORAL -> AccentColorSet(
        lightPrimary = Color(0xFFEA580C),
        lightOnPrimary = Color.White,
        lightPrimaryContainer = Color(0xFFFFEDD5),
        lightOnPrimaryContainer = Color(0xFF7C2D12),
        lightSecondary = Color(0xFF0284C7),
        lightSecondaryContainer = Color(0xFFE0F2FE),
        lightOnSecondaryContainer = Color(0xFF0C4A6E),
        darkPrimary = Color(0xFFFB923C),
        darkOnPrimary = Color(0xFF3B1300),
        darkPrimaryContainer = Color(0xFF7C2D12),
        darkOnPrimaryContainer = Color(0xFFFED7AA),
        darkSecondary = Color(0xFF38BDF8),
        darkSecondaryContainer = Color(0xFF0C4A6E),
        darkOnSecondaryContainer = Color(0xFFBAE6FD)
    )

    AppAccentPalette.AMBER -> AccentColorSet(
        lightPrimary = Color(0xFFB45309),
        lightOnPrimary = Color.White,
        lightPrimaryContainer = Color(0xFFFEF3C7),
        lightOnPrimaryContainer = Color(0xFF78350F),
        lightSecondary = Color(0xFF059669),
        lightSecondaryContainer = Color(0xFFD1FAE5),
        lightOnSecondaryContainer = Color(0xFF064E3B),
        darkPrimary = Color(0xFFFBBF24),
        darkOnPrimary = Color(0xFF362100),
        darkPrimaryContainer = Color(0xFF78350F),
        darkOnPrimaryContainer = Color(0xFFFDE68A),
        darkSecondary = Color(0xFF34D399),
        darkSecondaryContainer = Color(0xFF065F46),
        darkOnSecondaryContainer = Color(0xFFA7F3D0)
    )

    AppAccentPalette.CRIMSON -> AccentColorSet(
        lightPrimary = Color(0xFFE11D48),
        lightOnPrimary = Color.White,
        lightPrimaryContainer = Color(0xFFFFE4E6),
        lightOnPrimaryContainer = Color(0xFF881337),
        lightSecondary = Color(0xFF4F46E5),
        lightSecondaryContainer = Color(0xFFE0E7FF),
        lightOnSecondaryContainer = Color(0xFF312E81),
        darkPrimary = Color(0xFFFB7185),
        darkOnPrimary = Color(0xFF3D0312),
        darkPrimaryContainer = Color(0xFF881337),
        darkOnPrimaryContainer = Color(0xFFFECDD3),
        darkSecondary = Color(0xFF818CF8),
        darkSecondaryContainer = Color(0xFF312E81),
        darkOnSecondaryContainer = Color(0xFFC7D2FE)
    )
}

private fun buildColorScheme(darkTheme: Boolean, palette: AppAccentPalette): ColorScheme {
    val accent = accentSetFor(palette)
    return if (darkTheme) {
        darkColorScheme(
            primary = accent.darkPrimary,
            onPrimary = accent.darkOnPrimary,
            primaryContainer = accent.darkPrimaryContainer,
            onPrimaryContainer = accent.darkOnPrimaryContainer,
            secondary = accent.darkSecondary,
            onSecondary = CyanOnSecondaryDark,
            secondaryContainer = accent.darkSecondaryContainer,
            onSecondaryContainer = accent.darkOnSecondaryContainer,
            tertiary = AmberTertiaryDark,
            tertiaryContainer = AmberContainerDark,
            background = ObsidianBg,
            onBackground = TextPrimaryDark,
            surface = ObsidianSurface,
            onSurface = TextPrimaryDark,
            surfaceVariant = ObsidianSurfaceHigh,
            onSurfaceVariant = TextSecondaryDark,
            surfaceContainerLowest = ObsidianBg,
            surfaceContainerLow = ObsidianSurface,
            surfaceContainer = ObsidianSurfaceHigh,
            surfaceContainerHigh = ObsidianSurfaceHighest,
            outline = OutlineDark,
            outlineVariant = OutlineDark.copy(alpha = 0.6f),
            error = ErrorRedDark
        )
    } else {
        lightColorScheme(
            primary = accent.lightPrimary,
            onPrimary = accent.lightOnPrimary,
            primaryContainer = accent.lightPrimaryContainer,
            onPrimaryContainer = accent.lightOnPrimaryContainer,
            secondary = accent.lightSecondary,
            onSecondary = Color.White,
            secondaryContainer = accent.lightSecondaryContainer,
            onSecondaryContainer = accent.lightOnSecondaryContainer,
            tertiary = AmberTertiaryLight,
            tertiaryContainer = AmberContainerLight,
            background = PorcelainBg,
            onBackground = TextPrimaryLight,
            surface = PorcelainSurface,
            onSurface = TextPrimaryLight,
            surfaceVariant = PorcelainSurfaceHigh,
            onSurfaceVariant = TextSecondaryLight,
            surfaceContainerLowest = PorcelainSurface,
            surfaceContainerLow = PorcelainBg,
            surfaceContainer = PorcelainSurfaceHigh,
            surfaceContainerHigh = PorcelainSurfaceHighest,
            outline = OutlineLight,
            outlineVariant = OutlineLight.copy(alpha = 0.7f),
            error = ErrorRedLight
        )
    }
}

val DroidHubShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DroidHubTheme(
    darkTheme: Boolean = false,
    accentPalette: AppAccentPalette = AppAccentPalette.EMERALD,
    content: @Composable () -> Unit
) {
    val colorScheme = buildColorScheme(darkTheme = darkTheme, palette = accentPalette)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = DroidHubTypography,
        shapes = DroidHubShapes,
        content = content
    )
}
