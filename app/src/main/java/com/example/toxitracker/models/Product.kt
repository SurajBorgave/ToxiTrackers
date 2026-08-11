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
    val completeNutrients: Map<String, NutrientInfo> = emptyMap(),
    val servingSize: String? = null
) {
    // Convenience property to get structured nutrition data
    val nutritionData: Map<String, NutrientInfo>
        get() {
            val basicData = mutableMapOf<String, NutrientInfo>()
            
            // Add basic nutrient information if not in completeNutrients
            if (completeNutrients["Energy"] == null && calories > 0) {
                basicData["Energy"] = NutrientInfo(calories.toFloat(), "kcal", true)
            }
            
            if (completeNutrients["Protein"] == null && protein > 0) {
                basicData["Protein"] = NutrientInfo(protein.toFloat(), "g", true)
            }
            
            if (completeNutrients["Carbohydrates"] == null && carbs > 0) {
                basicData["Carbohydrates"] = NutrientInfo(carbs.toFloat(), "g", true)
            }
            
            if (completeNutrients["Fat"] == null && fat > 0) {
                basicData["Fat"] = NutrientInfo(fat.toFloat(), "g", true)
            }
            
            if (completeNutrients["Sugars"] == null && sugar > 0) {
                basicData["Sugars"] = NutrientInfo(sugar.toFloat(), "g", true)
            }
            
            if (completeNutrients["Salt"] == null && salt > 0) {
                basicData["Salt"] = NutrientInfo(salt, "g", true)
            }
            
            // Combine with completeNutrients
            return completeNutrients + basicData
        }
}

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

/**
 * Extension function to parse nutrition data from a string (like OCR text)
 */
fun String.parseNutritionData(): Map<String, NutrientInfo> {
    val result = mutableMapOf<String, NutrientInfo>()
    val lines = this.split("\n")
    
    // Common nutrient names to look for
    val nutrientPatterns = mapOf(
        "energy|calories|kcal" to "Energy",
        "fat|lipid" to "Fat",
        "saturated|saturates" to "Saturated Fat",
        "carbohydrate|carbs" to "Carbohydrates",
        "sugar" to "Sugars",
        "fibre|fiber" to "Fiber",
        "protein" to "Protein",
        "salt" to "Salt",
        "sodium" to "Sodium"
    )
    
    // Units to detect
    val unitPatterns = listOf("g", "mg", "µg", "kcal", "kJ", "%")
    
    for (line in lines) {
        // Skip lines that are too short or don't have numbers
        if (line.length < 3 || !line.any { it.isDigit() }) continue
        
        // Try to extract nutrient name and value
        for ((pattern, standardName) in nutrientPatterns) {
            if (line.lowercase().contains(Regex(pattern))) {
                // Extract numeric value
                val valueMatch = Regex("\\d+[.,]?\\d*").find(line)
                if (valueMatch != null) {
                    val value = valueMatch.value.replace(",", ".").toFloatOrNull() ?: continue
                    
                    // Determine unit
                    val unit = unitPatterns.firstOrNull { line.contains(it) } ?: "g"
                    
                    // Determine if per100g or per serving
                    val per100g = line.contains("100") || !line.lowercase().contains("serving")
                    
                    result[standardName] = NutrientInfo(value, unit, per100g)
                    break
                }
            }
        }
    }
    
    return result
} 