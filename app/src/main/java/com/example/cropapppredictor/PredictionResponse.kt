package com.example.cropapppredictor

data class PredictionResponse(
    val predicted_category: String,
    val confidence: Double,
    val class_probabilities: Map<String, Double>
)
