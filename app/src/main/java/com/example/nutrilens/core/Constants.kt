package com.example.nutrilens.core

object Constants {
    /**
     * Primary Gemini model used for food scanning and connection tests.
     * Change this one line to switch the default model.
     */
    const val GEMINI_MODEL = "gemini-3.8-flash"

    /**
     * Automatic fallback models tried when the primary model returns 503 (high demand)
     * or 504 (gateway timeout).
     */
    val GEMINI_FALLBACK_MODELS: List<String> = listOf(
        "gemini-3.5-flash-lite",
        "gemini-2.5-flash"
    )

    const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
    const val OPEN_FOOD_FACTS_BASE_URL = "https://world.openfoodfacts.org/api/v2/product"

    const val IMAGE_MAX_DIMENSION_PX = 1024
    const val IMAGE_JPEG_QUALITY = 82
    const val LOW_CONFIDENCE_THRESHOLD = 0.6
    const val DEFAULT_WATER_GOAL_ML = 2500
    const val WATER_STEP_ML = 250
}
