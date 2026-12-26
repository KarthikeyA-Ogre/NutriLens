package com.example.nutrilens

import com.example.nutrilens.core.ImageProcessor
import com.example.nutrilens.core.PhotoQuality
import com.example.nutrilens.ui.screens.scan.LensKind
import com.example.nutrilens.ui.screens.scan.classifyLens
import com.example.nutrilens.ui.screens.scan.formatLensLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageProcessorTest {

    @Test
    fun computeTargetDimensions_12MP_fastMode() {
        val (w, h) = ImageProcessor.computeTargetDimensions(4000, 3000, PhotoQuality.FAST.maxDimensionPx)
        assertEquals(1280, w)
        assertEquals(960, h)
    }

    @Test
    fun computeTargetDimensions_50MP_highDetailMode() {
        val (w, h) = ImageProcessor.computeTargetDimensions(8160, 6120, PhotoQuality.HIGH_DETAIL.maxDimensionPx)
        assertEquals(1920, w)
        assertEquals(1440, h)
    }

    @Test
    fun computeTargetDimensions_200MP_portraitPreservesAspectRatio() {
        val (w, h) = ImageProcessor.computeTargetDimensions(12240, 16320, PhotoQuality.FAST.maxDimensionPx)
        assertEquals(960, w)
        assertEquals(1280, h)
    }

    @Test
    fun computeTargetDimensions_12000x9000_fastAndHighDetail() {
        val fast = ImageProcessor.computeTargetDimensions(12000, 9000, PhotoQuality.FAST.maxDimensionPx)
        assertEquals(1280, fast.first)
        assertEquals(960, fast.second)

        val high = ImageProcessor.computeTargetDimensions(12000, 9000, PhotoQuality.HIGH_DETAIL.maxDimensionPx)
        assertEquals(1920, high.first)
        assertEquals(1440, high.second)
    }

    @Test
    fun computeTargetDimensions_doesNotUpscaleSmallImages() {
        val (w, h) = ImageProcessor.computeTargetDimensions(800, 600, PhotoQuality.HIGH_DETAIL.maxDimensionPx)
        assertEquals(800, w)
        assertEquals(600, h)
    }

    @Test
    fun calculateInSampleSize_avoidsOomOnVeryLargeImages() {
        val sample200 = ImageProcessor.calculateInSampleSize(16320, 12240, 1280)
        assertTrue("Expected power-of-two sample >= 8 for 200MP image, got $sample200", sample200 >= 8)
        assertTrue("Expected sample to be power of 2", (sample200 and (sample200 - 1)) == 0)

        val sample12k = ImageProcessor.calculateInSampleSize(12000, 9000, 1920)
        assertTrue("Expected sample >= 4 for 12000x9000 image, got $sample12k", sample12k >= 4)
    }

    @Test
    fun lensClassification_mapsEquivFocalLengthsCorrectly() {
        assertEquals(LensKind.ULTRA_WIDE, classifyLens(isFront = false, equivFocalMm = 14f))
        assertEquals("0.6×", formatLensLabel(LensKind.ULTRA_WIDE, 14f))

        assertEquals(LensKind.MAIN, classifyLens(isFront = false, equivFocalMm = 24f))
        assertEquals("1×", formatLensLabel(LensKind.MAIN, 24f))

        assertEquals(LensKind.TELEPHOTO, classifyLens(isFront = false, equivFocalMm = 72f))
        assertEquals("3×", formatLensLabel(LensKind.TELEPHOTO, 72f))

        assertEquals(LensKind.FRONT, classifyLens(isFront = true, equivFocalMm = 26f))
        assertEquals("Front", formatLensLabel(LensKind.FRONT, 26f))
    }
}
