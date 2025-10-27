package com.example.movenetposetracking

import android.content.Context
import android.graphics.Bitmap
import android.graphics.PointF
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import org.tensorflow.lite.support.image.ops.ResizeWithCropOrPadOp
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import kotlin.math.min

/**
 * MoveNet Pose Detector using TensorFlow Lite
 */
class MoveNetPoseDetector(
    private val context: Context,
    private val modelType: ModelType = ModelType.getDefaultModel(),
    var listener: DetectorListener? = null
) {
    private var interpreter: Interpreter? = null
    private var inputWidth = modelType.inputSize
    private var inputHeight = modelType.inputSize
    
    // Confidence threshold for keypoints
    private val minConfidence = 0.3f
    
    private var lastInferenceTimeNanos: Long = 0
    var lastInferenceTimeMs: Long = 0
        private set

    interface DetectorListener {
        fun onError(error: String)
        fun onResults(person: Person?, inferenceTime: Long)
    }

    init {
        setupInterpreter()
    }

    private fun setupInterpreter() {
        try {
            val options = Interpreter.Options().apply {
                setNumThreads(4)
            }
            
            // Try to load the model from assets
            // Note: The user will need to download and add the model file
            val model = FileUtil.loadMappedFile(context, modelType.fileName)
            interpreter = Interpreter(model, options)
            
            // Get input shape
            val inputShape = interpreter?.getInputTensor(0)?.shape()
            inputHeight = inputShape?.get(1) ?: modelType.inputSize
            inputWidth = inputShape?.get(2) ?: modelType.inputSize
            
        } catch (e: Exception) {
            listener?.onError("Error loading model: ${e.message}")
        }
    }

    /**
     * Detect pose from bitmap
     */
    fun detectPose(bitmap: Bitmap) {
        if (interpreter == null) {
            listener?.onError("Interpreter not initialized")
            return
        }

        try {
            val startTime = System.nanoTime()
            
            // Preprocess image
            val tensorImage = preprocessImage(bitmap)
            
            // Prepare output buffer
            // MoveNet output shape: [1, 1, 17, 3] where 17 is number of keypoints
            // and 3 is [y, x, score]
            val outputShape = interpreter?.getOutputTensor(0)?.shape() ?: intArrayOf(1, 1, 17, 3)
            val numElements = outputShape.fold(1) { acc, dim -> acc * dim }
            
            // Create output map for TFLite interpreter
            val outputArray = Array(1) { Array(1) { Array(17) { FloatArray(3) } } }
            
            // Run inference
            interpreter?.run(tensorImage.buffer, outputArray)
            
            // Post-process output
            val person = processOutput(outputArray, bitmap.width, bitmap.height)
            
            lastInferenceTimeNanos = System.nanoTime() - startTime
            lastInferenceTimeMs = lastInferenceTimeNanos / 1_000_000
            
            listener?.onResults(person, lastInferenceTimeMs)
            
        } catch (e: Exception) {
            listener?.onError("Error during inference: ${e.message}")
        }
    }

    private fun preprocessImage(bitmap: Bitmap): TensorImage {
        // Create TensorImage from bitmap
        val tensorImage = TensorImage(DataType.FLOAT32)
        tensorImage.load(bitmap)
        
        // Create processor to resize image to model input size
        val imageProcessor = ImageProcessor.Builder()
            .add(ResizeWithCropOrPadOp(
                getCropSize(bitmap.height, bitmap.width),
                getCropSize(bitmap.height, bitmap.width)
            ))
            .add(ResizeOp(inputHeight, inputWidth, ResizeOp.ResizeMethod.BILINEAR))
            .build()
        
        return imageProcessor.process(tensorImage)
    }

    private fun getCropSize(imageHeight: Int, imageWidth: Int): Int {
        return min(imageHeight, imageWidth)
    }

    private fun processOutput(
        outputArray: Array<Array<Array<FloatArray>>>,
        imageWidth: Int,
        imageHeight: Int
    ): Person? {
        val keyPoints = mutableListOf<KeyPoint>()
        
        // MoveNet outputs: [1, 1, 17, 3] where 17 is keypoints and 3 is [y, x, score]
        for (i in 0 until 17) {
            val y = outputArray[0][0][i][0]
            val x = outputArray[0][0][i][1]
            val score = outputArray[0][0][i][2]
            
            // Convert normalized coordinates (0-1) to image coordinates
            val position = PointF(
                x * imageWidth,
                y * imageHeight
            )
            
            BodyPart.fromInt(i)?.let { bodyPart ->
                keyPoints.add(KeyPoint(bodyPart, position, score))
            }
        }
        
        // Filter keypoints by confidence
        val validKeyPoints = keyPoints.filter { it.score > minConfidence }
        
        // Calculate overall person score as average of keypoint scores
        val personScore = if (validKeyPoints.isNotEmpty()) {
            validKeyPoints.map { it.score }.average().toFloat()
        } else {
            0f
        }
        
        return if (validKeyPoints.isNotEmpty()) {
            Person(validKeyPoints, personScore)
        } else {
            null
        }
    }

    /**
     * Close the detector and release resources
     */
    fun close() {
        interpreter?.close()
        interpreter = null
    }
}

