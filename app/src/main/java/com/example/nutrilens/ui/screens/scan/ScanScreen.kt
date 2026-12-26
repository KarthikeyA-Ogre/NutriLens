package com.example.nutrilens.ui.screens.scan

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.FileProvider
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.nutrilens.data.local.CommonFood
import com.example.nutrilens.data.local.CommonFoodsDatabase
import com.example.nutrilens.domain.DraftFoodItem
import com.example.nutrilens.domain.MealType
import com.example.nutrilens.domain.ScanError
import com.example.nutrilens.ui.components.GlassButton
import com.example.nutrilens.ui.components.GlassCard
import com.example.nutrilens.ui.theme.LocalNutriColors
import com.example.nutrilens.ui.theme.NutriCoral
import com.example.nutrilens.ui.theme.NutriEmerald
import com.example.nutrilens.ui.theme.NutriTeal
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import dev.chrisbanes.haze.HazeState
import java.io.File
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.roundToInt

enum class ScanMode(val label: String) {
    FOOD("Food"),
    BARCODE("Barcode"),
    MANUAL("Manual")
}

@Composable
fun ScanScreen(
    initialMode: ScanMode = ScanMode.FOOD,
    isAnalyzing: Boolean,
    error: ScanError?,
    draftItems: List<DraftFoodItem>?,
    draftPhotoPath: String?,
    draftSummary: String,
    selectedMealType: MealType,
    extraContext: String,
    canReanalyze: Boolean,
    usingCustomApiKey: Boolean = false,
    hazeState: HazeState?,
    onBack: () -> Unit,
    onOpenApiSettings: () -> Unit = {},
    onAnalyzeImageFile: (File) -> Unit,
    onAnalyzeImageUri: (Uri) -> Unit,
    onBarcodeDetected: (String) -> Unit,
    onSelectManualFood: (DraftFoodItem) -> Unit,
    onUpdateDraftItem: (DraftFoodItem) -> Unit,
    onDeleteDraftItem: (String) -> Unit,
    onAddDraftItem: (DraftFoodItem) -> Unit,
    onMealTypeChange: (MealType) -> Unit,
    onExtraContextChange: (String) -> Unit,
    onReanalyze: () -> Unit,
    onConfirmLog: () -> Unit,
    onDismissSheet: () -> Unit,
    onDismissError: () -> Unit
) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(initialMode) }
    var flashOn by remember { mutableStateOf(false) }
    var useFrontCamera by remember { mutableStateOf(false) }
    var pendingSystemPhoto by remember { mutableStateOf<File?>(null) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAnalyzeImageUri(uri)
        }
    }

    val systemCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingSystemPhoto
        pendingSystemPhoto = null
        if (success && file != null && file.exists()) {
            onAnalyzeImageFile(file)
        } else {
            file?.delete()
        }
    }

    fun launchSystemCamera() {
        runCatching {
            val file = File.createTempFile("syscam_", ".jpg", context.cacheDir)
            pendingSystemPhoto = file
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            systemCameraLauncher.launch(uri)
        }.onFailure {
            pendingSystemPhoto?.delete()
            pendingSystemPhoto = null
        }
    }

    LaunchedEffect(mode) {
        if ((mode == ScanMode.FOOD || mode == ScanMode.BARCODE) && !hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraRef by remember { mutableStateOf<Camera?>(null) }

    LaunchedEffect(flashOn, cameraRef) {
        cameraRef?.cameraControl?.enableTorch(flashOn)
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF06090F))) {
        when {
            mode == ScanMode.MANUAL -> {
                ManualFoodPickerPane(
                    hazeState = hazeState,
                    onPick = onSelectManualFood
                )
            }
            !hasCameraPermission -> {
                CameraPermissionDeniedPane(
                    onOpenGallery = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onOpenSettings = {
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                        )
                    },
                    onRequestAgain = { permissionLauncher.launch(Manifest.permission.CAMERA) }
                )
            }
            else -> {
                val frozenPhoto = draftPhotoPath?.let { File(it) }?.takeIf { it.exists() }
                if (isAnalyzing && frozenPhoto != null) {
                    // Freeze on captured image immediately so user does NOT need to keep holding the camera still
                    AsyncImage(
                        model = frozenPhoto,
                        contentDescription = "Captured meal preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
                } else {
                    CameraPreviewPane(
                        mode = mode,
                        useFrontCamera = useFrontCamera,
                        isAnalyzing = isAnalyzing,
                        onImageCaptureReady = { imageCapture = it },
                        onCameraReady = { cameraRef = it },
                        onBarcodeDetected = { code ->
                            if (!isAnalyzing && draftItems == null && error == null) {
                                onBarcodeDetected(code)
                            }
                        }
                    )
                }
                ViewfinderOverlay(mode = mode, isAnalyzing = isAnalyzing)
            }
        }

        // Top controls bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.48f))
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                // Mode Switch: Food | Barcode | Manual
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ScanMode.entries.forEach { tab ->
                        val selected = mode == tab
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selected) Color.White else Color.Transparent)
                                .clickable {
                                    mode = tab
                                    onDismissError()
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color(0xFF09090B) else Color.White,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                if (mode != ScanMode.MANUAL && hasCameraPermission) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = {
                                flashOn = false
                                useFrontCamera = !useFrontCamera
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.48f))
                        ) {
                            Icon(
                                Icons.Rounded.Cameraswitch,
                                contentDescription = "Switch camera",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = { flashOn = !flashOn },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.48f))
                        ) {
                            Icon(
                                if (flashOn) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                                contentDescription = "Toggle flash",
                                tint = if (flashOn) Color.White else Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.size(44.dp))
                }
            }
        }

        // Bottom camera controls (Food & Barcode modes)
        if (mode != ScanMode.MANUAL && hasCameraPermission) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 32.dp, vertical = 28.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Pick from gallery", tint = Color.White)
                }

                if (mode == ScanMode.FOOD) {
                    Box(
                        modifier = Modifier
                            .size(78.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f))
                            .border(3.dp, Color.White, CircleShape)
                            .clickable(enabled = !isAnalyzing) {
                                val capture = imageCapture ?: return@clickable
                                val tmpFile = File.createTempFile("capture_", ".jpg", context.cacheDir)
                                val opts = ImageCapture.OutputFileOptions.Builder(tmpFile).build()
                                capture.takePicture(
                                    opts,
                                    ContextCompat.getMainExecutor(context),
                                    object : ImageCapture.OnImageSavedCallback {
                                        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                            onAnalyzeImageFile(tmpFile)
                                        }

                                        override fun onError(exception: ImageCaptureException) {
                                            tmpFile.delete()
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(30.dp), strokeWidth = 3.dp)
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(78.dp)
                            .clip(CircleShape)
                            .background(NutriEmerald.copy(alpha = 0.25f))
                            .border(2.dp, NutriEmerald, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(30.dp))
                        } else {
                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }
                }

                IconButton(
                    onClick = { launchSystemCamera() },
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                ) {
                    Icon(
                        Icons.Rounded.PhotoCamera,
                        contentDescription = "Open device camera app",
                        tint = Color.White
                    )
                }
            }
        }

        // Apple-style monochrome Liquid Glass analyzing overlay with cycling status messages
        if (isAnalyzing) {
            AnalyzingLiquidOverlay(isBarcode = mode == ScanMode.BARCODE)
        }

        // Busy / quota popup suggesting the user's own free Gemini API key,
        // or compact monochrome error card for other scan errors.
        error?.let { scanError ->
            if (scanError.suggestOwnApiKey) {
                val popupTitle = when (scanError) {
                    is ScanError.MissingApiKey -> "Add a Gemini API Key"
                    is ScanError.Unauthorized -> "Check Your API Key"
                    else -> if (usingCustomApiKey) "API Is Busy Right Now" else "Shared API Is Busy"
                }
                val popupBody = if (usingCustomApiKey && scanError !is ScanError.Unauthorized && scanError !is ScanError.MissingApiKey) {
                    "${scanError.message}\n\nYou can also try switching to another Gemini model in Profile or add this meal manually."
                } else {
                    "${scanError.message}\n\nAdding your own free key from Google AI Studio gives you your own quota so scans don't wait behind other users."
                }
                AlertDialog(
                    onDismissRequest = onDismissError,
                    containerColor = Color(0xFF111113),
                    titleContentColor = Color.White,
                    textContentColor = Color(0xFFD4D4D8),
                    icon = {
                        Icon(
                            Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = Color.White
                        )
                    },
                    title = {
                        Text(
                            text = popupTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = popupBody,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFD4D4D8)
                            )
                            TextButton(
                                onClick = {
                                    onDismissError()
                                    mode = ScanMode.MANUAL
                                },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("Add meal manually instead", color = Color(0xFFA1A1AA))
                            }
                        }
                    },
                    confirmButton = {
                        GlassButton(
                            onClick = {
                                onDismissError()
                                onOpenApiSettings()
                            },
                            tintColor = Color.White,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = if (usingCustomApiKey) "API Settings" else "Use My API Key",
                                color = Color(0xFF09090B),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = onDismissError) {
                            Text("Dismiss", color = Color(0xFFD4D4D8))
                        }
                    }
                )
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(18.dp)
                ) {
                    GlassCard(
                        hazeState = hazeState,
                        tintColor = Color(0xE609090B),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = Color.White)
                                Text(scanError.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            }
                            Text(scanError.message, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD4D4D8))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                GlassButton(
                                    onClick = {
                                        onDismissError()
                                        mode = ScanMode.MANUAL
                                    },
                                    contentPadding = PaddingValues(vertical = 10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Add Manually", color = Color.White, style = MaterialTheme.typography.labelLarge)
                                }
                                GlassButton(
                                    onClick = onDismissError,
                                    tintColor = Color.White,
                                    contentPadding = PaddingValues(vertical = 10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Dismiss", color = Color(0xFF09090B), style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Editable Result Bottom Sheet
    if (draftItems != null) {
        ScanResultSheet(
            items = draftItems,
            photoPath = draftPhotoPath,
            summary = draftSummary,
            selectedMealType = selectedMealType,
            extraContext = extraContext,
            canReanalyze = canReanalyze,
            onUpdateItem = onUpdateDraftItem,
            onDeleteItem = onDeleteDraftItem,
            onAddItem = onAddDraftItem,
            onMealTypeChange = onMealTypeChange,
            onExtraContextChange = onExtraContextChange,
            onReanalyze = onReanalyze,
            onConfirmLog = onConfirmLog,
            onDismiss = onDismissSheet
        )
    }
}

@Composable
private fun AnalyzingLiquidOverlay(isBarcode: Boolean) {
    val stages = remember(isBarcode) {
        if (isBarcode) {
            listOf("Scanning barcode…", "Looking up product…")
        } else {
            listOf(
                "Analyzing photo…",
                "Identifying foods…",
                "Estimating portions…",
                "Calculating macros…"
            )
        }
    }
    var stageIndex by remember(isBarcode) { mutableStateOf(0) }
    LaunchedEffect(isBarcode) {
        while (true) {
            kotlinx.coroutines.delay(1900)
            stageIndex = (stageIndex + 1) % stages.size
        }
    }

    val transition = rememberInfiniteTransition(label = "analyzing_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring"
    )
    val sweepY by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sweep_y"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Subtle sweeping luminous light beam across the frozen photo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val y = size.height * (0.18f + 0.64f * sweepY)
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Transparent,
                        0.45f to Color.White.copy(alpha = 0.08f),
                        0.50f to Color.White.copy(alpha = 0.24f),
                        0.55f to Color.White.copy(alpha = 0.08f),
                        1.0f to Color.Transparent
                    ),
                    startY = y - 80f,
                    endY = y + 80f
                )
            )
        }

        // Centered monochrome Liquid Glass capsule with pulsing concentric ring
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .clip(RoundedCornerShape(32.dp))
                .background(Color.Black.copy(alpha = 0.62f))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.65f),
                            Color.White.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.40f)
                        )
                    ),
                    shape = RoundedCornerShape(32.dp)
                )
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = (1f - pulse) * 0.55f),
                            radius = size.minDimension * (0.28f + 0.26f * pulse),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                        )
                    }
                    CircularProgressIndicator(
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.2.dp
                    )
                }
                Column {
                    Text(
                        text = if (isBarcode) "Barcode" else "NutriLens",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.62f)
                    )
                    Text(
                        text = stages[stageIndex],
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraPreviewPane(
    mode: ScanMode,
    useFrontCamera: Boolean,
    isAnalyzing: Boolean,
    onImageCaptureReady: (ImageCapture) -> Unit,
    onCameraReady: (Camera) -> Unit,
    onBarcodeDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val scanner = remember { BarcodeScanning.getClient() }
    val busy = remember { AtomicBoolean(false) }

    DisposableEffect(Unit) {
        onDispose {
            scanner.close()
            analysisExecutor.shutdown()
        }
    }

    LaunchedEffect(mode, useFrontCamera, lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            val provider = providerFuture.get()
            val resolutionSelector = ResolutionSelector.Builder()
                .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                .build()
            val preview = Preview.Builder()
                .setResolutionSelector(resolutionSelector)
                .build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                .setResolutionSelector(resolutionSelector)
                .build()
            onImageCaptureReady(capture)

            val analysis = if (mode == ScanMode.BARCODE) {
                ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { imgAnalysis ->
                        imgAnalysis.setAnalyzer(analysisExecutor) { proxy: ImageProxy ->
                            if (isAnalyzing || busy.get()) {
                                proxy.close()
                                return@setAnalyzer
                            }
                            @Suppress("UnsafeOptInUsageError")
                            val mediaImage = proxy.image
                            if (mediaImage != null) {
                                busy.set(true)
                                val input = InputImage.fromMediaImage(mediaImage, proxy.imageInfo.rotationDegrees)
                                scanner.process(input)
                                    .addOnSuccessListener { barcodes ->
                                        val code = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                                        if (code != null) {
                                            onBarcodeDetected(code)
                                        }
                                    }
                                    .addOnCompleteListener {
                                        busy.set(false)
                                        proxy.close()
                                    }
                            } else {
                                proxy.close()
                            }
                        }
                    }
            } else null

            val selector = if (useFrontCamera) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }
            val camera = runCatching {
                provider.unbindAll()
                if (analysis != null) {
                    provider.bindToLifecycle(lifecycleOwner, selector, preview, capture, analysis)
                } else {
                    provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                }
            }.getOrNull()
            if (camera != null) onCameraReady(camera)
        }, ContextCompat.getMainExecutor(context))
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun ViewfinderOverlay(mode: ScanMode, isAnalyzing: Boolean) {
    val transition = rememberInfiniteTransition(label = "scan_line")
    val lineFraction by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "line_y"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val boxWidth = if (mode == ScanMode.BARCODE) 290.dp else 270.dp
        val boxHeight = if (mode == ScanMode.BARCODE) 170.dp else 270.dp

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Canvas(modifier = Modifier.size(width = boxWidth, height = boxHeight)) {
                val w = size.width
                val h = size.height
                val len = 34.dp.toPx()
                val stroke = 4.dp.toPx()
                val color = Color.White.copy(alpha = 0.92f)

                // Top-left
                drawLine(color, Offset(0f, 0f), Offset(len, 0f), stroke, StrokeCap.Round)
                drawLine(color, Offset(0f, 0f), Offset(0f, len), stroke, StrokeCap.Round)
                // Top-right
                drawLine(color, Offset(w, 0f), Offset(w - len, 0f), stroke, StrokeCap.Round)
                drawLine(color, Offset(w, 0f), Offset(w, len), stroke, StrokeCap.Round)
                // Bottom-left
                drawLine(color, Offset(0f, h), Offset(len, h), stroke, StrokeCap.Round)
                drawLine(color, Offset(0f, h), Offset(0f, h - len), stroke, StrokeCap.Round)
                // Bottom-right
                drawLine(color, Offset(w, h), Offset(w - len, h), stroke, StrokeCap.Round)
                drawLine(color, Offset(w, h), Offset(w, h - len), stroke, StrokeCap.Round)

                if (isAnalyzing || mode == ScanMode.BARCODE) {
                    val y = h * lineFraction
                    drawLine(
                        brush = Brush.horizontalGradient(listOf(Color.Transparent, Color.White, Color.White.copy(alpha = 0.8f), Color.Transparent)),
                        start = Offset(8f, y),
                        end = Offset(w - 8f, y),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
            Text(
                text = if (mode == ScanMode.BARCODE) "Align product barcode inside frame"
                else "Center your plate inside the frame",
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun CameraPermissionDeniedPane(
    onOpenGallery: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestAgain: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = NutriEmerald, modifier = Modifier.size(64.dp))
        Text(
            "Camera Permission Needed",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Text(
            "Allow camera access to scan meals and barcodes, or pick a photo directly from your gallery.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFFCBD5E1),
            textAlign = TextAlign.Center
        )
        GlassButton(
            onClick = onOpenGallery,
            tintColor = NutriEmerald.copy(alpha = 0.8f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.size(8.dp))
            Text("Choose from Gallery", color = Color.White, style = MaterialTheme.typography.labelLarge)
        }
        GlassButton(onClick = onRequestAgain, modifier = Modifier.fillMaxWidth()) {
            Text("Allow Camera", color = Color.White, style = MaterialTheme.typography.labelLarge)
        }
        Text(
            "Open App Settings",
            color = NutriTeal,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.clickable(onClick = onOpenSettings).padding(8.dp)
        )
    }
}

@Composable
private fun ManualFoodPickerPane(
    hazeState: HazeState?,
    onPick: (DraftFoodItem) -> Unit
) {
    val colors = LocalNutriColors.current
    var query by remember { mutableStateOf("") }
    val results = remember(query) { CommonFoodsDatabase.search(query) }

    var customName by remember { mutableStateOf("") }
    var customGrams by remember { mutableStateOf("100") }
    var customKcal by remember { mutableStateOf("150") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 68.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search Indian & international foods…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = NutriEmerald,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Quick custom entry card
        item {
            GlassCard(
                hazeState = hazeState,
                tintColor = Color.White.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Custom Quick Add", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text("Food name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = customGrams,
                            onValueChange = { customGrams = it.filter(Char::isDigit) },
                            label = { Text("Grams") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = customKcal,
                            onValueChange = { customKcal = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("kcal/100g") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    GlassButton(
                        onClick = {
                            if (customName.isNotBlank()) {
                                onPick(
                                    DraftFoodItem(
                                        localId = UUID.randomUUID().toString(),
                                        name = customName.trim(),
                                        baseGrams = customGrams.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 100.0,
                                        kcalPer100g = customKcal.toDoubleOrNull() ?: 0.0,
                                        proteinPer100g = 0.0,
                                        carbsPer100g = 0.0,
                                        fatPer100g = 0.0,
                                        fiberPer100g = 0.0,
                                        confidence = 1.0,
                                        notes = "Custom manual entry"
                                    )
                                )
                            }
                        },
                        tintColor = NutriEmerald.copy(alpha = 0.8f),
                        contentPadding = PaddingValues(vertical = 10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Configure & Add", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        items(results, key = { it.name }) { food: CommonFood ->
            val servingKcal = (food.kcalPer100g * food.defaultServingG / 100.0).roundToInt()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable {
                        onPick(
                            DraftFoodItem(
                                localId = UUID.randomUUID().toString(),
                                name = food.name,
                                baseGrams = food.defaultServingG,
                                kcalPer100g = food.kcalPer100g,
                                proteinPer100g = food.proteinPer100g,
                                carbsPer100g = food.carbsPer100g,
                                fatPer100g = food.fatPer100g,
                                fiberPer100g = food.fiberPer100g,
                                confidence = 1.0,
                                notes = "${food.category} • standard reference"
                            )
                        )
                    }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(food.name, style = MaterialTheme.typography.bodyLarge, color = Color.White, fontWeight = FontWeight.Medium)
                    Text(
                        "${food.defaultServingG.roundToInt()}g • P ${food.proteinPer100g.roundToInt()}g  C ${food.carbsPer100g.roundToInt()}g  F ${food.fatPer100g.roundToInt()}g per 100g",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("$servingKcal kcal", style = MaterialTheme.typography.labelLarge, color = NutriEmerald)
                    Icon(Icons.Rounded.Add, contentDescription = "Add", tint = NutriEmerald)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
