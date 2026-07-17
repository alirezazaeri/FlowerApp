package com.zaeri.sabourinia.flowerapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.tensorflow.lite.schema.BuiltinOperator
import org.tensorflow.lite.schema.Model
import org.tensorflow.lite.schema.TensorType
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class ModelContractTest {
    private val assets = File("src/main/assets")

    @Test
    fun labelsContainExactly102NonEmptyEntries() {
        assertEquals(102, labels().size)
    }

    @Test
    fun inputTensorMatchesExpectedContract() {
        val model = model()
        val graph = model.subgraphs(0)
        val input = graph.tensors(graph.inputs(0))

        assertEquals(1, graph.inputsLength())
        assertEquals(TensorType.FLOAT32, input.type())
        assertTrue(tensorShape(input).contentEquals(intArrayOf(1, 224, 224, 3)))
    }

    @Test
    fun outputTensorMatchesExpectedContract() {
        val model = model()
        val graph = model.subgraphs(0)
        val output = graph.tensors(graph.outputs(0))

        assertEquals(1, graph.outputsLength())
        assertEquals(TensorType.FLOAT32, output.type())
        assertTrue(tensorShape(output).contentEquals(intArrayOf(1, 102)))
    }

    @Test
    fun labelCountMatchesOutputWidth() {
        val graph = model().subgraphs(0)
        val output = graph.tensors(graph.outputs(0))

        assertEquals(labels().size, output.shape(1))
    }

    @Test
    fun modelOutputAlreadyUsesSoftmax() {
        val model = model()
        val graph = model.subgraphs(0)
        val finalOperator = graph.operators(graph.operatorsLength() - 1)
        val operatorCode = model.operatorCodes(finalOperator.opcodeIndex().toInt())

        assertEquals(BuiltinOperator.SOFTMAX, operatorCode.builtinCode())
    }

    private fun labels(): List<String> = File(assets, "labels.txt")
        .readLines()
        .map(String::trim)
        .filter(String::isNotEmpty)

    private fun model(): Model {
        val bytes = File(assets, "mobilenetv2_optimized.tflite").readBytes()
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        assertTrue(Model.ModelBufferHasIdentifier(buffer))
        return Model.getRootAsModel(buffer)
    }

    private fun tensorShape(tensor: org.tensorflow.lite.schema.Tensor): IntArray {
        return IntArray(tensor.shapeLength()) { index -> tensor.shape(index) }
    }
}
