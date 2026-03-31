package com.example.carmpgapp.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.carmpgapp.data.CarFeatures
import com.example.carmpgapp.predictions.CarMileagePredictor

@Composable
fun CarMileagePredicatorScreen(context: Context? = null) {

    // Variables ( State Management )
    var validationErrors by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    // Default Car features
    var carFeatures by remember {
        mutableStateOf(CarFeatures())
    }

    val appContext = context ?: LocalContext.current
    val predictor = remember { CarMileagePredictor(appContext) }

    var predictionResult by remember { mutableStateOf<Float?>(null)}

    var isLoading by remember { mutableStateOf(false)}

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(top=16.dp)
             .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF009688), // Cyan
                        Color(0xFF2196F3), // Blue
                        Color(0xFF4CAF50) // Electric Green
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            ),
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .padding(top = 24.dp, start = 16.dp, end = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Car Mileage Predictor",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            CarFeaturesForm(
                carFeatures = carFeatures,
                onFeaturesChanged = { carFeatures = it },
                validationErrors = validationErrors
            )

            Button(
                onClick = {
                    val validation = predictor.validateFeatures(carFeatures)
                    validationErrors = validation.errors

                    if (validation.isValid) {
                        isLoading = true
                        predictionResult = predictor.predictMileage(carFeatures)
                        isLoading = false
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                enabled = !isLoading

            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Predicting....")

                } else {
                    Text("Predict MPG")
                }
            }

                Spacer(modifier = Modifier.height(20.dp))

                predictionResult?.let { mpg ->
                    PredictionResultCard(mpg)
                }
            }
        }
    }

