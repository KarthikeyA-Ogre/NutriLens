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
import com.example.nutrilens.ui.theme.LocalAppearanceConfig
import com.example.nutrilens.ui.theme.LocalNutriColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Monochrome silk-light ambient backdrop designed to refract crisply through Haze Liquid Glass.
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
    val t1 = if (appearance.animateBackground) t1Raw else 0.4f
    val t2 = if (appearance.animateBackground) t2Raw else 1.2f
    val t3 = if (appearance.animateBackground) t3Raw else 2.1f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgBase)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Strong crisp tonal gradients so glass edges visibly refract light like iOS 26
            val c1 = Offset(w * (0.20f + 0.16f * cos(t1)), h * (0.14f + 0.09f * sin(t1)))
            val c2 = Offset(w * (0.86f + 0.12f * sin(t2)), h * (0.42f + 0.15f * cos(t2)))
            val c3 = Offset(w * (0.30f + 0.20f * cos(t3 + 1.1f)), h * (0.84f + 0.09f * sin(t3 + 0.5f)))
            val c4 = Offset(w * (0.72f + 0.10f * cos(t1 + 2.4f)), h * (0.18f + 0.12f * sin(t2 + 1.5f)))

            val intensity = appearance.gradientIntensity.coerceIn(0f, 1f)
            val orb1Color = (if (colors.isDark) Color.White.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.16f)).let { it.copy(alpha = it.alpha * intensity) }
            val orb2Color = (if (colors.isDark) Color(0xFF94A3B8).copy(alpha = 0.24f) else Color(0xFF3F3F46).copy(alpha = 0.18f)).let { it.copy(alpha = it.alpha * intensity) }
            val orb3Color = (if (colors.isDark) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.90f)).let { it.copy(alpha = it.alpha * intensity) }
            val orb4Color = (if (colors.isDark) Color(0xFF52525B).copy(alpha = 0.36f) else Color(0xFF71717A).copy(alpha = 0.16f)).let { it.copy(alpha = it.alpha * intensity) }

            drawCircle(
                brush = Brush.radialGradient(listOf(orb1Color, Color.Transparent), center = c1, radius = w * 0.72f),
                radius = w * 0.72f,
                center = c1
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(orb2Color, Color.Transparent), center = c2, radius = w * 0.78f),
                radius = w * 0.78f,
                center = c2
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(orb3Color, Color.Transparent), center = c3, radius = w * 0.74f),
                radius = w * 0.74f,
                center = c3
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(orb4Color, Color.Transparent), center = c4, radius = w * 0.60f),
                radius = w * 0.60f,
                center = c4
            )
        }
    }
}
