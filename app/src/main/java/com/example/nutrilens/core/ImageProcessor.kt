package com.example.nutrilens.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
    val savedFilePath: String
)

object ImageProcessor {

    suspend fun processUri(context: Context, uri: Uri): Result<ProcessedImage> =
        withContext(Dispatchers.IO) {
            runCatching {
                val inputBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("Unable to open image stream")
                processBytes(context, inputBytes)
            }
        }

    suspend fun processFile(context: Context, file: File): Result<ProcessedImage> =
        withContext(Dispatchers.IO) {
            runCatching {
                val inputBytes = file.readBytes()
                processBytes(context, inputBytes)
            }
        }

    private fun processBytes(context: Context, rawBytes: ByteArray): ProcessedImage {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)

        val sampleSize = calculateInSampleSize(
            bounds.outWidth,
            bounds.outHeight,
            Constants.IMAGE_MAX_DIMENSION_PX
        )
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
            ?: error("Unable to decode image bitmap")

        val orientation = runCatching {
            ExifInterface(rawBytes.inputStream()).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val rotated = rotateIfNeeded(decoded, orientation)
        val scaled = scaleDown(rotated, Constants.IMAGE_MAX_DIMENSION_PX)

        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, Constants.IMAGE_JPEG_QUALITY, baos)
        val jpegBytes = baos.toByteArray()

        val photosDir = File(context.filesDir, "meal_photos").apply { mkdirs() }
        val photoFile = File(photosDir, "meal_${System.currentTimeMillis()}.jpg")
        FileOutputStream(photoFile).use { it.write(jpegBytes) }

        if (rotated !== decoded && !decoded.isRecycled) decoded.recycle()
        if (scaled !== rotated && !rotated.isRecycled) rotated.recycle()
        if (!scaled.isRecycled) scaled.recycle()

        return ProcessedImage(jpegBytes = jpegBytes, savedFilePath = photoFile.absolutePath)
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var sample = 1
        val largest = max(width, height)
        while (largest / (sample * 2) >= maxDim) {
            sample *= 2
        }
        return sample
    }

    private fun scaleDown(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val targetW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun rotateIfNeeded(bitmap: Bitmap, orientation: Int): Bitmap {
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
