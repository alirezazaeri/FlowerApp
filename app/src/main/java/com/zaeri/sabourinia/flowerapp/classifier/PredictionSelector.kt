package com.zaeri.sabourinia.flowerapp.classifier

object PredictionSelector {
    fun bestIndex(scores: FloatArray, labelCount: Int): Int {
        require(scores.isNotEmpty()) { "Prediction scores must not be empty." }
        require(scores.size == labelCount) {
            "Prediction count ${scores.size} does not match $labelCount labels."
        }
        return scores.indices.maxByOrNull(scores::get)
            ?: error("Unable to select a prediction.")
    }
}
