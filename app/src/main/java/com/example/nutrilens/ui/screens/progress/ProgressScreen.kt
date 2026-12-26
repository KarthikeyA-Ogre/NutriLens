package com.example.nutrilens.ui.screens.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.nutrilens.core.DateUtils
import com.example.nutrilens.core.UnitConverter
import com.example.nutrilens.core.WeightUnit
import com.example.nutrilens.data.local.FoodLogEntity
import com.example.nutrilens.data.local.WeightLogEntity
import com.example.nutrilens.domain.NutritionCalculator
import com.example.nutrilens.ui.components.GlassButton
import com.example.nutrilens.ui.components.GlassCard
import com.example.nutrilens.ui.theme.LocalNutriColors
import com.example.nutrilens.ui.theme.NutriAmber
import com.example.nutrilens.ui.theme.NutriCoral
import com.example.nutrilens.ui.theme.NutriEmerald
import com.example.nutrilens.ui.theme.NutriTeal
import dev.chrisbanes.haze.HazeState
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    allFoodLogs: List<FoodLogEntity>,
    weightLogs: List<WeightLogEntity>,
    loggedDates: List<String>,
    calorieGoal: Int,
    weightUnit: WeightUnit,
    hazeState: HazeState?,
    onAddWeight: (Double, String) -> Unit,
    onDeleteWeight: (WeightLogEntity) -> Unit
) {
    val colors = LocalNutriColors.current
    var showWeightDialog by remember { mutableStateOf(false) }

    val last7Days = remember { DateUtils.lastNDaysIso(7) }
    val weeklyCalories = remember(allFoodLogs, last7Days) {
        last7Days.map { date ->
            val sum = NutritionCalculator.sumFoodLogs(allFoodLogs.filter { it.date == date }).calories
            date to sum.roundToInt()
        }
    }
    val weeklyMacros = remember(allFoodLogs, last7Days) {
        val last7Set = last7Days.toSet()
        NutritionCalculator.sumFoodLogs(allFoodLogs.filter { it.date in last7Set })
    }
    val averageIntake = remember(weeklyCalories) {
        val nonZero = weeklyCalories.map { it.second }.filter { it > 0 }
        if (nonZero.isEmpty()) 0 else nonZero.average().roundToInt()
    }
    val streak = remember(loggedDates) { calculateStreak(loggedDates) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text("Progress", style = MaterialTheme.typography.headlineLarge, color = colors.textPrimary)
                Text("Your weekly nutrition & weight trends", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }
        }

        // Streak & 7-Day Average Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(hazeState = hazeState, modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(NutriAmber.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = NutriAmber)
                        }
                        Column {
                            Text("Streak", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            Text("$streak day${if (streak == 1) "" else "s"}", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        }
                    }
                }
                GlassCard(hazeState = hazeState, modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(NutriTeal.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = NutriTeal)
                        }
                        Column {
                            Text("7d Avg", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            Text("$averageIntake kcal", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        }
                    }
                }
            }
        }

        // Weekly Calories vs Goal Chart
        item {
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Weekly Calories", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        Text("Goal: $calorieGoal", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }

                    WeeklyCaloriesChart(
                        data = weeklyCalories,
                        goal = calorieGoal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weeklyCalories.forEach { (iso, kcal) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = DateUtils.formatShortDay(iso),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = if (kcal > 0) "$kcal" else "-",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textTertiary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Macro Distribution Donut (7-Day Split)
        item {
            MacroSplitDonutCard(
                proteinG = weeklyMacros.proteinG,
                carbsG = weeklyMacros.carbsG,
                fatG = weeklyMacros.fatG,
                hazeState = hazeState
            )
        }

        // Weight Log & Trend Chart
        item {
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Weight Log", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                            val latest = weightLogs.lastOrNull()
                            Text(
                                text = if (latest != null) "Latest: ${UnitConverter.formatWeight(latest.weightKg, weightUnit)}"
                                else "Log your first weight entry",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                        GlassButton(
                            onClick = { showWeightDialog = true },
                            tintColor = NutriEmerald.copy(alpha = 0.8f),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text("Log", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }

                    if (weightLogs.size >= 2) {
                        WeightLineChart(
                            logs = weightLogs.takeLast(12),
                            weightUnit = weightUnit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        )
                    } else {
                        Text(
                            text = "Add at least 2 entries to display the trend chart.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textTertiary
                        )
                    }
                }
            }
        }

        items(weightLogs.reversed().take(10), key = { it.id }) { entry ->
            GlassCard(
                hazeState = hazeState,
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(UnitConverter.formatWeight(entry.weightKg, weightUnit), style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        Text(
                            text = DateUtils.formatDisplay(entry.date) + if (entry.note.isNotBlank()) " • ${entry.note}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                    IconButton(onClick = { onDeleteWeight(entry) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete weight entry", tint = NutriCoral)
                    }
                }
            }
        }
    }

    if (showWeightDialog) {
        AddWeightDialog(
            weightUnit = weightUnit,
            onDismiss = { showWeightDialog = false },
            onSave = { displayVal, note ->
                val kg = UnitConverter.toKg(displayVal, weightUnit)
                onAddWeight(kg, note)
                showWeightDialog = false
            }
        )
    }
}

@Composable
private fun WeeklyCaloriesChart(
    data: List<Pair<String, Int>>,
    goal: Int,
    modifier: Modifier = Modifier
) {
    val colors = LocalNutriColors.current
    val maxVal = max(goal, data.maxOfOrNull { it.second } ?: 0).coerceAtLeast(100) * 1.15f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val barSlot = w / data.size.coerceAtLeast(1)
        val barWidth = (barSlot * 0.48f).coerceAtLeast(10f)

        // Dashed goal line
        val goalY = h - (goal / maxVal) * h
        drawLine(
            color = if (colors.isDark) Color.White.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.35f),
            start = Offset(0f, goalY),
            end = Offset(w, goalY),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
        )

        data.forEachIndexed { idx, (_, kcal) ->
            val xCenter = barSlot * idx + barSlot / 2f
            val barH = ((kcal / maxVal) * h).coerceAtLeast(if (kcal > 0) 6f else 2f)
            val barColor = when {
                kcal == 0 -> colors.textTertiary.copy(alpha = 0.18f)
                kcal > goal -> if (colors.isDark) Color(0xFF71717A) else Color(0xFF52525B)
                else -> if (colors.isDark) Color(0xFFFFFFFF) else Color(0xFF09090B)
            }
            drawRoundRect(
                color = barColor,
                topLeft = Offset(xCenter - barWidth / 2f, h - barH),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }
    }
}

@Composable
private fun WeightLineChart(
    logs: List<WeightLogEntity>,
    weightUnit: WeightUnit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNutriColors.current
    val strokeColor = if (colors.isDark) Color(0xFFFFFFFF) else Color(0xFF09090B)
    val values = logs.map { UnitConverter.displayWeightValue(it.weightKg, weightUnit).toFloat() }
    val minV = (values.minOrNull() ?: 0f) - 1f
    val maxV = (values.maxOrNull() ?: 1f) + 1f
    val range = (maxV - minV).coerceAtLeast(1f)

    Canvas(modifier = modifier) {
        val pad = 16f
        val chartW = size.width - pad * 2
        val chartH = size.height - pad * 2
        val path = Path()

        values.forEachIndexed { index, v ->
            val x = pad + (index.toFloat() / (values.size - 1).coerceAtLeast(1)) * chartW
            val y = pad + (1f - (v - minV) / range) * chartH
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(color = strokeColor, radius = 6f, center = Offset(x, y))
        }

        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun AddWeightDialog(
    weightUnit: WeightUnit,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit
) {
    var weightText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Weight (${weightUnit.label})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Weight (${weightUnit.label})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val value = weightText.toDoubleOrNull()
                    if (value != null && value > 10.0) onSave(value, note.trim())
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun MacroSplitDonutCard(
    proteinG: Double,
    carbsG: Double,
    fatG: Double,
    hazeState: HazeState?
) {
    val colors = LocalNutriColors.current
    val pCal = (proteinG * 4.0).coerceAtLeast(0.0)
    val cCal = (carbsG * 4.0).coerceAtLeast(0.0)
    val fCal = (fatG * 9.0).coerceAtLeast(0.0)
    val total = (pCal + cCal + fCal).coerceAtLeast(0.0)

    val pPct = if (total > 0) ((pCal / total) * 100).roundToInt() else 0
    val cPct = if (total > 0) ((cCal / total) * 100).roundToInt() else 0
    val fPct = if (total > 0) ((fCal / total) * 100).roundToInt() else 0

    val pColor = if (colors.isDark) Color(0xFFFFFFFF) else Color(0xFF09090B)
    val cColor = if (colors.isDark) Color(0xFFA1A1AA) else Color(0xFF52525B)
    val fColor = if (colors.isDark) Color(0xFF52525B) else Color(0xFFA1A1AA)

    GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(modifier = Modifier.size(96.dp)) {
                val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Butt)
                val arcSize = Size(size.width - stroke.width, size.height - stroke.width)
                val topLeft = Offset(stroke.width / 2f, stroke.width / 2f)

                if (total <= 0.0) {
                    drawArc(
                        color = colors.textTertiary.copy(alpha = 0.2f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke
                    )
                } else {
                    var start = -90f
                    val pSweep = (pCal / total * 360.0).toFloat()
                    val cSweep = (cCal / total * 360.0).toFloat()
                    val fSweep = (360f - pSweep - cSweep).coerceAtLeast(0f)

                    if (pSweep > 0f) {
                        drawArc(pColor, start, pSweep, false, topLeft, arcSize, style = stroke)
                        start += pSweep
                    }
                    if (cSweep > 0f) {
                        drawArc(cColor, start, cSweep, false, topLeft, arcSize, style = stroke)
                        start += cSweep
                    }
                    if (fSweep > 0f) {
                        drawArc(fColor, start, fSweep, false, topLeft, arcSize, style = stroke)
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("7-Day Macro Split", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                MacroLegendRow("Protein", "$pPct%", "${proteinG.roundToInt()}g", pColor)
                MacroLegendRow("Carbs", "$cPct%", "${carbsG.roundToInt()}g", cColor)
                MacroLegendRow("Fat", "$fPct%", "${fatG.roundToInt()}g", fColor)
            }
        }
    }
}

@Composable
private fun MacroLegendRow(label: String, pct: String, grams: String, dotColor: Color) {
    val colors = LocalNutriColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(dotColor))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }
        Text("$pct ($grams)", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
    }
}

private fun calculateStreak(loggedDatesIso: List<String>): Int {
    if (loggedDatesIso.isEmpty()) return 0
    val dateSet = loggedDatesIso.toSet()
    var cursor = LocalDate.now()
    if (!dateSet.contains(DateUtils.toIso(cursor))) {
        cursor = cursor.minusDays(1)
        if (!dateSet.contains(DateUtils.toIso(cursor))) return 0
    }
    var streak = 0
    while (dateSet.contains(DateUtils.toIso(cursor))) {
        streak++
        cursor = cursor.minusDays(1)
    }
    return streak
}
