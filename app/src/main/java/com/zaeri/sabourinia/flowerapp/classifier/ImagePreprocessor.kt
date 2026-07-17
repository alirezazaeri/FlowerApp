package com.zaeri.sabourinia.flowerapp.classifier

import android.graphics.Bitmap
import androidx.core.graphics.scale
import java.nio.ByteBuffer
import java.nio.ByteOrder

object ImagePreprocessor {
    const val INPUT_WIDTH = 224
    const val INPUT_HEIGHT = 224
    const val CHANNEL_COUNT = 3
    const val FLOAT_BYTES = 4
    const val BUFFER_CAPACITY = INPUT_WIDTH * INPUT_HEIGHT * CHANNEL_COUNT * FLOAT_BYTES

    fun prepare(bitmap: Bitmap): ByteBuffer {
        val resized = bitmap.scale(INPUT_WIDTH, INPUT_HEIGHT, true)
        return try {
            val pixels = IntArray(INPUT_WIDTH * INPUT_HEIGHT)
            resized.getPixels(pixels, 0, INPUT_WIDTH, 0, 0, INPUT_WIDTH, INPUT_HEIGHT)
            rgbPixelsToBuffer(pixels)
        } finally {
            if (resized !== bitmap) {
                resized.recycle()
            }
        }
    }

    fun rgbPixelsToBuffer(pixels: IntArray): ByteBuffer {
        require(pixels.size == INPUT_WIDTH * INPUT_HEIGHT) {
            "Expected ${INPUT_WIDTH * INPUT_HEIGHT} pixels, found ${pixels.size}."
        }

        return ByteBuffer.allocateDirect(BUFFER_CAPACITY)
            .order(ByteOrder.nativeOrder())
            .apply {
                pixels.forEach { pixel ->
                    putFloat(normalizeChannel(pixel shr 16 and 0xFF))
                    putFloat(normalizeChannel(pixel shr 8 and 0xFF))
                    putFloat(normalizeChannel(pixel and 0xFF))
                }
                rewind()
            }
    }

    fun normalizeChannel(channel: Int): Float {
        require(channel in 0..255) { "RGB channel must be between 0 and 255." }
        return channel / 255.0f
    }
}
