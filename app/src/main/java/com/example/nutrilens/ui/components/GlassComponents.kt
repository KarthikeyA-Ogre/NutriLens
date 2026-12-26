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
import com.example.nutrilens.ui.theme.LocalAppearanceConfig
import com.example.nutrilens.ui.theme.LocalNutriColors
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass

/**
 * Reusable iPhone-style Liquid Glass container powered by Haze 2.2 `haze-glass`.
 * Combines real optical refraction, frosted depth, directional specular rim highlight,
 * and subtle inner sheen in monochrome black & white.
 * Falls back cleanly to a tinted semi-opaque surface when backdrop blur is unavailable.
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
        val alpha = if (colors.isDark) appearance.glassOpacity.coerceIn(0.06f, 0.65f)
        else (appearance.glassOpacity + 0.45f).coerceIn(0.35f, 0.94f)
        Color.White.copy(alpha = alpha)
    } else {
        colors.glassFallback
    }

    // Diagonal Apple-style specular rim: bright top-left, soft mid, subtle bottom-right catch light
    val specularRim = remember(colors.isDark) {
        if (colors.isDark) {
            Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = 0.62f),
                    0.28f to Color.White.copy(alpha = 0.16f),
                    0.68f to Color.White.copy(alpha = 0.06f),
                    1.0f to Color.White.copy(alpha = 0.30f)
                ),
                start = Offset.Zero,
                end = Offset(900f, 900f)
            )
        } else {
            Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to Color.White.copy(alpha = 0.98f),
                    0.35f to Color.White.copy(alpha = 0.48f),
                    0.70f to Color.Black.copy(alpha = 0.06f),
                    1.0f to Color.White.copy(alpha = 0.80f)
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

    val backdropModifier = if (supportsGlass && appearance.glassPreset != com.example.nutrilens.ui.theme.GlassPreset.SOLID) {
        Modifier.hazeGlass(
            input = HazeInput.Sources(hazeState),
            style = glassStyle
        )
    } else {
        Modifier.background(fill)
    }

    val borderModifier = if (appearance.showSpecularRim) {
        Modifier.border(width = 1.dp, brush = specularRim, shape = shape)
    } else {
        Modifier.border(width = 0.5.dp, color = colors.textTertiary.copy(alpha = 0.2f), shape = shape)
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
                // Soft inner convex liquid sheen at the top edge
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
            .then(borderModifier)
            .padding(contentPadding),
        contentAlignment = contentAlignment,
        content = content
    )
}

/**
 * Reusable Liquid Glass button with fluid spring press feedback.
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
        targetValue = if (pressed && enabled) 0.965f else 1f,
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
                alpha = if (enabled) 1f else 0.50f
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
