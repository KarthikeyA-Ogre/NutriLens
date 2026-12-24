package com.example.nutrilens

import com.example.nutrilens.data.remote.GeminiJsonParser
import com.example.nutrilens.data.remote.ParsedGeminiResult
import com.example.nutrilens.domain.ScanError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiJsonParserTest {

    @Test
    fun parseValidMultiItemResponse() {
        val raw = """
            {
              "meal_summary": "North Indian thali",
              "items": [
                {
                  "name": "Paneer Butter Masala",
                  "estimated_weight_g": 200,
                  "kcal_per_100g": 212,
                  "protein_per_100g": 8.9,
                  "carbs_per_100g": 9.4,
                  "fat_per_100g": 15.6,
                  "fiber_per_100g": 1.5,
                  "confidence": 0.88,
                  "notes": "Assumes medium butter & cream gravy"
                },
                {
                  "name": "Chapati",
                  "estimated_weight_g": 80,
                  "kcal_per_100g": 297,
                  "protein_per_100g": 9.6,
                  "carbs_per_100g": 55.8,
                  "fat_per_100g": 3.7,
                  "fiber_per_100g": 9.2,
                  "confidence": 0.55,
                  "notes": "2 medium rotis with light ghee"
                }
              ]
            }
        """.trimIndent()

        val result = GeminiJsonParser.parseFoodResponse(raw)
        assertTrue(result is ParsedGeminiResult.Success)
        val ok = result as ParsedGeminiResult.Success
        assertEquals(2, ok.items.size)
        assertEquals("Paneer Butter Masala", ok.items[0].name)
        assertEquals(0.55, ok.items[1].confidence, 0.001)
    }

    @Test
    fun parseMarkdownFencedJson() {
        val raw = """
            ```json
            {"items":[{"name":"Banana","estimated_weight_g":118,"kcal_per_100g":89,"protein_per_100g":1.1,"carbs_per_100g":22.8,"fat_per_100g":0.3,"fiber_per_100g":2.6,"confidence":1.4,"notes":""}]}
            ```
        """.trimIndent()

        val result = GeminiJsonParser.parseFoodResponse(raw)
        assertTrue(result is ParsedGeminiResult.Success)
        val item = (result as ParsedGeminiResult.Success).items.first()
        assertEquals("Banana", item.name)
        // Confidence clamped to 1.0
        assertEquals(1.0, item.confidence, 0.001)
    }

    @Test
    fun parseEmptyItems_returnsNoFoodFound() {
        val raw = """{"meal_summary":"No food","items":[]}"""
        val result = GeminiJsonParser.parseFoodResponse(raw)
        assertTrue(result is ParsedGeminiResult.Failure)
        assertTrue((result as ParsedGeminiResult.Failure).error is ScanError.NoFoodFound)
    }

    @Test
    fun parseMalformedJson_returnsInvalidResponse() {
        val raw = "{ items: [ broken json"
        val result = GeminiJsonParser.parseFoodResponse(raw)
        assertTrue(result is ParsedGeminiResult.Failure)
        assertTrue((result as ParsedGeminiResult.Failure).error is ScanError.InvalidResponse)
    }
}
