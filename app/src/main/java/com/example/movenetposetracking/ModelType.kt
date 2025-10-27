package com.example.movenetposetracking

/**
 * MoveNet model types
 */
enum class ModelType(val fileName: String, val inputSize: Int) {
    Lightning("movenet_lightning.tflite", 192),
    Thunder("movenet_thunder.tflite", 256);
    
    companion object {
        fun getDefaultModel() = Lightning
    }
}

