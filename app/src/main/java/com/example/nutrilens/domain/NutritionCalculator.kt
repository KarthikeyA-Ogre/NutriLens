package com.example.nutrilens.domain

import com.example.nutrilens.data.local.FoodLogEntity

/**
 * Single source of truth for scaling nutrition values by weight in grams.
 * calories = kcal_per_100g * grams / 100 (same for all macros).
 */
object NutritionCalculator {

    fun calculate(
        grams: Double,
        kcalPer100g: Double,
        proteinPer100g: Double,
        carbsPer100g: Double,
        fatPer100g: Double,
        fiberPer100g: Double = 0.0
    ): MacroTotals {
        val factor = grams.coerceAtLeast(0.0) / 100.0
        return MacroTotals(
            calories = kcalPer100g.coerceAtLeast(0.0) * factor,
            proteinG = proteinPer100g.coerceAtLeast(0.0) * factor,
            carbsG = carbsPer100g.coerceAtLeast(0.0) * factor,
            fatG = fatPer100g.coerceAtLeast(0.0) * factor,
            fiberG = fiberPer100g.coerceAtLeast(0.0) * factor
        )
    }

    fun forFoodLog(log: FoodLogEntity): MacroTotals = calculate(
        grams = log.grams,
        kcalPer100g = log.kcalPer100g,
        proteinPer100g = log.proteinPer100g,
        carbsPer100g = log.carbsPer100g,
        fatPer100g = log.fatPer100g,
        fiberPer100g = log.fiberPer100g
    )

    fun sumFoodLogs(logs: List<FoodLogEntity>): MacroTotals =
        logs.fold(MacroTotals()) { acc, log ->
            val item = forFoodLog(log)
            MacroTotals(
                calories = acc.calories + item.calories,
                proteinG = acc.proteinG + item.proteinG,
                carbsG = acc.carbsG + item.carbsG,
                fatG = acc.fatG + item.fatG,
                fiberG = acc.fiberG + item.fiberG
            )
        }

    fun sumDraftItems(items: List<DraftFoodItem>): MacroTotals =
        items.fold(MacroTotals()) { acc, item ->
            val t = item.totals
            MacroTotals(
                calories = acc.calories + t.calories,
                proteinG = acc.proteinG + t.proteinG,
                carbsG = acc.carbsG + t.carbsG,
                fatG = acc.fatG + t.fatG,
                fiberG = acc.fiberG + t.fiberG
            )
        }
}
