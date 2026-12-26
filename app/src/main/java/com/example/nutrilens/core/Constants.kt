package com.example.nutrilens.core

data class GeminiModelOption(
    val id: String,
    val label: String,
    val badge: String
)

enum class PhotoQuality(val label: String, val subtitle: String, val maxDimensionPx: Int) {
    FAST("Fast", "1280 px • quicker upload", 1280),
    HIGH_DETAIL("High detail", "1920 px • sharper plates", 1920)
}

object Constants {
    /**
     * Primary default Gemini model used for food scanning and connection tests.
     * Flash-Lite is fastest and works reliably on free-tier API keys.
     */
    const val GEMINI_MODEL = "gemini-3.5-flash-lite"

    val GEMINI_MODEL_OPTIONS: List<GeminiModelOption> = listOf(
        GeminiModelOption("gemini-3.5-flash-lite", "Gemini 3.5 Flash-Lite", "Free & Fast"),
        GeminiModelOption("gemini-3.1-flash-lite", "Gemini 3.1 Flash-Lite", "Backup Free"),
        GeminiModelOption("gemini-helium", "Gemini Helium", "Balanced"),
        GeminiModelOption("gemini-4-neon", "Gemini 4 Neon", "Pro (Quota)"),
        GeminiModelOption("gemini-4-carbon", "Gemini 4 Carbon", "Flagship (Quota)")
    )

    /**
     * Automatic fallback models tried when the selected model returns 404, 429, 500, 502, 503, or 504.
     */
    val GEMINI_FALLBACK_MODELS: List<String> = listOf(
        "gemini-3.5-flash-lite",
        "gemini-3.1-flash-lite",
        "gemini-helium"
    )

    const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
    const val OPEN_FOOD_FACTS_BASE_URL = "https://world.openfoodfacts.org/api/v2/product"

    const val IMAGE_MAX_DIMENSION_PX = 1280
    const val IMAGE_JPEG_QUALITY = 85
    const val IMAGE_MAX_UPLOAD_BYTES = 1_000_000
    const val LOW_CONFIDENCE_THRESHOLD = 0.6
    const val DEFAULT_WATER_GOAL_ML = 2500
    const val DEFAULT_FIBER_GOAL_G = 30
    const val WATER_STEP_ML = 250
}
