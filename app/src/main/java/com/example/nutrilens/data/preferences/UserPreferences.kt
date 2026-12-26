package com.example.nutrilens.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.nutrilens.core.Constants
import com.example.nutrilens.core.PhotoQuality
import com.example.nutrilens.core.WeightUnit
import com.example.nutrilens.ui.theme.AppearanceConfig
import com.example.nutrilens.ui.theme.GlassPreset
import com.example.nutrilens.ui.theme.SpringFeel
import com.example.nutrilens.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nutrilens_prefs")

@Serializable
data class SavedMealTemplate(
    val id: String,
    val name: String,
    val mealType: String,
    val grams: Double,
    val kcalPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double = 0.0
)

class UserPreferences(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
        val GLASS_PRESET = stringPreferencesKey("glass_preset")
        val CORNER_RADIUS_DP = androidx.datastore.preferences.core.floatPreferencesKey("corner_radius_dp")
        val GLASS_OPACITY = androidx.datastore.preferences.core.floatPreferencesKey("glass_opacity")
        val BLUR_RADIUS_DP = androidx.datastore.preferences.core.floatPreferencesKey("blur_radius_dp")
        val RIM_WIDTH_DP = androidx.datastore.preferences.core.floatPreferencesKey("rim_width_dp")
        val GRADIENT_INTENSITY = androidx.datastore.preferences.core.floatPreferencesKey("gradient_intensity")
        val SPRING_FEEL = stringPreferencesKey("spring_feel")
        val ANIMATE_BACKGROUND = booleanPreferencesKey("animate_background")
        val SHOW_SPECULAR_RIM = booleanPreferencesKey("show_specular_rim")
        val SOUND_FEEDBACK = booleanPreferencesKey("sound_feedback")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val CUSTOM_GEMINI_API_KEY = stringPreferencesKey("custom_gemini_api_key")
        val SELECTED_GEMINI_MODEL = stringPreferencesKey("selected_gemini_model")
        val PHOTO_QUALITY = stringPreferencesKey("photo_quality")
        val EXERCISE_KCAL_MAP_JSON = stringPreferencesKey("exercise_kcal_map_json")
        val FAVORITE_MEALS_JSON = stringPreferencesKey("favorite_meals_json")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { it[Keys.ONBOARDING_COMPLETED] ?: false }

    val themeMode: Flow<ThemeMode> = context.dataStore.data
        .map { prefs ->
            runCatching { ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name) }
                .getOrDefault(ThemeMode.SYSTEM)
        }

    val appearanceConfig: Flow<AppearanceConfig> = context.dataStore.data
        .map { prefs ->
            val theme = runCatching { ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name) }
                .getOrDefault(ThemeMode.SYSTEM)
            val preset = runCatching { GlassPreset.valueOf(prefs[Keys.GLASS_PRESET] ?: GlassPreset.CLEAR.name) }
                .getOrDefault(GlassPreset.CLEAR)
            val springFeel = runCatching { SpringFeel.valueOf(prefs[Keys.SPRING_FEEL] ?: SpringFeel.BALANCED.name) }
                .getOrDefault(SpringFeel.BALANCED)
            AppearanceConfig(
                themeMode = theme,
                glassPreset = preset,
                cornerRadiusDp = (prefs[Keys.CORNER_RADIUS_DP] ?: 28f).coerceIn(14f, 38f),
                glassOpacity = (prefs[Keys.GLASS_OPACITY] ?: preset.darkAlpha).coerceIn(0.02f, 0.95f),
                blurRadiusDp = (prefs[Keys.BLUR_RADIUS_DP] ?: 22f).coerceIn(4f, 48f),
                rimWidthDp = (prefs[Keys.RIM_WIDTH_DP] ?: 0.0f).coerceIn(0f, 2.5f),
                gradientIntensity = (prefs[Keys.GRADIENT_INTENSITY] ?: 0.95f).coerceIn(0f, 1.0f),
                springFeel = springFeel,
                animateBackground = prefs[Keys.ANIMATE_BACKGROUND] ?: true,
                showSpecularRim = prefs[Keys.SHOW_SPECULAR_RIM] ?: true,
                soundFeedback = prefs[Keys.SOUND_FEEDBACK] ?: true,
                hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true
            )
        }

    val weightUnit: Flow<WeightUnit> = context.dataStore.data
        .map { prefs ->
            runCatching { WeightUnit.valueOf(prefs[Keys.WEIGHT_UNIT] ?: WeightUnit.KG.name) }
                .getOrDefault(WeightUnit.KG)
        }

    val customGeminiApiKey: Flow<String> = context.dataStore.data
        .map { it[Keys.CUSTOM_GEMINI_API_KEY] ?: "" }

    val selectedGeminiModel: Flow<String> = context.dataStore.data
        .map {
            val saved = it[Keys.SELECTED_GEMINI_MODEL]
            if (saved.isNullOrBlank() || saved.equals("gemini-3.8-flash", ignoreCase = true)) {
                Constants.GEMINI_MODEL
            } else {
                saved
            }
        }

    val photoQuality: Flow<PhotoQuality> = context.dataStore.data
        .map { prefs ->
            runCatching { PhotoQuality.valueOf(prefs[Keys.PHOTO_QUALITY] ?: PhotoQuality.FAST.name) }
                .getOrDefault(PhotoQuality.FAST)
        }

    val exerciseKcalByDate: Flow<Map<String, Int>> = context.dataStore.data
        .map { prefs ->
            val raw = prefs[Keys.EXERCISE_KCAL_MAP_JSON] ?: return@map emptyMap()
            runCatching { json.decodeFromString<Map<String, Int>>(raw) }.getOrDefault(emptyMap())
        }

    val favoriteMeals: Flow<List<SavedMealTemplate>> = context.dataStore.data
        .map { prefs ->
            val raw = prefs[Keys.FAVORITE_MEALS_JSON] ?: return@map emptyList()
            runCatching { json.decodeFromString<List<SavedMealTemplate>>(raw) }.getOrDefault(emptyList())
        }

    val weatherCity: Flow<String> = context.dataStore.data
        .map { it[Keys.WEATHER_CITY] ?: "" }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setGlassPreset(preset: GlassPreset) {
        context.dataStore.edit {
            it[Keys.GLASS_PRESET] = preset.name
            it[Keys.GLASS_OPACITY] = preset.darkAlpha
        }
    }

    suspend fun setCornerRadiusDp(radius: Float) {
        context.dataStore.edit { it[Keys.CORNER_RADIUS_DP] = radius.coerceIn(14f, 38f) }
    }

    suspend fun setGlassOpacity(opacity: Float) {
        context.dataStore.edit { it[Keys.GLASS_OPACITY] = opacity.coerceIn(0.05f, 0.95f) }
    }

    suspend fun setAnimateBackground(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ANIMATE_BACKGROUND] = enabled }
    }

    suspend fun setShowSpecularRim(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_SPECULAR_RIM] = enabled }
    }

    suspend fun setSoundFeedback(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_FEEDBACK] = enabled }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setBlurRadiusDp(radius: Float) {
        context.dataStore.edit { it[Keys.BLUR_RADIUS_DP] = radius.coerceIn(4f, 48f) }
    }

    suspend fun setRimWidthDp(width: Float) {
        context.dataStore.edit { it[Keys.RIM_WIDTH_DP] = width.coerceIn(0f, 2.5f) }
    }

    suspend fun setGradientIntensity(intensity: Float) {
        context.dataStore.edit { it[Keys.GRADIENT_INTENSITY] = intensity.coerceIn(0f, 1.0f) }
    }

    suspend fun setSpringFeel(feel: SpringFeel) {
        context.dataStore.edit { it[Keys.SPRING_FEEL] = feel.name }
    }

    suspend fun resetAppearanceDefaults() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.GLASS_PRESET)
            prefs.remove(Keys.CORNER_RADIUS_DP)
            prefs.remove(Keys.GLASS_OPACITY)
            prefs.remove(Keys.BLUR_RADIUS_DP)
            prefs.remove(Keys.RIM_WIDTH_DP)
            prefs.remove(Keys.GRADIENT_INTENSITY)
            prefs.remove(Keys.SPRING_FEEL)
            prefs.remove(Keys.ANIMATE_BACKGROUND)
            prefs.remove(Keys.SHOW_SPECULAR_RIM)
        }
    }

    suspend fun setWeightUnit(unit: WeightUnit) {
        context.dataStore.edit { it[Keys.WEIGHT_UNIT] = unit.name }
    }

    suspend fun setCustomGeminiApiKey(key: String) {
        context.dataStore.edit { it[Keys.CUSTOM_GEMINI_API_KEY] = key.trim() }
    }

    suspend fun setSelectedGeminiModel(model: String) {
        context.dataStore.edit {
            it[Keys.SELECTED_GEMINI_MODEL] = model.trim().ifBlank { Constants.GEMINI_MODEL }
        }
    }

    suspend fun setPhotoQuality(quality: PhotoQuality) {
        context.dataStore.edit { it[Keys.PHOTO_QUALITY] = quality.name }
    }

    suspend fun addExerciseCalories(dateIso: String, deltaKcal: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.EXERCISE_KCAL_MAP_JSON]
                ?.let { runCatching { json.decodeFromString<Map<String, Int>>(it) }.getOrNull() }
                ?.toMutableMap()
                ?: mutableMapOf()
            val updated = ((current[dateIso] ?: 0) + deltaKcal).coerceAtLeast(0)
            if (updated == 0) current.remove(dateIso) else current[dateIso] = updated
            prefs[Keys.EXERCISE_KCAL_MAP_JSON] = json.encodeToString(current)
        }
    }

    suspend fun resetExerciseCalories(dateIso: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.EXERCISE_KCAL_MAP_JSON]
                ?.let { runCatching { json.decodeFromString<Map<String, Int>>(it) }.getOrNull() }
                ?.toMutableMap()
                ?: return@edit
            current.remove(dateIso)
            prefs[Keys.EXERCISE_KCAL_MAP_JSON] = json.encodeToString(current)
        }
    }

    suspend fun toggleFavoriteMeal(template: SavedMealTemplate) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_MEALS_JSON]
                ?.let { runCatching { json.decodeFromString<List<SavedMealTemplate>>(it) }.getOrNull() }
                ?.toMutableList()
                ?: mutableListOf()
            val existingIdx = current.indexOfFirst {
                it.name.equals(template.name, ignoreCase = true)
            }
            if (existingIdx >= 0) {
                current.removeAt(existingIdx)
            } else {
                current.add(0, template)
            }
            prefs[Keys.FAVORITE_MEALS_JSON] = json.encodeToString(current)
        }
    }

    suspend fun setWeatherCity(city: String) {
        context.dataStore.edit { it[Keys.WEATHER_CITY] = city.trim() }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
