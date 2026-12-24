package com.example.nutrilens.ui.components

import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.nutrilens.ui.theme.LocalNutriColors
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur

/**
 * Reusable Liquid Glass container used across NutriLens.
 * Uses real backdrop blur via Haze on Android 12+ and falls back to a tinted semi-opaque surface
 * on older Android versions.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    cornerRadius: Dp = 28.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    tintColor: Color? = null,
    elevation: Dp = 8.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalNutriColors.current
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && hazeState != null
    val fill = tintColor ?: if (supportsBlur) colors.glassFill else colors.glassFallback

    val borderBrush = remember(colors.glassBorderTop, colors.glassBorderBottom) {
        Brush.linearGradient(
            colors = listOf(colors.glassBorderTop, colors.glassBorderBottom),
            start = Offset.Zero,
            end = Offset(0f, 600f)
        )
    }

    val blurStyle = remember(fill) {
        HazeBlurStyle {
            blurRadius(24.dp)
            noiseFactor(0.04f)
            colorEffects(listOf(HazeColorEffect.tint(fill)))
        }
    }

    val blurModifier = if (supportsBlur) {
        Modifier.hazeBlur(
            input = HazeInput.Sources(hazeState),
            style = blurStyle
        )
    } else {
        Modifier.background(fill)
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (colors.isDark) 0.35f else 0.10f),
                spotColor = Color.Black.copy(alpha = if (colors.isDark) 0.35f else 0.12f)
            )
            .clip(shape)
            .then(blurModifier)
            .drawBehind {
                // Subtle top specular highlight
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (colors.isDark) 0.14f else 0.35f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.38f
                    )
                )
            }
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Reusable Liquid Glass button with spring press feedback.
 */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    hazeState: HazeState? = null,
    cornerRadius: Dp = 28.dp,
    tintColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit
) {
    val colors = LocalNutriColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glass_btn_scale"
    )

    val effectiveTint = (tintColor ?: colors.glassFill).copy(
        alpha = if (enabled) (tintColor?.alpha ?: colors.glassFill.alpha) else 0.08f
    )

    GlassCard(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.55f
            }
            .clip(RoundedCornerShape(cornerRadius))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        hazeState = hazeState,
        cornerRadius = cornerRadius,
        contentPadding = contentPadding,
        tintColor = effectiveTint,
        elevation = if (pressed) 3.dp else 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}
