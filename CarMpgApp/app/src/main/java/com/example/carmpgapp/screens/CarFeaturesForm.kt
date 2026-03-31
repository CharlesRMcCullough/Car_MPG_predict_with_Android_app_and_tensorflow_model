package com.example.carmpgapp.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.carmpgapp.data.CarFeatures

@Composable
fun CarFeaturesForm(
    carFeatures: CarFeatures,
    onFeaturesChanged: (CarFeatures) -> Unit,
    validationErrors: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column( modifier = Modifier.padding(16.dp)) {

            Text(
                text =  "Car Specifications",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Text Fields

            FeatureTextField(
                label = "Cylinders",
                value = carFeatures.cylinders.toString(),
                onValueChange = {
                    newValue -> onFeaturesChanged
                    (carFeatures.copy(cylinders = newValue.toFloatOrNull() ?: 4f))
                },
                placeHolder = "4, 6, 8"
            )

            FeatureTextField(
                label = "Displacement (cc)",
                value = carFeatures.displacement.toString(),
                onValueChange = {
                        newValue -> onFeaturesChanged(
                    carFeatures.copy(displacement = newValue.toFloatOrNull() ?: 150f)
                )},
                placeHolder = "100, 150, 200"
            )

            FeatureTextField(
                label = "Horsepower",
                value = carFeatures.horsepower.toString(),
                onValueChange = {
                        newValue -> onFeaturesChanged(
                    carFeatures.copy(horsepower = newValue.toFloatOrNull() ?: 100f)
                )},
                placeHolder = "50, 100, 150"
            )

            FeatureTextField(
                label = "Weight (lbs)",
                value = carFeatures.weight.toString(),
                onValueChange = { newValue ->
                    onFeaturesChanged(
                        carFeatures.copy(weight = newValue.toFloatOrNull() ?: 3000f)
                    )
                },
                placeHolder = "2000, 3000, 4000"
            )

            FeatureTextField(
                label = "Acceleration (0-60 sec)",
                value = carFeatures.acceleration.toString(),
                onValueChange = { newValue ->
                    onFeaturesChanged(
                        carFeatures.copy(acceleration = newValue.toFloatOrNull() ?: 15f))},
                placeHolder = "5, 10, 15"
            )

            FeatureTextField(
                label = "Model Year (70-82)",
                value = carFeatures.modelYear.toString(),
                onValueChange = {
                        newValue -> onFeaturesChanged(
                    carFeatures.copy(modelYear = newValue.toFloatOrNull() ?: 76f))
                },
                placeHolder = "76"
            )

            Text(
                text = "Origin",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ){
                OriginChip(
                    text = "American",
                    selected = carFeatures.origin1 == 1f,
                    onClick = {
                        onFeaturesChanged(
                            carFeatures.copy(
                                origin1 = 1f,
                                origin2 = 0f,
                                origin3 = 0f
                            ))
                    }
                )

                OriginChip(
                    text = "European",
                    selected = carFeatures.origin2 == 1f,
                    onClick = {
                        onFeaturesChanged(
                            carFeatures.copy(
                                origin1 = 0f,
                                origin2 = 1f,
                                origin3 = 0f
                            ))
                    }
                )

                OriginChip(
                    text = "Japanese",
                    selected = carFeatures.origin3 == 1f,
                    onClick = {
                        onFeaturesChanged(
                            carFeatures.copy(
                                origin1 = 0f,
                                origin2 = 0f,
                                origin3 = 1f
                            ))
                    }
                )
            }

            if (validationErrors.isNotEmpty()){
                Spacer(modifier = Modifier.height(8.dp))
                ValidationErrors(errors = validationErrors)
            }
        }
    }
}