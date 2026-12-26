package com.example.nutrilens.ui.screens.scan

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.view.ScaleGestureDetector
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraState
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GridOff
import androidx.compose.material.icons.rounded.GridOn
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import com.example.nutrilens.data.local.CommonFood
import com.example.nutrilens.data.local.CommonFoodsDatabase
import com.example.nutrilens.domain.DraftFoodItem
import com.example.nutrilens.domain.MealType
import com.example.nutrilens.domain.ScanError
import com.example.nutrilens.ui.components.GlassButton
import com.example.nutrilens.ui.components.GlassCard
import com.example.nutrilens.ui.theme.LocalNutriColors
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.roundToInt

enum class ScanMode(val label: String) {
    FOOD("Food"),
    BARCODE("Barcode"),
    MANUAL("Manual")
}

private enum class FlashOption(val label: String, val captureMode: Int) {
    OFF("Off", ImageCapture.FLASH_MODE_OFF),
    AUTO("Auto", ImageCapture.FLASH_MODE_AUTO),
    ON("On", ImageCapture.FLASH_MODE_ON);

    fun next(): FlashOption = when (this) {
        OFF -> AUTO
        AUTO -> ON
        ON -> OFF
    }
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
    onCameraError: (String, String) -> Unit = { _, _ -> },
    onAnalyzeImageFile: (File) -> Unit,
    onAnalyzeImageUri: (Uri) -> Unit,
    onBarcodeDetected: (String) -> Unit,
    onSelectManualFood: (DraftFoodItem) -> Unit,
    onEstimateManualFood: (String, Double) -> Unit = { _, _ -> },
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
    var flashOption by remember { mutableStateOf(FlashOption.OFF) }
    var showGrid by remember { mutableStateOf(false) }
    var availableLenses by remember { mutableStateOf<List<CameraLensOption>>(emptyList()) }
    var selectedLens by remember { mutableStateOf<CameraLensOption?>(null) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var showZoomPill by remember { mutableStateOf(false) }
    var focusPoint by remember { mutableStateOf<Offset?>(null) }
    var cameraHasFlash by remember { mutableStateOf(false) }
    var cameraBindNonce by remember { mutableIntStateOf(0) }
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
            onCameraError(
                "Camera App Unavailable",
                "Could not open your phone's camera app. Try picking a photo from Gallery instead."
            )
        }
    }

    LaunchedEffect(mode) {
        if ((mode == ScanMode.FOOD || mode == ScanMode.BARCODE) && !hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Auto-hide focus reticle & zoom indicator after brief feedback
    LaunchedEffect(focusPoint) {
        if (focusPoint != null) {
            delay(900)
            focusPoint = null
        }
    }
    LaunchedEffect(zoomRatio) {
        if (showZoomPill) {
            delay(1100)
            showZoomPill = false
        }
    }

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraRef by remember { mutableStateOf<Camera?>(null) }

    // Keep ImageCapture flash mode and barcode torch in sync with user selection.
    // Flash defaults to OFF so tap-to-focus metering never fires the flashlight unexpectedly.
    LaunchedEffect(flashOption, imageCapture, mode, cameraRef, cameraHasFlash) {
        imageCapture?.flashMode = flashOption.captureMode
        if (cameraHasFlash) {
            val enableTorch = mode == ScanMode.BARCODE && flashOption == FlashOption.ON
            cameraRef?.cameraControl?.enableTorch(enableTorch)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF06090F))) {
        when {
            mode == ScanMode.MANUAL -> {
                ManualFoodPickerPane(
                    hazeState = hazeState,
                    onPick = onSelectManualFood,
                    onEstimate = onEstimateManualFood
                )
            }
            !hasCameraPermission -> {
                CameraPermissionDeniedPane(
                    onOpenGallery = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onOpenCameraApp = { launchSystemCamera() },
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
                        selectedLens = selectedLens,
                        bindNonce = cameraBindNonce,
                        isAnalyzing = isAnalyzing,
                        onLensesDiscovered = { lenses ->
                            availableLenses = lenses
                            if (selectedLens == null || lenses.none { it.id == selectedLens?.id }) {
                                selectedLens = lenses.firstOrNull { it.kind == LensKind.MAIN }
                                    ?: lenses.firstOrNull()
                            }
                        },
                        onImageCaptureReady = { cap ->
                            cap.flashMode = flashOption.captureMode
                            imageCapture = cap
                        },
                        onCameraReady = { cam ->
                            cameraRef = cam
                            cameraHasFlash = cam.cameraInfo.hasFlashUnit()
                        },
                        onFocusTap = { offset -> focusPoint = offset },
                        onZoomChanged = { ratio ->
                            zoomRatio = ratio
                            showZoomPill = true
                        },
                        onCameraError = onCameraError,
                        onBarcodeDetected = { code ->
                            if (!isAnalyzing && draftItems == null && error == null) {
                                onBarcodeDetected(code)
                            }
                        }
                    )
                }

                if (showGrid && !isAnalyzing) {
                    GridOverlay()
                }
                focusPoint?.let { pt ->
                    FocusReticle(center = pt)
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(42.dp)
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
                                .padding(horizontal = 13.dp, vertical = 7.dp)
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

                if (mode != ScanMode.MANUAL && hasCameraPermission && cameraHasFlash) {
                    IconButton(
                        onClick = { flashOption = flashOption.next() },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.48f))
                    ) {
                        Icon(
                            when (flashOption) {
                                FlashOption.OFF -> Icons.Rounded.FlashOff
                                FlashOption.AUTO -> Icons.Rounded.FlashAuto
                                FlashOption.ON -> Icons.Rounded.FlashOn
                            },
                            contentDescription = "Flash: ${flashOption.label}",
                            tint = if (flashOption == FlashOption.OFF) Color.White.copy(alpha = 0.65f) else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(42.dp))
                }
            }

            // Grid toggle stacked cleanly below Flash so top-row buttons never overlap
            if (mode != ScanMode.MANUAL && hasCameraPermission && !isAnalyzing) {
                IconButton(
                    onClick = { showGrid = !showGrid },
                    modifier = Modifier
                        .align(Alignment.End)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.48f))
                ) {
                    Icon(
                        if (showGrid) Icons.Rounded.GridOn else Icons.Rounded.GridOff,
                        contentDescription = "Toggle grid",
                        tint = if (showGrid) Color.White else Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            // Live zoom ratio readout pill when pinching
            AnimatedVisibility(
                visible = showZoomPill && mode != ScanMode.MANUAL && !isAnalyzing,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f×", zoomRatio),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Bottom camera controls (lens switcher + Gallery | Shutter | Phone Camera App)
        if (mode != ScanMode.MANUAL && hasCameraPermission) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Show lens switcher ONLY when device actually exposes 2+ lenses
                if (availableLenses.size > 1 && !isAnalyzing) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.52f))
                            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        availableLenses.forEach { lens ->
                            val isSelected = selectedLens?.id == lens.id
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.White else Color.Transparent)
                                    .clickable {
                                        selectedLens = lens
                                        zoomRatio = 1f
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = lens.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) Color(0xFF09090B) else Color.White,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                                    val capture = imageCapture
                                    if (capture == null) {
                                        onCameraError(
                                            "Camera Not Ready",
                                            "Please wait a moment for the camera to finish starting, or open your phone camera app."
                                        )
                                        return@clickable
                                    }
                                    val tmpFile = runCatching {
                                        File.createTempFile("capture_", ".jpg", context.cacheDir)
                                    }.getOrElse {
                                        onCameraError(
                                            "Storage Error",
                                            "Could not create a temporary file for the photo. Check available device storage."
                                        )
                                        return@clickable
                                    }
                                    val opts = ImageCapture.OutputFileOptions.Builder(tmpFile).build()
                                    capture.flashMode = flashOption.captureMode
                                    capture.takePicture(
                                        opts,
                                        ContextCompat.getMainExecutor(context),
                                        object : ImageCapture.OnImageSavedCallback {
                                            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                                onAnalyzeImageFile(tmpFile)
                                            }

                                            override fun onError(exception: ImageCaptureException) {
                                                tmpFile.delete()
                                                val msg = when (exception.imageCaptureError) {
                                                    ImageCapture.ERROR_CAMERA_CLOSED -> "The camera was closed or is in use by another app."
                                                    ImageCapture.ERROR_FILE_IO -> "Could not save the captured photo. Check available storage."
                                                    else -> "Capture failed. Hold steady and try again, or use your phone camera app."
                                                }
                                                onCameraError("Capture Failed", msg)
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
                                .background(Color.White.copy(alpha = 0.2f))
                                .border(2.dp, Color.White, CircleShape),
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
                            contentDescription = "Open phone camera app",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        if (isAnalyzing) {
            AnalyzingLiquidOverlay(
                isBarcode = mode == ScanMode.BARCODE,
                isManual = mode == ScanMode.MANUAL
            )
        }

        // Busy / quota popup suggesting user's own free Gemini API key,
        // or monochrome error card for camera / OOM / barcode / offline errors.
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
                    icon = { Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = Color.White) },
                    title = { Text(popupTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(popupBody, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD4D4D8))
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
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (scanError is ScanError.CameraError) {
                                    GlassButton(
                                        onClick = {
                                            onDismissError()
                                            cameraBindNonce++
                                        },
                                        contentPadding = PaddingValues(vertical = 10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Retry", color = Color.White, style = MaterialTheme.typography.labelLarge)
                                    }
                                    GlassButton(
                                        onClick = {
                                            onDismissError()
                                            launchSystemCamera()
                                        },
                                        contentPadding = PaddingValues(vertical = 10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Camera App", color = Color.White, style = MaterialTheme.typography.labelLarge)
                                    }
                                } else {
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
private fun AnalyzingLiquidOverlay(isBarcode: Boolean, isManual: Boolean = false) {
    val stages = remember(isBarcode, isManual) {
        when {
            isBarcode -> listOf("Scanning barcode…", "Looking up product…")
            isManual -> listOf("Looking up food…", "Calculating macros…")
            else -> listOf("Examining plate…", "Identifying dishes…", "Estimating portions…", "Calculating macros…")
        }
    }
    var stageIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(stages) {
        while (true) {
            delay(1700)
            stageIndex = (stageIndex + 1) % stages.size
        }
    }

    val pulse = rememberInfiniteTransition(label = "analyzing_pulse")
    val ringScale by pulse.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(animation = tween(1200, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "ring_scale"
    )
    val ringAlpha by pulse.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(animation = tween(1200, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "ring_alpha"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xD909090B))
                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(28.dp))
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = ringAlpha),
                            radius = size.minDimension * 0.42f * ringScale,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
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
    selectedLens: CameraLensOption?,
    bindNonce: Int,
    isAnalyzing: Boolean,
    onLensesDiscovered: (List<CameraLensOption>) -> Unit,
    onImageCaptureReady: (ImageCapture) -> Unit,
    onCameraReady: (Camera) -> Unit,
    onFocusTap: (Offset) -> Unit,
    onZoomChanged: (Float) -> Unit,
    onCameraError: (String, String) -> Unit,
    onBarcodeDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            // TextureView avoids SurfaceView hole-punch rectangular artifacts during transitions
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val scanner = remember { BarcodeScanning.getClient() }
    val busy = remember { AtomicBoolean(false) }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }

    val scaleDetector = remember(context) {
        ScaleGestureDetector(
            context,
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    val cam = activeCamera ?: return false
                    val state = cam.cameraInfo.zoomState.value ?: return false
                    val next = (state.zoomRatio * detector.scaleFactor)
                        .coerceIn(state.minZoomRatio, state.maxZoomRatio)
                    cam.cameraControl.setZoomRatio(next)
                    onZoomChanged(next)
                    return true
                }
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            scanner.close()
            analysisExecutor.shutdown()
        }
    }

    LaunchedEffect(mode, selectedLens?.id, bindNonce, lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            val provider = runCatching { providerFuture.get() }.getOrElse {
                onCameraError(
                    "Camera Unavailable",
                    "Could not start the camera service. Please close other camera apps and retry."
                )
                return@addListener
            }

            val lenses = discoverCameraLenses(provider)
            onLensesDiscovered(lenses)
            val chosen = selectedLens ?: lenses.firstOrNull { it.kind == LensKind.MAIN } ?: lenses.firstOrNull()
            if (chosen == null) {
                onCameraError(
                    "No Camera Found",
                    "This device didn't report a usable camera. You can still upload from Gallery or add food manually."
                )
                return@addListener
            }

            // Let CameraX pick the best available resolution supported by this device (no hardcoded MP/size).
            val previewSelector = ResolutionSelector.Builder()
                .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                .build()
            val captureSelector = ResolutionSelector.Builder()
                .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                .setResolutionStrategy(ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY)
                .build()

            val preview = Preview.Builder()
                .setResolutionSelector(previewSelector)
                .build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                .setResolutionSelector(captureSelector)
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
                                        if (code != null) onBarcodeDetected(code)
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

            val camera = runCatching {
                provider.unbindAll()
                if (analysis != null) {
                    provider.bindToLifecycle(lifecycleOwner, chosen.selector, preview, capture, analysis)
                } else {
                    provider.bindToLifecycle(lifecycleOwner, chosen.selector, preview, capture)
                }
            }.getOrElse {
                onCameraError(
                    "Camera Busy",
                    "The camera could not be opened — another app may be using it. Close it and tap Retry."
                )
                return@addListener
            }

            activeCamera = camera
            onCameraReady(camera)

            camera.cameraInfo.cameraState.observe(lifecycleOwner) { state ->
                state.error?.let { err ->
                    val (title, msg) = when (err.code) {
                        CameraState.ERROR_CAMERA_IN_USE -> "Camera In Use" to "Another app is currently using the camera. Close it and tap Retry."
                        CameraState.ERROR_MAX_CAMERAS_IN_USE -> "Camera Busy" to "Too many cameras are active right now. Close other apps and try again."
                        CameraState.ERROR_CAMERA_DISABLED -> "Camera Disabled" to "Camera access is disabled by a device policy or switch."
                        CameraState.ERROR_DO_NOT_DISTURB_MODE_ENABLED -> "Camera Blocked" to "Do Not Disturb mode blocked camera access. Turn it off or use Gallery."
                        CameraState.ERROR_STREAM_CONFIG -> "Camera Error" to "Could not configure this lens. Try switching lenses or using your phone camera app."
                        else -> "Camera Error" to "Something went wrong with the camera. Tap Retry or open your phone camera app."
                    }
                    onCameraError(title, msg)
                }
            }
        }, ContextCompat.getMainExecutor(context))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(activeCamera) {
                detectTapGestures { offset ->
                    val cam = activeCamera ?: return@detectTapGestures
                    val point = previewView.meteringPointFactory.createPoint(offset.x, offset.y)
                    val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF)
                        .setAutoCancelDuration(3, TimeUnit.SECONDS)
                        .build()
                    cam.cameraControl.startFocusAndMetering(action)
                    onFocusTap(offset)
                }
            }
    ) {
        AndroidView(
            factory = {
                previewView.apply {
                    setOnTouchListener { _, event ->
                        scaleDetector.onTouchEvent(event)
                        false
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun GridOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val c = Color.White.copy(alpha = 0.28f)
        val w = 0.8.dp.toPx()
        drawLine(c, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), strokeWidth = w)
        drawLine(c, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), strokeWidth = w)
        drawLine(c, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), strokeWidth = w)
        drawLine(c, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), strokeWidth = w)
    }
}

@Composable
private fun FocusReticle(center: Offset) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val r = 28.dp.toPx()
        drawCircle(
            color = Color.White.copy(alpha = 0.9f),
            radius = r,
            center = center,
            style = Stroke(width = 1.6.dp.toPx())
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.6f),
            radius = 3.dp.toPx(),
            center = center
        )
    }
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
        label = "scan_y"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val frameSize = size.minDimension * if (mode == ScanMode.BARCODE) 0.72f else 0.78f
        val left = (size.width - frameSize) / 2f
        val top = (size.height - frameSize) / 2f
        val right = left + frameSize
        val bottom = top + frameSize
        val corner = 34.dp.toPx()
        val stroke = 3.5.dp.toPx()
        val bracketColor = Color.White.copy(alpha = 0.92f)

        drawLine(bracketColor, Offset(left, top + corner), Offset(left, top), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(left, top), Offset(left + corner, top), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(right - corner, top), Offset(right, top), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(right, top), Offset(right, top + corner), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(left, bottom - corner), Offset(left, bottom), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(left, bottom), Offset(left + corner, bottom), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(right - corner, bottom), Offset(right, bottom), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(right, bottom), Offset(right, bottom - corner), stroke, StrokeCap.Round)

        if (isAnalyzing || mode == ScanMode.BARCODE) {
            val y = top + frameSize * lineFraction
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.9f), Color.Transparent),
                    startX = left,
                    endX = right
                ),
                start = Offset(left + 8.dp.toPx(), y),
                end = Offset(right - 8.dp.toPx(), y),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun CameraPermissionDeniedPane(
    onOpenGallery: () -> Unit,
    onOpenCameraApp: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestAgain: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF09090B))
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(tintColor = Color(0xCC18181B), modifier = Modifier.fillMaxWidth()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp))
                Text("Camera Access Needed", style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center)
                Text(
                    "Allow camera access to scan meals live, or pick a photo from your Gallery or phone Camera app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD4D4D8),
                    textAlign = TextAlign.Center
                )
                GlassButton(onClick = onOpenGallery, tintColor = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Text("Pick from Gallery", color = Color(0xFF09090B), style = MaterialTheme.typography.labelLarge)
                }
                GlassButton(onClick = onOpenCameraApp, modifier = Modifier.fillMaxWidth()) {
                    Text("Open Phone Camera App", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    GlassButton(onClick = onRequestAgain, modifier = Modifier.weight(1f)) {
                        Text("Allow", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                    GlassButton(onClick = onOpenSettings, modifier = Modifier.weight(1f)) {
                        Text("Settings", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ManualFoodPickerPane(
    hazeState: HazeState?,
    onPick: (DraftFoodItem) -> Unit,
    onEstimate: (String, Double) -> Unit = { _, _ -> }
) {
    val colors = LocalNutriColors.current
    var query by remember { mutableStateOf("") }
    var customName by remember { mutableStateOf("") }
    var customGrams by remember { mutableStateOf("100") }

    val filtered = remember(query) { CommonFoodsDatabase.search(query) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF09090B))
            .statusBarsPadding()
            .padding(top = 74.dp),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.textTertiary) },
                placeholder = { Text("Search Indian & global foods…") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            GlassCard(hazeState = hazeState, tintColor = Color(0x8818181B), modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Estimate Any Food", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        "Enter the food name and grams — we'll calculate calories, protein, carbs, and fat.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA1A1AA)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            label = { Text("Food name") },
                            placeholder = { Text("e.g. Chicken curry") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier.weight(1.4f)
                        )
                        OutlinedTextField(
                            value = customGrams,
                            onValueChange = { customGrams = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Grams") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    GlassButton(
                        onClick = {
                            val grams = customGrams.toDoubleOrNull() ?: 0.0
                            if (customName.isNotBlank() && grams > 0) {
                                onEstimate(customName.trim(), grams)
                            }
                        },
                        tintColor = Color.White,
                        contentPadding = PaddingValues(vertical = 10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF09090B), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Calculate Macros & Add", color = Color(0xFF09090B), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        items(filtered, key = { it.name }) { food: CommonFood ->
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
                    Text("$servingKcal kcal", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Icon(Icons.Rounded.Add, contentDescription = "Add", tint = Color.White)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
