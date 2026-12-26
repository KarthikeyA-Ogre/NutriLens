package com.example.nutrilens.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.nutrilens.R
import com.example.nutrilens.ui.navigation.Routes
import com.example.nutrilens.ui.theme.LocalAppearanceConfig
import com.example.nutrilens.ui.theme.LocalNutriColors
import dev.chrisbanes.haze.HazeState
import kotlin.math.roundToInt

private val barTabs = listOf(
    Routes.HOME,
    Routes.PROGRESS,
    Routes.SCAN,
    Routes.LOG,
    Routes.PROFILE
)

@Composable
fun FloatingGlassBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    hazeState: HazeState?,
    modifier: Modifier = Modifier
) {
    val colors = LocalNutriColors.current
    val appearance = LocalAppearanceConfig.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    val activeIndex = barTabs.indexOf(currentRoute).takeIf { it >= 0 } ?: 0
    var isDragging by remember { mutableStateOf(false) }
    var dragIndex by remember { mutableIntStateOf(activeIndex) }
    val displayIndex = if (isDragging) dragIndex else activeIndex

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp),
            hazeState = hazeState,
            cornerRadius = 33.dp,
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp),
            elevation = 20.dp,
            useClearOptics = true
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(currentRoute) {
                        val slotWidthPx = size.width / barTabs.size.toFloat()
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                val idx = (offset.x / slotWidthPx).toInt().coerceIn(0, barTabs.lastIndex)
                                dragIndex = idx
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            onDragEnd = {
                                val targetRoute = barTabs[dragIndex]
                                isDragging = false
                                if (targetRoute != currentRoute) {
                                    onNavigate(targetRoute)
                                }
                            },
                            onDragCancel = { isDragging = false },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val idx = (change.position.x / slotWidthPx).toInt().coerceIn(0, barTabs.lastIndex)
                                if (idx != dragIndex) {
                                    dragIndex = idx
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        )
                    }
            ) {
                val slotWidth = maxWidth / barTabs.size
                val slotWidthPx = with(density) { slotWidth.toPx() }
                val indicatorX by animateFloatAsState(
                    targetValue = displayIndex * slotWidthPx,
                    animationSpec = spring(
                        dampingRatio = appearance.springFeel.damping,
                        stiffness = appearance.springFeel.stiffness
                    ),
                    label = "liquid_pill_x"
                )

                // Sliding iPhone Liquid Glass active pill under thumb (for non-center tabs)
                if (displayIndex != 2 || isDragging) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(indicatorX.roundToInt(), 0) }
                            .width(slotWidth)
                            .fillMaxHeight()
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                            .clip(CircleShape)
                            .background(
                                colors.textPrimary.copy(
                                    alpha = when {
                                        isDragging && colors.isDark -> 0.24f
                                        isDragging -> 0.14f
                                        colors.isDark -> 0.14f
                                        else -> 0.08f
                                    }
                                )
                            )
                            .border(
                                width = 0.75.dp,
                                color = colors.textPrimary.copy(alpha = if (isDragging) 0.35f else 0.16f),
                                shape = CircleShape
                            )
                    )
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
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Routes.HOME) }
                    )
                    NavBarItem(
                        label = "Progress",
                        icon = Icons.Rounded.Insights,
                        selected = displayIndex == 1,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Routes.PROGRESS) }
                    )
                    Box(modifier = Modifier.weight(1f))
                    NavBarItem(
                        label = "Log",
                        icon = Icons.Rounded.Book,
                        selected = displayIndex == 3,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Routes.LOG) }
                    )
                    NavBarItem(
                        label = "Profile",
                        icon = Icons.Rounded.Person,
                        selected = displayIndex == 4,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Routes.PROFILE) }
                    )
                }
            }
        }

        // Elevated monochrome lens shutter Scan button (grows slightly when scrubbed over!)
        val scanScale by animateFloatAsState(
            targetValue = if (isDragging && dragIndex == 2) 1.14f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "scan_scrub_scale"
        )
        Box(
            modifier = Modifier
                .offset(y = (-14).dp)
                .size(66.dp)
                .graphicsLayer {
                    scaleX = scanScale
                    scaleY = scanScale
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
                    onClick = { onNavigate(Routes.SCAN) }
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNutriColors.current
    val tint by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else colors.textTertiary,
        label = "nav_tint"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.07f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "nav_scale"
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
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
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}
