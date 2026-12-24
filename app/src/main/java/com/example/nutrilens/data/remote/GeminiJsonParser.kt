package com.example.nutrilens.data.remote

import com.example.nutrilens.domain.DraftFoodItem
import com.example.nutrilens.domain.ScanError
import kotlinx.serialization.json.Json
import java.util.UUID

sealed class ParsedGeminiResult {
    data class Success(val items: List<DraftFoodItem>, val summary: String) : ParsedGeminiResult()
    data class Failure(val error: ScanError) : ParsedGeminiResult()
}

/**
 * Strict yet defensive parser for Gemini JSON responses.
 * Handles markdown code fences, clamps out-of-range numbers, and detects empty/malformed output.
 */
object GeminiJsonParser {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    fun parseFoodResponse(rawText: String): ParsedGeminiResult {
        val cleaned = stripMarkdownFences(rawText).trim()
        if (cleaned.isEmpty()) {
            return ParsedGeminiResult.Failure(ScanError.InvalidResponse("Empty text returned"))
        }

        val parsed = runCatching {
            json.decodeFromString<GeminiFoodResponse>(cleaned)
        }.getOrElse { ex ->
            return ParsedGeminiResult.Failure(
                ScanError.InvalidResponse(ex.message?.take(80) ?: "Malformed JSON")
            )
        }

        val validItems = parsed.items
            .filter { it.name.isNotBlank() }
            .map { item ->
                DraftFoodItem(
                    localId = UUID.randomUUID().toString(),
                    name = item.name.trim(),
                    baseGrams = item.estimatedWeightG.coerceIn(1.0, 3000.0),
                    multiplier = 1.0,
                    kcalPer100g = item.kcalPer100g.coerceIn(0.0, 950.0),
                    proteinPer100g = item.proteinPer100g.coerceIn(0.0, 100.0),
                    carbsPer100g = item.carbsPer100g.coerceIn(0.0, 100.0),
                    fatPer100g = item.fatPer100g.coerceIn(0.0, 100.0),
                    fiberPer100g = item.fiberPer100g.coerceIn(0.0, 100.0),
                    confidence = item.confidence.coerceIn(0.0, 1.0),
                    notes = item.notes.trim()
                )
            }

        if (validItems.isEmpty()) {
            return ParsedGeminiResult.Failure(ScanError.NoFoodFound)
        }

        return ParsedGeminiResult.Success(
            items = validItems,
            summary = parsed.mealSummary.trim()
        )
    }

    internal fun stripMarkdownFences(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("```")) return trimmed
        val firstNewLine = trimmed.indexOf('\n')
        if (firstNewLine == -1) return trimmed.removeSurrounding("```")
        val withoutStart = trimmed.substring(firstNewLine + 1)
        val lastFence = withoutStart.lastIndexOf("```")
        return if (lastFence >= 0) withoutStart.substring(0, lastFence).trim() else withoutStart.trim()
    }
}
