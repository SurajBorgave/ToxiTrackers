package com.example.toxitracker.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.google.gson.annotations.SerializedName

/**
 * Represents the response from Gemini API for product analysis
 */
data class ProductAnalysisResponse(
    @SerializedName("harmful_ingredients")
    val harmfulIngredients: List<HarmfulIngredient> = emptyList(),
    
    @SerializedName("health_score")
    val healthScore: Int = 0,
    
    @SerializedName("suggestion")
    val suggestion: String = "",
    
    @SerializedName("serving_recommendation")
    val servingRecommendation: String = "",
    
    @SerializedName("alternatives")
    val alternatives: List<String> = emptyList(),
    
    @SerializedName("key_allergens")
    val keyAllergens: List<String> = emptyList()
) {
    /**
     * Gets the color for the health score
     */
    fun getHealthScoreColor(): Color {
        return when {
            healthScore >= 80 -> Color(0xFF4CAF50) // Green for high scores
            healthScore >= 50 -> Color(0xFFFFC107) // Yellow/Amber for medium scores
            else -> Color(0xFFF44336) // Red for low scores
        }
    }
    
    /**
     * Gets a badge color for the suggestion
     */
    fun getSuggestionColor(): Color {
        return when (suggestion) {
            "Safe to Eat" -> Color(0xFF4CAF50) // Green
            "Consume in Moderation" -> Color(0xFFFFC107) // Yellow/Amber
            "Avoid" -> Color(0xFFF44336) // Red
            else -> Color(0xFF9E9E9E) // Grey for unknown
        }
    }
}

/**
 * Represents a harmful ingredient identified in the product
 */
data class HarmfulIngredient(
    @SerializedName("name")
    val name: String = "",
    
    @SerializedName("concern")
    val concern: String = "",
    
    @SerializedName("daily_limit")
    val dailyLimit: String = "",
    
    @SerializedName("amount_per_serving")
    val amountPerServing: String = ""
) 