package com.example.toxitracker.util

import android.annotation.SuppressLint
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

class TextRecognizerAnalyzer(
    private val onIngredientsDetected: (String, String?) -> Unit,
    private val onFailure: (Exception) -> Unit
) : ImageAnalysis.Analyzer {
    
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private var lastAnalyzedTimestamp = 0L
    
    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val currentTimestamp = System.currentTimeMillis()
        
        // Process every 1000 milliseconds to avoid overwhelming the system
        if (currentTimestamp - lastAnalyzedTimestamp >= TimeUnit.MILLISECONDS.toMillis(1000)) {
            imageProxy.image?.let { image ->
                val inputImage = InputImage.fromMediaImage(
                    image, 
                    imageProxy.imageInfo.rotationDegrees
                )
                
                recognizer.process(inputImage)
                    .addOnSuccessListener { textResult ->
                        val ingredients = extractIngredients(textResult)
                        val productName = extractProductName(textResult)
                        
                        if (ingredients.isNotEmpty()) {
                            onIngredientsDetected(ingredients, productName)
                        }
                    }
                    .addOnFailureListener { exception ->
                        onFailure(exception)
                    }
                    .addOnCompleteListener {
                        imageProxy.close()
                    }
                
                lastAnalyzedTimestamp = currentTimestamp
            } ?: imageProxy.close()
        } else {
            imageProxy.close()
        }
    }
    
    /**
     * Extract ingredients from the detected text
     */
    private fun extractIngredients(textResult: Text): String {
        val fullText = textResult.text
        val lines = fullText.split("\n")
        
        // Common patterns to identify ingredient lists
        val ingredientMarkers = listOf(
            "ingredients:", 
            "ingredients", 
            "ingredient:", 
            "ingredient", 
            "contains:"
        ).map { it.lowercase() }
        
        // Find where ingredients start
        var ingredientsStartIndex = -1
        var ingredientsEndIndex = lines.size
        
        for (i in lines.indices) {
            val line = lines[i].trim().lowercase()
            
            // Check if this line marks the start of ingredients
            if (ingredientMarkers.any { marker -> line.contains(marker) }) {
                ingredientsStartIndex = i
                break
            }
        }
        
        // If ingredients section not found
        if (ingredientsStartIndex == -1) {
            return ""
        }
        
        // Find where ingredients section ends (usually ends at a new major section like nutrition facts)
        val endMarkers = listOf(
            "nutrition facts", 
            "nutritional information", 
            "storage", 
            "best before", 
            "manufacturer"
        ).map { it.lowercase() }
        
        for (i in (ingredientsStartIndex + 1) until lines.size) {
            val line = lines[i].trim().lowercase()
            if (endMarkers.any { marker -> line.contains(marker) }) {
                ingredientsEndIndex = i
                break
            }
        }
        
        // Extract the ingredients text
        val ingredientsLines = lines.subList(ingredientsStartIndex, ingredientsEndIndex)
        return ingredientsLines.joinToString("\n").trim()
    }
    
    /**
     * Try to extract the product name from detected text
     */
    private fun extractProductName(textResult: Text): String? {
        val lines = textResult.text.split("\n")
        
        // Simple heuristic: the product name is often one of the first few lines
        // with moderate length and no special characters
        for (i in 0 until minOf(5, lines.size)) {
            val line = lines[i].trim()
            if (line.length in 3..50 && !line.contains(":") && !line.matches(Regex(".*\\d+.*"))) {
                return line
            }
        }
        
        return null
    }
} 