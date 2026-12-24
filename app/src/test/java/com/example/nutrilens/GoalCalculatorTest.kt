package com.example.nutrilens

import com.example.nutrilens.domain.ActivityLevel
import com.example.nutrilens.domain.Gender
import com.example.nutrilens.domain.GoalCalculator
import com.example.nutrilens.domain.GoalType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GoalCalculatorTest {

    @Test
    fun maleMaintainModerate_matchesMifflinStJeor() {
        // BMR = 10*70 + 6.25*175 - 5*25 + 5 = 700 + 1093.75 - 125 + 5 = 1673.75 -> 1674
        // TDEE = 1673.75 * 1.55 = 2594.3125 -> 2594
        val result = GoalCalculator.calculate(
            age = 25,
            gender = Gender.MALE,
            heightCm = 175.0,
            weightKg = 70.0,
            activityLevel = ActivityLevel.MODERATE,
            goalType = GoalType.MAINTAIN
        )
        assertEquals(1674, result.bmr)
        assertEquals(2594, result.tdee)
        assertEquals(2594, result.targetCalories)
    }

    @Test
    fun femaleLoseSedentary_subtracts500() {
        // BMR = 10*60 + 6.25*162 - 5*30 - 161 = 600 + 1012.5 - 150 - 161 = 1301.5 -> 1302
        // TDEE = 1301.5 * 1.2 = 1561.8 -> 1562
        // Target = max(1200, 1561.8 - 500) = 1200 (safe floor)
        val result = GoalCalculator.calculate(
            age = 30,
            gender = Gender.FEMALE,
            heightCm = 162.0,
            weightKg = 60.0,
            activityLevel = ActivityLevel.SEDENTARY,
            goalType = GoalType.LOSE
        )
        assertEquals(1302, result.bmr)
        assertEquals(1562, result.tdee)
        assertEquals(1200, result.targetCalories)
    }

    @Test
    fun maleGainVeryActive_adds300() {
        val result = GoalCalculator.calculate(
            age = 24,
            gender = Gender.MALE,
            heightCm = 180.0,
            weightKg = 75.0,
            activityLevel = ActivityLevel.VERY_ACTIVE,
            goalType = GoalType.GAIN
        )
        assertEquals(result.tdee + 300, result.targetCalories)
        assertTrue(result.proteinGoalG > 0)
        assertTrue(result.carbsGoalG > 0)
        assertTrue(result.fatGoalG > 0)
    }
}
