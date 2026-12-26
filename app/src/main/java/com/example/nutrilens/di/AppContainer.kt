package com.example.nutrilens.di

import android.content.Context
import com.example.nutrilens.data.local.NutriLensDatabase
import com.example.nutrilens.data.preferences.UserPreferences
import com.example.nutrilens.data.remote.FirebaseSyncService
import com.example.nutrilens.data.remote.GeminiApiService
import com.example.nutrilens.data.remote.OpenFoodFactsService
import com.example.nutrilens.data.remote.WeatherService
import com.example.nutrilens.data.repository.NutriLensRepository
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val database: NutriLensDatabase by lazy { NutriLensDatabase.getInstance(context) }

    val repository: NutriLensRepository by lazy { NutriLensRepository(database.dao()) }

    val preferences: UserPreferences by lazy { UserPreferences(context) }

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    val geminiApiService: GeminiApiService by lazy { GeminiApiService(okHttpClient) }

    val openFoodFactsService: OpenFoodFactsService by lazy { OpenFoodFactsService(okHttpClient) }

    val firebaseSyncService: FirebaseSyncService by lazy { FirebaseSyncService() }

    val weatherService: WeatherService by lazy { WeatherService(okHttpClient) }
}
