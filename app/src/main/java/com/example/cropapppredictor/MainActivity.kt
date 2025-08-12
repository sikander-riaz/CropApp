@file:Suppress("PreviewAnnotationInFunctionWithParameters")

package com.example.cropapppredictor
//import com.example.cropapppredictor.PredictionRepository
//import com.example.cropapppredictor.PredictionViewModel

import PredictionRepository


import PredictionViewModel
import android.annotation.SuppressLint
import android.net.Uri
import androidx.compose.ui.tooling.preview.Preview
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.room.Room
import com.example.cropapppredictor.ui.theme.CropAppPredictorTheme
import com.google.gson.Gson
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CropAppPredictorTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(title = { Text("Crop App Predictor") })
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    NavigationStack() //
                }
            }
        }
    }
}

// ---------------------- MainScreen ----------------------


@Composable
fun MainScreen(navController: NavController, modifier: Modifier = Modifier) {
    var nitrogen by remember { mutableStateOf("36") }
    var phosphorus by remember { mutableStateOf("35") }
    var potassium by remember { mutableStateOf("50") }
    var temperature by remember { mutableStateOf("5") }
    var humidity by remember { mutableStateOf("70") }
    var ph by remember { mutableStateOf("3") }
    var rainfall by remember { mutableStateOf("200") }

    var predictionResult by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = "Enter details about your soil and weather",
            modifier = Modifier
                .background(color = Color.Green)
                .padding(16.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        NumericInputField("Nitrogen (N)", nitrogen) { nitrogen = it }
        NumericInputField("Phosphorus (P)", phosphorus) { phosphorus = it }
        NumericInputField("Potassium (K)", potassium) { potassium = it }
        NumericInputField("Temperature (°C)", temperature) { temperature = it }
        NumericInputField("Humidity (%)", humidity) { humidity = it }
        NumericInputField("pH", ph) { ph = it }
        NumericInputField("Rainfall (mm)", rainfall) { rainfall = it }

        Spacer(modifier = Modifier.height(16.dp))

        val context = LocalContext.current
        val dataStoreManager = remember { DataStoreManager(context) }
        Button(onClick = {
            isLoading = true
            coroutineScope.launch {
                try {
                    val request = PredictionRequest(
                        N = nitrogen.toInt(),
                        P = phosphorus.toInt(),
                        K = potassium.toInt(),
                        temperature = temperature.toFloat(),
                        humidity = humidity.toFloat(),
                        ph = ph.toFloat(),
                        rainfall = rainfall.toFloat()
                    )

                    val gson = Gson()
                    Log.d("REQUEST_JSON", gson.toJson(request))

                    val response = RetrofitInstance.api.getPrediction(request)

                    // Save to DataStore (for quick last prediction)
                    dataStoreManager.savePrediction(response)

                    // Save to Room (for permanent history)
                    val db = Room.databaseBuilder(
                        context,
                        PredictionDatabase::class.java,
                        "prediction_db"
                    ).build()

                    val repo = PredictionRepository(db.predictionDao())
                    val predictionViewModel = PredictionViewModel(repo)

                    predictionViewModel.savePrediction(response)

                    predictionResult = """
                Category: ${response.predicted_category}
                Confidence: ${response.confidence}
                Probabilities: ${response.class_probabilities.entries.joinToString { "${it.key}: ${it.value}" }}
            """.trimIndent()
                } catch (e: Exception) {
                    predictionResult = "Error: ${e.localizedMessage}"
                } finally {
                    isLoading = false
                }
            }
        }) {
            Text("Predict Crop Type")
        }



        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator()
        }

        predictionResult?.let {
            Text(it, color = Color.Black)
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = {
                navController.navigate(Screen.Detail.route + "?text=${Uri.encode(it)}")
            }) {
                Text("View Details")
            }
        }
    }
}
//@Preview

@Composable
fun NumericInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    TextField(
        value = value,
        onValueChange = { newValue ->
            if (newValue.all { it.isDigit() }) {
                onValueChange(newValue)
            }
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    )
}

// ---------------------- DetailScreen ----------------------

@Composable
fun DetailScreen(text: String?) {
    val context = LocalContext.current
    val dataStoreManager = remember { DataStoreManager(context) }
    val prediction by dataStoreManager.lastPrediction.collectAsState(initial = null)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text("Detail Screen", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))

        prediction?.let {
            Text("Category: ${it.predicted_category}")
            Text("Confidence: ${it.confidence}")
            Text("Probabilities:")
            it.class_probabilities.forEach { (crop, value) ->
                Text("$crop: $value")
            }
        } ?: Text("No saved prediction yet")
    }
}

