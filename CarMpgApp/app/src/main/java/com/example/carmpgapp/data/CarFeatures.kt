package com.example.carmpgapp.data

data class CarFeatures (
    val cylinders: Float = 4f,
    val displacement: Float = 150f,
    val horsepower: Float = 100f,
    val weight: Float = 3000f,
    val acceleration: Float = 15f,
    val modelYear: Float = 76f,
    val origin1: Float = 1f,
    val origin2: Float = 0f,
    val origin3: Float = 0f
)

data class ValidateResults(
    val isValid: Boolean,
    val errors: List<String> = emptyList()
)

