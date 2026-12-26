package com.example.nutrilens.data.remote

import android.util.Base64
import com.example.nutrilens.BuildConfig
import com.example.nutrilens.core.Constants
import com.example.nutrilens.domain.DraftFoodItem
import com.example.nutrilens.domain.ScanError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed class GeminiScanOutcome {
    data class Success(val items: List<DraftFoodItem>, val summary: String) : GeminiScanOutcome()
    data class Failure(val error: ScanError) : GeminiScanOutcome()
}

data class GeminiConnectionTestResult(
    val success: Boolean,
    val message: String
)

class GeminiApiService(
    private val client: OkHttpClient,
    private val fallbackApiKey: String = BuildConfig.GEMINI_API_KEY
) {
    @Volatile
    private var overrideApiKey: String = ""

    @Volatile
    private var selectedModel: String = Constants.GEMINI_MODEL

    fun setCustomApiKey(key: String) {
        overrideApiKey = key.trim()
    }

    fun setSelectedModel(model: String) {
        val cleaned = model.trim()
        selectedModel = if (cleaned.isBlank() || cleaned.equals("gemini-3.8-flash", ignoreCase = true)) {
            Constants.GEMINI_MODEL
        } else {
            cleaned
        }
    }

    private fun resolveApiKey(): String =
        overrideApiKey.ifBlank { fallbackApiKey }

    private fun resolveModelsToTry(): List<String> =
        (listOf(selectedModel) + Constants.GEMINI_FALLBACK_MODELS).distinct()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun analyzeFoodImage(
        jpegBytes: ByteArray,
        extraContext: String = ""
    ): GeminiScanOutcome = withContext(Dispatchers.IO) {
        if (resolveApiKey().isBlank()) {
            return@withContext GeminiScanOutcome.Failure(ScanError.MissingApiKey)
        }

        val base64Image = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
        val prompt = buildFoodPrompt(extraContext)
        val bodyJson = buildVisionRequestBody(prompt, base64Image)

        val modelsToTry = resolveModelsToTry()
        var lastError: ScanError = ScanError.InvalidResponse("Unknown error")

        for ((index, model) in modelsToTry.withIndex()) {
            when (val http = executeGenerateContent(bodyJson, model)) {
                is HttpCallResult.Success -> {
                    when (val parsed = GeminiJsonParser.parseFoodResponse(http.text)) {
                        is ParsedGeminiResult.Success -> {
                            return@withContext GeminiScanOutcome.Success(parsed.items, parsed.summary)
                        }
                        is ParsedGeminiResult.Failure -> {
                            lastError = parsed.error
                            if (parsed.error is ScanError.NoFoodFound) {
                                return@withContext GeminiScanOutcome.Failure(parsed.error)
                            }
                            if (index < modelsToTry.lastIndex) {
                                delay(600L)
                            }
                        }
                    }
                }
                is HttpCallResult.Failure -> {
                    lastError = http.error
                    val isRetryable = http.statusCode in setOf(404, 429, 500, 502, 503, 504) ||
                        http.error is ScanError.Timeout
                    if (!isRetryable || index == modelsToTry.lastIndex) {
                        return@withContext GeminiScanOutcome.Failure(http.error)
                    }
                    delay(900L)
                }
            }
        }
        GeminiScanOutcome.Failure(lastError)
    }

    suspend fun testConnection(): GeminiConnectionTestResult = withContext(Dispatchers.IO) {
        if (resolveApiKey().isBlank()) {
            return@withContext GeminiConnectionTestResult(
                success = false,
                message = ScanError.MissingApiKey.message
            )
        }

        val body = buildJsonObject {
            putJsonArray("contents") {
                add(buildJsonObject {
                    putJsonArray("parts") {
                        add(buildJsonObject { put("text", "Reply with the single word: OK") })
                    }
                })
            }
            putJsonObject("generationConfig") {
                // Thinking models need headroom beyond the final reply word
                put("maxOutputTokens", 256)
                put("temperature", 0)
            }
        }.toString()

        val modelsToTry = resolveModelsToTry()
        var firstError: ScanError? = null
        var firstCode = 0
        for ((index, model) in modelsToTry.withIndex()) {
            when (val result = executeGenerateContent(body, model)) {
                is HttpCallResult.Success -> {
                    return@withContext if (index == 0) {
                        GeminiConnectionTestResult(
                            success = true,
                            message = "Connected! Model $model responded: \"${result.text.trim().take(32)}\""
                        )
                    } else {
                        GeminiConnectionTestResult(
                            success = true,
                            message = "${modelsToTry.first()} was unavailable ($firstCode), fallback $model responded: \"${result.text.trim().take(32)}\""
                        )
                    }
                }
                is HttpCallResult.Failure -> {
                    if (firstError == null) {
                        firstError = result.error
                        firstCode = result.statusCode
                    }
                    val retryable = result.statusCode in setOf(404, 429, 500, 502, 503, 504) ||
                        result.error is ScanError.Timeout
                    if (!retryable || index == modelsToTry.lastIndex) {
                        return@withContext GeminiConnectionTestResult(
                            success = false,
                            message = "${firstError.title}: ${firstError.message}"
                        )
                    }
                }
            }
        }
        GeminiConnectionTestResult(
            success = false,
            message = "${firstError?.title ?: "Error"}: ${firstError?.message ?: "Connection failed"}"
        )
    }

    /**
     * Text-only nutrition estimator for Manual mode: user provides food name & grams,
     * Gemini returns accurate per-100g calories + protein/carbs/fat/fiber so the app
     * scales all numbers consistently.
     */
    suspend fun estimateFoodByName(
        foodName: String,
        grams: Double
    ): GeminiScanOutcome = withContext(Dispatchers.IO) {
        if (resolveApiKey().isBlank()) {
            return@withContext GeminiScanOutcome.Failure(ScanError.MissingApiKey)
        }
        val cleanName = foodName.trim()
        val safeGrams = grams.coerceIn(1.0, 5000.0)
        val prompt = """
            You are an expert nutritionist. Estimate accurate per-100g cooked nutrition values for this food:
            Food: "$cleanName"
            Portion entered by user: ${safeGrams.toInt()} grams.
            Support both Indian and international dishes.
            Return ONE item with:
            - name: concise common name for "$cleanName"
            - estimated_weight_g: $safeGrams
            - kcal_per_100g, protein_per_100g, carbs_per_100g, fat_per_100g, fiber_per_100g: realistic per-100g cooked values
            - confidence: 0.0 to 1.0
            - notes: brief preparation assumption (e.g. cooked, grilled, standard recipe)
            Return ONLY valid JSON matching the schema.
        """.trimIndent()

        val bodyJson = buildJsonObject {
            putJsonArray("contents") {
                add(buildJsonObject {
                    putJsonArray("parts") {
                        add(buildJsonObject { put("text", prompt) })
                    }
                })
            }
            putJsonObject("generationConfig") {
                put("temperature", 0.1)
                put("maxOutputTokens", 1024)
                put("responseMimeType", "application/json")
                put("responseSchema", buildResponseSchema())
            }
        }.toString()

        val modelsToTry = resolveModelsToTry()
        var lastError: ScanError = ScanError.InvalidResponse("Unknown error")
        for ((index, model) in modelsToTry.withIndex()) {
            when (val http = executeGenerateContent(bodyJson, model)) {
                is HttpCallResult.Success -> {
                    when (val parsed = GeminiJsonParser.parseFoodResponse(http.text)) {
                        is ParsedGeminiResult.Success -> {
                            val adjusted = parsed.items.map {
                                it.copy(baseGrams = safeGrams, multiplier = 1.0)
                            }
                            return@withContext GeminiScanOutcome.Success(adjusted, parsed.summary)
                        }
                        is ParsedGeminiResult.Failure -> {
                            lastError = parsed.error
                            if (index < modelsToTry.lastIndex) delay(400L)
                        }
                    }
                }
                is HttpCallResult.Failure -> {
                    lastError = http.error
                    val retryable = http.statusCode in setOf(404, 429, 500, 502, 503, 504) ||
                        http.error is ScanError.Timeout
                    if (!retryable || index == modelsToTry.lastIndex) {
                        return@withContext GeminiScanOutcome.Failure(http.error)
                    }
                    delay(500L)
                }
            }
        }
        GeminiScanOutcome.Failure(lastError)
    }

    private fun buildFoodPrompt(extraContext: String): String {
        val contextLine = if (extraContext.isNotBlank()) {
            "\nUser-provided context (incorporate carefully): ${extraContext.trim()}"
        } else ""

        return """
            You are an expert nutritionist analyzing a meal photo for a calorie tracking app.
            Identify EVERY distinct food item visible on the plate separately (support both Indian and international dishes, e.g. roti/chapati, dal, sabzi, paneer, rice, biryani, chutney, raita, salad, sauces, drinks).
            If no food is present in the image, return {"items": [], "meal_summary": "No food found"}.

            For each item, estimate:
            - name: concise common name
            - estimated_weight_g: realistic portion weight in grams
            - kcal_per_100g, protein_per_100g, carbs_per_100g, fat_per_100g, fiber_per_100g: accurate per-100g cooked nutrition values
            - confidence: 0.0 to 1.0 reflecting visual certainty
            - notes: brief assumptions about oil, ghee, sugar, gravy, or preparation method
            $contextLine
            Return ONLY valid JSON matching the schema.
        """.trimIndent()
    }

    private fun buildVisionRequestBody(prompt: String, base64Image: String): String =
        buildJsonObject {
            putJsonArray("contents") {
                add(buildJsonObject {
                    putJsonArray("parts") {
                        add(buildJsonObject { put("text", prompt) })
                        add(buildJsonObject {
                            putJsonObject("inlineData") {
                                put("mimeType", "image/jpeg")
                                put("data", base64Image)
                            }
                        })
                    }
                })
            }
            putJsonObject("generationConfig") {
                put("temperature", 0.2)
                put("maxOutputTokens", 2048)
                put("responseMimeType", "application/json")
                put("responseSchema", buildResponseSchema())
            }
        }.toString()

    private fun buildResponseSchema(): JsonObject = buildJsonObject {
        put("type", "OBJECT")
        putJsonObject("properties") {
            putJsonObject("meal_summary") { put("type", "STRING") }
            putJsonObject("items") {
                put("type", "ARRAY")
                putJsonObject("items") {
                    put("type", "OBJECT")
                    putJsonObject("properties") {
                        putJsonObject("name") { put("type", "STRING") }
                        putJsonObject("estimated_weight_g") { put("type", "NUMBER") }
                        putJsonObject("kcal_per_100g") { put("type", "NUMBER") }
                        putJsonObject("protein_per_100g") { put("type", "NUMBER") }
                        putJsonObject("carbs_per_100g") { put("type", "NUMBER") }
                        putJsonObject("fat_per_100g") { put("type", "NUMBER") }
                        putJsonObject("fiber_per_100g") { put("type", "NUMBER") }
                        putJsonObject("confidence") { put("type", "NUMBER") }
                        putJsonObject("notes") { put("type", "STRING") }
                    }
                    put(
                        "required",
                        buildJsonArray {
                            add(kotlinx.serialization.json.JsonPrimitive("name"))
                            add(kotlinx.serialization.json.JsonPrimitive("estimated_weight_g"))
                            add(kotlinx.serialization.json.JsonPrimitive("kcal_per_100g"))
                            add(kotlinx.serialization.json.JsonPrimitive("protein_per_100g"))
                            add(kotlinx.serialization.json.JsonPrimitive("carbs_per_100g"))
                            add(kotlinx.serialization.json.JsonPrimitive("fat_per_100g"))
                            add(kotlinx.serialization.json.JsonPrimitive("fiber_per_100g"))
                            add(kotlinx.serialization.json.JsonPrimitive("confidence"))
                            add(kotlinx.serialization.json.JsonPrimitive("notes"))
                        }
                    )
                }
            }
        }
        put(
            "required",
            buildJsonArray {
                add(kotlinx.serialization.json.JsonPrimitive("items"))
            }
        )
    }

    private fun executeGenerateContent(
        bodyJson: String,
        model: String = Constants.GEMINI_MODEL
    ): HttpCallResult {
        val url = "${Constants.GEMINI_BASE_URL}/$model:generateContent?key=${resolveApiKey()}"
        val request = Request.Builder()
            .url(url)
            .post(bodyJson.toRequestBody(jsonMediaType))
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                val rawBody = response.body.string()
                if (!response.isSuccessful) {
                    val apiMessage = extractErrorMessage(rawBody)
                    val mapped = when (response.code) {
                        401, 403 -> ScanError.Unauthorized
                        429 -> ScanError.QuotaExceeded
                        504 -> ScanError.Timeout
                        503 -> ScanError.ApiError(503, "Gemini servers are temporarily busy. Please try again.")
                        else -> ScanError.ApiError(response.code, apiMessage)
                    }
                    return HttpCallResult.Failure(mapped, response.code)
                }
                val text = extractCandidateText(rawBody)
                if (text.isNullOrBlank()) {
                    HttpCallResult.Failure(ScanError.InvalidResponse("No candidate text in response"))
                } else {
                    HttpCallResult.Success(text)
                }
            }
        } catch (_: UnknownHostException) {
            HttpCallResult.Failure(ScanError.NoInternet)
        } catch (_: SocketTimeoutException) {
            HttpCallResult.Failure(ScanError.Timeout)
        } catch (e: Exception) {
            HttpCallResult.Failure(ScanError.ApiError(0, e.message ?: "Network error"))
        }
    }

    private fun extractCandidateText(rawBody: String): String? = runCatching {
        val root = json.parseToJsonElement(rawBody).jsonObject
        val parts = root["candidates"]?.jsonArray?.firstOrNull()
            ?.jsonObject?.get("content")?.jsonObject
            ?.get("parts")?.jsonArray
            ?: return@runCatching null

        // Prefer the last non-thought text part (for thinking models)
        parts.mapNotNull { element ->
            val obj = element.jsonObject
            val isThought = obj["thought"]?.jsonPrimitive?.contentOrNull == "true"
            if (isThought) null else obj["text"]?.jsonPrimitive?.contentOrNull
        }.firstOrNull { it.isNotBlank() }
            ?: parts.firstNotNullOfOrNull { it.jsonObject["text"]?.jsonPrimitive?.contentOrNull?.takeIf(String::isNotBlank) }
    }.getOrNull()

    private fun extractErrorMessage(rawBody: String): String = runCatching {
        val root = json.parseToJsonElement(rawBody).jsonObject
        root["error"]?.jsonObject?.get("message")?.jsonPrimitive?.contentOrNull
            ?.take(140) ?: rawBody.take(140)
    }.getOrDefault(rawBody.take(140))

    private sealed class HttpCallResult {
        data class Success(val text: String) : HttpCallResult()
        data class Failure(val error: ScanError, val statusCode: Int = 0) : HttpCallResult()
    }
}
