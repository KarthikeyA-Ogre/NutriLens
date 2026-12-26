package com.example.nutrilens.core

data class GeminiModelOption(
    val id: String,
    val label: String,
    val badge: String
)

object Constants {
    /**
     * Primary default Gemini model used for food scanning and connection tests.
     * Users can also override this in Profile -> Gemini AI Connection.
     */
    const val GEMINI_MODEL = "gemini-helium"

    val GEMINI_MODEL_OPTIONS: List<GeminiModelOption> = listOf(
        GeminiModelOption("gemini-helium", "Gemini Helium", "Recommended"),
        GeminiModelOption("gemini-4-neon", "Gemini 4 Neon", "Fast Pro"),
        GeminiModelOption("gemini-4-carbon", "Gemini 4 Carbon", "Flagship"),
        GeminiModelOption("gemini-3.5-flash-lite", "Gemini 3.5 Flash-Lite", "Fastest")
    )

    /**
     * Automatic fallback models tried when the selected model returns 404, 500, 502, 503, or 504.
     */
    val GEMINI_FALLBACK_MODELS: List<String> = listOf(
        "gemini-helium",
        "gemini-3.5-flash-lite",
        "gemini-3.1-flash-lite"
    )

    const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
    const val OPEN_FOOD_FACTS_BASE_URL = "https://world.openfoodfacts.org/api/v2/product"

    const val IMAGE_MAX_DIMENSION_PX = 1280
    const val IMAGE_JPEG_QUALITY = 88
    const val LOW_CONFIDENCE_THRESHOLD = 0.6
    const val DEFAULT_WATER_GOAL_ML = 2500
    const val DEFAULT_FIBER_GOAL_G = 30
    const val WATER_STEP_ML = 250
}
