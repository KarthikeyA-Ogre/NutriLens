package com.example.nutrilens.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.nutrilens.ui.theme.LocalNutriColors

@Composable
fun CalorieRing(
    consumed: Int,
    goal: Int,
    modifier: Modifier = Modifier,
    size: Dp = 196.dp,
    strokeWidth: Dp = 18.dp
) {
    val colors = LocalNutriColors.current
    val safeGoal = goal.coerceAtLeast(1)
    val rawProgress = consumed.toFloat() / safeGoal.toFloat()
    val clampedProgress = rawProgress.coerceIn(0f, 1f)
    val isOver = consumed > goal

    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessVeryLow
        ),
        label = "ring_progress"
    )
    val animatedRemaining by animateIntAsState(
        targetValue = kotlin.math.abs(goal - consumed),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "ring_remaining"
    )

    val trackColor = if (colors.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.10f)
    val arcColors = if (colors.isDark) {
        if (isOver) listOf(Color(0xFFA1A1AA), Color(0xFF52525B))
        else listOf(Color(0xFFFFFFFF), Color(0xFFA1A1AA))
    } else {
        if (isOver) listOf(Color(0xFF52525B), Color(0xFF71717A))
        else listOf(Color(0xFF09090B), Color(0xFF52525B))
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)

            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            if (animatedProgress > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(arcColors),
                    startAngle = 135f,
                    sweepAngle = 270f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (isOver) "OVER BY" else "REMAINING",
                style = MaterialTheme.typography.labelSmall,
                color = if (isOver) colors.textPrimary else colors.textSecondary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "$animatedRemaining",
                style = MaterialTheme.typography.displayLarge,
                color = colors.textPrimary
            )
            Text(
                text = "kcal",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textTertiary
            )
        }
    }
}
