package com.example.nutrilens.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nutrilens.core.Constants
import com.example.nutrilens.core.DateUtils
import com.example.nutrilens.core.ImageProcessor
import com.example.nutrilens.core.PhotoQuality
import com.example.nutrilens.core.WeightUnit
import com.example.nutrilens.data.local.FoodLogEntity
import com.example.nutrilens.data.local.UserProfileEntity
import com.example.nutrilens.data.local.WeightLogEntity
import com.example.nutrilens.data.remote.BarcodeLookupOutcome
import com.example.nutrilens.data.remote.GeminiConnectionTestResult
import com.example.nutrilens.data.remote.GeminiScanOutcome
import com.example.nutrilens.di.AppContainer
import com.example.nutrilens.domain.DraftFoodItem
import com.example.nutrilens.domain.MealType
import com.example.nutrilens.domain.ScanError
import com.example.nutrilens.ui.theme.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

data class ScanUiState(
    val isAnalyzing: Boolean = false,
    val error: ScanError? = null,
    val draftItems: List<DraftFoodItem>? = null,
    val draftPhotoPath: String? = null,
    val draftSummary: String = "",
    val selectedMealType: MealType = MealType.guessForCurrentHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)),
    val extraContext: String = "",
    val lastJpegBytes: ByteArray? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class NutriLensViewModel(
    application: Application,
    private val container: AppContainer
) : AndroidViewModel(application) {

    private val repo = container.repository
    private val prefs = container.preferences

    val onboardingCompleted: StateFlow<Boolean?> = prefs.onboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val themeMode: StateFlow<ThemeMode> = prefs.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    val appearanceConfig: StateFlow<com.example.nutrilens.ui.theme.AppearanceConfig> = prefs.appearanceConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.example.nutrilens.ui.theme.AppearanceConfig())

    val weightUnit: StateFlow<WeightUnit> = prefs.weightUnit
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WeightUnit.KG)

    val customGeminiApiKey: StateFlow<String> = prefs.customGeminiApiKey
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val selectedGeminiModel: StateFlow<String> = prefs.selectedGeminiModel
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Constants.GEMINI_MODEL)

    val photoQuality: StateFlow<PhotoQuality> = prefs.photoQuality
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PhotoQuality.FAST)

    val exerciseKcalByDate: StateFlow<Map<String, Int>> = prefs.exerciseKcalByDate
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val favoriteMeals: StateFlow<List<com.example.nutrilens.data.preferences.SavedMealTemplate>> = prefs.favoriteMeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            prefs.customGeminiApiKey.collect { key ->
                container.geminiApiService.setCustomApiKey(key)
            }
        }
        viewModelScope.launch {
            prefs.selectedGeminiModel.collect { model ->
                container.geminiApiService.setSelectedModel(model)
            }
        }
    }

    val userProfile: StateFlow<UserProfileEntity> = repo.observeUserProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfileEntity())
        .let { flow ->
            val fallback = MutableStateFlow(UserProfileEntity())
            viewModelScope.launch {
                repo.observeUserProfile().collect { fallback.value = it ?: UserProfileEntity() }
            }
            fallback.asStateFlow()
        }

    private val _selectedDateIso = MutableStateFlow(DateUtils.todayIso())
    val selectedDateIso: StateFlow<String> = _selectedDateIso.asStateFlow()

    val foodLogsForSelectedDate: StateFlow<List<FoodLogEntity>> = _selectedDateIso
        .flatMapLatest { repo.observeFoodLogsForDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val waterForSelectedDate: StateFlow<Int> = _selectedDateIso
        .flatMapLatest { repo.observeWaterTotalForDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val allFoodLogs: StateFlow<List<FoodLogEntity>> = repo.observeAllFoodLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val loggedDates: StateFlow<List<String>> = repo.observeLoggedDates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weightLogs: StateFlow<List<WeightLogEntity>> = repo.observeAllWeightLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _scanState = MutableStateFlow(ScanUiState())
    val scanState: StateFlow<ScanUiState> = _scanState.asStateFlow()

    private val _isTestingGemini = MutableStateFlow(false)
    val isTestingGemini: StateFlow<Boolean> = _isTestingGemini.asStateFlow()

    private val _geminiTestResult = MutableStateFlow<GeminiConnectionTestResult?>(null)
    val geminiTestResult: StateFlow<GeminiConnectionTestResult?> = _geminiTestResult.asStateFlow()

    val currentUser = container.firebaseSyncService.currentUser

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authStatus = MutableStateFlow<String?>(null)
    val authStatus: StateFlow<String?> = _authStatus.asStateFlow()

    private val _isSyncingCloud = MutableStateFlow(false)
    val isSyncingCloud: StateFlow<Boolean> = _isSyncingCloud.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    private val _weather = MutableStateFlow<com.example.nutrilens.data.remote.LocalWeather?>(null)
    val weather: StateFlow<com.example.nutrilens.data.remote.LocalWeather?> = _weather.asStateFlow()

    private val _weatherError = MutableStateFlow<String?>(null)
    val weatherError: StateFlow<String?> = _weatherError.asStateFlow()

    val weatherCity: StateFlow<String> = prefs.weatherCity
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    init {
        viewModelScope.launch {
            prefs.weatherCity.collect { city ->
                val cleaned = city.trim()
                val fetched = container.weatherService.fetchCurrentWeather(cleaned)
                if (fetched != null) {
                    _weather.value = fetched
                } else if (cleaned.isNotEmpty()) {
                    // Recover gracefully if an invalid city was saved earlier
                    _weather.value = container.weatherService.fetchCurrentWeather("")
                    _weatherError.value = "Couldn't find \"$cleaned\". Showing nearby weather."
                }
            }
        }
    }

    fun setWeatherCity(city: String) {
        viewModelScope.launch {
            val cleaned = city.trim()
            if (cleaned.isEmpty()) {
                _weatherError.value = null
                prefs.setWeatherCity("")
                val fallback = container.weatherService.fetchCurrentWeather("")
                if (fallback != null) _weather.value = fallback
                return@launch
            }
            val result = container.weatherService.fetchCurrentWeather(cleaned)
            if (result != null) {
                _weatherError.value = null
                _weather.value = result
                prefs.setWeatherCity(cleaned)
            } else {
                // Keep the previous valid weather card visible and tell the user why
                _weatherError.value = "Couldn't find \"$cleaned\". Check the spelling and try again."
            }
        }
    }

    fun clearWeatherError() {
        _weatherError.value = null
    }

    fun refreshWeather() {
        viewModelScope.launch {
            _weather.value = container.weatherService.fetchCurrentWeather(weatherCity.value)
        }
    }

    fun shiftDate(delta: Long) {
        _selectedDateIso.value = DateUtils.shiftDays(_selectedDateIso.value, delta)
    }

    fun saveProfile(profile: UserProfileEntity, markOnboardingDone: Boolean = false) {
        viewModelScope.launch {
            repo.saveUserProfile(profile)
            if (markOnboardingDone) {
                prefs.setOnboardingCompleted(true)
            }
            if (currentUser.value != null) {
                container.firebaseSyncService.syncToCloud(
                    profile = profile,
                    foodLogs = allFoodLogs.value,
                    weightLogs = weightLogs.value,
                    exerciseByDate = exerciseKcalByDate.value,
                    todayDateIso = _selectedDateIso.value,
                    todayWaterMl = waterForSelectedDate.value
                ).onSuccess {
                    _syncMessage.value = "Profile & data synced to cloud."
                }.onFailure { ex ->
                    _syncMessage.value = "Saved locally. Cloud sync failed: ${ex.message ?: "Check Firestore rules"}"
                }
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setGlassPreset(preset: com.example.nutrilens.ui.theme.GlassPreset) {
        viewModelScope.launch { prefs.setGlassPreset(preset) }
    }

    fun setCornerRadiusDp(radius: Float) {
        viewModelScope.launch { prefs.setCornerRadiusDp(radius) }
    }

    fun setGlassOpacity(opacity: Float) {
        viewModelScope.launch { prefs.setGlassOpacity(opacity) }
    }

    fun setAnimateBackground(enabled: Boolean) {
        viewModelScope.launch { prefs.setAnimateBackground(enabled) }
    }

    fun setShowSpecularRim(enabled: Boolean) {
        viewModelScope.launch { prefs.setShowSpecularRim(enabled) }
    }

    fun setBlurRadiusDp(radius: Float) {
        viewModelScope.launch { prefs.setBlurRadiusDp(radius) }
    }

    fun setRimWidthDp(width: Float) {
        viewModelScope.launch { prefs.setRimWidthDp(width) }
    }

    fun setGradientIntensity(intensity: Float) {
        viewModelScope.launch { prefs.setGradientIntensity(intensity) }
    }

    fun setSpringFeel(feel: com.example.nutrilens.ui.theme.SpringFeel) {
        viewModelScope.launch { prefs.setSpringFeel(feel) }
    }

    fun setSoundFeedback(enabled: Boolean) {
        viewModelScope.launch { prefs.setSoundFeedback(enabled) }
    }

    fun setHapticFeedback(enabled: Boolean) {
        viewModelScope.launch { prefs.setHapticFeedback(enabled) }
    }

    fun resetAppearanceDefaults() {
        viewModelScope.launch { prefs.resetAppearanceDefaults() }
    }

    fun setWeightUnit(unit: WeightUnit) {
        viewModelScope.launch { prefs.setWeightUnit(unit) }
    }

    fun setCustomGeminiApiKey(key: String) {
        viewModelScope.launch {
            val cleaned = key.trim()
            prefs.setCustomGeminiApiKey(cleaned)
            container.geminiApiService.setCustomApiKey(cleaned)
            _geminiTestResult.value = null
        }
    }

    fun setSelectedGeminiModel(model: String) {
        viewModelScope.launch {
            val cleaned = model.trim().ifBlank { Constants.GEMINI_MODEL }
            prefs.setSelectedGeminiModel(cleaned)
            container.geminiApiService.setSelectedModel(cleaned)
            _geminiTestResult.value = null
        }
    }

    fun setPhotoQuality(quality: PhotoQuality) {
        viewModelScope.launch {
            prefs.setPhotoQuality(quality)
        }
    }

    fun reportScanCameraError(title: String, message: String) {
        _scanState.value = _scanState.value.copy(
            isAnalyzing = false,
            error = ScanError.CameraError(title, message)
        )
    }

    fun addExerciseCalories(deltaKcal: Int) {
        viewModelScope.launch { prefs.addExerciseCalories(_selectedDateIso.value, deltaKcal) }
    }

    fun resetExerciseCalories() {
        viewModelScope.launch { prefs.resetExerciseCalories(_selectedDateIso.value) }
    }

    fun toggleFavoriteFromLog(log: FoodLogEntity) {
        viewModelScope.launch {
            prefs.toggleFavoriteMeal(
                com.example.nutrilens.data.preferences.SavedMealTemplate(
                    id = "${log.name.lowercase()}_${log.grams.toInt()}",
                    name = log.name,
                    mealType = log.mealType,
                    grams = log.grams,
                    kcalPer100g = log.kcalPer100g,
                    proteinPer100g = log.proteinPer100g,
                    carbsPer100g = log.carbsPer100g,
                    fatPer100g = log.fatPer100g,
                    fiberPer100g = log.fiberPer100g
                )
            )
        }
    }

    fun relogFavorite(template: com.example.nutrilens.data.preferences.SavedMealTemplate) {
        viewModelScope.launch {
            repo.addFoodLog(
                FoodLogEntity(
                    date = _selectedDateIso.value,
                    mealType = template.mealType,
                    name = template.name,
                    grams = template.grams,
                    kcalPer100g = template.kcalPer100g,
                    proteinPer100g = template.proteinPer100g,
                    carbsPer100g = template.carbsPer100g,
                    fatPer100g = template.fatPer100g,
                    fiberPer100g = template.fiberPer100g
                )
            )
        }
    }

    fun addWater(amountMl: Int) {
        viewModelScope.launch { repo.addWater(_selectedDateIso.value, amountMl) }
    }

    fun undoWater() {
        viewModelScope.launch { repo.undoLastWater(_selectedDateIso.value) }
    }

    fun addWeight(weightKg: Double, note: String) {
        viewModelScope.launch { repo.addWeightLog(DateUtils.todayIso(), weightKg, note) }
    }

    fun deleteWeight(log: WeightLogEntity) {
        viewModelScope.launch { repo.deleteWeightLog(log) }
    }

    fun updateFoodLog(log: FoodLogEntity) {
        viewModelScope.launch { repo.updateFoodLog(log) }
    }

    fun deleteFoodLog(log: FoodLogEntity) {
        viewModelScope.launch { repo.deleteFoodLog(log) }
    }

    fun quickAddCalories(name: String, mealType: MealType, calories: Int, proteinG: Double = 0.0, carbsG: Double = 0.0, fatG: Double = 0.0) {
        viewModelScope.launch {
            repo.addFoodLog(
                FoodLogEntity(
                    date = _selectedDateIso.value,
                    mealType = mealType.name,
                    name = name.trim().ifBlank { "Quick Entry" },
                    grams = 100.0,
                    kcalPer100g = calories.coerceAtLeast(0).toDouble(),
                    proteinPer100g = proteinG.coerceAtLeast(0.0),
                    carbsPer100g = carbsG.coerceAtLeast(0.0),
                    fatPer100g = fatG.coerceAtLeast(0.0),
                    fiberPer100g = 0.0
                )
            )
        }
    }

    fun copyPreviousDayMeals(onResult: (Int) -> Unit) {
        val targetDate = _selectedDateIso.value
        val prevDate = DateUtils.shiftDays(targetDate, -1)
        viewModelScope.launch {
            val prevLogs = allFoodLogs.value.filter { it.date == prevDate }
            if (prevLogs.isNotEmpty()) {
                val copied = prevLogs.map { it.copy(id = 0, date = targetDate) }
                repo.addFoodLogs(copied)
            }
            onResult(prevLogs.size)
        }
    }

    fun buildDiaryCsv(): String {
        val header = "date,meal_type,name,grams,calories_kcal,protein_g,carbs_g,fat_g,fiber_g"
        val rows = allFoodLogs.value.map { log ->
            val t = com.example.nutrilens.domain.NutritionCalculator.forFoodLog(log)
            val safeName = "\"${log.name.replace("\"", "\"\"")}\""
            "${log.date},${log.mealType},$safeName,${"%.1f".format(log.grams)},${"%.1f".format(t.calories)},${"%.1f".format(t.proteinG)},${"%.1f".format(t.carbsG)},${"%.1f".format(t.fatG)},${"%.1f".format(t.fiberG)}"
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun analyzeImageFile(file: File) {
        viewModelScope.launch {
            _scanState.value = _scanState.value.copy(
                isAnalyzing = true,
                error = null,
                draftPhotoPath = file.absolutePath
            )
            val processed = ImageProcessor.processFile(getApplication(), file, photoQuality.value)
            file.delete()
            processed.fold(
                onSuccess = { img ->
                    _scanState.value = _scanState.value.copy(draftPhotoPath = img.savedFilePath)
                    runGeminiAnalysis(img.jpegBytes, img.savedFilePath, "")
                },
                onFailure = { ex ->
                    _scanState.value = _scanState.value.copy(
                        isAnalyzing = false,
                        error = if (ex is OutOfMemoryError) {
                            ScanError.OutOfMemory
                        } else {
                            ScanError.CameraError(
                                errorTitle = "Couldn't Read Photo",
                                errorMessage = ex.message ?: "Image processing failed. Please try again or pick another photo."
                            )
                        }
                    )
                }
            )
        }
    }

    fun analyzeImageUri(uri: Uri) {
        viewModelScope.launch {
            _scanState.value = _scanState.value.copy(isAnalyzing = true, error = null)
            val processed = ImageProcessor.processUri(getApplication(), uri, photoQuality.value)
            processed.fold(
                onSuccess = { img ->
                    _scanState.value = _scanState.value.copy(draftPhotoPath = img.savedFilePath)
                    runGeminiAnalysis(img.jpegBytes, img.savedFilePath, "")
                },
                onFailure = { ex ->
                    _scanState.value = _scanState.value.copy(
                        isAnalyzing = false,
                        error = if (ex is OutOfMemoryError) {
                            ScanError.OutOfMemory
                        } else {
                            ScanError.CameraError(
                                errorTitle = "Couldn't Open Photo",
                                errorMessage = ex.message ?: "Could not open the selected image. Please try another photo."
                            )
                        }
                    )
                }
            )
        }
    }

    fun reanalyzeWithContext() {
        val state = _scanState.value
        val bytes = state.lastJpegBytes ?: return
        viewModelScope.launch {
            _scanState.value = state.copy(isAnalyzing = true, error = null)
            runGeminiAnalysis(bytes, state.draftPhotoPath, state.extraContext)
        }
    }

    private suspend fun runGeminiAnalysis(bytes: ByteArray, photoPath: String?, context: String) {
        when (val outcome = container.geminiApiService.analyzeFoodImage(bytes, context)) {
            is GeminiScanOutcome.Success -> {
                _scanState.value = _scanState.value.copy(
                    isAnalyzing = false,
                    error = null,
                    draftItems = outcome.items,
                    draftPhotoPath = photoPath,
                    draftSummary = outcome.summary,
                    lastJpegBytes = bytes
                )
            }
            is GeminiScanOutcome.Failure -> {
                _scanState.value = _scanState.value.copy(
                    isAnalyzing = false,
                    error = outcome.error,
                    draftPhotoPath = photoPath,
                    lastJpegBytes = bytes
                )
            }
        }
    }

    fun lookupBarcode(code: String) {
        viewModelScope.launch {
            _scanState.value = _scanState.value.copy(isAnalyzing = true, error = null)
            when (val outcome = container.openFoodFactsService.lookupBarcode(code)) {
                is BarcodeLookupOutcome.Success -> {
                    _scanState.value = _scanState.value.copy(
                        isAnalyzing = false,
                        error = null,
                        draftItems = listOf(outcome.item),
                        draftPhotoPath = null,
                        draftSummary = "Barcode result",
                        lastJpegBytes = null
                    )
                }
                is BarcodeLookupOutcome.Failure -> {
                    _scanState.value = _scanState.value.copy(
                        isAnalyzing = false,
                        error = outcome.error
                    )
                }
            }
        }
    }

    fun openManualDraft(item: DraftFoodItem) {
        _scanState.value = _scanState.value.copy(
            error = null,
            draftItems = listOf(item),
            draftPhotoPath = null,
            draftSummary = "Manual entry",
            lastJpegBytes = null
        )
    }

    /**
     * Manual food calculator: user enters food name & grams, app checks the built-in
     * offline database first and falls back to Gemini AI to estimate accurate calories,
     * protein, carbs, fat, and fiber.
     */
    fun estimateManualFood(foodName: String, grams: Double) {
        val cleanName = foodName.trim()
        val safeGrams = grams.coerceIn(1.0, 5000.0)
        if (cleanName.isEmpty()) return

        // Fast exact/strong offline match in CommonFoodsDatabase first (0 ms, works offline!)
        val offlineMatch = com.example.nutrilens.data.local.CommonFoodsDatabase.items.firstOrNull {
            it.name.equals(cleanName, ignoreCase = true)
        } ?: com.example.nutrilens.data.local.CommonFoodsDatabase.items.firstOrNull {
            val itemLower = it.name.lowercase()
            val qLower = cleanName.lowercase()
            itemLower.startsWith(qLower) || itemLower.contains(" $qLower")
        }
        if (offlineMatch != null && cleanName.length >= 3) {
            openManualDraft(
                DraftFoodItem(
                    localId = java.util.UUID.randomUUID().toString(),
                    name = offlineMatch.name,
                    baseGrams = safeGrams,
                    kcalPer100g = offlineMatch.kcalPer100g,
                    proteinPer100g = offlineMatch.proteinPer100g,
                    carbsPer100g = offlineMatch.carbsPer100g,
                    fatPer100g = offlineMatch.fatPer100g,
                    fiberPer100g = offlineMatch.fiberPer100g,
                    confidence = 0.95,
                    notes = "Matched ${offlineMatch.category} reference • verify portion"
                )
            )
            return
        }

        viewModelScope.launch {
            _scanState.value = _scanState.value.copy(isAnalyzing = true, error = null)
            when (val outcome = container.geminiApiService.estimateFoodByName(cleanName, safeGrams)) {
                is GeminiScanOutcome.Success -> {
                    _scanState.value = _scanState.value.copy(
                        isAnalyzing = false,
                        error = null,
                        draftItems = outcome.items,
                        draftPhotoPath = null,
                        draftSummary = outcome.summary.ifBlank { "AI estimate for $cleanName" },
                        lastJpegBytes = null
                    )
                }
                is GeminiScanOutcome.Failure -> {
                    _scanState.value = _scanState.value.copy(
                        isAnalyzing = false,
                        error = outcome.error
                    )
                }
            }
        }
    }

    fun updateDraftItem(updated: DraftFoodItem) {
        val list = _scanState.value.draftItems ?: return
        _scanState.value = _scanState.value.copy(
            draftItems = list.map { if (it.localId == updated.localId) updated else it }
        )
    }

    fun deleteDraftItem(localId: String) {
        val list = _scanState.value.draftItems ?: return
        _scanState.value = _scanState.value.copy(
            draftItems = list.filterNot { it.localId == localId }
        )
    }

    fun addDraftItem(item: DraftFoodItem) {
        val list = _scanState.value.draftItems ?: emptyList()
        _scanState.value = _scanState.value.copy(draftItems = list + item)
    }

    fun setDraftMealType(mealType: MealType) {
        _scanState.value = _scanState.value.copy(selectedMealType = mealType)
    }

    fun setExtraContext(context: String) {
        _scanState.value = _scanState.value.copy(extraContext = context)
    }

    fun dismissScanSheet() {
        _scanState.value = ScanUiState(selectedMealType = _scanState.value.selectedMealType)
    }

    fun dismissScanError() {
        _scanState.value = _scanState.value.copy(error = null)
    }

    fun confirmDraftLog(onLogged: () -> Unit) {
        val state = _scanState.value
        val items = state.draftItems.orEmpty()
        if (items.isEmpty()) return

        viewModelScope.launch {
            val entities = items.map { item ->
                FoodLogEntity(
                    date = _selectedDateIso.value,
                    mealType = state.selectedMealType.name,
                    name = item.name.trim().ifBlank { "Food item" },
                    grams = item.effectiveGrams,
                    kcalPer100g = item.kcalPer100g,
                    proteinPer100g = item.proteinPer100g,
                    carbsPer100g = item.carbsPer100g,
                    fatPer100g = item.fatPer100g,
                    fiberPer100g = item.fiberPer100g,
                    photoPath = state.draftPhotoPath
                )
            }
            repo.addFoodLogs(entities)
            dismissScanSheet()
            onLogged()
        }
    }

    fun testGeminiConnection() {
        viewModelScope.launch {
            _isTestingGemini.value = true
            _geminiTestResult.value = null
            _geminiTestResult.value = container.geminiApiService.testConnection()
            _isTestingGemini.value = false
        }
    }

    fun clearAllData(onCleared: () -> Unit) {
        viewModelScope.launch {
            repo.clearAllData()
            prefs.clear()
            _geminiTestResult.value = null
            _syncMessage.value = null
            onCleared()
        }
    }

    fun signInWithEmail(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            _authStatus.value = null
            container.firebaseSyncService.signInWithEmail(email, password).fold(
                onSuccess = { user ->
                    _syncMessage.value = "Signed in as ${user.email}. Syncing…"
                    // Automatically pull cloud profile & logs; if cloud is empty, push local data up.
                    container.firebaseSyncService.pullFromCloud()
                        .onSuccess { snapshot ->
                            if (snapshot.profile != null) {
                                repo.saveUserProfile(snapshot.profile)
                                prefs.setOnboardingCompleted(true)
                                if (snapshot.foodLogs.isNotEmpty()) repo.addFoodLogs(snapshot.foodLogs)
                                snapshot.weightLogs.forEach { repo.addWeightLog(it.date, it.weightKg, it.note) }
                                snapshot.exerciseByDate.forEach { (date, kcal) ->
                                    prefs.resetExerciseCalories(date)
                                    prefs.addExerciseCalories(date, kcal)
                                }
                                _syncMessage.value = "Welcome back, ${snapshot.profile.name}! Synced ${snapshot.foodLogs.size} meals from cloud."
                            } else {
                                container.firebaseSyncService.syncToCloud(
                                    profile = userProfile.value,
                                    foodLogs = allFoodLogs.value,
                                    weightLogs = weightLogs.value,
                                    exerciseByDate = exerciseKcalByDate.value,
                                    todayDateIso = _selectedDateIso.value,
                                    todayWaterMl = waterForSelectedDate.value
                                ).onSuccess {
                                    _syncMessage.value = "Signed in & backed up your local profile to cloud."
                                }.onFailure { ex ->
                                    _syncMessage.value = "Signed in, backup failed: ${ex.message ?: "Publish firestore.rules"}"
                                }
                            }
                        }
                        .onFailure { ex ->
                            _syncMessage.value = "Signed in, sync failed: ${ex.message ?: "Publish firestore.rules"}"
                        }
                    _authLoading.value = false
                    onSuccess()
                },
                onFailure = { ex ->
                    _authLoading.value = false
                    _authError.value = ex.message ?: "Sign-in failed. Check email/password and Firebase Auth settings."
                }
            )
        }
    }

    fun signUpWithEmail(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            _authStatus.value = null
            container.firebaseSyncService.signUpWithEmail(email, password).fold(
                onSuccess = { user ->
                    _syncMessage.value = "Account created for ${user.email}. Backing up…"
                    container.firebaseSyncService.syncToCloud(
                        profile = userProfile.value,
                        foodLogs = allFoodLogs.value,
                        weightLogs = weightLogs.value,
                        exerciseByDate = exerciseKcalByDate.value,
                        todayDateIso = _selectedDateIso.value,
                        todayWaterMl = waterForSelectedDate.value
                    ).onSuccess {
                        _syncMessage.value = "Account created & profile backed up to cloud."
                    }.onFailure { ex ->
                        _syncMessage.value = "Account created, backup failed: ${ex.message ?: "Publish firestore.rules"}"
                    }
                    _authLoading.value = false
                    onSuccess()
                },
                onFailure = { ex ->
                    _authLoading.value = false
                    _authError.value = ex.message ?: "Could not create account."
                }
            )
        }
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            container.firebaseSyncService.sendPasswordReset(email).fold(
                onSuccess = {
                    _authLoading.value = false
                    _authStatus.value = "Password reset email sent to $email"
                },
                onFailure = { ex ->
                    _authLoading.value = false
                    _authError.value = ex.message ?: "Failed to send reset email."
                }
            )
        }
    }

    fun signOut() {
        container.firebaseSyncService.signOut()
        _syncMessage.value = "Signed out (local data preserved)"
    }

    fun syncNowToCloud() {
        viewModelScope.launch {
            _isSyncingCloud.value = true
            _syncMessage.value = null
            container.firebaseSyncService.syncToCloud(
                profile = userProfile.value,
                foodLogs = allFoodLogs.value,
                weightLogs = weightLogs.value,
                exerciseByDate = exerciseKcalByDate.value,
                todayDateIso = _selectedDateIso.value,
                todayWaterMl = waterForSelectedDate.value
            ).fold(
                onSuccess = { msg -> _syncMessage.value = msg },
                onFailure = { ex -> _syncMessage.value = "Sync failed: ${ex.message ?: "Check Firestore setup"}" }
            )
            _isSyncingCloud.value = false
        }
    }

    fun restoreFromCloud() {
        viewModelScope.launch {
            _isSyncingCloud.value = true
            _syncMessage.value = null
            container.firebaseSyncService.pullFromCloud().fold(
                onSuccess = { snapshot ->
                    snapshot.profile?.let { repo.saveUserProfile(it) }
                    if (snapshot.foodLogs.isNotEmpty()) repo.addFoodLogs(snapshot.foodLogs)
                    snapshot.weightLogs.forEach { repo.addWeightLog(it.date, it.weightKg, it.note) }
                    snapshot.exerciseByDate.forEach { (date, kcal) ->
                        prefs.resetExerciseCalories(date)
                        prefs.addExerciseCalories(date, kcal)
                    }
                    _syncMessage.value = "Restored ${snapshot.foodLogs.size} meals & ${snapshot.weightLogs.size} weight entries."
                },
                onFailure = { ex ->
                    _syncMessage.value = "Restore failed: ${ex.message ?: "Check connection"}"
                }
            )
            _isSyncingCloud.value = false
        }
    }

    class Factory(
        private val application: Application,
        private val container: AppContainer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            NutriLensViewModel(application, container) as T
    }
}
