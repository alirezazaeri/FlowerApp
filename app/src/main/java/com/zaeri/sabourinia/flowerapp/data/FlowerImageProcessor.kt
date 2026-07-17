package com.zaeri.sabourinia.flowerapp.data

import android.content.Context
import android.graphics.Bitmap
import androidx.core.net.toUri
import com.zaeri.sabourinia.flowerapp.classifier.FlowerClassifier
import com.zaeri.sabourinia.flowerapp.classifier.ModelInfo
import com.zaeri.sabourinia.flowerapp.classifier.TensorFlowFlowerClassifier
import com.zaeri.sabourinia.flowerapp.utils.SafeBitmapDecoder
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.Closeable

data class ProcessedFlower(
    val preview: Bitmap?,
    val label: String,
    val confidence: Float,
    val inferenceLatencyNanos: Long
)

interface ImageProcessor : Closeable {
    suspend fun validateModel(): ModelInfo
    suspend fun process(source: String): ProcessedFlower
}

class FlowerImageProcessor(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val inferenceDispatcher: CoroutineDispatcher = Dispatchers.Default
) : ImageProcessor {
    private val appContext = context.applicationContext
    private val decoder = SafeBitmapDecoder(appContext)
    private val interpreterMutex = Mutex()
    private val classifierDelegate = lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        TensorFlowFlowerClassifier(appContext)
    }
    private val classifier: FlowerClassifier by classifierDelegate

    override suspend fun validateModel(): ModelInfo = withContext(inferenceDispatcher) {
        interpreterMutex.withLock { classifier.modelInfo }
    }

    override suspend fun process(source: String): ProcessedFlower {
        val bitmap = withContext(ioDispatcher) {
            decoder.decode(source.toUri())
        }

        return try {
            val result = withContext(inferenceDispatcher) {
                interpreterMutex.withLock { classifier.classify(bitmap) }
            }
            ProcessedFlower(
                preview = bitmap,
                label = result.label,
                confidence = result.confidence,
                inferenceLatencyNanos = result.inferenceLatencyNanos
            )
        } catch (error: Throwable) {
            bitmap.recycle()
            throw error
        }
    }

    override fun close() {
        if (classifierDelegate.isInitialized()) {
            classifier.close()
        }
    }
}
