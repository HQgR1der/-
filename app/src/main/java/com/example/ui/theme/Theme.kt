package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.domain.model.ThemePreference

@Immutable
data class SanctuarySemanticColors(
    val goldAccent: Color,
    val goldSoft: Color,
    val hairlineBorder: Color,
    val sandSurface: Color,
    val beigeSurface: Color,
    val translucentCard: Color,
    val heroScrimTop: Color,
    val heroScrimBottom: Color,
    val buddhismTint: Color,
    val buddhismContainer: Color,
    val hinduismTint: Color,
    val hinduismContainer: Color,
)

private val LightSanctuaryColors = SanctuarySemanticColors(
    goldAccent = SubtleGold,
    goldSoft = GoldContainer,
    hairlineBorder = HairlineLightGray,
    sandSurface = SubtleSand,
    beigeSurface = WarmBeige,
    translucentCard = PureWhiteSurface.copy(alpha = 0.94f),
    heroScrimTop = Color.Black.copy(alpha = 0.08f),
    heroScrimBottom = Color.Black.copy(alpha = 0.56f),
    buddhismTint = BuddhismSageInk,
    buddhismContainer = BuddhismSageContainer,
    hinduismTint = HinduismBronzeInk,
    hinduismContainer = HinduismSandContainer,
)

private val DarkSanctuaryColors = SanctuarySemanticColors(
    goldAccent = NightGoldAccent,
    goldSoft = NightGoldContainer,
    hairlineBorder = NightHairline,
    sandSurface = NightSandSurface,
    beigeSurface = NightSandSurfaceHigh,
    translucentCard = NightSanctuarySurface.copy(alpha = 0.92f),
    heroScrimTop = Color.Black.copy(alpha = 0.18f),
    heroScrimBottom = Color.Black.copy(alpha = 0.72f),
    buddhismTint = NightBuddhismInk,
    buddhismContainer = NightBuddhismContainer,
    hinduismTint = NightHinduismInk,
    hinduismContainer = NightHinduismContainer,
)

val LocalSanctuaryColors = staticCompositionLocalOf { LightSanctuaryColors }

private val LightColorScheme = lightColorScheme(
    primary = TerracottaCoral,
    onPrimary = PureWhiteSurface,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = WarmBronze,
    onSecondary = PureWhiteSurface,
    secondaryContainer = WarmBronzeContainer,
    onSecondaryContainer = OnWarmBronzeContainer,
    tertiary = SubtleGold,
    onTertiary = PureWhiteSurface,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = OnGoldContainer,
    background = WarmWhiteBg,
    onBackground = InkAlmostBlack,
    surface = PureWhiteSurface,
    onSurface = InkAlmostBlack,
    surfaceVariant = WarmGraySurface,
    onSurfaceVariant = InkMutedGray,
    surfaceContainerLowest = PureWhiteSurface,
    surfaceContainerLow = WarmGraySurface,
    surfaceContainer = WarmGraySurface,
    surfaceContainerHigh = WarmGrayHigh,
    outline = HairlineLightGray,
    outlineVariant = HairlineLightGray,
    error = ErrorTerracotta,
    onError = OnErrorWhite,
)

private val DarkColorScheme = darkColorScheme(
    primary = NightCoralAccent,
    onPrimary = NightSanctuaryBg,
    primaryContainer = NightCoralContainer,
    onPrimaryContainer = NightOnCoralContainer,
    secondary = NightBronzeAccent,
    onSecondary = NightSanctuaryBg,
    secondaryContainer = NightBronzeContainer,
    onSecondaryContainer = NightOnBronzeContainer,
    tertiary = NightGoldAccent,
    onTertiary = NightSanctuaryBg,
    tertiaryContainer = NightGoldContainer,
    onTertiaryContainer = NightOnGoldContainer,
    background = NightSanctuaryBg,
    onBackground = NightInkPrimary,
    surface = NightSanctuarySurface,
    onSurface = NightInkPrimary,
    surfaceVariant = NightSandSurface,
    onSurfaceVariant = NightInkSecondary,
    surfaceContainerLowest = NightSanctuaryBg,
    surfaceContainerLow = NightSanctuarySurface,
    surfaceContainer = NightSandSurface,
    surfaceContainerHigh = NightSandSurfaceHigh,
    outline = NightHairline,
    outlineVariant = NightHairline,
    error = NightError,
    onError = NightSanctuaryBg,
)

@Composable
fun ObitelTheme(
    themePreference: ThemePreference = ThemePreference.LIGHT,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themePreference) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme
    val sanctuaryColors = if (useDarkTheme) DarkSanctuaryColors else LightSanctuaryColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !useDarkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !useDarkTheme
            }
        }
    }

    CompositionLocalProvider(LocalSanctuaryColors provides sanctuaryColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ObitelTypography,
            shapes = ObitelShapes,
            content = content,
        )
    }
}
