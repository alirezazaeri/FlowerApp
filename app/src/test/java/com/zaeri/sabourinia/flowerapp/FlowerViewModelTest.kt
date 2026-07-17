package com.zaeri.sabourinia.flowerapp

import com.zaeri.sabourinia.flowerapp.classifier.ModelInfo
import com.zaeri.sabourinia.flowerapp.data.ImageProcessor
import com.zaeri.sabourinia.flowerapp.data.ProcessedFlower
import com.zaeri.sabourinia.flowerapp.ui.state.InferenceState
import com.zaeri.sabourinia.flowerapp.ui.state.ModelStatus
import com.zaeri.sabourinia.flowerapp.viewmodel.FlowerViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FlowerViewModelTest {
    private val testScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @Test
    fun startsIdleAfterModelValidation() {
        val viewModel = viewModel(FakeProcessor())

        assertTrue(viewModel.uiState.value.modelStatus is ModelStatus.Ready)
        assertEquals(InferenceState.Idle, viewModel.uiState.value.inference)
        viewModel.close()
    }

    @Test
    fun transitionsFromIdleToLoadingThenSuccess() = runBlocking {
        val resultGate = CompletableDeferred<ProcessedFlower>()
        val processor = FakeProcessor { resultGate.await() }
        val viewModel = viewModel(processor)

        val job = viewModel.classify("content://test/flower")
        assertEquals(InferenceState.Loading, viewModel.uiState.value.inference)

        resultGate.complete(ProcessedFlower(null, "rose", 0.92f, 2_500_000L))
        job.join()

        val success = viewModel.uiState.value.inference as InferenceState.Success
        assertEquals("rose", success.label)
        assertEquals(2.5, success.inferenceLatencyMillis, 0.001)
        viewModel.close()
    }

    @Test
    fun transitionsFromLoadingToError() = runBlocking {
        val processor = FakeProcessor { error("Unreadable image") }
        val viewModel = viewModel(processor)

        val job = viewModel.classify("content://test/broken")
        job.join()

        val failure = viewModel.uiState.value.inference as InferenceState.Error
        assertEquals("Unreadable image", failure.message)
        viewModel.close()
    }

    @Test
    fun closingViewModelClosesProcessor() {
        val processor = FakeProcessor()
        val viewModel = viewModel(processor)

        viewModel.close()

        assertTrue(processor.closed)
    }

    private fun viewModel(processor: ImageProcessor): FlowerViewModel {
        return FlowerViewModel(
            processor = processor,
            workerDispatcher = Dispatchers.Unconfined,
            externalScope = testScope
        )
    }

    private class FakeProcessor(
        private val processBlock: suspend () -> ProcessedFlower = {
            ProcessedFlower(null, "rose", 0.9f, 1_000_000L)
        }
    ) : ImageProcessor {
        var closed = false

        override suspend fun validateModel() = ModelInfo(224, 224, 102)

        override suspend fun process(source: String): ProcessedFlower = processBlock()

        override fun close() {
            closed = true
        }
    }
}
