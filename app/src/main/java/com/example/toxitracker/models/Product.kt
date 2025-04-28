package com.example.toxitracker.models

data class Product(
    val name: String,
    val brand: String,
    val healthScore: Int,
    val sugarLevel: Int,
    val saltLevel: Int,
    val fatLevel: Int,
    val ingredients: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val sugar: Int,
    val salt: Float,
    val highlightedIngredients: List<HighlightedIngredient> = emptyList(),
    val imageUrl: String? = null,
    val completeNutrients: Map<String, NutrientInfo> = emptyMap()
)

data class HighlightedIngredient(
    val name: String,
    val description: String,
    val warningLevel: Int // 1 = low, 2 = medium, 3 = high
)

data class NutrientInfo(
    val value: Float,
    val unit: String,
    val per100g: Boolean
) {
    fun getFormattedValue(): String {
        val formattedValue = if (value < 10) {
            "%.1f".format(value)
        } else {
            "%.0f".format(value)
        }
        
        return "$formattedValue$unit${if (per100g) "/100g" else ""}"
    }
} 