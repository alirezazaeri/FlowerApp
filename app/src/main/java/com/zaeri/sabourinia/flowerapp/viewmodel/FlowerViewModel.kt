package com.zaeri.sabourinia.flowerapp.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zaeri.sabourinia.flowerapp.data.FlowerImageProcessor
import com.zaeri.sabourinia.flowerapp.data.ImageProcessor
import com.zaeri.sabourinia.flowerapp.ui.state.FlowerUiState
import com.zaeri.sabourinia.flowerapp.ui.state.InferenceState
import com.zaeri.sabourinia.flowerapp.ui.state.ModelStatus
import com.zaeri.sabourinia.flowerapp.utils.TemporaryCameraFileManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.Closeable
import java.io.File

class FlowerViewModel internal constructor(
    private val processor: ImageProcessor,
    private val temporaryFileManager: TemporaryCameraFileManager? = null,
    private val workerDispatcher: CoroutineDispatcher = Dispatchers.Default,
    externalScope: CoroutineScope? = null
) : ViewModel(), Closeable {
    private val scope = externalScope ?: viewModelScope
    private val mutableUiState = MutableStateFlow(FlowerUiState())
    val uiState: StateFlow<FlowerUiState> = mutableUiState.asStateFlow()

    private var currentJob: Job? = null
    private var closed = false

    init {
        scope.launch {
            runCatching {
                withContext(workerDispatcher) { processor.validateModel() }
            }.onSuccess { info ->
                mutableUiState.value = mutableUiState.value.copy(
                    modelStatus = ModelStatus.Ready(info)
                )
            }.onFailure { error ->
                mutableUiState.value = FlowerUiState(
                    modelStatus = ModelStatus.Unavailable(publicMessage(error)),
                    inference = InferenceState.Error("The bundled model could not be validated.")
                )
            }
        }
    }

    fun classify(source: String, temporaryCameraFile: File? = null): Job {
        check(!closed) { "ViewModel is closed." }
        currentJob?.cancel()
        mutableUiState.value = mutableUiState.value.copy(inference = InferenceState.Loading)

        return scope.launch {
            try {
                val result = withContext(workerDispatcher) { processor.process(source) }
                mutableUiState.value = mutableUiState.value.copy(
                    inference = InferenceState.Success(
                        preview = result.preview,
                        label = result.label,
                        confidence = result.confidence,
                        inferenceLatencyMillis = result.inferenceLatencyNanos / 1_000_000.0
                    )
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                mutableUiState.value = mutableUiState.value.copy(
                    inference = InferenceState.Error(publicMessage(error))
                )
            } finally {
                deleteManagedTemporaryFile(temporaryCameraFile)
            }
        }.also { currentJob = it }
    }

    fun showError(message: String) {
        currentJob?.cancel()
        mutableUiState.value = mutableUiState.value.copy(
            inference = InferenceState.Error(message)
        )
    }

    fun reset() {
        currentJob?.cancel()
        mutableUiState.value = mutableUiState.value.copy(inference = InferenceState.Idle)
    }

    override fun close() {
        if (!closed) {
            closed = true
            currentJob?.cancel()
            processor.close()
        }
    }

    override fun onCleared() {
        close()
        super.onCleared()
    }

    private fun deleteManagedTemporaryFile(file: File?) {
        temporaryFileManager?.delete(file)
    }

    private fun publicMessage(error: Throwable): String {
        return error.message?.takeIf(String::isNotBlank)
            ?: "The image could not be processed. Please choose another image."
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(FlowerViewModel::class.java))
            return FlowerViewModel(
                processor = FlowerImageProcessor(context.applicationContext),
                temporaryFileManager = TemporaryCameraFileManager(context.cacheDir)
            ) as T
        }
    }
}
