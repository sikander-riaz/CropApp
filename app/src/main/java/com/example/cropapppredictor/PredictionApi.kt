package com.example.cropapppredictor

import retrofit2.http.Body
import retrofit2.http.POST

interface PredictionApi {
    @POST("predict/")
    suspend fun getPrediction(@Body body: PredictionRequest): PredictionResponse

}
