package com.example.nutrilens.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import android.view.HapticFeedbackConstants
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.nutrilens.R
import com.example.nutrilens.core.SoundFeedback
import com.example.nutrilens.ui.navigation.Routes
import com.example.nutrilens.ui.theme.LocalAppearanceConfig
import com.example.nutrilens.ui.theme.LocalNutriColors
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass
import kotlin.math.abs
import kotlin.math.roundToInt

private val barTabs = listOf(
    Routes.HOME,
    Routes.PROGRESS,
    Routes.SCAN,
    Routes.LOG,
    Routes.PROFILE
)

/**
 * iPhone-style Liquid Glass floating bottom bar with continuous magnifying lens scrub.
 * Hold & drag horizontally across the capsule to slide a real magnifying optical glass bubble
 * across Home -> Progress -> Scan -> Log -> Profile with per-icon proximity magnification
 * and tactile haptic ticks.
 */
@Composable
fun FloatingGlassBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    hazeState: HazeState?,
    modifier: Modifier = Modifier
) {
    val colors = LocalNutriColors.current
    val appearance = LocalAppearanceConfig.current
    val view = LocalView.current
    val context = LocalContext.current
    val density = LocalDensity.current

    val activeIndex = barTabs.indexOf(currentRoute).takeIf { it >= 0 } ?: 0
    var isScrubbing by remember { mutableStateOf(false) }
    var dragIndex by remember { mutableIntStateOf(activeIndex) }
    // Normalized thumb position across 0f..1f of the bar width
    var thumbFraction by remember { mutableFloatStateOf((activeIndex + 0.5f) / barTabs.size) }

    val displayIndex = if (isScrubbing) dragIndex else activeIndex

    val barScale by animateFloatAsState(
        targetValue = if (isScrubbing) 1.035f else 1f,
        animationSpec = spring(
            dampingRatio = appearance.springFeel.damping,
            stiffness = appearance.springFeel.stiffness
        ),
        label = "bar_scrub_scale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        val barTint = if (colors.isDark) {
            Color(0xFF09090B).copy(alpha = 0.56f)
        } else {
            Color.White.copy(alpha = 0.78f)
        }
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .graphicsLayer {
                    scaleX = barScale
                    scaleY = barScale
                },
            hazeState = hazeState,
            cornerRadius = 33.dp,
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
            tintColor = barTint,
            elevation = 20.dp,
            useClearOptics = true
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(currentRoute) {
                        val widthPx = size.width.toFloat().coerceAtLeast(1f)
                        val slotWidthPx = widthPx / barTabs.size.toFloat()
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                isScrubbing = true
                                thumbFraction = (offset.x / widthPx).coerceIn(0f, 1f)
                                val idx = (offset.x / slotWidthPx).toInt().coerceIn(0, barTabs.lastIndex)
                                dragIndex = idx
                                if (appearance.hapticFeedback) {
                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                }
                                if (appearance.soundFeedback) {
                                    SoundFeedback.playTick(context)
                                }
                            },
                            onDragEnd = {
                                val targetRoute = barTabs[dragIndex]
                                isScrubbing = false
                                if (targetRoute != currentRoute) {
                                    if (appearance.hapticFeedback) {
                                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                    }
                                    if (appearance.soundFeedback) {
                                        SoundFeedback.playTap(context)
                                    }
                                    onNavigate(targetRoute)
                                }
                            },
                            onDragCancel = { isScrubbing = false },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                thumbFraction = (change.position.x / widthPx).coerceIn(0f, 1f)
                                val idx = (change.position.x / slotWidthPx).toInt().coerceIn(0, barTabs.lastIndex)
                                if (idx != dragIndex) {
                                    dragIndex = idx
                                    if (appearance.hapticFeedback) {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    }
                                    if (appearance.soundFeedback) {
                                        SoundFeedback.playTick(context)
                                    }
                                }
                            }
                        )
                    }
            ) {
                val totalWidthPx = with(density) { maxWidth.toPx() }
                val slotWidth = maxWidth / barTabs.size
                val slotWidthPx = totalWidthPx / barTabs.size

                // Smooth lens pill X follows exact finger while scrubbing, snaps to active tab at rest
                val targetPillX = if (isScrubbing) {
                    (thumbFraction * totalWidthPx - slotWidthPx / 2f)
                        .coerceIn(0f, (totalWidthPx - slotWidthPx).coerceAtLeast(0f))
                } else {
                    displayIndex * slotWidthPx
                }

                val pillX by animateFloatAsState(
                    targetValue = targetPillX,
                    animationSpec = spring(
                        dampingRatio = appearance.springFeel.damping,
                        stiffness = if (isScrubbing) 1400f else appearance.springFeel.stiffness
                    ),
                    label = "magnifying_pill_x"
                )
                val pillScale by animateFloatAsState(
                    targetValue = if (isScrubbing) 1.24f else 1.0f,
                    animationSpec = spring(
                        dampingRatio = appearance.springFeel.damping,
                        stiffness = appearance.springFeel.stiffness
                    ),
                    label = "magnifying_pill_scale"
                )

                // Continuous optical magnifying bubble sliding under the user's thumb
                val lensStyle = remember(colors.isDark, isScrubbing) {
                    GlassStyle.clear.then {
                        shape(CircleShape)
                        tint(
                            if (colors.isDark) {
                                Color.White.copy(alpha = if (isScrubbing) 0.26f else 0.18f)
                            } else {
                                Color(0xFF09090B).copy(alpha = if (isScrubbing) 0.12f else 0.08f)
                            }
                        )
                    }
                }
                if (displayIndex != 2 || isScrubbing) {
                    val lensModifier = Modifier
                        .offset { IntOffset(pillX.roundToInt(), 0) }
                        .width(slotWidth)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = pillScale
                            scaleY = pillScale
                        }
                        .padding(horizontal = 2.dp, vertical = 2.dp)

                    val pillBorderColor = if (colors.isDark) {
                        Color.White.copy(alpha = if (isScrubbing) 0.36f else 0.22f)
                    } else {
                        Color(0xFF09090B).copy(alpha = if (isScrubbing) 0.18f else 0.10f)
                    }

                    if (hazeState != null && isScrubbing) {
                        Box(
                            modifier = lensModifier
                                .hazeGlass(
                                    input = HazeInput.Sources(hazeState),
                                    style = lensStyle
                                )
                                .border(0.75.dp, pillBorderColor, CircleShape)
                        )
                    } else {
                        Box(
                            modifier = lensModifier
                                .clip(CircleShape)
                                .background(
                                    if (colors.isDark) Color.White.copy(alpha = if (isScrubbing) 0.24f else 0.16f)
                                    else Color(0xFF09090B).copy(alpha = if (isScrubbing) 0.12f else 0.08f)
                                )
                                .border(0.75.dp, pillBorderColor, CircleShape)
                        )
                    }
                }

                // Helper computing proximity-based magnification for each icon (Apple Dock wave!)
                fun proximityScale(index: Int): Float {
                    if (!isScrubbing) return if (displayIndex == index) 1.06f else 1f
                    val centerFrac = (index + 0.5f) / barTabs.size
                    val dist = abs(thumbFraction - centerFrac)
                    val influence = (1f - dist * barTabs.size * 0.85f).coerceIn(0f, 1f)
                    return 1.0f + influence * 0.36f
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavBarItem(
                        label = "Home",
                        icon = Icons.Rounded.Home,
                        selected = displayIndex == 0,
                        magnify = proximityScale(0),
                        isScrubbing = isScrubbing,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (appearance.soundFeedback) SoundFeedback.playTap(context)
                            if (appearance.hapticFeedback) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            onNavigate(Routes.HOME)
                        }
                    )
                    NavBarItem(
                        label = "Progress",
                        icon = Icons.Rounded.Insights,
                        selected = displayIndex == 1,
                        magnify = proximityScale(1),
                        isScrubbing = isScrubbing,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (appearance.soundFeedback) SoundFeedback.playTap(context)
                            if (appearance.hapticFeedback) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            onNavigate(Routes.PROGRESS)
                        }
                    )
                    Box(modifier = Modifier.weight(1f))
                    NavBarItem(
                        label = "Log",
                        icon = Icons.Rounded.Book,
                        selected = displayIndex == 3,
                        magnify = proximityScale(3),
                        isScrubbing = isScrubbing,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (appearance.soundFeedback) SoundFeedback.playTap(context)
                            if (appearance.hapticFeedback) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            onNavigate(Routes.LOG)
                        }
                    )
                    NavBarItem(
                        label = "Profile",
                        icon = Icons.Rounded.Person,
                        selected = displayIndex == 4,
                        magnify = proximityScale(4),
                        isScrubbing = isScrubbing,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (appearance.soundFeedback) SoundFeedback.playTap(context)
                            if (appearance.hapticFeedback) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            onNavigate(Routes.PROFILE)
                        }
                    )
                }
            }
        }

        // Elevated center Scan button (magnifies dynamically as lens slides across it!)
        val scanTargetScale = if (isScrubbing) {
            val dist = abs(thumbFraction - 0.5f)
            val influence = (1f - dist * barTabs.size * 0.85f).coerceIn(0f, 1f)
            1.0f + influence * 0.28f
        } else 1f
        val scanScale by animateFloatAsState(
            targetValue = scanTargetScale,
            animationSpec = spring(
                dampingRatio = appearance.springFeel.damping,
                stiffness = if (isScrubbing) 1200f else appearance.springFeel.stiffness
            ),
            label = "scan_magnify_scale"
        )
        Box(
            modifier = Modifier
                .offset(y = (-14).dp)
                .size(66.dp)
                .graphicsLayer {
                    scaleX = scanScale
                    scaleY = scanScale
                    translationY = if (isScrubbing && dragIndex == 2) -10f else 0f
                }
                .shadow(20.dp, CircleShape, ambientColor = Color.Black, spotColor = Color.Black)
                .clip(CircleShape)
                .background(if (colors.isDark) Color.White else Color(0xFF09090B))
                .border(
                    width = 1.5.dp,
                    color = if (colors.isDark) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.85f),
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        if (appearance.soundFeedback) SoundFeedback.playTap(context)
                        if (appearance.hapticFeedback) view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                        onNavigate(Routes.SCAN)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_nutrilens_mark),
                contentDescription = "Scan food",
                tint = if (colors.isDark) Color(0xFF09090B) else Color.White,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

@Composable
private fun NavBarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    magnify: Float,
    isScrubbing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNutriColors.current
    val appearance = LocalAppearanceConfig.current
    val tint by animateColorAsState(
        targetValue = if (selected) {
            colors.textPrimary
        } else {
            colors.textPrimary.copy(alpha = if (colors.isDark) 0.78f else 0.72f)
        },
        label = "nav_tint"
    )
    val animatedScale by animateFloatAsState(
        targetValue = magnify,
        animationSpec = spring(
            dampingRatio = appearance.springFeel.damping,
            stiffness = if (isScrubbing) 1200f else appearance.springFeel.stiffness
        ),
        label = "nav_magnify"
    )
    val liftY by animateFloatAsState(
        targetValue = if (isScrubbing) -(magnify - 1f) * 26f else 0f,
        animationSpec = spring(stiffness = 1200f),
        label = "nav_lift_y"
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .graphicsLayer {
                scaleX = animatedScale
                scaleY = animatedScale
                translationY = liftY
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}
