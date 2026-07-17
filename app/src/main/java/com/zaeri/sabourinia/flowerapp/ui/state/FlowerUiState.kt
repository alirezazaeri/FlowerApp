package com.zaeri.sabourinia.flowerapp.ui.state

import android.graphics.Bitmap
import com.zaeri.sabourinia.flowerapp.classifier.ModelInfo

sealed interface ModelStatus {
    data object Checking : ModelStatus
    data class Ready(val info: ModelInfo) : ModelStatus
    data class Unavailable(val message: String) : ModelStatus
}

sealed interface InferenceState {
    data object Idle : InferenceState
    data object Loading : InferenceState
    data class Success(
        val preview: Bitmap?,
        val label: String,
        val confidence: Float,
        val inferenceLatencyMillis: Double
    ) : InferenceState
    data class Error(val message: String) : InferenceState
}

data class FlowerUiState(
    val modelStatus: ModelStatus = ModelStatus.Checking,
    val inference: InferenceState = InferenceState.Idle
)
