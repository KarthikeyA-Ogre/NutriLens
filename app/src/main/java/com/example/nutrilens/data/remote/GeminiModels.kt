package com.example.nutrilens.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeminiFoodResponse(
    val items: List<GeminiFoodItem> = emptyList(),
    @SerialName("meal_summary") val mealSummary: String = ""
)

@Serializable
data class GeminiFoodItem(
    val name: String = "",
    @SerialName("estimated_weight_g") val estimatedWeightG: Double = 100.0,
    @SerialName("kcal_per_100g") val kcalPer100g: Double = 0.0,
    @SerialName("protein_per_100g") val proteinPer100g: Double = 0.0,
    @SerialName("carbs_per_100g") val carbsPer100g: Double = 0.0,
    @SerialName("fat_per_100g") val fatPer100g: Double = 0.0,
    @SerialName("fiber_per_100g") val fiberPer100g: Double = 0.0,
    val confidence: Double = 0.5,
    val notes: String = ""
)
