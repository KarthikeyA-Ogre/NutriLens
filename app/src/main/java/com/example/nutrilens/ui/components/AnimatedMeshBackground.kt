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
import com.example.nutrilens.ui.theme.LocalNutriColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedMeshBackground(modifier: Modifier = Modifier) {
    val colors = LocalNutriColors.current
    val transition = rememberInfiniteTransition(label = "mesh_bg")

    val t1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blob1"
    )
    val t2 by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blob2"
    )
    val t3 by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 21000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blob3"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgBase)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val c1 = Offset(
                x = w * (0.25f + 0.14f * cos(t1)),
                y = h * (0.18f + 0.10f * sin(t1))
            )
            val c2 = Offset(
                x = w * (0.78f + 0.12f * sin(t2)),
                y = h * (0.45f + 0.14f * cos(t2))
            )
            val c3 = Offset(
                x = w * (0.35f + 0.18f * cos(t3 + 1.2f)),
                y = h * (0.82f + 0.10f * sin(t3 + 0.6f))
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.blob1, Color.Transparent),
                    center = c1,
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = c1
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.blob2, Color.Transparent),
                    center = c2,
                    radius = w * 0.80f
                ),
                radius = w * 0.80f,
                center = c2
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.blob3, Color.Transparent),
                    center = c3,
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = c3
            )
        }
    }
}
