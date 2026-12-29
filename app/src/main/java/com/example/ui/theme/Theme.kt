package com.example.ui.theme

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
data class AlgoSemanticColors(
    val easy: Color,
    val easyContainer: Color,
    val medium: Color,
    val mediumContainer: Color,
    val hard: Color,
    val hardContainer: Color,
    val review: Color,
    val reviewContainer: Color,
    val aiAccent: Color,
    val aiContainer: Color,
    val borderSubtle: Color,
    val heatLevel0: Color,
    val heatLevel1: Color,
    val heatLevel2: Color,
    val heatLevel3: Color,
    val heatLevel4: Color,
    val isDark: Boolean
)

private val DarkSemanticColors = AlgoSemanticColors(
    easy = EmeraldPrimary,
    easyContainer = Color(0xFF0A2E23),
    medium = AmberSecondary,
    mediumContainer = Color(0xFF332106),
    hard = RoseError,
    hardContainer = Color(0xFF360F19),
    review = IndigoAccent,
    reviewContainer = Color(0xFF1E224A),
    aiAccent = CyanTertiary,
    aiContainer = Color(0xFF0C2A3D),
    borderSubtle = ObsidianBorder,
    heatLevel0 = Color(0xFF182235),
    heatLevel1 = Color(0xFF064E3B),
    heatLevel2 = Color(0xFF047857),
    heatLevel3 = Color(0xFF10B981),
    heatLevel4 = Color(0xFF34D399),
    isDark = true
)

private val LightSemanticColors = AlgoSemanticColors(
    easy = EmeraldLightPrimary,
    easyContainer = EmeraldLightContainer,
    medium = AmberLightSecondary,
    mediumContainer = AmberLightContainer,
    hard = RoseLightError,
    hardContainer = RoseLightContainer,
    review = Color(0xFF4F46E5),
    reviewContainer = Color(0xFFE0E7FF),
    aiAccent = CyanLightTertiary,
    aiContainer = CyanLightContainer,
    borderSubtle = LightBorder,
    heatLevel0 = Color(0xFFE2E8F0),
    heatLevel1 = Color(0xFFA7F3D0),
    heatLevel2 = Color(0xFF34D399),
    heatLevel3 = Color(0xFF059669),
    heatLevel4 = Color(0xFF047857),
    isDark = false
)

val LocalAlgoColors = staticCompositionLocalOf { DarkSemanticColors }

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color(0xFF032117),
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = AmberSecondary,
    onSecondary = Color(0xFF2B1300),
    secondaryContainer = AmberSecondaryContainer,
    onSecondaryContainer = AmberOnContainer,
    tertiary = CyanTertiary,
    onTertiary = Color(0xFF032233),
    tertiaryContainer = CyanTertiaryContainer,
    onTertiaryContainer = CyanOnContainer,
    error = RoseError,
    onError = Color.White,
    errorContainer = RoseErrorContainer,
    onErrorContainer = RoseOnContainer,
    background = ObsidianCanvas,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = ObsidianTextSecondary,
    surfaceContainerLowest = ObsidianCanvas,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = Color(0xFF2D3B56),
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1E293B)
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldLightPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldLightContainer,
    onPrimaryContainer = EmeraldLightOnContainer,
    secondary = AmberLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = AmberLightContainer,
    onSecondaryContainer = AmberLightOnContainer,
    tertiary = CyanLightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = CyanLightContainer,
    onTertiaryContainer = CyanLightOnContainer,
    error = RoseLightError,
    onError = Color.White,
    errorContainer = RoseLightContainer,
    onErrorContainer = RoseLightOnContainer,
    background = LightCanvas,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = Color(0xFFE2E8F0)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AlgoPulseTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalAlgoColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
