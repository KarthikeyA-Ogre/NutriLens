package com.example.nutrilens.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.ui.platform.LocalView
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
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
 * Pure optical iOS-style Liquid Glass container powered directly by Haze 2.2 `haze-glass`.
 *
 * IMPORTANT: In Liquid Glass mode (`GlassPreset.CLEAR`), we do NOT paint a fake white slab,
 * fake sticker border, or extra clip on top — Haze 2.2's real refraction shader, continuous
 * corner mask, inner rim highlight, and outer edge outline render completely unobstructed.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    cornerRadius: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    tintColor: Color? = null,
    elevation: Dp = 10.dp,
    useClearOptics: Boolean = false,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalNutriColors.current
    val appearance = LocalAppearanceConfig.current
    val resolvedRadius = cornerRadius ?: appearance.cornerRadiusDp.dp
    val shape = RoundedCornerShape(resolvedRadius)
    val supportsGlass = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && hazeState != null

    val tint = tintColor ?: if (supportsGlass) {
        val alpha = if (colors.isDark) {
            appearance.glassOpacity.coerceIn(0.02f, 0.55f)
        } else {
            (appearance.glassOpacity + 0.16f).coerceIn(0.14f, 0.85f)
        }
        if (colors.isDark) Color.White.copy(alpha = alpha) else Color.White.copy(alpha = alpha)
    } else {
        colors.glassFallback
    }

    val basePreset = if (useClearOptics) GlassPreset.CLEAR else appearance.glassPreset

    val opticalGlassStyle = remember(tint, resolvedRadius, useClearOptics, appearance.showSpecularRim) {
        val base = if (useClearOptics) GlassStyle.clear else GlassStyle.regular
        base.then {
            shape(shape)
            tint(tint)
        }
    }

    val blurStyle = remember(tint, appearance.blurRadiusDp) {
        HazeBlurStyle {
            blurRadius(appearance.blurRadiusDp.dp)
            noiseFactor(0.03f)
            colorEffects(listOf(HazeColorEffect.tint(tint)))
        }
    }

    val optionalCustomRim = if (appearance.rimWidthDp > 0f && appearance.showSpecularRim) {
        Modifier.border(
            width = appearance.rimWidthDp.dp,
            color = if (colors.isDark) Color.White.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.10f),
            shape = shape
        )
    } else {
        Modifier
    }

    when {
        supportsGlass && basePreset == GlassPreset.CLEAR -> {
            // Pure unobstructed Haze 2.2 Liquid Glass optical refraction!
            Box(
                modifier = modifier
                    .hazeGlass(
                        input = HazeInput.Sources(hazeState),
                        style = opticalGlassStyle
                    )
                    .then(optionalCustomRim)
                    .padding(contentPadding),
                contentAlignment = contentAlignment,
                content = content
            )
        }

        supportsGlass && basePreset == GlassPreset.FROSTED -> {
            Box(
                modifier = modifier
                    .shadow(
                        elevation = elevation,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = if (colors.isDark) 0.45f else 0.08f),
                        spotColor = Color.Black.copy(alpha = if (colors.isDark) 0.45f else 0.12f)
                    )
                    .clip(shape)
                    .hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = blurStyle
                    )
                    .border(
                        width = 0.75.dp,
                        color = if (colors.isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.75f),
                        shape = shape
                    )
                    .padding(contentPadding),
                contentAlignment = contentAlignment,
                content = content
            )
        }

        else -> {
            Box(
                modifier = modifier
                    .shadow(
                        elevation = elevation / 2,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = if (colors.isDark) 0.35f else 0.06f),
                        spotColor = Color.Black.copy(alpha = if (colors.isDark) 0.35f else 0.08f)
                    )
                    .clip(shape)
                    .background(if (tintColor != null) tintColor else colors.glassFallback)
                    .border(
                        width = 0.75.dp,
                        color = colors.textTertiary.copy(alpha = 0.22f),
                        shape = shape
                    )
                    .padding(contentPadding),
                contentAlignment = contentAlignment,
                content = content
            )
        }
    }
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
    val appearance = LocalAppearanceConfig.current
    val view = LocalView.current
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

    val effectiveTint = tintColor?.copy(alpha = if (enabled) tintColor.alpha else tintColor.alpha * 0.4f)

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
                onClick = {
                    if (appearance.hapticFeedback) {
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    }
                    onClick()
                }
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
