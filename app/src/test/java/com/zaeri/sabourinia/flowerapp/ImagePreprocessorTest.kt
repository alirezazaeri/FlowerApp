package com.zaeri.sabourinia.flowerapp

import com.zaeri.sabourinia.flowerapp.classifier.ImagePreprocessor
import com.zaeri.sabourinia.flowerapp.classifier.PredictionSelector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImagePreprocessorTest {
    @Test
    fun preprocessingBufferHasExactCapacityAndStartsAtZero() {
        val pixels = IntArray(ImagePreprocessor.INPUT_WIDTH * ImagePreprocessor.INPUT_HEIGHT)
        val buffer = ImagePreprocessor.rgbPixelsToBuffer(pixels)

        assertEquals(ImagePreprocessor.BUFFER_CAPACITY, buffer.capacity())
        assertEquals(0, buffer.position())
    }

    @Test
    fun normalizationRemainsWithinZeroAndOne() {
        assertEquals(0.0f, ImagePreprocessor.normalizeChannel(0))
        assertEquals(1.0f, ImagePreprocessor.normalizeChannel(255))
        assertTrue(ImagePreprocessor.normalizeChannel(127) in 0.0f..1.0f)
    }

    @Test
    fun topPredictionIndexIsValid() {
        val scores = FloatArray(102) { 0.001f }
        scores[73] = 0.9f

        assertEquals(73, PredictionSelector.bestIndex(scores, 102))
    }
}
