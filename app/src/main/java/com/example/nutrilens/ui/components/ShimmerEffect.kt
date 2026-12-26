package com.example.nutrilens.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.nutrilens.ui.theme.LocalNutriColors

/**
 * Subtle monochrome diagonal light-sweep shimmer for loading placeholders.
 */
fun Modifier.liquidShimmer(
    shape: Shape = RoundedCornerShape(10.dp),
    durationMillis: Int = 1250
): Modifier = composed {
    val colors = LocalNutriColors.current
    val transition = rememberInfiniteTransition(label = "liquid_shimmer")
    val progress by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    val base = if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
    val peak = if (colors.isDark) Color.White.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.14f)
    val brush = Brush.linearGradient(
        colors = listOf(base, peak, base),
        start = Offset(progress * 320f, 0f),
        end = Offset((progress + 0.8f) * 320f, 120f)
    )
    this
        .clip(shape)
        .background(brush)
}
