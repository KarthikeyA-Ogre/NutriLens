package com.example.nutrilens.ui.components

import android.os.Build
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
import com.example.nutrilens.ui.theme.GlassPreset
import com.example.nutrilens.ui.theme.LocalAppearanceConfig
import com.example.nutrilens.ui.theme.LocalNutriColors
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass

/**
 * Reusable Liquid Glass container driven live by AppearanceConfig.
 * Supports:
 * - GlassPreset.CLEAR   -> real Haze 2.2 optical refraction (`hazeGlass`)
 * - GlassPreset.FROSTED -> real Haze 2.2 tunable backdrop blur (`hazeBlur`, live blurRadiusDp)
 * - GlassPreset.SOLID   -> clean minimal matte surface
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    cornerRadius: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    tintColor: Color? = null,
    elevation: Dp = 10.dp,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalNutriColors.current
    val appearance = LocalAppearanceConfig.current
    val resolvedRadius = cornerRadius ?: appearance.cornerRadiusDp.dp
    val shape: Shape = RoundedCornerShape(resolvedRadius)
    val supportsGlass = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && hazeState != null
    val fill = tintColor ?: if (supportsGlass) {
        val alpha = if (colors.isDark) appearance.glassOpacity.coerceIn(0.05f, 0.70f)
        else (appearance.glassOpacity + 0.40f).coerceIn(0.28f, 0.96f)
        Color.White.copy(alpha = alpha)
    } else {
        colors.glassFallback
    }

    val specularRim = remember(colors.isDark) {
        if (colors.isDark) {
            Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = 0.65f),
                    0.28f to Color.White.copy(alpha = 0.16f),
                    0.68f to Color.White.copy(alpha = 0.06f),
                    1.0f to Color.White.copy(alpha = 0.32f)
                ),
                start = Offset.Zero,
                end = Offset(900f, 900f)
            )
        } else {
            Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = 0.98f),
                    0.35f to Color.White.copy(alpha = 0.48f),
                    0.70f to Color.Black.copy(alpha = 0.08f),
                    1.0f to Color.White.copy(alpha = 0.82f)
                ),
                start = Offset.Zero,
                end = Offset(900f, 900f)
            )
        }
    }

    val glassStyle = remember(fill, resolvedRadius) {
        GlassStyle.regular.then {
            tint(fill)
        }
    }

    val blurStyle = remember(fill, appearance.blurRadiusDp) {
        HazeBlurStyle {
            blurRadius(appearance.blurRadiusDp.dp)
            noiseFactor(0.04f)
            colorEffects(listOf(HazeColorEffect.tint(fill)))
        }
    }

    val backdropModifier = when {
        !supportsGlass || appearance.glassPreset == GlassPreset.SOLID -> Modifier.background(fill)
        appearance.glassPreset == GlassPreset.FROSTED -> Modifier.hazeBlur(
            input = HazeInput.Sources(hazeState),
            style = blurStyle
        )
        else -> Modifier.hazeGlass(
            input = HazeInput.Sources(hazeState),
            style = glassStyle
        )
    }

    val rimWidth = appearance.rimWidthDp.dp
    val borderModifier = when {
        rimWidth <= 0.dp -> Modifier
        appearance.showSpecularRim -> Modifier.border(width = rimWidth, brush = specularRim, shape = shape)
        else -> Modifier.border(width = rimWidth, color = colors.textTertiary.copy(alpha = 0.25f), shape = shape)
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (colors.isDark) 0.50f else 0.10f),
                spotColor = Color.Black.copy(alpha = if (colors.isDark) 0.55f else 0.14f)
            )
            .clip(shape)
            .then(backdropModifier)
            .drawBehind {
                if (appearance.showSpecularRim) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (colors.isDark) 0.18f else 0.45f),
                                Color.White.copy(alpha = if (colors.isDark) 0.03f else 0.08f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.46f
                        )
                    )
                }
            }
            .then(borderModifier)
            .padding(contentPadding),
        contentAlignment = contentAlignment,
        content = content
    )
}

/**
 * Reusable Liquid Glass button with live user-configurable spring feel.
 */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    hazeState: HazeState? = null,
    cornerRadius: Dp? = null,
    tintColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit
) {
    val colors = LocalNutriColors.current
    val appearance = LocalAppearanceConfig.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = appearance.springFeel.damping,
            stiffness = appearance.springFeel.stiffness
        ),
        label = "glass_btn_scale"
    )

    val effectiveTint = (tintColor ?: colors.glassFill).copy(
        alpha = if (enabled) (tintColor?.alpha ?: appearance.glassOpacity) else 0.08f
    )

    GlassCard(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.50f
            }
            .clip(RoundedCornerShape(cornerRadius ?: appearance.cornerRadiusDp.dp))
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
        elevation = if (pressed) 4.dp else 10.dp,
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}
