package com.example.nutrilens.ui.theme

import android.app.Activity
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
        blob1 = NutriEmerald.copy(alpha = 0.35f),
        blob2 = NutriTeal.copy(alpha = 0.28f),
        blob3 = NutriViolet.copy(alpha = 0.25f)
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = NutriEmeraldLight,
    onPrimary = Color(0xFF042F2E),
    secondary = NutriTeal,
    onSecondary = Color(0xFF082F49),
    tertiary = NutriAmber,
    background = DarkBgBase,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = DarkTextSecondary,
    error = NutriCoral,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = NutriEmerald,
    onPrimary = Color.White,
    secondary = Color(0xFF0891B2),
    onSecondary = Color.White,
    tertiary = Color(0xFFD97706),
    background = LightBgBase,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = LightTextSecondary,
    error = Color(0xFFE11D48),
    onError = Color.White
)

@Composable
fun NutriLensTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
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
            blob1 = NutriEmerald.copy(alpha = 0.36f),
            blob2 = NutriTeal.copy(alpha = 0.28f),
            blob3 = NutriViolet.copy(alpha = 0.24f)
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
            blob1 = NutriEmerald.copy(alpha = 0.24f),
            blob2 = NutriSky.copy(alpha = 0.26f),
            blob3 = NutriAmber.copy(alpha = 0.16f)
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

    CompositionLocalProvider(LocalNutriColors provides nutriColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
