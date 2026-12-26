package com.example.nutrilens

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.nutrilens.ui.NutriLensViewModel
import com.example.nutrilens.ui.components.AnimatedMeshBackground
import com.example.nutrilens.ui.components.FloatingGlassBottomBar
import com.example.nutrilens.ui.components.NutriLensSplashOverlay
import com.example.nutrilens.ui.navigation.Routes
import com.example.nutrilens.ui.screens.auth.AuthScreen
import com.example.nutrilens.ui.screens.home.HomeScreen
import com.example.nutrilens.ui.screens.log.LogScreen
import com.example.nutrilens.ui.screens.onboarding.OnboardingScreen
import com.example.nutrilens.ui.screens.onboarding.ProfileSetupScreen
import com.example.nutrilens.ui.screens.profile.ProfileScreen
import com.example.nutrilens.ui.screens.progress.ProgressScreen
import com.example.nutrilens.ui.screens.scan.ScanMode
import com.example.nutrilens.ui.screens.scan.ScanScreen
import com.example.nutrilens.ui.theme.NutriLensTheme
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

private val swipeOrder = listOf(
    Routes.HOME,
    Routes.PROGRESS,
    Routes.LOG,
    Routes.PROFILE
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as NutriLensApp
        setContent {
            val vm: NutriLensViewModel = viewModel(
                factory = NutriLensViewModel.Factory(app, app.container)
            )
            val appearance by vm.appearanceConfig.collectAsStateWithLifecycle()

            NutriLensTheme(themeMode = appearance.themeMode, appearance = appearance) {
                NutriLensRoot(vm = vm)
            }
        }
    }
}

@Composable
private fun NutriLensRoot(vm: NutriLensViewModel) {
    val onboardingDone by vm.onboardingCompleted.collectAsStateWithLifecycle()
    if (onboardingDone == null) return

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in Routes.bottomBarRoutes

    val hazeState = rememberHazeState()
    // Second haze source captures BOTH the background AND scrolling cards/text
    // so the floating iPhone glass bottom bar bends & refracts real content underneath!
    val chromeHazeState = rememberHazeState()

    val selectedDate by vm.selectedDateIso.collectAsStateWithLifecycle()
    val profile by vm.userProfile.collectAsStateWithLifecycle()
    val todayLogs by vm.foodLogsForSelectedDate.collectAsStateWithLifecycle()
    val waterMl by vm.waterForSelectedDate.collectAsStateWithLifecycle()
    val allLogs by vm.allFoodLogs.collectAsStateWithLifecycle()
    val loggedDates by vm.loggedDates.collectAsStateWithLifecycle()
    val weightLogs by vm.weightLogs.collectAsStateWithLifecycle()
    val themeMode by vm.themeMode.collectAsStateWithLifecycle()
    val appearance by vm.appearanceConfig.collectAsStateWithLifecycle()
    val weightUnit by vm.weightUnit.collectAsStateWithLifecycle()
    val customGeminiApiKey by vm.customGeminiApiKey.collectAsStateWithLifecycle()
    val selectedGeminiModel by vm.selectedGeminiModel.collectAsStateWithLifecycle()
    val photoQuality by vm.photoQuality.collectAsStateWithLifecycle()
    val exerciseMap by vm.exerciseKcalByDate.collectAsStateWithLifecycle()
    val favoriteMeals by vm.favoriteMeals.collectAsStateWithLifecycle()
    val weather by vm.weather.collectAsStateWithLifecycle()
    val weatherCity by vm.weatherCity.collectAsStateWithLifecycle()
    val weatherError by vm.weatherError.collectAsStateWithLifecycle()
    val scanState by vm.scanState.collectAsStateWithLifecycle()
    val isTestingGemini by vm.isTestingGemini.collectAsStateWithLifecycle()
    val geminiTestResult by vm.geminiTestResult.collectAsStateWithLifecycle()
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val authLoading by vm.authLoading.collectAsStateWithLifecycle()
    val authError by vm.authError.collectAsStateWithLifecycle()
    val authStatus by vm.authStatus.collectAsStateWithLifecycle()
    val isSyncingCloud by vm.isSyncingCloud.collectAsStateWithLifecycle()
    val syncMessage by vm.syncMessage.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = 0) { swipeOrder.size }
    val startDestination = if (onboardingDone == true) Routes.MAIN_TABS else Routes.ONBOARDING
    val activeTabRoute = if (currentRoute == Routes.MAIN_TABS) swipeOrder[pagerState.currentPage] else currentRoute

    var scanInitialMode by remember { mutableStateOf(ScanMode.FOOD) }
    val navigateTab: (String) -> Unit = { route ->
        if (route == Routes.SCAN) {
            scanInitialMode = ScanMode.FOOD
            navController.navigate(Routes.SCAN) {
                launchSingleTop = true
            }
        } else {
            val targetIdx = swipeOrder.indexOf(route).coerceAtLeast(0)
            if (currentRoute != Routes.MAIN_TABS) {
                val popped = navController.popBackStack(Routes.MAIN_TABS, inclusive = false)
                if (!popped) {
                    navController.navigate(Routes.MAIN_TABS) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
            coroutineScope.launch {
                if (pagerState.currentPage != targetIdx) {
                    pagerState.animateScrollToPage(
                        targetIdx,
                        animationSpec = tween(220, easing = FastOutSlowInEasing)
                    )
                }
            }
        }
    }

    var showSplash by remember { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Wrap BOTH background AND scrolling screens in chromeHazeState so the
        // floating Liquid Glass tab bar refracts real cards, charts & text underneath!
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(chromeHazeState)
        ) {
            AnimatedMeshBackground(
                modifier = Modifier.hazeSource(hazeState)
            )

            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.fillMaxSize(),
                enterTransition = {
                    fadeIn(animationSpec = tween(110, easing = FastOutSlowInEasing))
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(80, easing = FastOutSlowInEasing))
                },
                popEnterTransition = {
                    fadeIn(animationSpec = tween(110, easing = FastOutSlowInEasing))
                },
                popExitTransition = {
                    fadeOut(animationSpec = tween(80, easing = FastOutSlowInEasing))
                }
            ) {
            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    hazeState = hazeState,
                    onFinished = {
                        navController.navigate(Routes.PROFILE_SETUP)
                    },
                    onSignInClick = {
                        navController.navigate(Routes.AUTH)
                    }
                )
            }

            composable(Routes.PROFILE_SETUP) {
                ProfileSetupScreen(
                    hazeState = hazeState,
                    initialProfile = if (onboardingDone == true) profile else null,
                    onSave = { updated ->
                        vm.saveProfile(updated, markOnboardingDone = true)
                        val popped = navController.popBackStack(Routes.MAIN_TABS, inclusive = false)
                        if (!popped) {
                            navController.navigate(Routes.MAIN_TABS) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(Routes.AUTH) {
                AuthScreen(
                    isLoading = authLoading,
                    errorMessage = authError,
                    statusMessage = authStatus,
                    hazeState = hazeState,
                    onBack = { navController.popBackStack() },
                    onSignIn = { email, password ->
                        vm.signInWithEmail(email, password) { navController.popBackStack() }
                    },
                    onSignUp = { email, password ->
                        vm.signUpWithEmail(email, password) { navController.popBackStack() }
                    },
                    onResetPassword = vm::resetPassword
                )
            }

            composable(Routes.MAIN_TABS) {
                BackHandler(enabled = pagerState.currentPage != 0) {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(
                            0,
                            animationSpec = tween(220, easing = FastOutSlowInEasing)
                        )
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 3,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (swipeOrder[page]) {
                        Routes.HOME -> {
                            HomeScreen(
                                selectedDateIso = selectedDate,
                                onShiftDate = vm::shiftDate,
                                profile = profile,
                                foodLogs = todayLogs,
                                waterMl = waterMl,
                                exerciseBurnedKcal = exerciseMap[selectedDate] ?: 0,
                                favoriteMeals = favoriteMeals,
                                weather = weather,
                                weatherCity = weatherCity,
                                weatherError = weatherError,
                                hazeState = hazeState,
                                onSetWeatherCity = vm::setWeatherCity,
                                onClearWeatherError = vm::clearWeatherError,
                                onUpdateFoodLog = vm::updateFoodLog,
                                onDeleteFoodLog = vm::deleteFoodLog,
                                onToggleFavorite = vm::toggleFavoriteFromLog,
                                onAddWater = vm::addWater,
                                onUndoWater = vm::undoWater,
                                onAddExercise = vm::addExerciseCalories,
                                onResetExercise = vm::resetExerciseCalories,
                                onRelogFavorite = { fav ->
                                    vm.relogFavorite(fav)
                                    Toast.makeText(context, "Logged ${fav.name}", Toast.LENGTH_SHORT).show()
                                },
                                onQuickAdd = { name, meal, kcal -> vm.quickAddCalories(name, meal, kcal) },
                                onQuickAddEstimate = { name, meal, grams ->
                                    vm.setDraftMealType(meal)
                                    vm.estimateManualFood(name, grams)
                                    scanInitialMode = ScanMode.MANUAL
                                    navController.navigate(Routes.SCAN) {
                                        launchSingleTop = true
                                    }
                                },
                                onCopyYesterday = {
                                    vm.copyPreviousDayMeals { count ->
                                        val msg = if (count > 0) "Copied $count item${if (count == 1) "" else "s"} from yesterday"
                                        else "No meals logged yesterday"
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onOpenScan = {
                                    scanInitialMode = ScanMode.FOOD
                                    navController.navigate(Routes.SCAN) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenManualScan = { meal ->
                                    vm.setDraftMealType(meal)
                                    scanInitialMode = ScanMode.MANUAL
                                    navController.navigate(Routes.SCAN) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        Routes.PROGRESS -> {
                            ProgressScreen(
                                allFoodLogs = allLogs,
                                weightLogs = weightLogs,
                                loggedDates = loggedDates,
                                calorieGoal = profile.dailyCalorieGoal,
                                weightUnit = weightUnit,
                                hazeState = hazeState,
                                onAddWeight = vm::addWeight,
                                onDeleteWeight = vm::deleteWeight
                            )
                        }

                        Routes.LOG -> {
                            LogScreen(
                                allLogs = allLogs,
                                hazeState = hazeState,
                                onUpdateLog = vm::updateFoodLog,
                                onDeleteLog = vm::deleteFoodLog,
                                onOpenManualAdd = {
                                    scanInitialMode = ScanMode.MANUAL
                                    navController.navigate(Routes.SCAN) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        else -> {
                            ProfileScreen(
                                profile = profile,
                                themeMode = themeMode,
                                appearance = appearance,
                                weightUnit = weightUnit,
                                customGeminiApiKey = customGeminiApiKey,
                                selectedGeminiModel = selectedGeminiModel,
                                photoQuality = photoQuality,
                                signedInEmail = currentUser?.email,
                                isSyncingCloud = isSyncingCloud,
                                syncMessage = syncMessage,
                                isTestingGemini = isTestingGemini,
                                geminiTestResult = geminiTestResult,
                                hazeState = hazeState,
                                onEditProfile = { navController.navigate(Routes.PROFILE_SETUP) },
                                onOpenAuth = { navController.navigate(Routes.AUTH) },
                                onSignOut = vm::signOut,
                                onSyncCloud = vm::syncNowToCloud,
                                onRestoreCloud = vm::restoreFromCloud,
                                onThemeChange = vm::setThemeMode,
                                onGlassPresetChange = vm::setGlassPreset,
                                onCornerRadiusChange = vm::setCornerRadiusDp,
                                onGlassOpacityChange = vm::setGlassOpacity,
                                onBlurRadiusChange = vm::setBlurRadiusDp,
                                onRimWidthChange = vm::setRimWidthDp,
                                onGradientIntensityChange = vm::setGradientIntensity,
                                onSpringFeelChange = vm::setSpringFeel,
                                onAnimateBgChange = vm::setAnimateBackground,
                                onSpecularRimChange = vm::setShowSpecularRim,
                                onSoundFeedbackChange = vm::setSoundFeedback,
                                onHapticFeedbackChange = vm::setHapticFeedback,
                                onResetAppearance = vm::resetAppearanceDefaults,
                                onUnitChange = vm::setWeightUnit,
                                onSaveCustomApiKey = vm::setCustomGeminiApiKey,
                                onSelectGeminiModel = vm::setSelectedGeminiModel,
                                onPhotoQualityChange = vm::setPhotoQuality,
                                onTestGemini = vm::testGeminiConnection,
                                onExportCsv = {
                                    val csv = vm.buildDiaryCsv()
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/csv"
                                        putExtra(Intent.EXTRA_SUBJECT, "NutriLens Food Diary")
                                        putExtra(Intent.EXTRA_TEXT, csv)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Export NutriLens Diary"))
                                },
                                onReplayOnboarding = {
                                    navController.navigate(Routes.ONBOARDING)
                                },
                                onClearAllData = {
                                    vm.clearAllData {
                                        navController.navigate(Routes.ONBOARDING) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            composable(
                route = Routes.SCAN,
                enterTransition = { fadeIn(tween(130, easing = FastOutSlowInEasing)) },
                exitTransition = { fadeOut(tween(90, easing = FastOutSlowInEasing)) },
                popEnterTransition = { fadeIn(tween(120, easing = FastOutSlowInEasing)) },
                popExitTransition = { fadeOut(tween(90, easing = FastOutSlowInEasing)) }
            ) {
                ScanScreen(
                    initialMode = scanInitialMode,
                    isAnalyzing = scanState.isAnalyzing,
                    error = scanState.error,
                    draftItems = scanState.draftItems,
                    draftPhotoPath = scanState.draftPhotoPath,
                    draftSummary = scanState.draftSummary,
                    selectedMealType = scanState.selectedMealType,
                    extraContext = scanState.extraContext,
                    canReanalyze = scanState.lastJpegBytes != null,
                    usingCustomApiKey = customGeminiApiKey.isNotBlank(),
                    hazeState = hazeState,
                    onBack = {
                        vm.dismissScanSheet()
                        navController.popBackStack()
                    },
                    onOpenApiSettings = {
                        vm.dismissScanSheet()
                        navigateTab(Routes.PROFILE)
                    },
                    onAnalyzeImageFile = vm::analyzeImageFile,
                    onAnalyzeImageUri = vm::analyzeImageUri,
                    onBarcodeDetected = vm::lookupBarcode,
                    onSelectManualFood = vm::openManualDraft,
                    onEstimateManualFood = vm::estimateManualFood,
                    onUpdateDraftItem = vm::updateDraftItem,
                    onDeleteDraftItem = vm::deleteDraftItem,
                    onAddDraftItem = vm::addDraftItem,
                    onMealTypeChange = vm::setDraftMealType,
                    onExtraContextChange = vm::setExtraContext,
                    onReanalyze = vm::reanalyzeWithContext,
                    onConfirmLog = {
                        vm.confirmDraftLog {
                            val popped = navController.popBackStack(Routes.MAIN_TABS, inclusive = false)
                            if (!popped) {
                                navController.navigate(Routes.MAIN_TABS) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                            coroutineScope.launch {
                                pagerState.scrollToPage(0)
                            }
                        }
                    },
                    onDismissSheet = vm::dismissScanSheet,
                    onDismissError = vm::dismissScanError,
                    onCameraError = vm::reportScanCameraError
                )
            }
        }
        }

        if (showBottomBar) {
            FloatingGlassBottomBar(
                currentRoute = activeTabRoute,
                onNavigate = navigateTab,
                hazeState = chromeHazeState,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        NutriLensSplashOverlay(
            visible = showSplash,
            onFinished = { showSplash = false }
        )

        // Remind users to free up space once private meal photos reach 50+
        var dismissedPhotoLimitNotice by remember { mutableStateOf(false) }
        var highPhotoNotice by remember { mutableStateOf<Pair<Int, Long>?>(null) }
        val totalLogsCount by vm.allFoodLogs.collectAsStateWithLifecycle()
        LaunchedEffect(showSplash, totalLogsCount.size, dismissedPhotoLimitNotice) {
            if (!showSplash && !dismissedPhotoLimitNotice) {
                val dir = File(context.filesDir, "meal_photos")
                val files = dir.listFiles()?.filter { it.isFile } ?: emptyList()
                if (files.size >= 50) {
                    highPhotoNotice = Pair(files.size, files.sumOf { it.length() })
                }
            }
        }
        highPhotoNotice?.let { (count, bytes) ->
            val mb = bytes / (1024.0 * 1024.0)
            val sizeLabel = if (mb >= 0.1) String.format(Locale.US, "%.1f MB", mb) else "${bytes / 1024L} KB"
            AlertDialog(
                onDismissRequest = {
                    dismissedPhotoLimitNotice = true
                    highPhotoNotice = null
                },
                containerColor = Color(0xFF111113),
                titleContentColor = Color.White,
                textContentColor = Color(0xFFD4D4D8),
                title = { Text("Clean Up Meal Photos?") },
                text = {
                    Text(
                        "You have $count saved meal photos ($sizeLabel) in NutriLens private storage (files/meal_photos/). " +
                            "Clearing them frees up space without deleting your calorie or meal logs."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val dir = File(context.filesDir, "meal_photos")
                            val deleted = dir.listFiles()?.count { it.isFile && it.delete() } ?: 0
                            dismissedPhotoLimitNotice = true
                            highPhotoNotice = null
                            Toast.makeText(context, "Cleared $deleted meal photos.", Toast.LENGTH_SHORT).show()
                        }
                    ) { Text("Clear Photos", color = Color.White) }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            dismissedPhotoLimitNotice = true
                            highPhotoNotice = null
                        }
                    ) { Text("Later", color = Color(0xFFA1A1AA)) }
                }
            )
        }
    }
}
