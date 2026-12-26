package com.example.nutrilens.ui.theme

import android.app.Activity
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class GlassPreset(val label: String, val darkAlpha: Float, val lightAlpha: Float) {
    CLEAR("Liquid", 0.08f, 0.24f),      // Authentic crystal-clear haze-glass refraction
    FROSTED("Blur", 0.18f, 0.62f),      // haze-blur tunable backdrop blur
    SOLID("Minimal", 0.50f, 0.92f)      // clean matte surface
}

enum class SpringFeel(val label: String, val damping: Float, val stiffness: Float) {
    SMOOTH("Smooth", Spring.DampingRatioNoBouncy, Spring.StiffnessLow),
    BALANCED("Balanced", Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow),
    SNAPPY("Snappy", Spring.DampingRatioLowBouncy, Spring.StiffnessMedium)
}

data class AppearanceConfig(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val glassPreset: GlassPreset = GlassPreset.CLEAR,
    val cornerRadiusDp: Float = 28f,
    val glassOpacity: Float = 0.08f,
    val blurRadiusDp: Float = 22f,
    val rimWidthDp: Float = 0.0f,
    val gradientIntensity: Float = 0.95f,
    val springFeel: SpringFeel = SpringFeel.BALANCED,
    val animateBackground: Boolean = true,
    val showSpecularRim: Boolean = true,
    val soundFeedback: Boolean = true,
    val hapticFeedback: Boolean = true
)

val LocalAppearanceConfig = staticCompositionLocalOf { AppearanceConfig() }

data class NutriColors(
    val isDark: Boolean,
    val glassFill: Color,
    val glassFallback: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val bgBase: Color,
    val blob1: Color,
    val blob2: Color,
    val blob3: Color
)

val LocalNutriColors = staticCompositionLocalOf {
    NutriColors(
        isDark = true,
        glassFill = DarkGlassFill,
        glassFallback = DarkGlassFallback,
        glassBorderTop = DarkGlassBorderTop,
        glassBorderBottom = DarkGlassBorderBottom,
        textPrimary = DarkTextPrimary,
        textSecondary = DarkTextSecondary,
        textTertiary = DarkTextTertiary,
        bgBase = DarkBgBase,
        blob1 = Color(0xFFFFFFFF).copy(alpha = 0.16f),
        blob2 = Color(0xFF71717A).copy(alpha = 0.24f),
        blob3 = Color(0xFF27272A).copy(alpha = 0.42f)
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF09090B),
    secondary = Color(0xFFD4D4D8),
    onSecondary = Color(0xFF09090B),
    tertiary = Color(0xFFA1A1AA),
    background = DarkBgBase,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = Color(0xFF27272A),
    onSurfaceVariant = DarkTextSecondary,
    error = Color(0xFFE4E4E7),
    onError = Color(0xFF09090B)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF09090B),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF3F3F46),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFF71717A),
    background = LightBgBase,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = Color(0xFFE4E4E7),
    onSurfaceVariant = LightTextSecondary,
    error = Color(0xFF27272A),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun NutriLensTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    appearance: AppearanceConfig = AppearanceConfig(themeMode = themeMode),
    content: @Composable () -> Unit
) {
    val darkTheme = when (appearance.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val nutriColors = if (darkTheme) {
        NutriColors(
            isDark = true,
            glassFill = DarkGlassFill,
            glassFallback = DarkGlassFallback,
            glassBorderTop = DarkGlassBorderTop,
            glassBorderBottom = DarkGlassBorderBottom,
            textPrimary = DarkTextPrimary,
            textSecondary = DarkTextSecondary,
            textTertiary = DarkTextTertiary,
            bgBase = DarkBgBase,
            blob1 = Color(0xFFFFFFFF).copy(alpha = 0.16f),
            blob2 = Color(0xFF71717A).copy(alpha = 0.24f),
            blob3 = Color(0xFF27272A).copy(alpha = 0.42f)
        )
    } else {
        NutriColors(
            isDark = false,
            glassFill = LightGlassFill,
            glassFallback = LightGlassFallback,
            glassBorderTop = LightGlassBorderTop,
            glassBorderBottom = LightGlassBorderBottom,
            textPrimary = LightTextPrimary,
            textSecondary = LightTextSecondary,
            textTertiary = LightTextTertiary,
            bgBase = LightBgBase,
            blob1 = Color(0xFF000000).copy(alpha = 0.10f),
            blob2 = Color(0xFF71717A).copy(alpha = 0.14f),
            blob3 = Color(0xFFFFFFFF).copy(alpha = 0.55f)
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalNutriColors provides nutriColors,
        LocalAppearanceConfig provides appearance
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
