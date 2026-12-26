package com.example.nutrilens.domain

enum class MealType(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACKS("Snacks");

    companion object {
        fun fromString(value: String): MealType =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true) }
                ?: LUNCH

        fun guessForCurrentHour(hour: Int): MealType = when (hour) {
            in 5..10 -> BREAKFAST
            in 11..15 -> LUNCH
            in 16..18 -> SNACKS
            else -> DINNER
        }
    }
}

enum class Gender(val label: String) {
    MALE("Male"),
    FEMALE("Female")
}

enum class ActivityLevel(val label: String, val description: String, val multiplier: Double) {
    SEDENTARY("Sedentary", "Little or no exercise", 1.2),
    LIGHT("Light", "Exercise 1–3 days/week", 1.375),
    MODERATE("Moderate", "Exercise 3–5 days/week", 1.55),
    VERY_ACTIVE("Very Active", "Hard exercise 6–7 days/week", 1.725)
}

enum class GoalType(val label: String, val deltaKcal: Int) {
    LOSE("Lose Weight", -500),
    MAINTAIN("Maintain", 0),
    GAIN("Gain Weight", 300)
}

data class DailyGoalBreakdown(
    val bmr: Int,
    val tdee: Int,
    val targetCalories: Int,
    val proteinGoalG: Double,
    val carbsGoalG: Double,
    val fatGoalG: Double
)

data class MacroTotals(
    val calories: Double = 0.0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double = 0.0
)

/**
 * Editable food item produced by Gemini Vision, Barcode lookup, or Manual entry.
 * Calories and macros are always calculated by the app from per-100g values * grams / 100.
 */
data class DraftFoodItem(
    val localId: String,
    val name: String,
    val baseGrams: Double,
    val multiplier: Double = 1.0,
    val kcalPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double,
    val confidence: Double = 1.0,
    val notes: String = ""
) {
    val effectiveGrams: Double
        get() = (baseGrams * multiplier).coerceAtLeast(1.0)

    val totals: MacroTotals
        get() = NutritionCalculator.calculate(
            grams = effectiveGrams,
            kcalPer100g = kcalPer100g,
            proteinPer100g = proteinPer100g,
            carbsPer100g = carbsPer100g,
            fatPer100g = fatPer100g,
            fiberPer100g = fiberPer100g
        )
}

sealed class ScanError(val title: String, val message: String) {
    val suggestOwnApiKey: Boolean
        get() = when (this) {
            is QuotaExceeded, is Timeout, is MissingApiKey, is Unauthorized -> true
            is ApiError -> code in setOf(429, 500, 502, 503, 504) ||
                detail.contains("high demand", ignoreCase = true) ||
                detail.contains("overload", ignoreCase = true) ||
                detail.contains("busy", ignoreCase = true) ||
                detail.contains("quota", ignoreCase = true) ||
                detail.contains("rate", ignoreCase = true)
            else -> false
        }

    data object MissingApiKey : ScanError(
        title = "API Key Missing",
        message = "Add your free Gemini API key in Profile → Gemini AI Connection to scan meals."
    )
    data object NoInternet : ScanError(
        title = "No Internet Connection",
        message = "Please check your connection and try again, or use Manual mode offline."
    )
    data object Timeout : ScanError(
        title = "AI Is Busy Right Now",
        message = "The request timed out due to heavy traffic. Try again in a moment or switch to your own free API key."
    )
    data object Unauthorized : ScanError(
        title = "Authentication Failed (401)",
        message = "Your Gemini API key appears invalid or lacks permission. Check it in Profile → Gemini AI Connection."
    )
    data object QuotaExceeded : ScanError(
        title = "API Limit Reached (429)",
        message = "The shared Gemini API hit its rate limit. Add your own free key in Profile to scan without waiting."
    )
    data object NoFoodFound : ScanError(
        title = "No Food Detected",
        message = "We couldn't identify food in this image. Try a clearer photo or add items manually."
    )
    data class InvalidResponse(val detail: String) : ScanError(
        title = "Unreadable AI Response",
        message = "The model returned an unexpected format. Please retry. ($detail)"
    )
    data class ProductNotFound(val barcode: String) : ScanError(
        title = "Product Not Found",
        message = "Barcode $barcode isn't in Open Food Facts yet. You can add it manually."
    )
    data object OutOfMemory : ScanError(
        title = "Image Too Large",
        message = "Not enough memory to process this photo. Switch Photo quality to Fast in Profile or pick a smaller image."
    )
    data class CameraError(val errorTitle: String, val errorMessage: String) : ScanError(
        title = errorTitle,
        message = errorMessage
    )
    data class ApiError(val code: Int, val detail: String) : ScanError(
        title = "API Error ($code)",
        message = detail.ifBlank { "An unexpected error occurred while calling the service." }
    )
}
