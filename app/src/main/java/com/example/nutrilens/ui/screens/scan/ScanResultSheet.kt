package com.example.nutrilens.ui.screens.scan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.nutrilens.core.Constants
import com.example.nutrilens.domain.DraftFoodItem
import com.example.nutrilens.domain.MealType
import com.example.nutrilens.domain.NutritionCalculator
import com.example.nutrilens.ui.components.GlassButton
import com.example.nutrilens.ui.theme.CarbsColor
import com.example.nutrilens.ui.theme.FatColor
import com.example.nutrilens.ui.theme.LocalNutriColors
import com.example.nutrilens.ui.theme.NutriAmber
import com.example.nutrilens.ui.theme.NutriCoral
import com.example.nutrilens.ui.theme.NutriEmerald
import com.example.nutrilens.ui.theme.ProteinColor
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanResultSheet(
    items: List<DraftFoodItem>,
    photoPath: String?,
    summary: String,
    selectedMealType: MealType,
    extraContext: String,
    canReanalyze: Boolean,
    onUpdateItem: (DraftFoodItem) -> Unit,
    onDeleteItem: (String) -> Unit,
    onAddItem: (DraftFoodItem) -> Unit,
    onMealTypeChange: (MealType) -> Unit,
    onExtraContextChange: (String) -> Unit,
    onReanalyze: () -> Unit,
    onConfirmLog: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalNutriColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val total = NutritionCalculator.sumDraftItems(items)
    var showAddForm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (colors.isDark) Color(0xFF111113) else Color(0xFFF8F8FA),
        contentColor = colors.textPrimary,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header row with optional photo thumbnail
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!photoPath.isNullOrBlank() && File(photoPath).exists()) {
                    AsyncImage(
                        model = File(photoPath),
                        contentDescription = "Scanned meal",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${total.calories.roundToInt()} kcal",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "P ${total.proteinG.roundToInt()}g  •  C ${total.carbsG.roundToInt()}g  •  F ${total.fatG.roundToInt()}g  •  Fib ${total.fiberG.roundToInt()}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    if (summary.isNotBlank()) {
                        Text(summary, style = MaterialTheme.typography.bodyMedium, color = colors.textTertiary)
                    }
                }
            }

            // Meal type selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealType.entries.forEach { meal ->
                    val selected = meal == selectedMealType
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                                else colors.textTertiary.copy(alpha = 0.12f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onMealTypeChange(meal) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = meal.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) MaterialTheme.colorScheme.primary else colors.textPrimary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            // Editable items
            items.forEach { item ->
                DraftItemEditorCard(
                    item = item,
                    onUpdate = onUpdateItem,
                    onDelete = { onDeleteItem(item.localId) }
                )
            }

            // Add missing item toggle / form
            if (showAddForm) {
                AddMissingItemCard(
                    onAdd = { newItem ->
                        onAddItem(newItem)
                        showAddForm = false
                    },
                    onCancel = { showAddForm = false }
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, colors.textTertiary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .clickable { showAddForm = true }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Add missing item", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }

            // Optional "add context" + Re-analyze button
            if (canReanalyze) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = extraContext,
                        onValueChange = onExtraContextChange,
                        label = { Text("Add context (e.g. cooked in 1 tbsp oil)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = colors.textTertiary.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    GlassButton(
                        onClick = onReanalyze,
                        tintColor = colors.textTertiary.copy(alpha = 0.18f),
                        contentPadding = PaddingValues(vertical = 11.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Re-analyze with Context", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                    }
                }
            }

            // Required AI Disclaimer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.textTertiary.copy(alpha = 0.12f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                Text(
                    text = "Calories and macros are AI estimates and may sometimes be wrong. Please check and adjust before logging.",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
            }

            // Confirm CTA
            GlassButton(
                onClick = onConfirmLog,
                enabled = items.isNotEmpty(),
                tintColor = NutriEmerald.copy(alpha = if (colors.isDark) 0.55f else 0.92f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Add to Log (${total.calories.roundToInt()} kcal)",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DraftItemEditorCard(
    item: DraftFoodItem,
    onUpdate: (DraftFoodItem) -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalNutriColors.current
    val totals = item.totals
    val lowConfidence = item.confidence < Constants.LOW_CONFIDENCE_THRESHOLD

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(if (colors.isDark) Color.White.copy(alpha = 0.07f) else Color.White)
            .border(
                width = 1.dp,
                color = if (lowConfidence) NutriAmber.copy(alpha = 0.6f)
                else colors.textTertiary.copy(alpha = 0.22f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (lowConfidence) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(NutriAmber.copy(alpha = 0.18f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = NutriAmber, modifier = Modifier.size(15.dp))
                Text(
                    "Not sure, please confirm",
                    style = MaterialTheme.typography.labelSmall,
                    color = NutriAmber,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = item.name,
                onValueChange = { onUpdate(item.copy(name = it)) },
                label = { Text("Item") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove item", tint = NutriCoral)
            }
        }

        // Portion grams input + live calories
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedTextField(
                value = item.effectiveGrams.roundToInt().toString(),
                onValueChange = { raw ->
                    val parsed = raw.filter(Char::isDigit).toDoubleOrNull()
                    if (parsed != null && parsed >= 1.0) {
                        onUpdate(item.copy(baseGrams = parsed, multiplier = 1.0))
                    }
                },
                label = { Text("Grams (g)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(width = 112.dp, height = 60.dp)
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${totals.calories.roundToInt()} kcal",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("P ${totals.proteinG.roundToInt()}g", style = MaterialTheme.typography.labelSmall, color = ProteinColor)
                    Text("C ${totals.carbsG.roundToInt()}g", style = MaterialTheme.typography.labelSmall, color = CarbsColor)
                    Text("F ${totals.fatG.roundToInt()}g", style = MaterialTheme.typography.labelSmall, color = FatColor)
                }
            }
        }

        // 0.5x to 3x portion multiplier slider
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Portion multiplier", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                Text(
                    String.format(Locale.US, "%.1fx (%dg)", item.multiplier, item.effectiveGrams.roundToInt()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Slider(
                value = item.multiplier.toFloat().coerceIn(0.5f, 3.0f),
                onValueChange = { onUpdate(item.copy(multiplier = it.toDouble())) },
                valueRange = 0.5f..3.0f,
                colors = SliderDefaults.colors(
                    thumbColor = colors.textPrimary,
                    activeTrackColor = colors.textPrimary,
                    inactiveTrackColor = colors.textTertiary.copy(alpha = 0.28f)
                )
            )
        }

        if (item.notes.isNotBlank()) {
            Text(
                text = "Note: ${item.notes}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textTertiary
            )
        }
    }
}

@Composable
private fun AddMissingItemCard(
    onAdd: (DraftFoodItem) -> Unit,
    onCancel: () -> Unit
) {
    val colors = LocalNutriColors.current
    var name by remember { mutableStateOf("") }
    var grams by remember { mutableStateOf("100") }
    var kcal100 by remember { mutableStateOf("150") }
    var protein100 by remember { mutableStateOf("5") }
    var carbs100 by remember { mutableStateOf("20") }
    var fat100 by remember { mutableStateOf("5") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color.White)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Add Custom Item", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Food name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = grams,
                onValueChange = { grams = it.filter(Char::isDigit) },
                label = { Text("Grams") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = kcal100,
                onValueChange = { kcal100 = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("kcal/100g") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = protein100,
                onValueChange = { protein100 = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("P/100g") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = carbs100,
                onValueChange = { carbs100 = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("C/100g") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = fat100,
                onValueChange = { fat100 = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("F/100g") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .clickable(onClick = onCancel)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Cancel", color = colors.textSecondary)
            }
            GlassButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(
                            DraftFoodItem(
                                localId = UUID.randomUUID().toString(),
                                name = name.trim(),
                                baseGrams = grams.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 100.0,
                                kcalPer100g = kcal100.toDoubleOrNull() ?: 0.0,
                                proteinPer100g = protein100.toDoubleOrNull() ?: 0.0,
                                carbsPer100g = carbs100.toDoubleOrNull() ?: 0.0,
                                fatPer100g = fat100.toDoubleOrNull() ?: 0.0,
                                fiberPer100g = 0.0,
                                confidence = 1.0,
                                notes = "Manually added"
                            )
                        )
                    }
                },
                tintColor = NutriEmerald.copy(alpha = 0.8f),
                contentPadding = PaddingValues(vertical = 10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Add Item", color = Color.White, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
