package com.example.nutrilens.domain

import kotlin.math.roundToInt

/**
 * Calculates BMR, TDEE, daily calorie goal, and macro splits via the Mifflin-St Jeor equation.
 */
object GoalCalculator {

    fun calculate(
        age: Int,
        gender: Gender,
        heightCm: Double,
        weightKg: Double,
        activityLevel: ActivityLevel,
        goalType: GoalType
    ): DailyGoalBreakdown {
        val safeAge = age.coerceIn(10, 120)
        val safeHeight = heightCm.coerceIn(100.0, 260.0)
        val safeWeight = weightKg.coerceIn(25.0, 350.0)

        val genderOffset = when (gender) {
            Gender.MALE -> 5.0
            Gender.FEMALE -> -161.0
        }
        val bmr = 10.0 * safeWeight + 6.25 * safeHeight - 5.0 * safeAge + genderOffset
        val tdee = bmr * activityLevel.multiplier
        val targetCalories = (tdee + goalType.deltaKcal).roundToInt().coerceAtLeast(1200)

        // Balanced macro split: 25% protein (4 kcal/g), 45% carbs (4 kcal/g), 30% fat (9 kcal/g)
        val proteinG = (targetCalories * 0.25) / 4.0
        val carbsG = (targetCalories * 0.45) / 4.0
        val fatG = (targetCalories * 0.30) / 9.0

        return DailyGoalBreakdown(
            bmr = bmr.roundToInt(),
            tdee = tdee.roundToInt(),
            targetCalories = targetCalories,
            proteinGoalG = proteinG.roundToInt().toDouble(),
            carbsGoalG = carbsG.roundToInt().toDouble(),
            fatGoalG = fatG.roundToInt().toDouble()
        )
    }
}
