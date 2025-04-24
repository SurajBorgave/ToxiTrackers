package com.example.toxitracker.models

import com.google.gson.annotations.SerializedName

data class OpenFoodFactsResponse(
    val code: String?,
    val product: ProductResponse?,
    val status: Int,
    val status_verbose: String?
)

data class ProductResponse(
    val id: String?,
    
    @SerializedName("product_name")
    val productName: String?,
    
    @SerializedName("product_name_en")
    val productNameEn: String?,
    
    val brands: String?,
    
    @SerializedName("brands_tags")
    val brandsTags: List<String>?,
    
    @SerializedName("image_url")
    val imageUrl: String?,
    
    @SerializedName("image_front_url")
    val imageFrontUrl: String?,
    
    val ingredients: List<Ingredient>?,
    
    @SerializedName("ingredients_text")
    val ingredientsText: String?,
    
    @SerializedName("ingredients_analysis_tags")
    val ingredientsAnalysisTags: List<String>?,
    
    val nutriments: Nutriments?,
    
    @SerializedName("nutriscore_grade")
    val nutriscoreGrade: String?,
    
    @SerializedName("nutriscore_score")
    val nutriscoreScore: Int?,
    
    @SerializedName("nova_group")
    val novaGroup: Int?,
    
    val additives: List<String>?,
    
    @SerializedName("additives_tags")
    val additivesTags: List<String>?
)

data class Ingredient(
    val id: String?,
    val percent_estimate: Float?,
    val percent_max: Float?,
    val percent_min: Float?,
    val text: String?,
    val vegan: String?,
    val vegetarian: String?
)

data class Nutriments(
    val carbohydrates: Float?,
    val carbohydrates_100g: Float?,
    val carbohydrates_unit: String?,
    
    val energy: Float?,
    val energy_100g: Float?,
    val energy_kcal: Float?,
    val energy_kcal_100g: Float?,
    val energy_unit: String?,
    
    val fat: Float?,
    val fat_100g: Float?,
    val fat_unit: String?,
    
    @SerializedName("saturated-fat")
    val saturatedFat: Float?,
    
    @SerializedName("saturated-fat_100g")
    val saturatedFat100g: Float?,
    
    val proteins: Float?,
    val proteins_100g: Float?,
    val proteins_unit: String?,
    
    val salt: Float?,
    val salt_100g: Float?,
    val salt_unit: String?,
    
    val sodium: Float?,
    val sodium_100g: Float?,
    
    val sugars: Float?,
    val sugars_100g: Float?,
    val sugars_unit: String?,
    
    // Additional nutrients
    val fiber: Float?,
    val fiber_100g: Float?,
    val fiber_unit: String?,
    
    @SerializedName("trans-fat")
    val transFat: Float?,
    
    @SerializedName("trans-fat_100g")
    val transFat100g: Float?,
    
    val cholesterol: Float?,
    val cholesterol_100g: Float?,
    val cholesterol_unit: String?,
    
    val calcium: Float?,
    val calcium_100g: Float?,
    val calcium_unit: String?,
    
    val iron: Float?,
    val iron_100g: Float?,
    val iron_unit: String?,
    
    @SerializedName("vitamin-a")
    val vitaminA: Float?,
    
    @SerializedName("vitamin-a_100g")
    val vitaminA100g: Float?,
    
    @SerializedName("vitamin-c")
    val vitaminC: Float?,
    
    @SerializedName("vitamin-c_100g")
    val vitaminC100g: Float?,
    
    val alcohol: Float?,
    val alcohol_100g: Float?,
    val alcohol_unit: String?,
    
    // Added nutrients specifically for beverages like Pepsi
    val caffeine: Float?,
    val caffeine_100g: Float?,
    val caffeine_unit: String?,
    
    // Acidity regulators like phosphoric acid (E338) in Pepsi
    @SerializedName("ph")
    val ph: Float?,
    
    // Added sugars - might be available in some products
    @SerializedName("added-sugars")
    val addedSugars: Float?,
    
    @SerializedName("added-sugars_100g")
    val addedSugars100g: Float?,
    
    // Potential additives that could be included in nutritional data
    @SerializedName("phosphorus")
    val phosphorus: Float?,
    
    @SerializedName("phosphorus_100g")
    val phosphorus100g: Float?,
    
    // Catch-all property for any additional nutrients not explicitly defined
    @SerializedName("additives")
    val additives: Map<String, Any>? = null
) 