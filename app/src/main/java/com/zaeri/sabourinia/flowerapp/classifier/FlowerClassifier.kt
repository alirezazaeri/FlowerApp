package com.zaeri.sabourinia.flowerapp.classifier

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import java.io.Closeable

data class ModelInfo(
    val inputWidth: Int,
    val inputHeight: Int,
    val classCount: Int
)

data class ClassificationResult(
    val label: String,
    val confidence: Float,
    val inferenceLatencyNanos: Long
)

interface FlowerClassifier : Closeable {
    val modelInfo: ModelInfo
    fun classify(bitmap: Bitmap): ClassificationResult
}

class TensorFlowFlowerClassifier(context: Context) : FlowerClassifier {
    private val lock = Any()
    private val interpreter: Interpreter
    private val labels: List<String>
    private var closed = false

    override val modelInfo: ModelInfo

    init {
        val appContext = context.applicationContext
        labels = appContext.assets.open(LABELS_FILE).bufferedReader().useLines { lines ->
            lines.map(String::trim).filter(String::isNotEmpty).toList()
        }

        require(labels.size == EXPECTED_CLASS_COUNT) {
            "Expected $EXPECTED_CLASS_COUNT labels, found ${labels.size}."
        }

        val modelBuffer = FileUtil.loadMappedFile(appContext, MODEL_FILE)
        interpreter = Interpreter(modelBuffer)

        try {
            modelInfo = validateModel(interpreter, labels.size)
        } catch (error: Throwable) {
            interpreter.close()
            throw error
        }
    }

    override fun classify(bitmap: Bitmap): ClassificationResult = synchronized(lock) {
        check(!closed) { "Classifier has already been closed." }

        val inputBuffer = ImagePreprocessor.prepare(bitmap)
        inputBuffer.rewind()
        val output = Array(1) { FloatArray(labels.size) }

        val startNanos = System.nanoTime()
        interpreter.run(inputBuffer, output)
        val latencyNanos = System.nanoTime() - startNanos

        val scores = output[0]
        val bestIndex = PredictionSelector.bestIndex(scores, labels.size)

        check(bestIndex in labels.indices) {
            "Prediction index $bestIndex does not map to a label."
        }

        ClassificationResult(
            label = labels[bestIndex],
            confidence = scores[bestIndex],
            inferenceLatencyNanos = latencyNanos
        )
    }

    override fun close() = synchronized(lock) {
        if (!closed) {
            closed = true
            interpreter.close()
        }
    }

    private fun validateModel(interpreter: Interpreter, labelCount: Int): ModelInfo {
        require(interpreter.inputTensorCount == 1) {
            "Expected one input tensor, found ${interpreter.inputTensorCount}."
        }
        require(interpreter.outputTensorCount == 1) {
            "Expected one output tensor, found ${interpreter.outputTensorCount}."
        }

        val input = interpreter.getInputTensor(0)
        val output = interpreter.getOutputTensor(0)

        require(input.shape().contentEquals(EXPECTED_INPUT_SHAPE)) {
            "Unexpected input tensor shape: ${input.shape().contentToString()}."
        }
        require(input.dataType() == DataType.FLOAT32) {
            "Expected FLOAT32 input, found ${input.dataType()}."
        }
        require(output.shape().contentEquals(intArrayOf(1, EXPECTED_CLASS_COUNT))) {
            "Unexpected output tensor shape: ${output.shape().contentToString()}."
        }
        require(output.dataType() == DataType.FLOAT32) {
            "Expected FLOAT32 output, found ${output.dataType()}."
        }
        require(output.shape()[1] == labelCount) {
            "Output width ${output.shape()[1]} does not match $labelCount labels."
        }

        return ModelInfo(
            inputWidth = EXPECTED_INPUT_SHAPE[2],
            inputHeight = EXPECTED_INPUT_SHAPE[1],
            classCount = labelCount
        )
    }

    companion object {
        const val MODEL_FILE = "mobilenetv2_optimized.tflite"
        const val LABELS_FILE = "labels.txt"
        const val EXPECTED_CLASS_COUNT = 102
        val EXPECTED_INPUT_SHAPE = intArrayOf(1, 224, 224, 3)
    }
}
