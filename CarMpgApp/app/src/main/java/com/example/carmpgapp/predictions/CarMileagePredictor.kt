package com.example.carmpgapp.predictions

import android.content.Context
import com.example.carmpgapp.data.CarFeatures
import com.example.carmpgapp.data.ValidateResults
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import java.nio.ByteBuffer
import java.nio.ByteOrder
import android.util.Log

class CarMileagePredictor(context: Context) {
    // Your app's engine for running TFLITE Models
    private lateinit var interpreter: Interpreter

    // Input & Output shapes from your model
    private val inputShape = intArrayOf(1,9) // 1 sample, 9 features
    private val outputShape = intArrayOf(1,1) // 1 sample, 1 output (MPG)


    init {
        val model = loadModelFile(context)
        interpreter = Interpreter(model)
    }


    // Feature Scaling
    private val featureMeans = floatArrayOf(
        5.41939f, // Cylinders mean
        194.411990f, // Displacement mean
        104.469388f, // hp mean
        2977.584184f, // weight mean
        15.541327f, // accel mean
        75.979592f, // model year mean
        0.645367f,  // origin1 mean
        0.153355f,  // origin2 mean
        0.201278f,  // origin3 mean
    )

    private val featureStds = floatArrayOf(
        1.705783f, // cylinders std
        104.644004f, // Displacement std
        38.491160f, // hp std
        849.402560f, // weigh std
        2.758864f, // accel std
        3.683737f, // model year std
        0.805518f,// origin1 std
        0.360906f, // origin2 std
        0.401597f  // origin3 std
    )



    // Loading Tensorflow model from the app's ml folder & preparing
    // it in the specific format that TFLite Interpreter requires

    private fun loadModelFile(context: Context): ByteBuffer{

        val assetFileDescriptor = context.assets.openFd("car_mpg_prediction.tflite")

        // Creating the input Stream
        // This allows you to read the model file as a stream of bytes
        val fileInputStream = assetFileDescriptor.createInputStream()

        // Reading the model file as a byte array
        val bytes = fileInputStream.readBytes()

        // allocateDirect(): creates a direct byte buffer outside the
        // normal java heap
        val modelBuffer = ByteBuffer.allocateDirect(bytes.size)
        // ensures the model data is interpreted correctly by the
        // native tensorflow lite code
        // IMportant for cross-platform compatibility
        modelBuffer.order(ByteOrder.nativeOrder())

        // Copy model data into buffer
        modelBuffer.put(bytes)

        return modelBuffer

    }

    fun predictMileage(carFeatures: CarFeatures): Float{
        try {
            // Prepare input tensor
            // Convert CarFeatures to a float array
            // TensorBuffer: creates and manipulate 2D arrays
            // that tflite models understand
            val inputBuffer = TensorBuffer.createFixedSize(
                inputShape, DataType.FLOAT32
            )

            // Features without scaling
            val featuresWithoutScaling = floatArrayOf(
                carFeatures.cylinders,
                carFeatures.displacement,
                carFeatures.horsepower,
                carFeatures.weight,
                carFeatures.acceleration,
                carFeatures.modelYear,
                carFeatures.origin1,
                carFeatures.origin2,
                carFeatures.origin3
            )

            // Features with scaling (x - mean)/std
            val featuresWithScaling = floatArrayOf(
                (carFeatures.cylinders - featureMeans[0])/ featureStds[0],
                (carFeatures.displacement - featureMeans[1])/ featureStds[1],
                (carFeatures.horsepower - featureMeans[2])/ featureStds[2],
                (carFeatures.weight - featureMeans[3])/ featureStds[3],
                (carFeatures.acceleration - featureMeans[4])/ featureStds[4],
                (carFeatures.modelYear - featureMeans[5])/ featureStds[5],
                (carFeatures.origin1 - featureMeans[6])/ featureStds[6],
                (carFeatures.origin2 - featureMeans[7])/ featureStds[7],
                (carFeatures.origin3 - featureMeans[8])/ featureStds[8]
            )

            // Debugging the scaled features
            Log.d("Scaling", "Cylinders: ${featuresWithScaling[0]}")
            println("____ Scaled Features ____")
            featuresWithScaling.forEachIndexed { index, value ->
                println("Feature $index: $value")
            }





            inputBuffer.loadArray(featuresWithScaling)

            // Prepare output tensor:
            val outputBuffer = TensorBuffer.createFixedSize(
                outputShape, DataType.FLOAT32
            )

            // Run inference
            interpreter.run(
                inputBuffer.buffer,
                outputBuffer.buffer)


            // get prediction result:
            val results = outputBuffer.floatArray
            val prediction = results[0]



            return prediction

        }catch (e: Exception){
            throw RuntimeException("Error during model inference" +
                    ": ${e.message}")
        }

    }


    fun validateFeatures(carFeatures: CarFeatures): ValidateResults {
        val errors = mutableListOf<String>()

        if (carFeatures.cylinders !in 3f..8f){
            errors.add("Cylinders must be between 3 and 8")
        }
        if (carFeatures.displacement !in 68f..455f){
            errors.add("Displacement must be between 68 and 455")
        }

        if (carFeatures.horsepower !in 46f..230f){
            errors.add("Horsepower must be between 46 and 230")
        }

        if (carFeatures.weight !in 1613f..5140f){
            errors.add("Weight must be between 1613 and 5140")
        }
        if (carFeatures.acceleration !in 8f..25f){
            errors.add("Acceleration must be between 8 and 25")
        }
        if (carFeatures.modelYear !in 70f..82f){
            errors.add("Model Year must be between 70 and 82")
        }

        return ValidateResults(
            isValid = errors.isEmpty(),
            errors = errors
        )

    }
}
