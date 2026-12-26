package com.example.nutrilens.ui.screens.home

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.platform.LocalView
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
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import com.example.nutrilens.data.remote.LocalWeather
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.nutrilens.data.local.CommonFoodsDatabase
import com.example.nutrilens.data.local.FoodLogEntity
import com.example.nutrilens.data.local.UserProfileEntity
import com.example.nutrilens.domain.MacroTotals
import com.example.nutrilens.domain.MealType
import com.example.nutrilens.domain.NutritionCalculator
import com.example.nutrilens.ui.components.CalorieRing
import com.example.nutrilens.ui.components.GlassCard
import com.example.nutrilens.ui.components.MacroProgressBar
import com.example.nutrilens.ui.components.liquidShimmer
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    selectedDateIso: String,
    onShiftDate: (Long) -> Unit,
    profile: UserProfileEntity,
    foodLogs: List<FoodLogEntity>,
    waterMl: Int,
    exerciseBurnedKcal: Int,
    favoriteMeals: List<com.example.nutrilens.data.preferences.SavedMealTemplate>,
    weather: LocalWeather?,
    weatherCity: String,
    weatherError: String? = null,
    hazeState: HazeState?,
    onSetWeatherCity: (String) -> Unit,
    onClearWeatherError: () -> Unit = {},
    onUpdateFoodLog: (FoodLogEntity) -> Unit = {},
    onDeleteFoodLog: (FoodLogEntity) -> Unit,
    onToggleFavorite: (FoodLogEntity) -> Unit,
    onAddWater: (Int) -> Unit,
    onUndoWater: () -> Unit,
    onAddExercise: (Int) -> Unit,
    onResetExercise: () -> Unit,
    onRelogFavorite: (com.example.nutrilens.data.preferences.SavedMealTemplate) -> Unit,
    onQuickAdd: (String, MealType, Int) -> Unit,
    onQuickAddEstimate: (String, MealType, Double) -> Unit = { _, _, _ -> },
    onCopyYesterday: () -> Unit,
    onOpenScan: () -> Unit,
    onOpenManualScan: (MealType) -> Unit = { onOpenScan() }
) {
    val colors = LocalNutriColors.current
    val totals = NutritionCalculator.sumFoodLogs(foodLogs)
    val netCalories = (totals.calories.roundToInt() - exerciseBurnedKcal).coerceAtLeast(0)
    var showQuickAddDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var showCustomExerciseDialog by remember { mutableStateOf(false) }
    var showCustomWaterDialog by remember { mutableStateOf(false) }
    var editingLog by remember { mutableStateOf<FoodLogEntity?>(null) }
    val view = LocalView.current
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

        // Compact monochrome Weather & Hydration Tip strip (always tappable so users can fix city)
        item {
            GlassCard(
                hazeState = hazeState,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showCityDialog = true }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                            Column {
                                if (weather != null) {
                                    Text(
                                        text = "${weather.city} • ${weather.temperatureC}°C • ${weather.condition}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "${weather.hydrationTip} (tap to change city)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary
                                    )
                                } else if (weatherError.isNullOrBlank()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.55f)
                                                .height(12.dp)
                                                .liquidShimmer()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.75f)
                                                .height(9.dp)
                                                .liquidShimmer()
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Local weather unavailable",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Tap to set your city or town",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                        if (weather != null) {
                            Text(
                                text = "${weather.humidityPct}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textTertiary
                            )
                        }
                    }
                    if (!weatherError.isNullOrBlank()) {
                        Text(
                            text = weatherError,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textPrimary.copy(alpha = 0.85f)
                        )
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
                        SummaryStat("Net", "$netCalories", "kcal")
                        CalorieRing(
                            consumed = netCalories,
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

                    // Fiber micro-summary row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Fiber",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                        Text(
                            text = "${totals.fiberG.roundToInt()}g / 30g goal",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Quick Actions Row (Quick Add kcal & Copy Yesterday)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(
                    hazeState = hazeState,
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { showQuickAddDialog = true }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Quick Add", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                    }
                }
                GlassCard(
                    hazeState = hazeState,
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onCopyYesterday)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Copy Yesterday", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                    }
                }
            }
        }

        // Water Tracker Card (hold card for custom ml)
        item {
            WaterTrackerCard(
                waterMl = waterMl,
                goalMl = profile.waterGoalMl,
                hazeState = hazeState,
                onAdd = { onAddWater(Constants.WATER_STEP_ML) },
                onUndo = onUndoWater,
                onLongPress = {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    showCustomWaterDialog = true
                }
            )
        }

        // Exercise / Calories Burned Card (hold card for custom burned calories)
        item {
            GlassCard(
                hazeState = hazeState,
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = {},
                        onLongClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            showCustomExerciseDialog = true
                        }
                    )
            ) {
                val tint = if (colors.isDark) Color.White else Color(0xFF09090B)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(tint.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.DirectionsRun, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text("Exercise Burned", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Text(
                                text = "$exerciseBurnedKcal kcal burned • Hold for custom",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (exerciseBurnedKcal > 0) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(colors.textTertiary.copy(alpha = 0.18f))
                                    .clickable(onClick = onResetExercise),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Reset workout", tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tint.copy(alpha = 0.16f))
                                .clickable { onAddExercise(150) }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text("+150", style = MaterialTheme.typography.labelMedium, color = tint, fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tint.copy(alpha = 0.22f))
                                .clickable { onAddExercise(300) }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text("+300", style = MaterialTheme.typography.labelMedium, color = tint, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Saved Favorites (1-Tap Re-Log)
        if (favoriteMeals.isNotEmpty()) {
            item {
                GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Favorites", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        favoriteMeals.take(5).forEach { fav ->
                            val kcal = (fav.kcalPer100g * fav.grams / 100.0).roundToInt()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (colors.isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.04f))
                                    .clickable { onRelogFavorite(fav) }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(fav.name, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary, modifier = Modifier.weight(1f))
                                Text("+ $kcal kcal", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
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
                    favoriteNames = favoriteMeals.map { it.name.lowercase() }.toSet(),
                    hazeState = hazeState,
                    onEdit = { editingLog = it },
                    onDelete = onDeleteFoodLog,
                    onToggleFavorite = onToggleFavorite,
                    onAddClick = onOpenScan,
                    onLongPressManual = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        onOpenManualScan(meal)
                    }
                )
            }
        }
    }

    if (showQuickAddDialog) {
        QuickAddCaloriesDialog(
            onDismiss = { showQuickAddDialog = false },
            onConfirmEstimate = { name, meal, grams ->
                showQuickAddDialog = false
                onQuickAddEstimate(name, meal, grams)
            },
            onConfirmExactCalories = { name, meal, kcal ->
                onQuickAdd(name, meal, kcal)
                showQuickAddDialog = false
            }
        )
    }

    if (showCityDialog) {
        var cityDraft by remember(weatherCity, weather?.city) { mutableStateOf(weatherCity.ifBlank { weather?.city.orEmpty() }) }
        AlertDialog(
            onDismissRequest = {
                onClearWeatherError()
                showCityDialog = false
            },
            title = { Text("Set Weather City") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cityDraft,
                        onValueChange = { cityDraft = it },
                        label = { Text("Your city or town") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!weatherError.isNullOrBlank()) {
                        Text(
                            text = weatherError,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                    TextButton(
                        onClick = {
                            onSetWeatherCity("")
                            showCityDialog = false
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Use auto location")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSetWeatherCity(cityDraft)
                        showCityDialog = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onClearWeatherError()
                        showCityDialog = false
                    }
                ) { Text("Cancel") }
            }
        )
    }

    if (showCustomExerciseDialog) {
        var burnText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCustomExerciseDialog = false },
            title = { Text("Add Burned Calories") },
            text = {
                OutlinedTextField(
                    value = burnText,
                    onValueChange = { value -> burnText = value.filter { it.isDigit() } },
                    label = { Text("Calories burned (kcal)") },
                    placeholder = { Text("e.g. 420") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val parsed = burnText.toIntOrNull()?.coerceAtLeast(1)
                        if (parsed != null) {
                            onAddExercise(parsed)
                        }
                        showCustomExerciseDialog = false
                    }
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomExerciseDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showCustomWaterDialog) {
        var waterText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCustomWaterDialog = false },
            title = { Text("Add Water") },
            text = {
                OutlinedTextField(
                    value = waterText,
                    onValueChange = { value -> waterText = value.filter { it.isDigit() } },
                    label = { Text("Amount (ml)") },
                    placeholder = { Text("e.g. 500") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val parsed = waterText.toIntOrNull()?.coerceAtLeast(1)
                        if (parsed != null) {
                            onAddWater(parsed)
                        }
                        showCustomWaterDialog = false
                    }
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomWaterDialog = false }) { Text("Cancel") }
            }
        )
    }

    editingLog?.let { log ->
        var editName by remember(log.id) { mutableStateOf(log.name) }
        var editGramsText by remember(log.id) { mutableStateOf(log.grams.roundToInt().toString()) }
        var editMeal by remember(log.id) { mutableStateOf(MealType.fromString(log.mealType)) }
        val parsedGrams = editGramsText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: log.grams
        val previewTotals = NutritionCalculator.calculate(
            grams = parsedGrams,
            kcalPer100g = log.kcalPer100g,
            proteinPer100g = log.proteinPer100g,
            carbsPer100g = log.carbsPer100g,
            fatPer100g = log.fatPer100g,
            fiberPer100g = log.fiberPer100g
        )
        AlertDialog(
            onDismissRequest = { editingLog = null },
            title = { Text("Edit Entry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Food name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editGramsText,
                        onValueChange = { v -> editGramsText = v.filter { it.isDigit() || it == '.' } },
                        label = { Text("Grams") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${previewTotals.calories.roundToInt()} kcal • P ${previewTotals.proteinG.roundToInt()}g  C ${previewTotals.carbsG.roundToInt()}g  F ${previewTotals.fatG.roundToInt()}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MealType.entries.forEach { mt ->
                            val selected = editMeal == mt
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else colors.textTertiary.copy(alpha = 0.16f)
                                    )
                                    .clickable { editMeal = mt }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mt.label.take(5),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else colors.textPrimary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateFoodLog(
                            log.copy(
                                name = editName.trim().ifBlank { log.name },
                                grams = parsedGrams,
                                mealType = editMeal.name
                            )
                        )
                        editingLog = null
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            onDeleteFoodLog(log)
                            editingLog = null
                        }
                    ) { Text("Delete", color = NutriCoral) }
                    TextButton(onClick = { editingLog = null }) { Text("Cancel") }
                }
            }
        )
    }
}

@Composable
private fun QuickAddCaloriesDialog(
    onDismiss: () -> Unit,
    onConfirmEstimate: (String, MealType, Double) -> Unit,
    onConfirmExactCalories: (String, MealType, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var gramsText by remember { mutableStateOf("200") }
    var kcalText by remember { mutableStateOf("") }
    var manualExactKcalMode by remember { mutableStateOf(false) }
    var selectedMeal by remember {
        mutableStateOf(MealType.guessForCurrentHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)))
    }

    val cleanQuery = name.trim()
    val parsedGrams = gramsText.toDoubleOrNull()?.coerceIn(1.0, 5000.0) ?: 0.0
    val offlineMatch = remember(cleanQuery) {
        if (cleanQuery.length < 3) null
        else CommonFoodsDatabase.items.firstOrNull {
            it.name.equals(cleanQuery, ignoreCase = true)
        } ?: CommonFoodsDatabase.items.firstOrNull {
            val itemLower = it.name.lowercase()
            val qLower = cleanQuery.lowercase()
            itemLower.startsWith(qLower) || itemLower.contains(" $qLower")
        }
    }
    val offlinePreview = remember(offlineMatch, parsedGrams) {
        if (offlineMatch != null && parsedGrams > 0.0) {
            NutritionCalculator.calculate(
                grams = parsedGrams,
                kcalPer100g = offlineMatch.kcalPer100g,
                proteinPer100g = offlineMatch.proteinPer100g,
                carbsPer100g = offlineMatch.carbsPer100g,
                fatPer100g = offlineMatch.fatPer100g,
                fiberPer100g = offlineMatch.fiberPer100g
            )
        } else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (manualExactKcalMode) "Quick Add Exact kcal" else "Quick Add Food")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (manualExactKcalMode) "Label (e.g. Protein Bar)" else "Food name (e.g. Biryani)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!manualExactKcalMode) {
                    OutlinedTextField(
                        value = gramsText,
                        onValueChange = { gramsText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Portion weight (grams)") },
                        placeholder = { Text("e.g. 250") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (offlineMatch != null && offlinePreview != null) {
                        Text(
                            text = "Offline match (${offlineMatch.name}): ${offlinePreview.calories.roundToInt()} kcal • P ${offlinePreview.proteinG.roundToInt()}g  C ${offlinePreview.carbsG.roundToInt()}g  F ${offlinePreview.fatG.roundToInt()}g",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            text = "Uses built-in food library offline, or Gemini AI for custom dishes to calculate kcal, protein, carbs, fat & fiber.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = kcalText,
                        onValueChange = { kcalText = it.filter(Char::isDigit) },
                        label = { Text("Exact calories from label (kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealType.entries.forEach { meal ->
                        val selected = selectedMeal == meal
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                    else Color.Transparent
                                )
                                .clickable { selectedMeal = meal }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                meal.label.take(5),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                TextButton(
                    onClick = { manualExactKcalMode = !manualExactKcalMode },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = if (manualExactKcalMode) "Estimate macros from grams instead" else "Have exact label kcal? Enter directly",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        },
        confirmButton = {
            if (!manualExactKcalMode) {
                TextButton(
                    enabled = cleanQuery.isNotEmpty() && parsedGrams > 0.0,
                    onClick = { onConfirmEstimate(cleanQuery, selectedMeal, parsedGrams) }
                ) {
                    Text("Calculate & Add")
                }
            } else {
                TextButton(
                    enabled = (kcalText.toIntOrNull() ?: 0) > 0,
                    onClick = {
                        val kcal = kcalText.toIntOrNull() ?: 0
                        if (kcal > 0) onConfirmExactCalories(name, selectedMeal, kcal)
                    }
                ) { Text("Add") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WaterTrackerCard(
    waterMl: Int,
    goalMl: Int,
    hazeState: HazeState?,
    onAdd: () -> Unit,
    onUndo: () -> Unit,
    onLongPress: () -> Unit = {}
) {
    val colors = LocalNutriColors.current
    val progress = (waterMl.toFloat() / goalMl.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val waterTint = if (colors.isDark) Color(0xFFFFFFFF) else Color(0xFF09090B)
    GlassCard(
        hazeState = hazeState,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = {}, onLongClick = onLongPress)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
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
                            "$waterMl / $goalMl ml • Hold for custom",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                colors.textTertiary.copy(alpha = if (waterMl > 0) 0.22f else 0.10f)
                            )
                            .clickable(enabled = waterMl > 0, onClick = onUndo),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Remove,
                            contentDescription = "Remove water",
                            tint = colors.textPrimary.copy(alpha = if (waterMl > 0) 1f else 0.35f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(waterTint.copy(alpha = 0.20f))
                            .clickable(onClick = onAdd),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = "Add 250 ml",
                            tint = waterTint,
                            modifier = Modifier.size(18.dp)
                        )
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MealSectionCard(
    mealType: MealType,
    logs: List<FoodLogEntity>,
    totals: MacroTotals,
    favoriteNames: Set<String>,
    hazeState: HazeState?,
    onEdit: (FoodLogEntity) -> Unit = {},
    onDelete: (FoodLogEntity) -> Unit,
    onToggleFavorite: (FoodLogEntity) -> Unit,
    onAddClick: () -> Unit,
    onLongPressManual: () -> Unit = {}
) {
    val colors = LocalNutriColors.current
    var expanded by remember(mealType) { mutableStateOf(true) }

    GlassCard(
        hazeState = hazeState,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { if (logs.isNotEmpty()) expanded = !expanded },
                onLongClick = onLongPressManual
            )
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mealType.label, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        Text(
                            text = if (logs.isEmpty()) "No items • Hold for manual" else "${totals.calories.roundToInt()} kcal • ${logs.size} item${if (logs.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                    if (logs.isNotEmpty()) {
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = if (expanded) "Collapse ${mealType.label}" else "Expand ${mealType.label}",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.size(8.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
                        .combinedClickable(
                            onClick = onAddClick,
                            onLongClick = onLongPressManual
                        )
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

            AnimatedVisibility(visible = expanded && logs.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    logs.forEach { log ->
                        key(log.id) {
                            SwipeableFoodRow(
                                log = log,
                                onDelete = { onDelete(log) },
                                onClick = { onEdit(log) },
                                isFavorite = log.name.lowercase() in favoriteNames,
                                onToggleFavorite = { onToggleFavorite(log) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableFoodRow(
    log: FoodLogEntity,
    onDelete: () -> Unit,
    onClick: (() -> Unit)? = null,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null
) {
    val colors = LocalNutriColors.current
    val dismissState = rememberSwipeToDismissBoxState()

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onDelete()
            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }

    val totals = NutritionCalculator.forFoodLog(log)
    val isSwipingLeft = dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        backgroundContent = {
            if (isSwipingLeft) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NutriCoral.copy(alpha = 0.88f))
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = Color.White)
                }
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (colors.isDark) Color(0xFF18181B) else Color.White)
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

            if (onToggleFavorite != null) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = if (isFavorite) "Remove favorite" else "Save favorite",
                        tint = if (isFavorite) colors.textPrimary else colors.textTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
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
