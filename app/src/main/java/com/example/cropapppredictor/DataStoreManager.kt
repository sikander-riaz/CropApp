package com.example.cropapppredictor

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension to create DataStore
val Context.dataStore by preferencesDataStore(name = "prediction_data")

class DataStoreManager(private val context: Context) {

    companion object {
        private val LAST_PREDICTION = stringPreferencesKey("last_prediction")
    }

    private val gson = Gson()

    // Save PredictionResponse as JSON
    suspend fun savePrediction(response: PredictionResponse) {
        context.dataStore.edit { prefs ->
            prefs[LAST_PREDICTION] = gson.toJson(response)
        }
    }

    // Read PredictionResponse from DataStore
    val lastPrediction: Flow<PredictionResponse?> = context.dataStore.data.map { prefs ->
        prefs[LAST_PREDICTION]?.let { json ->
            gson.fromJson(json, PredictionResponse::class.java)
        }
    }
}
