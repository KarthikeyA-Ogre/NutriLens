package com.example.nutrilens.ui.screens.scan

import android.hardware.camera2.CameraCharacteristics
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.CameraSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import kotlin.math.roundToInt

enum class LensKind(val defaultLabel: String) {
    ULTRA_WIDE("0.5×"),
    MAIN("1×"),
    TELEPHOTO("2×"),
    FRONT("Front")
}

data class CameraLensOption(
    val id: String,
    val label: String,
    val kind: LensKind,
    val selector: CameraSelector,
    val isFront: Boolean
)

/**
 * Discovers real camera lenses exposed by the device via CameraX ProcessCameraProvider
 * + Camera2 interop (wide/main, ultra-wide, telephoto if available, and front).
 * Never hardcodes resolutions or assumes multiple lenses exist.
 */
@OptIn(ExperimentalCamera2Interop::class)
fun discoverCameraLenses(provider: ProcessCameraProvider): List<CameraLensOption> {
    val found = mutableListOf<CameraLensOption>()
    val seenKinds = mutableSetOf<LensKind>()

    val backMain = mutableListOf<CameraLensOption>()
    val backOthers = mutableListOf<CameraLensOption>()
    val fronts = mutableListOf<CameraLensOption>()

    val allInfos = provider.availableCameraInfos
    for (info in allInfos) {
        val c2 = runCatching { Camera2CameraInfo.from(info) }.getOrNull() ?: continue
        val facing = c2.getCameraCharacteristic(CameraCharacteristics.LENS_FACING) ?: continue
        val cameraId = c2.cameraId
        val isFront = facing == CameraCharacteristics.LENS_FACING_FRONT

        // Try classifying physical lenses nested inside logical multi-cameras first
        val physicals = runCatching { info.physicalCameraInfos }.getOrDefault(emptySet())
        val candidates = if (physicals.isNotEmpty() && !isFront) {
            physicals.mapNotNull { phys ->
                val pc2 = runCatching { Camera2CameraInfo.from(phys) }.getOrNull() ?: return@mapNotNull null
                Triple(pc2.cameraId, pc2, false)
            }
        } else {
            listOf(Triple(cameraId, c2, isFront))
        }

        for ((id, meta, front) in candidates) {
            val focalLengths = meta.getCameraCharacteristic(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
            val sensorSize = meta.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)
            val focal = focalLengths?.firstOrNull()
            val equivMm = if (focal != null && sensorSize != null && sensorSize.width > 0f) {
                focal * (36f / sensorSize.width)
            } else {
                null
            }

            val kind = classifyLens(isFront = front, equivFocalMm = equivMm)
            if (kind in seenKinds) continue

            val label = formatLensLabel(kind, equivMm)
            val selector = CameraSelector.Builder()
                .addCameraFilter { infos ->
                    val matched = infos.filter { candidate ->
                        runCatching { Camera2CameraInfo.from(candidate).cameraId == id }.getOrDefault(false)
                    }
                    matched.ifEmpty {
                        infos.filter { candidate ->
                            val cFacing = runCatching {
                                Camera2CameraInfo.from(candidate).getCameraCharacteristic(CameraCharacteristics.LENS_FACING)
                            }.getOrNull()
                            cFacing == facing
                        }
                    }
                }
                .build()

            val option = CameraLensOption(
                id = id,
                label = label,
                kind = kind,
                selector = selector,
                isFront = front
            )
            seenKinds.add(kind)
            when (kind) {
                LensKind.MAIN -> backMain.add(option)
                LensKind.FRONT -> fronts.add(option)
                else -> backOthers.add(option)
            }
        }
    }

    // Order cleanly: Ultra-wide -> Main (1x) -> Telephoto -> Front
    found.addAll(backOthers.filter { it.kind == LensKind.ULTRA_WIDE })
    found.addAll(backMain)
    found.addAll(backOthers.filter { it.kind == LensKind.TELEPHOTO })
    found.addAll(fronts)

    // Safe fallback if Camera2 interop returned nothing on an unusual emulator
    if (found.isEmpty()) {
        if (runCatching { provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) }.getOrDefault(false)) {
            found.add(
                CameraLensOption(
                    id = "default_back",
                    label = "1×",
                    kind = LensKind.MAIN,
                    selector = CameraSelector.DEFAULT_BACK_CAMERA,
                    isFront = false
                )
            )
        }
        if (runCatching { provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) }.getOrDefault(false)) {
            found.add(
                CameraLensOption(
                    id = "default_front",
                    label = "Front",
                    kind = LensKind.FRONT,
                    selector = CameraSelector.DEFAULT_FRONT_CAMERA,
                    isFront = true
                )
            )
        }
    }
    return found
}

internal fun classifyLens(isFront: Boolean, equivFocalMm: Float?): LensKind {
    if (isFront) return LensKind.FRONT
    if (equivFocalMm == null) return LensKind.MAIN
    return when {
        equivFocalMm < 21f -> LensKind.ULTRA_WIDE
        equivFocalMm >= 45f -> LensKind.TELEPHOTO
        else -> LensKind.MAIN
    }
}

internal fun formatLensLabel(kind: LensKind, equivFocalMm: Float?): String = when (kind) {
    LensKind.ULTRA_WIDE -> {
        if (equivFocalMm != null && equivFocalMm in 13f..18f) "0.6×" else "0.5×"
    }
    LensKind.MAIN -> "1×"
    LensKind.TELEPHOTO -> {
        if (equivFocalMm != null && equivFocalMm >= 45f) {
            val zoom = (equivFocalMm / 24f).roundToInt().coerceIn(2, 10)
            "${zoom}×"
        } else {
            "2×"
        }
    }
    LensKind.FRONT -> "Front"
}
