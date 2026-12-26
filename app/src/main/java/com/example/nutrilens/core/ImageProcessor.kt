package com.example.nutrilens.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

data class ProcessedImage(
    val jpegBytes: ByteArray,
    val savedFilePath: String,
    val width: Int,
    val height: Int
)

/**
 * Memory-safe, EXIF-aware image downscale pipeline used by CameraX captures,
 * the system camera app, and gallery uploads.
 *
 * Uses ImageDecoder (API 28+, we are minSdk 33) to decode directly at target size
 * without allocating full 50MP/200MP bitmaps in RAM, with a streaming BitmapFactory
 * fallback and iterative JPEG compression targeting <= 1 MB.
 */
object ImageProcessor {

    suspend fun processUri(
        context: Context,
        uri: Uri,
        quality: PhotoQuality = PhotoQuality.FAST
    ): Result<ProcessedImage> = try {
        val bitmap = withContext(Dispatchers.Default) {
            decodeWithImageDecoder(
                source = ImageDecoder.createSource(context.contentResolver, uri),
                maxDim = quality.maxDimensionPx
            ) ?: decodeUriWithBitmapFactory(context, uri, quality.maxDimensionPx)
        }
        compressAndPersist(context, bitmap, quality.maxDimensionPx)
    } catch (oom: OutOfMemoryError) {
        Result.failure(oom)
    } catch (t: Throwable) {
        Result.failure(t)
    }

    suspend fun processFile(
        context: Context,
        file: File,
        quality: PhotoQuality = PhotoQuality.FAST
    ): Result<ProcessedImage> = try {
        val bitmap = withContext(Dispatchers.Default) {
            decodeWithImageDecoder(
                source = ImageDecoder.createSource(file),
                maxDim = quality.maxDimensionPx
            ) ?: decodeFileWithBitmapFactory(file, quality.maxDimensionPx)
        }
        compressAndPersist(context, bitmap, quality.maxDimensionPx)
    } catch (oom: OutOfMemoryError) {
        Result.failure(oom)
    } catch (t: Throwable) {
        Result.failure(t)
    }

    private suspend fun compressAndPersist(
        context: Context,
        decoded: Bitmap,
        maxDim: Int
    ): Result<ProcessedImage> {
        var scaled: Bitmap? = null
        return try {
            val (jpegBytes, outW, outH) = withContext(Dispatchers.Default) {
                val target = scaleDownIfNeeded(decoded, maxDim)
                scaled = target
                val bytes = compressUnderLimit(
                    bitmap = target,
                    initialQuality = Constants.IMAGE_JPEG_QUALITY,
                    maxBytes = Constants.IMAGE_MAX_UPLOAD_BYTES
                )
                Triple(bytes, target.width, target.height)
            }

            val savedPath = withContext(Dispatchers.IO) {
                val photosDir = File(context.filesDir, "meal_photos").apply { mkdirs() }
                val photoFile = File(photosDir, "meal_${System.currentTimeMillis()}.jpg")
                FileOutputStream(photoFile).use { it.write(jpegBytes) }
                photoFile.absolutePath
            }

            Result.success(
                ProcessedImage(
                    jpegBytes = jpegBytes,
                    savedFilePath = savedPath,
                    width = outW,
                    height = outH
                )
            )
        } catch (oom: OutOfMemoryError) {
            Result.failure(oom)
        } catch (t: Throwable) {
            Result.failure(t)
        } finally {
            val s = scaled
            if (s != null && s !== decoded && !s.isRecycled) {
                s.recycle()
            }
            if (!decoded.isRecycled) {
                decoded.recycle()
            }
        }
    }

    private fun decodeWithImageDecoder(source: ImageDecoder.Source, maxDim: Int): Bitmap? =
        runCatching {
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.isMutableRequired = false
                val (targetW, targetH) = computeTargetDimensions(
                    srcWidth = info.size.width,
                    srcHeight = info.size.height,
                    maxDim = maxDim
                )
                decoder.setTargetSize(targetW, targetH)
            }
        }.getOrNull()

    private fun decodeUriWithBitmapFactory(
        context: Context,
        uri: Uri,
        maxDim: Int
    ): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: error("Unable to open image stream")

        val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: error("Unable to decode image")

        val orientation = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

        return rotateAndRecycleIfNeeded(raw, orientation)
    }

    private fun decodeFileWithBitmapFactory(file: File, maxDim: Int): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)

        val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val raw = BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
            ?: error("Unable to decode image file")

        val orientation = runCatching {
            ExifInterface(file.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        return rotateAndRecycleIfNeeded(raw, orientation)
    }

    private fun rotateAndRecycleIfNeeded(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> return bitmap
        }
        val transformed = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (transformed !== bitmap && !bitmap.isRecycled) {
            bitmap.recycle()
        }
        return transformed
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val (targetW, targetH) = computeTargetDimensions(bitmap.width, bitmap.height, maxDim)
        if (targetW == bitmap.width && targetH == bitmap.height) return bitmap
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun compressUnderLimit(
        bitmap: Bitmap,
        initialQuality: Int,
        maxBytes: Int
    ): ByteArray {
        val qualities = listOf(initialQuality, 78, 70, 62, 54, 46, 38)
        var best = ByteArray(0)
        for (q in qualities) {
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, q, baos)
            best = baos.toByteArray()
            if (best.size <= maxBytes) return best
        }
        return best
    }

    /**
     * Pure helper: computes downscaled dimensions keeping aspect ratio without upscaling.
     */
    internal fun computeTargetDimensions(
        srcWidth: Int,
        srcHeight: Int,
        maxDim: Int
    ): Pair<Int, Int> {
        if (srcWidth <= 0 || srcHeight <= 0 || maxDim <= 0) {
            return Pair(srcWidth.coerceAtLeast(1), srcHeight.coerceAtLeast(1))
        }
        val largest = max(srcWidth, srcHeight)
        if (largest <= maxDim) return Pair(srcWidth, srcHeight)
        val scale = maxDim.toDouble() / largest.toDouble()
        val targetW = (srcWidth * scale).roundToInt().coerceAtLeast(1)
        val targetH = (srcHeight * scale).roundToInt().coerceAtLeast(1)
        return Pair(targetW, targetH)
    }

    /**
     * Pure helper: power-of-2 subsampling factor for BitmapFactory fallback on huge (e.g. 200MP) images.
     */
    internal fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var sample = 1
        val largest = max(width, height)
        if (maxDim <= 0) return 1
        while (largest / (sample * 2) >= maxDim) {
            sample *= 2
        }
        return sample
    }
}
