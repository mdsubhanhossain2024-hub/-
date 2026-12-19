package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class BroadcastExtendedColors(
    val liveRed: Color,
    val liveRedContainer: Color,
    val goldAccent: Color,
    val goldContainer: Color,
    val signalBlue: Color,
    val cardElevated: Color,
    val mutedText: Color,
    val scrimBottom: Color
)

val LocalBroadcastColors = staticCompositionLocalOf {
    BroadcastExtendedColors(
        liveRed = LiveCrimson,
        liveRedContainer = LiveCrimsonDark,
        goldAccent = HarvestGold,
        goldContainer = GoldContainer,
        signalBlue = SkySignal,
        cardElevated = ElevatedCard,
        mutedText = InkMuted,
        scrimBottom = ObsidianBg
    )
}

private val BroadcastDarkColors = darkColorScheme(
    primary = BangladeshEmerald,
    onPrimary = OnEmerald,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldBright,
    secondary = HarvestGold,
    onSecondary = OnGold,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = HarvestGold,
    tertiary = LiveCrimson,
    onTertiary = Color.White,
    tertiaryContainer = LiveCrimsonDark,
    onTertiaryContainer = Color(0xFFFFDADA),
    background = ObsidianBg,
    onBackground = InkPrimary,
    surface = DeepForestSurface,
    onSurface = InkPrimary,
    surfaceVariant = HighSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = DeepForestSurface,
    surfaceContainer = ElevatedCard,
    surfaceContainerHigh = HighSurface,
    surfaceContainerHighest = Color(0xFF283C37),
    outline = SubtleOutline,
    outlineVariant = HairlineOutline,
    error = LiveCrimson,
    onError = Color.White
)

private val BroadcastLightColors = lightColorScheme(
    primary = DeepEmeraldLight,
    onPrimary = Color.White,
    primaryContainer = DeepEmeraldLightContainer,
    onPrimaryContainer = Color(0xFF013121),
    secondary = Color(0xFFB45309),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF451A03),
    tertiary = Color(0xFFDC2626),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEE2E2),
    onTertiaryContainer = Color(0xFF7F1D1D),
    background = PaperBg,
    onBackground = LightInkPrimary,
    surface = PaperSurface,
    onSurface = LightInkPrimary,
    surfaceVariant = PaperHigh,
    onSurfaceVariant = LightInkSecondary,
    surfaceContainerLowest = PaperSurface,
    surfaceContainerLow = Color(0xFFF8FAF9),
    surfaceContainer = PaperCard,
    surfaceContainerHigh = PaperHigh,
    surfaceContainerHighest = Color(0xFFCFE0DA),
    outline = PaperOutline,
    outlineVariant = Color(0xFFD6E3DE),
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val BroadcastShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun JhenaigatiTvTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BroadcastDarkColors else BroadcastLightColors
    val extendedColors = if (darkTheme) {
        BroadcastExtendedColors(
            liveRed = LiveCrimson,
            liveRedContainer = LiveCrimsonDark,
            goldAccent = HarvestGold,
            goldContainer = GoldContainer,
            signalBlue = SkySignal,
            cardElevated = ElevatedCard,
            mutedText = InkMuted,
            scrimBottom = ObsidianBg
        )
    } else {
        BroadcastExtendedColors(
            liveRed = Color(0xFFDC2626),
            liveRedContainer = Color(0xFFFEE2E2),
            goldAccent = Color(0xFFD97706),
            goldContainer = Color(0xFFFEF3C7),
            signalBlue = Color(0xFF0284C7),
            cardElevated = PaperSurface,
            mutedText = LightInkMuted,
            scrimBottom = Color(0xFF0B1512)
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalBroadcastColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = JhenaigatiTypography,
            shapes = BroadcastShapes,
            content = content
        )
    }
}

object BroadcastTheme {
    val extras: BroadcastExtendedColors
        @Composable get() = LocalBroadcastColors.current
}
