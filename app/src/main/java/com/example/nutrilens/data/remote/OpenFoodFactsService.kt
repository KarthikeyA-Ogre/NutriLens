package com.example.nutrilens.data.remote

import com.example.nutrilens.core.Constants
import com.example.nutrilens.domain.DraftFoodItem
import com.example.nutrilens.domain.ScanError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.UUID

sealed class BarcodeLookupOutcome {
    data class Success(val item: DraftFoodItem) : BarcodeLookupOutcome()
    data class Failure(val error: ScanError) : BarcodeLookupOutcome()
}

class OpenFoodFactsService(private val client: OkHttpClient) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun lookupBarcode(barcode: String): BarcodeLookupOutcome = withContext(Dispatchers.IO) {
        val cleanCode = barcode.trim()
        if (cleanCode.isEmpty()) {
            return@withContext BarcodeLookupOutcome.Failure(ScanError.ProductNotFound(barcode))
        }

        val url = "${Constants.OPEN_FOOD_FACTS_BASE_URL}/$cleanCode.json"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "NutriLensAndroid/1.0")
            .get()
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext BarcodeLookupOutcome.Failure(
                        if (response.code == 404) ScanError.ProductNotFound(cleanCode)
                        else ScanError.ApiError(response.code, "Open Food Facts lookup failed")
                    )
                }

                val rawBody = response.body.string()
                val root = json.parseToJsonElement(rawBody).jsonObject
                val status = root["status"]?.jsonPrimitive?.intOrNull ?: 0
                val product = root["product"]?.jsonObject

                if (status != 1 || product == null) {
                    return@withContext BarcodeLookupOutcome.Failure(ScanError.ProductNotFound(cleanCode))
                }

                val name = product["product_name"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                    ?: product["product_name_en"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                    ?: "Packaged Food ($cleanCode)"

                val brand = product["brands"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                val displayName = if (brand.isNotBlank() && !name.contains(brand, ignoreCase = true)) {
                    "$brand — $name"
                } else name

                val nutriments = product["nutriments"]?.jsonObject
                val kcal = nutriments?.get("energy-kcal_100g")?.jsonPrimitive?.doubleOrNull
                    ?: ((nutriments?.get("energy_100g")?.jsonPrimitive?.doubleOrNull ?: 0.0) / 4.184)
                val protein = nutriments?.get("proteins_100g")?.jsonPrimitive?.doubleOrNull ?: 0.0
                val carbs = nutriments?.get("carbohydrates_100g")?.jsonPrimitive?.doubleOrNull ?: 0.0
                val fat = nutriments?.get("fat_100g")?.jsonPrimitive?.doubleOrNull ?: 0.0
                val fiber = nutriments?.get("fiber_100g")?.jsonPrimitive?.doubleOrNull ?: 0.0

                val servingGrams = product["serving_quantity"]?.jsonPrimitive?.doubleOrNull
                    ?.takeIf { it in 1.0..1000.0 } ?: 100.0

                BarcodeLookupOutcome.Success(
                    DraftFoodItem(
                        localId = UUID.randomUUID().toString(),
                        name = displayName,
                        baseGrams = servingGrams,
                        multiplier = 1.0,
                        kcalPer100g = kcal.coerceIn(0.0, 950.0),
                        proteinPer100g = protein.coerceIn(0.0, 100.0),
                        carbsPer100g = carbs.coerceIn(0.0, 100.0),
                        fatPer100g = fat.coerceIn(0.0, 100.0),
                        fiberPer100g = fiber.coerceIn(0.0, 100.0),
                        confidence = 1.0,
                        notes = "From Open Food Facts (barcode $cleanCode)"
                    )
                )
            }
        } catch (_: UnknownHostException) {
            BarcodeLookupOutcome.Failure(ScanError.NoInternet)
        } catch (_: SocketTimeoutException) {
            BarcodeLookupOutcome.Failure(ScanError.Timeout)
        } catch (e: Exception) {
            BarcodeLookupOutcome.Failure(ScanError.ApiError(0, e.message ?: "Lookup error"))
        }
    }
}
