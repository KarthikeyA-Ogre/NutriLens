package com.example.nutrilens.ui.components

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nutrilens.R
import com.example.nutrilens.ui.navigation.Routes
import com.example.nutrilens.ui.theme.LocalNutriColors
import com.example.nutrilens.ui.theme.NutriEmerald
import com.example.nutrilens.ui.theme.NutriTeal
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
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            hazeState = hazeState,
            cornerRadius = 32.dp,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
            elevation = 14.dp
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
                // Spacer for large floating center Scan button
                Box(modifier = Modifier.size(64.dp))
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

        // Large elevated center Scan button
        Box(
            modifier = Modifier
                .offset(y = (-14).dp)
                .size(66.dp)
                .shadow(16.dp, CircleShape, ambientColor = NutriEmerald, spotColor = NutriEmerald)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(colors = listOf(NutriEmerald, NutriTeal))
                )
                .border(2.dp, Color.White.copy(alpha = if (colors.isDark) 0.4f else 0.85f), CircleShape)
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
                tint = Color.White,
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
    val tint = if (selected) MaterialTheme.colorScheme.primary else colors.textTertiary

    Column(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
