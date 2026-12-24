package com.example.nutrilens.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.nutrilens.core.Constants
import com.example.nutrilens.core.DateUtils
import com.example.nutrilens.data.local.FoodLogEntity
import com.example.nutrilens.data.local.UserProfileEntity
import com.example.nutrilens.domain.MacroTotals
import com.example.nutrilens.domain.MealType
import com.example.nutrilens.domain.NutritionCalculator
import com.example.nutrilens.ui.components.CalorieRing
import com.example.nutrilens.ui.components.GlassCard
import com.example.nutrilens.ui.components.MacroProgressBar
import com.example.nutrilens.ui.theme.CarbsColor
import com.example.nutrilens.ui.theme.FatColor
import com.example.nutrilens.ui.theme.LocalNutriColors
import com.example.nutrilens.ui.theme.NutriCoral
import com.example.nutrilens.ui.theme.ProteinColor
import com.example.nutrilens.ui.theme.WaterColor
import dev.chrisbanes.haze.HazeState
import java.io.File
import java.util.Calendar
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    selectedDateIso: String,
    onShiftDate: (Long) -> Unit,
    profile: UserProfileEntity,
    foodLogs: List<FoodLogEntity>,
    waterMl: Int,
    hazeState: HazeState?,
    onDeleteFoodLog: (FoodLogEntity) -> Unit,
    onAddWater: (Int) -> Unit,
    onUndoWater: () -> Unit,
    onOpenScan: () -> Unit
) {
    val colors = LocalNutriColors.current
    val totals = NutritionCalculator.sumFoodLogs(foodLogs)
    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Greeting + Date selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$greeting, ${profile.name}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = DateUtils.formatDisplay(selectedDateIso),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onShiftDate(-1) }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous day", tint = colors.textPrimary)
                    }
                    IconButton(onClick = { onShiftDate(1) }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Next day", tint = colors.textPrimary)
                    }
                }
            }
        }

        // Calorie Ring + Macro Bars Card
        item {
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SummaryStat("Eaten", "${totals.calories.roundToInt()}", "kcal")
                        CalorieRing(
                            consumed = totals.calories.roundToInt(),
                            goal = profile.dailyCalorieGoal,
                            size = 178.dp,
                            strokeWidth = 16.dp
                        )
                        SummaryStat("Goal", "${profile.dailyCalorieGoal}", "kcal")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        MacroProgressBar(
                            label = "Protein",
                            grams = totals.proteinG,
                            goalGrams = profile.proteinGoalG,
                            accentColor = if (colors.isDark) Color(0xFFFFFFFF) else Color(0xFF09090B),
                            modifier = Modifier.weight(1f)
                        )
                        MacroProgressBar(
                            label = "Carbs",
                            grams = totals.carbsG,
                            goalGrams = profile.carbsGoalG,
                            accentColor = if (colors.isDark) Color(0xFFA1A1AA) else Color(0xFF52525B),
                            modifier = Modifier.weight(1f)
                        )
                        MacroProgressBar(
                            label = "Fat",
                            grams = totals.fatG,
                            goalGrams = profile.fatGoalG,
                            accentColor = if (colors.isDark) Color(0xFF71717A) else Color(0xFF71717A),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Water Tracker Card
        item {
            WaterTrackerCard(
                waterMl = waterMl,
                goalMl = profile.waterGoalMl,
                hazeState = hazeState,
                onAdd = { onAddWater(Constants.WATER_STEP_ML) },
                onUndo = onUndoWater
            )
        }

        // Meal Sections
        MealType.entries.forEach { meal ->
            val mealLogs = foodLogs.filter { it.mealType.equals(meal.name, ignoreCase = true) }
            val mealTotals = NutritionCalculator.sumFoodLogs(mealLogs)

            item(key = "meal_${meal.name}") {
                MealSectionCard(
                    mealType = meal,
                    logs = mealLogs,
                    totals = mealTotals,
                    hazeState = hazeState,
                    onDelete = onDeleteFoodLog,
                    onAddClick = onOpenScan
                )
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, unit: String) {
    val colors = LocalNutriColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
        Text(value, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary, fontWeight = FontWeight.Bold)
        Text(unit, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
    }
}

@Composable
private fun WaterTrackerCard(
    waterMl: Int,
    goalMl: Int,
    hazeState: HazeState?,
    onAdd: () -> Unit,
    onUndo: () -> Unit
) {
    val colors = LocalNutriColors.current
    val progress = (waterMl.toFloat() / goalMl.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val waterTint = if (colors.isDark) Color(0xFFFFFFFF) else Color(0xFF09090B)
    GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(waterTint.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = waterTint, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text("Water Intake", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        Text(
                            "$waterMl / $goalMl ml",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onUndo,
                        enabled = waterMl > 0,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.textTertiary.copy(alpha = 0.16f))
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Remove water", tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = onAdd,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(waterTint.copy(alpha = 0.18f))
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add 250 ml", tint = waterTint, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (colors.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(waterTint)
                )
            }
        }
    }
}

@Composable
private fun MealSectionCard(
    mealType: MealType,
    logs: List<FoodLogEntity>,
    totals: MacroTotals,
    hazeState: HazeState?,
    onDelete: (FoodLogEntity) -> Unit,
    onAddClick: () -> Unit
) {
    val colors = LocalNutriColors.current

    GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(mealType.label, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                    Text(
                        text = if (logs.isEmpty()) "No items logged" else "${totals.calories.roundToInt()} kcal • ${logs.size} item${if (logs.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
                        .clickable(onClick = onAddClick)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        "+ Add",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            logs.forEach { log ->
                SwipeableFoodRow(log = log, onDelete = { onDelete(log) })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableFoodRow(
    log: FoodLogEntity,
    onDelete: () -> Unit,
    onClick: (() -> Unit)? = null
) {
    val colors = LocalNutriColors.current
    val dismissState = rememberSwipeToDismissBoxState()

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onDelete()
        }
    }

    val totals = NutritionCalculator.forFoodLog(log)

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NutriCoral.copy(alpha = 0.85f))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = Color.White)
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (colors.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.55f))
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!log.photoPath.isNullOrBlank() && File(log.photoPath).exists()) {
                AsyncImage(
                    model = File(log.photoPath),
                    contentDescription = log.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Restaurant,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = log.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${log.grams.roundToInt()}g • P ${totals.proteinG.roundToInt()}g  C ${totals.carbsG.roundToInt()}g  F ${totals.fatG.roundToInt()}g",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }

            Text(
                text = "${totals.calories.roundToInt()}",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.size(2.dp))
        }
    }
}
