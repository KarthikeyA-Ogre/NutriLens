package com.example.nutrilens.ui.screens.log

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.nutrilens.core.DateUtils
import com.example.nutrilens.data.local.FoodLogEntity
import com.example.nutrilens.domain.NutritionCalculator
import com.example.nutrilens.ui.components.GlassButton
import com.example.nutrilens.ui.components.GlassCard
import com.example.nutrilens.ui.screens.home.SwipeableFoodRow
import com.example.nutrilens.ui.theme.LocalNutriColors
import com.example.nutrilens.ui.theme.NutriEmerald
import dev.chrisbanes.haze.HazeState
import kotlin.math.roundToInt

@Composable
fun LogScreen(
    allLogs: List<FoodLogEntity>,
    hazeState: HazeState?,
    onUpdateLog: (FoodLogEntity) -> Unit,
    onDeleteLog: (FoodLogEntity) -> Unit,
    onOpenManualAdd: () -> Unit
) {
    val colors = LocalNutriColors.current
    var query by remember { mutableStateOf("") }
    var editingLog by remember { mutableStateOf<FoodLogEntity?>(null) }

    val filtered = remember(allLogs, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) allLogs
        else allLogs.filter {
            it.name.lowercase().contains(q) || it.mealType.lowercase().contains(q)
        }
    }
    val grouped = remember(filtered) { filtered.groupBy { it.date } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Food Diary", style = MaterialTheme.typography.headlineLarge, color = colors.textPrimary)
                    Text("${allLogs.size} total entries", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                }
                GlassButton(
                    onClick = onOpenManualAdd,
                    hazeState = hazeState,
                    tintColor = NutriEmerald.copy(alpha = if (colors.isDark) 0.45f else 0.85f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                    Text("Add", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search logged meals…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = colors.textTertiary.copy(alpha = 0.35f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (grouped.isEmpty()) {
            item {
                GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (query.isBlank()) "Your diary is empty. Scan a meal or tap Add to log your first entry."
                        else "No meals match \"$query\".",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary
                    )
                }
            }
        } else {
            grouped.forEach { (dateIso, logs) ->
                val dayTotals = NutritionCalculator.sumFoodLogs(logs)
                item(key = "header_$dateIso") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            DateUtils.formatDisplay(dateIso),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            "${dayTotals.calories.roundToInt()} kcal",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                items(logs, key = { it.id }) { log ->
                    SwipeableFoodRow(
                        log = log,
                        onDelete = { onDeleteLog(log) },
                        onClick = { editingLog = log }
                    )
                }
            }
        }
    }

    editingLog?.let { log ->
        EditPortionDialog(
            log = log,
            onDismiss = { editingLog = null },
            onSave = { updated ->
                onUpdateLog(updated)
                editingLog = null
            }
        )
    }
}

@Composable
private fun EditPortionDialog(
    log: FoodLogEntity,
    onDismiss: () -> Unit,
    onSave: (FoodLogEntity) -> Unit
) {
    var grams by remember(log.id) { mutableDoubleStateOf(log.grams) }
    val preview = NutritionCalculator.calculate(
        grams = grams,
        kcalPer100g = log.kcalPer100g,
        proteinPer100g = log.proteinPer100g,
        carbsPer100g = log.carbsPer100g,
        fatPer100g = log.fatPer100g,
        fiberPer100g = log.fiberPer100g
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(log.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${grams.roundToInt()} g — ${preview.calories.roundToInt()} kcal")
                Text(
                    "P ${preview.proteinG.roundToInt()}g  •  C ${preview.carbsG.roundToInt()}g  •  F ${preview.fatG.roundToInt()}g",
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = grams.toFloat().coerceIn(10f, 1000f),
                    onValueChange = { grams = it.toDouble() },
                    valueRange = 10f..1000f
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(log.copy(grams = grams)) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
