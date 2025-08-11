package com.example.cropapppredictor


import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cropapppredictor.ui.theme.CropAppPredictorTheme
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.RectangleShape
import com.google.gson.Gson

class MainActivity : ComponentActivity() {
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
                ) { innerPadding ->
                    MainScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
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
        textafterheader()
        Spacer(modifier = Modifier.height(16.dp))

        NumericInputField("Nitrogen (N)", nitrogen) { nitrogen = it }
        NumericInputField("Phosphorus (P)", phosphorus) { phosphorus = it }
        NumericInputField("Potassium (K)", potassium) { potassium = it }
        NumericInputField("Temperature (°C)", temperature) { temperature = it }
        NumericInputField("Humidity (%)", humidity) { humidity = it }
        NumericInputField("pH", ph) { ph = it }
        NumericInputField("Rainfall (mm)", rainfall) { rainfall = it }

        Spacer(modifier = Modifier.height(16.dp))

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

                    // Log JSON here
                    val gson = Gson()
                    Log.d("REQUEST_JSON", gson.toJson(request))

                    val response = RetrofitInstance.api.getPrediction(request)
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
        }
    }
}


@Composable
fun textafterheader() {
    Text(
        text = "Enter details about your soil and weather",
        modifier = Modifier
            .background(color = Color.Green)
            .padding(16.dp)
    )
}



@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    CropAppPredictorTheme {
        MainScreen()
    }
}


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
@Composable
fun submitbutton() {
    Button(
        onClick = { /* Handle click */ },
        shape = RectangleShape,
        modifier = Modifier
            .width(120.dp)
            .height(50.dp)
            .padding(8.dp)
    ) {
        Text("Rectangle", color = Color.White)
    }
}


@Composable
fun DetailScreen(text: String?) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Text("Detail Screen")
        Text("$text")
    }
}