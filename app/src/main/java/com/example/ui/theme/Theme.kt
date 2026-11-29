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
import com.example.data.model.KokizThemeMode

@Immutable
data class KokizExtendedColors(
    val themeMode: KokizThemeMode = KokizThemeMode.WARM_LINEN,
    val isDark: Boolean = false,
    val obsidianDeep: Color = LinenCanvasDeep,
    val obsidianBase: Color = LinenCanvasBase,
    val obsidianIndigo: Color = LinenCanvasSecondary,
    val surfaceCard: Color = LinenSurfaceCard,
    val surfaceElevated: Color = LinenSurfaceElevated,
    val surfaceHighlight: Color = LinenSurfaceHighlight,
    val surfaceOutline: Color = LinenSurfaceOutline,
    val surfaceOutlineSubtle: Color = LinenSurfaceOutlineSubtle,
    val violet: Color = LinenVioletPrimary,
    val violetBright: Color = LinenVioletBright,
    val violetContainer: Color = LinenVioletContainer,
    val cyan: Color = LinenCyanPrimary,
    val cyanBright: Color = LinenCyanBright,
    val cyanContainer: Color = LinenCyanContainer,
    val amber: Color = LinenAmberPrimary,
    val amberBright: Color = LinenAmberBright,
    val amberContainer: Color = LinenAmberContainer,
    val success: Color = LinenEmeraldSuccess,
    val successContainer: Color = LinenEmeraldContainer,
    val danger: Color = LinenRoseError,
    val dangerContainer: Color = LinenRoseContainer,
    val inkPrimary: Color = LinenInkPrimary,
    val inkSecondary: Color = LinenInkSecondary,
    val inkTertiary: Color = LinenInkTertiary
)

val KokizWarmLinenExtendedColors = KokizExtendedColors(
    themeMode = KokizThemeMode.WARM_LINEN,
    isDark = false
)

val KokizDarkExtendedColors = KokizExtendedColors(
    themeMode = KokizThemeMode.PURE_BLACK,
    isDark = true,
    obsidianDeep = ObsidianDeep,
    obsidianBase = ObsidianBase,
    obsidianIndigo = ObsidianIndigo,
    surfaceCard = SurfaceCard,
    surfaceElevated = SurfaceElevated,
    surfaceHighlight = SurfaceHighlight,
    surfaceOutline = SurfaceOutline,
    surfaceOutlineSubtle = SurfaceOutlineSubtle,
    violet = VioletPrimary,
    violetBright = VioletBright,
    violetContainer = VioletContainer,
    cyan = ElectricCyan,
    cyanBright = CyanBright,
    cyanContainer = CyanContainer,
    amber = SubtleAmber,
    amberBright = AmberBright,
    amberContainer = AmberContainer,
    success = EmeraldSuccess,
    successContainer = EmeraldContainer,
    danger = RoseError,
    dangerContainer = RoseContainer,
    inkPrimary = InkPrimary,
    inkSecondary = InkSecondary,
    inkTertiary = InkTertiary
)

val KokizLightExtendedColors = KokizExtendedColors(
    themeMode = KokizThemeMode.LIGHT,
    isDark = false,
    obsidianDeep = LightCanvasDeep,
    obsidianBase = LightCanvasBase,
    obsidianIndigo = LightCanvasIndigo,
    surfaceCard = LightSurfaceCard,
    surfaceElevated = LightSurfaceElevated,
    surfaceHighlight = LightSurfaceHighlight,
    surfaceOutline = LightSurfaceOutline,
    surfaceOutlineSubtle = LightSurfaceOutlineSubtle,
    violet = LightVioletPrimary,
    violetBright = LightVioletBright,
    violetContainer = LightVioletContainer,
    cyan = LightCyanPrimary,
    cyanBright = LightCyanBright,
    cyanContainer = LightCyanContainer,
    amber = LightAmberPrimary,
    amberBright = LightAmberBright,
    amberContainer = LightAmberContainer,
    success = LightEmeraldSuccess,
    successContainer = LightEmeraldContainer,
    danger = LightRoseError,
    dangerContainer = LightRoseContainer,
    inkPrimary = LightInkPrimary,
    inkSecondary = LightInkSecondary,
    inkTertiary = LightInkTertiary
)

val LocalKokizColors = staticCompositionLocalOf { KokizWarmLinenExtendedColors }

private val KokizWarmLinenColorScheme = lightColorScheme(
    primary = LinenVioletPrimary,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = LinenVioletContainer,
    onPrimaryContainer = LinenVioletBright,
    secondary = LinenCyanPrimary,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = LinenCyanContainer,
    onSecondaryContainer = LinenCyanBright,
    tertiary = LinenAmberPrimary,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = LinenAmberContainer,
    onTertiaryContainer = LinenAmberBright,
    background = LinenCanvasDeep,
    onBackground = LinenInkPrimary,
    surface = LinenCanvasBase,
    onSurface = LinenInkPrimary,
    surfaceVariant = LinenSurfaceCard,
    onSurfaceVariant = LinenInkSecondary,
    surfaceContainerLowest = LinenSurfaceCard,
    surfaceContainerLow = LinenCanvasBase,
    surfaceContainer = LinenCanvasSecondary,
    surfaceContainerHigh = LinenSurfaceHighlight,
    surfaceContainerHighest = LinenSurfaceOutlineSubtle,
    outline = LinenSurfaceOutline,
    outlineVariant = LinenSurfaceOutlineSubtle,
    error = LinenRoseError,
    onError = Color(0xFFFFFFFF),
    errorContainer = LinenRoseContainer,
    onErrorContainer = LinenRoseError
)

private val KokizDarkColorScheme = darkColorScheme(
    primary = VioletPrimary,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = VioletContainer,
    onPrimaryContainer = VioletBright,
    secondary = ElectricCyan,
    onSecondary = Color(0xFF000000),
    secondaryContainer = CyanContainer,
    onSecondaryContainer = CyanBright,
    tertiary = SubtleAmber,
    onTertiary = Color(0xFF000000),
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberBright,
    background = ObsidianDeep,
    onBackground = InkPrimary,
    surface = ObsidianBase,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ObsidianDeep,
    surfaceContainerLow = ObsidianBase,
    surfaceContainer = ObsidianIndigo,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = SurfaceHighlight,
    outline = SurfaceOutline,
    outlineVariant = SurfaceOutlineSubtle,
    error = RoseError,
    onError = Color(0xFFFFFFFF),
    errorContainer = RoseContainer,
    onErrorContainer = Color(0xFFFDA4AF)
)

private val KokizLightColorScheme = lightColorScheme(
    primary = LightVioletPrimary,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = LightVioletContainer,
    onPrimaryContainer = LightVioletBright,
    secondary = LightCyanPrimary,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = LightCyanContainer,
    onSecondaryContainer = LightCyanBright,
    tertiary = LightAmberPrimary,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = LightAmberContainer,
    onTertiaryContainer = LightAmberBright,
    background = LightCanvasDeep,
    onBackground = LightInkPrimary,
    surface = LightCanvasBase,
    onSurface = LightInkPrimary,
    surfaceVariant = LightSurfaceCard,
    onSurfaceVariant = LightInkSecondary,
    surfaceContainerLowest = LightSurfaceCard,
    surfaceContainerLow = LightCanvasBase,
    surfaceContainer = LightCanvasIndigo,
    surfaceContainerHigh = LightSurfaceHighlight,
    surfaceContainerHighest = LightSurfaceOutlineSubtle,
    outline = LightSurfaceOutline,
    outlineVariant = LightSurfaceOutlineSubtle,
    error = LightRoseError,
    onError = Color(0xFFFFFFFF),
    errorContainer = LightRoseContainer,
    onErrorContainer = LightRoseError
)

val KokizShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KokizTheme(
    themeMode: KokizThemeMode = KokizThemeMode.PURE_BLACK,
    content: @Composable () -> Unit
) {
    val extendedColors = when (themeMode) {
        KokizThemeMode.WARM_LINEN -> KokizWarmLinenExtendedColors
        KokizThemeMode.PURE_BLACK -> KokizDarkExtendedColors
        KokizThemeMode.LIGHT -> KokizLightExtendedColors
    }
    val colorScheme = when (themeMode) {
        KokizThemeMode.WARM_LINEN -> KokizWarmLinenColorScheme
        KokizThemeMode.PURE_BLACK -> KokizDarkColorScheme
        KokizThemeMode.LIGHT -> KokizLightColorScheme
    }

    CompositionLocalProvider(
        LocalKokizColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KokizTypography,
            shapes = KokizShapes,
            content = content
        )
    }
}

object KokizThemeTokens {
    val colors: KokizExtendedColors
        @Composable
        get() = LocalKokizColors.current
}
