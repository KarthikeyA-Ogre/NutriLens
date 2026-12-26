package com.example.nutrilens.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import kotlin.math.roundToInt

data class LocalWeather(
    val city: String,
    val temperatureC: Int,
    val condition: String,
    val humidityPct: Int,
    val hydrationTip: String
)

/**
 * Lightweight, zero-API-key weather lookup powered by Open-Meteo Geocoding + Forecast.
 * If [customCity] is blank, approximates location via ipwho.is (which reflects ISP city).
 * Tap the Weather card on Home to set your exact city without needing GPS permissions.
 */
class WeatherService(private val client: OkHttpClient) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchCurrentWeather(customCity: String = ""): LocalWeather? =
        withContext(Dispatchers.IO) {
            runCatching {
                val cleanCity = customCity.trim()
                val coords = if (cleanCity.isNotEmpty()) {
                    geocodeCity(cleanCity)
                } else {
                    geolocateByIp()
                } ?: return@runCatching null

                val (city, lat, lon) = coords
                val weatherUrl =
                    "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,relative_humidity_2m,weather_code"
                val wReq = Request.Builder().url(weatherUrl).get().build()
                client.newCall(wReq).execute().use { res ->
                    if (!res.isSuccessful) return@runCatching null
                    val root = json.parseToJsonElement(res.body.string()).jsonObject
                    val current = root["current"]?.jsonObject ?: return@runCatching null
                    val temp = (current["temperature_2m"]?.jsonPrimitive?.doubleOrNull
                        ?: return@runCatching null).roundToInt()
                    val humidity = current["relative_humidity_2m"]?.jsonPrimitive?.intOrNull ?: 0
                    val code = current["weather_code"]?.jsonPrimitive?.intOrNull ?: 0
                    val condition = wmoCodeLabel(code)
                    val tip = when {
                        temp >= 33 -> "Hot out. Drink an extra 500 ml water."
                        temp >= 27 -> "Warm day. Keep water nearby."
                        temp <= 14 -> "Cool weather. Warm drinks count too."
                        else -> "Good weather for a walk."
                    }
                    LocalWeather(
                        city = city,
                        temperatureC = temp,
                        condition = condition,
                        humidityPct = humidity,
                        hydrationTip = tip
                    )
                }
            }.getOrNull()
        }

    private fun geocodeCity(cityQuery: String): Triple<String, Double, Double>? {
        val encoded = URLEncoder.encode(cityQuery, "UTF-8")
        val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=en&format=json"
        val req = Request.Builder().url(url).get().build()
        return client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) return null
            val root = json.parseToJsonElement(res.body.string()).jsonObject
            val first = root["results"]?.jsonArray?.firstOrNull()?.jsonObject ?: return null
            val name = first["name"]?.jsonPrimitive?.content ?: cityQuery
            val lat = first["latitude"]?.jsonPrimitive?.doubleOrNull ?: return null
            val lon = first["longitude"]?.jsonPrimitive?.doubleOrNull ?: return null
            Triple(name, lat, lon)
        }
    }

    private fun geolocateByIp(): Triple<String, Double, Double>? {
        val geoReq = Request.Builder().url("https://ipwho.is/").get().build()
        return client.newCall(geoReq).execute().use { res ->
            if (!res.isSuccessful) return null
            val root = json.parseToJsonElement(res.body.string()).jsonObject
            val c = root["city"]?.jsonPrimitive?.content ?: "Local"
            val la = root["latitude"]?.jsonPrimitive?.doubleOrNull ?: return null
            val lo = root["longitude"]?.jsonPrimitive?.doubleOrNull ?: return null
            Triple(c, la, lo)
        }
    }

    private fun wmoCodeLabel(code: Int): String = when (code) {
        0 -> "Clear"
        1, 2 -> "Partly Cloudy"
        3 -> "Cloudy"
        45, 48 -> "Foggy"
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> "Rain"
        71, 73, 75, 85, 86 -> "Snow"
        95, 96, 99 -> "Thunderstorm"
        else -> "Mild"
    }
}
