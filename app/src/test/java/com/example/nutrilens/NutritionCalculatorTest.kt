package com.example.nutrilens

import com.example.nutrilens.domain.DraftFoodItem
import com.example.nutrilens.domain.NutritionCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class NutritionCalculatorTest {

    @Test
    fun calculate_scalesMacrosByGrams() {
        val totals = NutritionCalculator.calculate(
            grams = 150.0,
            kcalPer100g = 200.0,
            proteinPer100g = 10.0,
            carbsPer100g = 25.0,
            fatPer100g = 6.0,
            fiberPer100g = 4.0
        )
        assertEquals(300.0, totals.calories, 0.001)
        assertEquals(15.0, totals.proteinG, 0.001)
        assertEquals(37.5, totals.carbsG, 0.001)
        assertEquals(9.0, totals.fatG, 0.001)
        assertEquals(6.0, totals.fiberG, 0.001)
    }

    @Test
    fun draftFoodItem_multiplierScalesLive() {
        val item = DraftFoodItem(
            localId = "1",
            name = "Dal Tadka",
            baseGrams = 180.0,
            multiplier = 1.5,
            kcalPer100g = 120.0,
            proteinPer100g = 6.0,
            carbsPer100g = 14.0,
            fatPer100g = 4.0,
            fiberPer100g = 4.5
        )
        // 180 * 1.5 = 270g -> 120 * 2.7 = 324 kcal
        assertEquals(270.0, item.effectiveGrams, 0.001)
        assertEquals(324.0, item.totals.calories, 0.001)
        assertEquals(16.2, item.totals.proteinG, 0.001)
    }

    @Test
    fun sumDraftItems_aggregatesMultipleItems() {
        val rice = DraftFoodItem("1", "Rice", 150.0, 1.0, 130.0, 2.7, 28.0, 0.3, 0.4)
        val dal = DraftFoodItem("2", "Dal", 200.0, 1.0, 118.0, 6.2, 14.5, 4.1, 4.5)
        val total = NutritionCalculator.sumDraftItems(listOf(rice, dal))
        assertEquals(195.0 + 236.0, total.calories, 0.001)
    }
}
