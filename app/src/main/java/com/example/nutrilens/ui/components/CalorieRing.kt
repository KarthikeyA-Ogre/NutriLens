package com.example.nutrilens.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.nutrilens.ui.theme.LocalNutriColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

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

    // Animate smoothly up from 0 when entering Home so the meter feels alive immediately
    var hasAppeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { hasAppeared = true }

    val pulseScale = remember { Animatable(1f) }
    LaunchedEffect(consumed) {
        if (hasAppeared) {
            pulseScale.snapTo(1.045f)
            pulseScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val targetProgress = if (hasAppeared) clampedProgress else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessVeryLow
        ),
        label = "ring_progress"
    )
    val animatedRemaining by animateIntAsState(
        targetValue = if (hasAppeared) abs(goal - consumed) else goal,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "ring_remaining"
    )
    val animatedPct by animateIntAsState(
        targetValue = if (hasAppeared) (rawProgress * 100).roundToInt().coerceAtLeast(0) else 0,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "ring_pct"
    )

    val trackColor = if (colors.isDark) Color.White.copy(alpha = 0.13f) else Color.Black.copy(alpha = 0.09f)
    val tickColor = if (colors.isDark) Color.White.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.18f)
    val primaryInk = if (colors.isDark) Color.White else Color(0xFF09090B)
    val secondaryInk = if (colors.isDark) Color(0xFFA1A1AA) else Color(0xFF52525B)
    val arcColors = if (isOver) {
        listOf(secondaryInk, primaryInk.copy(alpha = 0.72f))
    } else {
        listOf(primaryInk, secondaryInk)
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pulseScale.value
                scaleY = pulseScale.value
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val ringInset = strokePx * 0.72f
            val arcSize = Size(this.size.width - ringInset * 2f, this.size.height - ringInset * 2f)
            val topLeft = Offset(ringInset, ringInset)
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = arcSize.width / 2f

            // Precision outer dial ticks (every 10% along the 270° meter arc)
            val tickRadius = radius + strokePx * 0.62f
            for (i in 0..20) {
                val deg = 135.0 + (270.0 * i / 20.0)
                val rad = deg * PI / 180.0
                val isMajor = i % 5 == 0
                val len = if (isMajor) 5.dp.toPx() else 2.5.dp.toPx()
                val start = Offset(
                    center.x + ((tickRadius - len) * cos(rad)).toFloat(),
                    center.y + ((tickRadius - len) * sin(rad)).toFloat()
                )
                val end = Offset(
                    center.x + (tickRadius * cos(rad)).toFloat(),
                    center.y + (tickRadius * sin(rad)).toFloat()
                )
                drawLine(
                    color = if (i / 20f <= animatedProgress && animatedProgress > 0.01f) {
                        primaryInk.copy(alpha = if (isMajor) 0.70f else 0.38f)
                    } else {
                        tickColor.copy(alpha = if (isMajor) 0.65f else 0.30f)
                    },
                    start = start,
                    end = end,
                    strokeWidth = if (isMajor) 1.6.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Recessed track arc
            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Active luminous sweep arc + leading tip dot
            val sweep = 270f * animatedProgress.coerceIn(0f, 1f)
            if (animatedProgress > 0.004f) {
                drawArc(
                    brush = Brush.sweepGradient(arcColors, center = center),
                    startAngle = 135f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                val headRad = (135.0 + sweep) * PI / 180.0
                val headCenter = Offset(
                    center.x + (radius * cos(headRad)).toFloat(),
                    center.y + (radius * sin(headRad)).toFloat()
                )
                drawCircle(
                    color = primaryInk.copy(alpha = 0.25f),
                    radius = strokePx * 0.78f,
                    center = headCenter
                )
                drawCircle(
                    color = if (colors.isDark) Color(0xFF09090B) else Color.White,
                    radius = strokePx * 0.28f,
                    center = headCenter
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
                text = "kcal • $animatedPct%",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textTertiary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
