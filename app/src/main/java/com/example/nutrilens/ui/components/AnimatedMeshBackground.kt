package com.example.nutrilens.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import com.example.nutrilens.ui.theme.LocalAppearanceConfig
import com.example.nutrilens.ui.theme.LocalNutriColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-contrast monochrome sculptural light backdrop crafted specifically for
 * optical refraction through Haze 2.2 Liquid Glass lenses.
 */
@Composable
fun AnimatedMeshBackground(modifier: Modifier = Modifier) {
    val colors = LocalNutriColors.current
    val appearance = LocalAppearanceConfig.current
    val transition = rememberInfiniteTransition(label = "liquid_mesh_bg")

    val t1Raw by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 19000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb1"
    )
    val t2Raw by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 25000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb2"
    )
    val t3Raw by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb3"
    )
    val t1 = if (appearance.animateBackground) t1Raw else 0.5f
    val t2 = if (appearance.animateBackground) t2Raw else 1.4f
    val t3 = if (appearance.animateBackground) t3Raw else 2.2f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (colors.isDark) Color(0xFF000000) else Color(0xFFEAECEF))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { }
        ) {
            val w = size.width
            val h = size.height
            val intensity = appearance.gradientIntensity.coerceIn(0f, 1f)

            // Three GPU-light luminous pools crafted for optical glass refraction without overdraw
            val c1 = Offset(w * (0.18f + 0.14f * cos(t1)), h * (0.14f + 0.08f * sin(t1)))
            val c2 = Offset(w * (0.85f + 0.12f * sin(t2)), h * (0.42f + 0.14f * cos(t2)))
            val c3 = Offset(w * (0.28f + 0.18f * cos(t3 + 1.1f)), h * (0.78f + 0.09f * sin(t3 + 0.5f)))

            val bright = Color.White
            val mid = if (colors.isDark) Color(0xFF71717A) else Color(0xFF18181B)

            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to bright.copy(alpha = (if (colors.isDark) 0.42f else 0.95f) * intensity),
                        0.45f to bright.copy(alpha = (if (colors.isDark) 0.14f else 0.45f) * intensity),
                        1.0f to Color.Transparent
                    ),
                    center = c1,
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = c1
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to mid.copy(alpha = (if (colors.isDark) 0.46f else 0.30f) * intensity),
                        0.55f to mid.copy(alpha = (if (colors.isDark) 0.16f else 0.10f) * intensity),
                        1.0f to Color.Transparent
                    ),
                    center = c2,
                    radius = w * 0.68f
                ),
                radius = w * 0.68f,
                center = c2
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to bright.copy(alpha = (if (colors.isDark) 0.34f else 0.90f) * intensity),
                        0.52f to bright.copy(alpha = (if (colors.isDark) 0.09f else 0.35f) * intensity),
                        1.0f to Color.Transparent
                    ),
                    center = c3,
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = c3
            )
        }
    }
}
