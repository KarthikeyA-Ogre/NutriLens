package com.example.nutrilens.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nutrilens.R
import com.example.nutrilens.ui.navigation.Routes
import com.example.nutrilens.ui.theme.LocalNutriColors
import dev.chrisbanes.haze.HazeState

@Composable
fun FloatingGlassBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    hazeState: HazeState?,
    modifier: Modifier = Modifier
) {
    val colors = LocalNutriColors.current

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
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
            elevation = 18.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavBarItem(
                    label = "Home",
                    icon = Icons.Rounded.Home,
                    selected = currentRoute == Routes.HOME,
                    onClick = { onNavigate(Routes.HOME) }
                )
                NavBarItem(
                    label = "Progress",
                    icon = Icons.Rounded.Insights,
                    selected = currentRoute == Routes.PROGRESS,
                    onClick = { onNavigate(Routes.PROGRESS) }
                )
                Box(modifier = Modifier.size(62.dp))
                NavBarItem(
                    label = "Log",
                    icon = Icons.Rounded.Book,
                    selected = currentRoute == Routes.LOG,
                    onClick = { onNavigate(Routes.LOG) }
                )
                NavBarItem(
                    label = "Profile",
                    icon = Icons.Rounded.Person,
                    selected = currentRoute == Routes.PROFILE,
                    onClick = { onNavigate(Routes.PROFILE) }
                )
            }
        }

        // Elevated monochrome lens shutter Scan button
        Box(
            modifier = Modifier
                .offset(y = (-14).dp)
                .size(66.dp)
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
    onClick: () -> Unit
) {
    val colors = LocalNutriColors.current
    val tint by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else colors.textTertiary,
        label = "nav_tint"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "nav_scale"
    )

    Column(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(
                if (selected) colors.textPrimary.copy(alpha = if (colors.isDark) 0.14f else 0.08f)
                else Color.Transparent
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 5.dp),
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
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
