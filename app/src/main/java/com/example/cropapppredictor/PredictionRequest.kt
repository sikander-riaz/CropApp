package com.example.cropapppredictor
import com.google.gson.annotations.SerializedName

data class PredictionRequest(
    @SerializedName("Nitrogen") val N: Int,
    @SerializedName("Phosphorus") val P: Int,
    @SerializedName("Potassium") val K: Int,
    @SerializedName("Temperature") val temperature: Float,
    @SerializedName("Humidity") val humidity: Float,
    @SerializedName("PH") val ph: Float,
    @SerializedName("Rainfall") val rainfall: Float
)
