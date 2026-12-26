package com.example.nutrilens.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutrilens.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Animated monochrome Liquid Glass reveal played briefly over the app launch.
 */
@Composable
fun NutriLensSplashOverlay(
    visible: Boolean,
    onFinished: () -> Unit
) {
    val logoScale = remember { Animatable(0.72f) }
    val logoAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(18f) }
    val textAlpha = remember { Animatable(0f) }
    val haloProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, tween(200, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        launch {
            haloProgress.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        }
        delay(80)
        launch {
            textAlpha.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
        }
        launch {
            textOffsetY.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
        }
        delay(340)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(tween(240)) + scaleOut(targetScale = 1.04f, animationSpec = tween(240))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF000000)),
            contentAlignment = Alignment.Center
        ) {
            // Luminous radial halo & expanding glass ripple rings
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = haloProgress.value
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to Color.White.copy(alpha = 0.22f * (0.4f + 0.6f * p)),
                            0.42f to Color.White.copy(alpha = 0.06f),
                            1.0f to Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * (0.42f + 0.22f * p)
                    ),
                    radius = size.minDimension * (0.42f + 0.22f * p),
                    center = center
                )

                // Inner expanding ring
                drawCircle(
                    color = Color.White.copy(alpha = (1f - p) * 0.28f),
                    radius = size.minDimension * (0.14f + 0.24f * p),
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                // Outer staggered ring
                val p2 = (p - 0.18f).coerceIn(0f, 1f)
                if (p2 > 0f) {
                    drawCircle(
                        color = Color.White.copy(alpha = (1f - p2) * 0.16f),
                        radius = size.minDimension * (0.18f + 0.36f * p2),
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Monochrome glass lens emblem
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .graphicsLayer {
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                            alpha = logoAlpha.value
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.18f),
                                    Color.White.copy(alpha = 0.04f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.65f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.White.copy(alpha = 0.35f)
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_nutrilens_mark),
                        contentDescription = "NutriLens logo",
                        tint = Color.White,
                        modifier = Modifier.size(56.dp)
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .graphicsLayer {
                            translationY = textOffsetY.value
                        }
                        .alpha(textAlpha.value)
                ) {
                    Text(
                        text = "NutriLens",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "OPTICAL NUTRITION TRACKER",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.58f),
                        letterSpacing = 2.4.sp
                    )
                }
            }
        }
    }
}
