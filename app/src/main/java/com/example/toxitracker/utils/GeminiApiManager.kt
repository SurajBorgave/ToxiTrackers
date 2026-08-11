package com.example.toxitracker.utils

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.GenerationConfig
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Utility class to manage the Gemini API key
 * This class uses DataStore to securely store the API key
 */
class GeminiApiManager(private val context: Context? = null) {
    
    companion object {
        private val Context.dataStore by preferencesDataStore(name = "gemini_settings")
        private val API_KEY = stringPreferencesKey("gemini_api_key")
        
        // Default test API key - replace with your actual API key or leave empty
        // Ideally, you would get this from a secure backend service
        private const val DEFAULT_API_KEY = "AIzaSyAkN7fmeOkdmiFkfwev0sY5n-iBHcwQ1Ok"
    }
    
    // Get the stored API key as a Flow
    val apiKeyFlow: Flow<String>? = context?.let {
        it.dataStore.data.map { preferences ->
            preferences[API_KEY] ?: DEFAULT_API_KEY
        }
    }
    
    // Save the API key to DataStore
    suspend fun saveApiKey(apiKey: String) {
        context?.let {
            it.dataStore.edit { preferences ->
                preferences[API_KEY] = apiKey
            }
        }
    }
    
    // Clear the API key from DataStore
    suspend fun clearApiKey() {
        context?.let {
            it.dataStore.edit { preferences ->
                preferences.remove(API_KEY)
            }
        }
    }
    
    private val apiKey = "AIzaSyAkN7fmeOkdmiFkfwev0sY5n-iBHcwQ1Ok" // Default API key
    
    // Configure the generative model with the correct model name
    private val generativeModel by lazy {
        GenerativeModel(
            modelName = "gemini-2.0-flash",
            apiKey = apiKey,
            generationConfig = generationConfig {
                temperature = 0.7f
                topK = 40
                topP = 0.95f
                maxOutputTokens = 2000
            }
        )
    }
    
    /**
     * Generate content using Gemini API
     * @param prompt The prompt to send to Gemini
     * @return The text response from Gemini
     */
    suspend fun generateContent(prompt: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val response = generativeModel.generateContent(prompt)
                response.text ?: throw Exception("Empty response from Gemini API")
            } catch (e: Exception) {
                Log.e("GeminiApiManager", "Error generating content: ${e.message}")
                throw e
            }
        }
    }
    
    /**
     * Analyze a product based on its barcode and user's health profile
     * @param barcode The product barcode
     * @param userHealthProfile A map containing the user's health profile data
     * @return JSON string analysis from Gemini
     */
    suspend fun analyzeProduct(barcode: String, userHealthProfile: Map<String, Any>): String {
        val allergies = (userHealthProfile["allergies"] as? List<*>)?.joinToString(", ") ?: "None"
        val healthConditions = (userHealthProfile["healthConditions"] as? List<*>)?.joinToString(", ") ?: "None"
        val dietType = userHealthProfile["dietType"] as? String ?: "No specific diet"
        val sugarThreshold = userHealthProfile["sugarThreshold"] as? String ?: "25g"
        
        val prompt = """
            Analyze this product and the user's health profile:
            
            Product Barcode: $barcode
            
            User Health Profile:
            - Allergies: $allergies
            - Health Conditions: $healthConditions
            - Diet Type: $dietType
            - Sugar Threshold: $sugarThreshold
            
            Provide a comprehensive analysis in the following JSON format ONLY:
            
            {
              "analysis": {
                "safety": {
                  "allergen_warnings": [
                    {
                      "type": "allergen_type",
                      "severity": "high/medium/low",
                      "component": "specific_ingredient",
                      "action": "recommended_action"
                    }
                  ],
                  "condition_risks": [
                    {
                      "condition": "health_condition",
                      "concern": "nutritional_aspect",
                      "per_serving": "amount",
                      "threshold": "recommended_limit"
                    }
                  ]
                },
                "nutrition": {
                  "pros": [
                    {
                      "nutrient": "nutrient_name",
                      "amount": "amount_with_unit",
                      "benefit": "health_benefit"
                    }
                  ],
                  "cons": [
                    {
                      "nutrient": "nutrient_name",
                      "amount": "amount_with_unit",
                      "risk": "health_risk"
                    }
                  ]
                },
                "recommendations": {
                  "verdict": "recommended/acceptable/not_recommended",
                  "alternatives": [
                    {
                      "name": "product_name",
                      "type": "product_type",
                      "benefits": "key_benefits"
                    }
                  ],
                  "usage_guidelines": [
                    {
                      "type": "guideline_type",
                      "value": "guideline_text"
                    }
                  ]
                },
                "scores": {
                  "overall": 0-100,
                  "breakdown": {
                    "safety": 0-100,
                    "macro_fit": 0-100,
                    "micro_fit": 0-100,
                    "processing": 0-100
                  }
                },
                "detailed_nutrition": [
                  {
                    "nutrient": "nutrient_name",
                    "amount": "amount_with_unit",
                    "evaluation": "evaluation_text" 
                  }
                ]
              }
            }
            
            DO NOT include explanations, just return the valid JSON.
        """.trimIndent()
        
        return generateContent(prompt)
    }
    
    /**
     * Compare two products based on their details and user's health profile
     * @param product1Details Map containing details of the first product
     * @param product2Details Map containing details of the second product
     * @param userHealthProfile Map containing the user's health profile data
     * @return JSON string comparison from Gemini
     */
    suspend fun compareProducts(
        product1Details: Map<String, Any>,
        product2Details: Map<String, Any>,
        userHealthProfile: Map<String, Any>
    ): String {
        // Extract product 1 details
        val product1Name = product1Details["name"] as? String ?: "Unknown Product"
        val product1Brand = product1Details["brand"] as? String ?: "Unknown Brand"
        val product1Ingredients = product1Details["ingredients"] as? String ?: "Not available"
        val product1DietaryType = product1Details["dietaryType"] as? String ?: "Unknown"
        val product1HealthScore = (product1Details["healthScore"] as? Number)?.toInt() ?: 0
        @Suppress("UNCHECKED_CAST")
        val product1NutritionalInfo = product1Details["nutritionalInfo"] as? Map<String, String> ?: emptyMap()

        // Extract product 2 details
        val product2Name = product2Details["name"] as? String ?: "Unknown Product"
        val product2Brand = product2Details["brand"] as? String ?: "Unknown Brand"
        val product2Ingredients = product2Details["ingredients"] as? String ?: "Not available"
        val product2DietaryType = product2Details["dietaryType"] as? String ?: "Unknown"
        val product2HealthScore = (product2Details["healthScore"] as? Number)?.toInt() ?: 0
        @Suppress("UNCHECKED_CAST")
        val product2NutritionalInfo = product2Details["nutritionalInfo"] as? Map<String, String> ?: emptyMap()

        // Extract health profile data
        val age = userHealthProfile["age"]?.toString() ?: "Unknown"
        val gender = userHealthProfile["gender"] as? String ?: "Unknown"
        val foodAllergies = (userHealthProfile["foodAllergies"] as? List<*>)?.joinToString(", ") ?: "None"
        val healthConditions = (userHealthProfile["healthConditions"] as? List<*>)?.joinToString(", ") ?: "None"
        val deficiencies = (userHealthProfile["deficiencies"] as? List<*>)?.joinToString(", ") ?: "None"
        val dietaryPreferences = (userHealthProfile["dietaryPreferences"] as? List<*>)?.joinToString(", ") ?: "None"
        val fitnessGoals = (userHealthProfile["fitnessGoals"] as? List<*>)?.joinToString(", ") ?: "None"
        val activityLevel = userHealthProfile["activityLevel"] as? String ?: "Unknown"
        val specialConditions = (userHealthProfile["specialConditions"] as? List<*>)?.joinToString(", ") ?: "None"

        val prompt = """
            Compare these two products and determine which is better based on the user's health profile:
            
            PRODUCT 1:
            - Name: $product1Name
            - Brand: $product1Brand
            - Ingredients: $product1Ingredients
            - Dietary Type: $product1DietaryType
            - Health Score: $product1HealthScore
            
            Nutritional Information (Product 1):
            ${product1NutritionalInfo.entries.joinToString("\n") { "- ${it.key}: ${it.value}" }}
            
            PRODUCT 2:
            - Name: $product2Name
            - Brand: $product2Brand
            - Ingredients: $product2Ingredients
            - Dietary Type: $product2DietaryType
            - Health Score: $product2HealthScore
            
            Nutritional Information (Product 2):
            ${product2NutritionalInfo.entries.joinToString("\n") { "- ${it.key}: ${it.value}" }}
            
            USER HEALTH PROFILE:
            - Age: $age
            - Gender: $gender
            - Activity Level: $activityLevel
            - Food Allergies: $foodAllergies
            - Health Conditions: $healthConditions
            - Nutritional Deficiencies: $deficiencies
            - Dietary Preferences: $dietaryPreferences
            - Fitness Goals: $fitnessGoals
            - Special Conditions: $specialConditions
            
            Provide a detailed comparison of these products in the following JSON format ONLY:
            
            {
              "comparison": {
                "summary": {
                  "better_choice": "Product 1" or "Product 2" or "Both Equal",
                  "overall_score": {
                    "product1": 0-100,
                    "product2": 0-100
                  },
                  "recommendation_reason": "brief_explanation"
                },
                "nutritional_comparison": {
                  "macronutrients": [
                    {
                      "nutrient": "nutrient_name",
                      "product1_amount": "amount",
                      "product2_amount": "amount",
                      "better_option": "Product 1" or "Product 2" or "Equal",
                      "relevance": "relevance_to_user_profile"
                    }
                  ],
                  "micronutrients": [
                    {
                      "nutrient": "nutrient_name",
                      "product1_amount": "amount",
                      "product2_amount": "amount",
                      "better_option": "Product 1" or "Product 2" or "Equal",
                      "relevance": "relevance_to_user_profile"
                    }
                  ],
                  "problematic_ingredients": {
                    "product1": [
                      {
                        "ingredient": "ingredient_name",
                        "concern": "health_concern",
                        "severity": "high/medium/low"
                      }
                    ],
                    "product2": [
                      {
                        "ingredient": "ingredient_name",
                        "concern": "health_concern",
                        "severity": "high/medium/low"
                      }
                    ]
                  }
                },
                "health_profile_fit": {
                  "allergies": {
                    "product1": "compatible/caution/incompatible",
                    "product2": "compatible/caution/incompatible",
                    "notes": "specific_notes"
                  },
                  "health_conditions": {
                    "product1": "beneficial/neutral/harmful",
                    "product2": "beneficial/neutral/harmful",
                    "notes": "specific_notes"
                  },
                  "dietary_preferences": {
                    "product1": "compatible/incompatible",
                    "product2": "compatible/incompatible",
                    "notes": "specific_notes"
                  },
                  "fitness_goals": {
                    "product1": "supportive/neutral/counterproductive",
                    "product2": "supportive/neutral/counterproductive",
                    "notes": "specific_notes"
                  }
                },
                "detailed_comparison": [
                  {
                    "aspect": "aspect_name",
                    "product1": "aspect_details",
                    "product2": "aspect_details",
                    "conclusion": "comparison_conclusion"
                  }
                ]
              }
            }
            
            DO NOT include explanations outside the JSON. Return ONLY valid JSON.
        """.trimIndent()
        
        return generateContent(prompt)
    }
    
    /**
     * Compare two products and translate the result
     * @param product1Details Map containing details of the first product
     * @param product2Details Map containing details of the second product
     * @param userHealthProfile Map containing the user's health profile
     * @param context Context for translation
     * @return Translated JSON string comparison
     */
    suspend fun compareProductsWithTranslation(
        product1Details: Map<String, Any>,
        product2Details: Map<String, Any>,
        userHealthProfile: Map<String, Any>,
        context: Context
    ): String {
        // First get the raw comparison
        val comparisonResult = compareProducts(product1Details, product2Details, userHealthProfile)
        
        // Then translate it
        return translateComparisonResponse(comparisonResult, context)
    }
    
    /**
     * Generates a comparison between two products using Gemini API.
     * 
     * @param prompt The detailed prompt describing the products to compare
     * @return JSON string containing the comparison result or null if there was an error
     */
    suspend fun generateComparison(prompt: String): String? {
        try {
            val generativeModel = GenerativeModel(
                modelName = "gemini-1.5-flash",
                apiKey = apiKey
            )
            
            Log.d("GeminiApiManager", "Sending comparison prompt to Gemini API")
            
            // Call the Gemini API with the comparison prompt
            val response = generativeModel.generateContent(prompt)
            
            // Extract the response text
            val responseText = response.text
            
            if (responseText == null) {
                Log.e("GeminiApiManager", "Null response from Gemini API")
                return null
            }
            
            Log.d("GeminiApiManager", "Received response from Gemini API")
            
            return responseText
        } catch (e: Exception) {
            Log.e("GeminiApiManager", "Error generating comparison: ${e.message}", e)
            return null
        }
    }
    
    /**
     * Analyzes a product and provides insights based on the product's details.
     * 
     * @param productDetails The product details to analyze
     * @param userHealthProfile Optional user health profile for personalized analysis
     * @return Analysis results as a structured string
     */
    suspend fun analyzeProduct(
        productDetails: Map<String, Any>,
        userHealthProfile: Map<String, Any>? = null
    ): String {
        try {
            // Extract product information
            val name = productDetails["name"] as? String ?: "Unknown Product"
            val brand = productDetails["brand"] as? String ?: ""
            val ingredients = productDetails["ingredients"] as? String ?: ""
            val category = productDetails["category"] as? String ?: ""
            
            // Extract health profile information if available
            val healthConditions = userHealthProfile?.get("healthConditions") as? List<String> ?: emptyList()
            val allergies = userHealthProfile?.get("foodAllergies") as? List<String> ?: emptyList()
            val dietaryPreferences = userHealthProfile?.get("dietaryPreferences") as? List<String> ?: emptyList()
            
            // Construct the prompt
            val prompt = """
                I need a detailed analysis of this food product:
                
                Product Name: $name
                Brand: $brand
                Category: $category
                Ingredients: $ingredients
                
                ${if (healthConditions.isNotEmpty()) "User has these health conditions: ${healthConditions.joinToString(", ")}" else ""}
                ${if (allergies.isNotEmpty()) "User has these allergies: ${allergies.joinToString(", ")}" else ""}
                ${if (dietaryPreferences.isNotEmpty()) "User has these dietary preferences: ${dietaryPreferences.joinToString(", ")}" else ""}
                
                Provide a comprehensive analysis of this product, including:
                1. Overall healthiness assessment
                2. Potential benefits
                3. Potential concerns or warnings
                4. Key ingredients analysis
                5. Nutritional value assessment (if data available)
                6. Suitability for the user's health profile (if provided)
                
                Please format the response in clear sections with headings.
            """.trimIndent()
            
            // Create the generative model
            val generativeModel = GenerativeModel(
                modelName = "gemini-1.5-flash",
                apiKey = apiKey
            )
            
            // Call the Gemini API
            val response = generativeModel.generateContent(prompt)
            
            // Extract the response text
            val responseText = response.text ?: "No analysis results available"
            
            return responseText
        } catch (e: Exception) {
            Log.e("GeminiApiManager", "Error analyzing product: ${e.message}", e)
            return "Error analyzing product: ${e.message}"
        }
    }
    
    /**
     * Analyze product ingredients and provide insights
     */
    suspend fun analyzeIngredients(ingredients: String): String {
        try {
            val prompt = """
                As a nutritional expert, analyze these food product ingredients:
                
                Ingredients: $ingredients
                
                Please provide:
                1. A summary of the overall healthiness
                2. Identify any potentially harmful ingredients or additives
                3. Highlight nutritional benefits of any healthy ingredients
                4. Note any common allergens present
                5. Suggest healthier alternatives if applicable
                
                Format your response with clear headings for each section.
            """.trimIndent()
            
            val generativeModel = GenerativeModel(
                modelName = "gemini-1.5-flash",
                apiKey = apiKey
            )
            
            val response = generativeModel.generateContent(prompt)
            return response.text ?: "No analysis results available"
            
        } catch (e: Exception) {
            Log.e("GeminiApiManager", "Error analyzing ingredients: ${e.message}", e)
            return "Error analyzing ingredients: ${e.message}"
        }
    }
    
    /**
     * Translates the text fields in the Gemini API response JSON
     * @param jsonString The original JSON string from Gemini API
     * @param context The context to use for translation
     * @param sourceLanguage The source language of the text
     * @param targetLanguage The target language to translate to (null to use the current app language)
     * @return The translated JSON string
     */
    suspend fun translateGeminiResponse(
        jsonString: String,
        context: Context,
        sourceLanguage: String = LanguageManager.LANGUAGE_ENGLISH,
        targetLanguage: String? = null
    ): String {
        try {
            // Parse the original JSON
            val jsonObject = JSONObject(jsonString as String)
            
            // If no analysis object exists, return the original string
            if (!jsonObject.has("analysis")) {
                return jsonString
            }
            
            val analysisObject = jsonObject.getJSONObject("analysis")
            
            // Process safety section if it exists
            if (analysisObject.has("safety")) {
                val safetyObject = analysisObject.getJSONObject("safety")
                
                // Process allergen warnings
                if (safetyObject.has("allergen_warnings")) {
                    val allergenArray = safetyObject.getJSONArray("allergen_warnings")
                    for (i in 0 until allergenArray.length()) {
                        val allergen = allergenArray.getJSONObject(i)
                        
                        // Translate relevant text fields
                        if (allergen.has("type")) {
                            allergen.put("type", allergen.getString("type").translate(context, sourceLanguage, targetLanguage))
                        }
                        if (allergen.has("component")) {
                            allergen.put("component", allergen.getString("component").translate(context, sourceLanguage, targetLanguage))
                        }
                        if (allergen.has("action")) {
                            allergen.put("action", allergen.getString("action").translate(context, sourceLanguage, targetLanguage))
                        }
                    }
                }
                
                // Process condition risks
                if (safetyObject.has("condition_risks")) {
                    val risksArray = safetyObject.getJSONArray("condition_risks")
                    for (i in 0 until risksArray.length()) {
                        val risk = risksArray.getJSONObject(i)
                        
                        // Translate relevant text fields
                        if (risk.has("condition")) {
                            risk.put("condition", risk.getString("condition").translate(context, sourceLanguage, targetLanguage))
                        }
                        if (risk.has("concern")) {
                            risk.put("concern", risk.getString("concern").translate(context, sourceLanguage, targetLanguage))
                        }
                    }
                }
            }
            
            // Process nutrition section if it exists
            if (analysisObject.has("nutrition")) {
                val nutritionObject = analysisObject.getJSONObject("nutrition")
                
                // Process pros
                if (nutritionObject.has("pros")) {
                    val prosArray = nutritionObject.getJSONArray("pros")
                    for (i in 0 until prosArray.length()) {
                        val pro = prosArray.getJSONObject(i)
                        
                        // Translate relevant text fields
                        if (pro.has("nutrient")) {
                            pro.put("nutrient", pro.getString("nutrient").translate(context, sourceLanguage, targetLanguage))
                        }
                        if (pro.has("benefit")) {
                            pro.put("benefit", pro.getString("benefit").translate(context, sourceLanguage, targetLanguage))
                        }
                    }
                }
                
                // Process cons
                if (nutritionObject.has("cons")) {
                    val consArray = nutritionObject.getJSONArray("cons")
                    for (i in 0 until consArray.length()) {
                        val con = consArray.getJSONObject(i)
                        
                        // Translate relevant text fields
                        if (con.has("nutrient")) {
                            con.put("nutrient", con.getString("nutrient").translate(context, sourceLanguage, targetLanguage))
                        }
                        if (con.has("risk")) {
                            con.put("risk", con.getString("risk").translate(context, sourceLanguage, targetLanguage))
                        }
                    }
                }
            }
            
            // Process recommendations section if it exists
            if (analysisObject.has("recommendations")) {
                val recommendationsObject = analysisObject.getJSONObject("recommendations")
                
                // Process alternatives
                if (recommendationsObject.has("alternatives")) {
                    val alternativesArray = recommendationsObject.getJSONArray("alternatives")
                    for (i in 0 until alternativesArray.length()) {
                        val alternative = alternativesArray.getJSONObject(i)
                        
                        // Translate relevant text fields
                        if (alternative.has("name")) {
                            alternative.put("name", alternative.getString("name").translate(context, sourceLanguage, targetLanguage))
                        }
                        if (alternative.has("type")) {
                            alternative.put("type", alternative.getString("type").translate(context, sourceLanguage, targetLanguage))
                        }
                        if (alternative.has("benefits")) {
                            alternative.put("benefits", alternative.getString("benefits").translate(context, sourceLanguage, targetLanguage))
                        }
                    }
                }
                
                // Process usage guidelines
                if (recommendationsObject.has("usage_guidelines")) {
                    val guidelinesArray = recommendationsObject.getJSONArray("usage_guidelines")
                    for (i in 0 until guidelinesArray.length()) {
                        val guideline = guidelinesArray.getJSONObject(i)
                        
                        // Translate relevant text fields
                        if (guideline.has("type")) {
                            guideline.put("type", guideline.getString("type").translate(context, sourceLanguage, targetLanguage))
                        }
                        if (guideline.has("value")) {
                            guideline.put("value", guideline.getString("value").translate(context, sourceLanguage, targetLanguage))
                        }
                    }
                }
            }
            
            // Process detailed nutrition section if it exists
            if (analysisObject.has("detailed_nutrition")) {
                val detailedNutritionArray = analysisObject.getJSONArray("detailed_nutrition")
                for (i in 0 until detailedNutritionArray.length()) {
                    val nutrient = detailedNutritionArray.getJSONObject(i)
                    
                    // Translate relevant text fields
                    if (nutrient.has("nutrient")) {
                        nutrient.put("nutrient", nutrient.getString("nutrient").translate(context, sourceLanguage, targetLanguage))
                    }
                    if (nutrient.has("evaluation")) {
                        nutrient.put("evaluation", nutrient.getString("evaluation").translate(context, sourceLanguage, targetLanguage))
                    }
                }
            }
            
            // Return the modified JSON string
            return jsonObject.toString()
        } catch (e: Exception) {
            Log.e("GeminiApiManager", "Error translating Gemini response: ${e.message}")
            // Return the original string if translation fails
            return jsonString
        }
    }
    
    /**
     * Translates the text fields in the Gemini API comparison response JSON
     * @param jsonString The original comparison JSON string from Gemini API
     * @param context The context to use for translation
     * @param sourceLanguage The source language of the text
     * @param targetLanguage The target language to translate to (null to use the current app language)
     * @return The translated JSON string
     */
    suspend fun translateComparisonResponse(
        jsonString: String,
        context: Context,
        sourceLanguage: String = LanguageManager.LANGUAGE_ENGLISH,
        targetLanguage: String? = null
    ): String {
        try {
            // Parse the original JSON
            val jsonObject = JSONObject(jsonString as String)
            
            // If no comparison object exists, return the original string
            if (!jsonObject.has("comparison")) {
                return jsonString
            }
            
            val comparisonObject = jsonObject.getJSONObject("comparison")
            
            // Process winner section if it exists
            if (comparisonObject.has("winner")) {
                val winnerObject = comparisonObject.getJSONObject("winner")
                
                // Translate the reason field
                if (winnerObject.has("reason")) {
                    winnerObject.put("reason", winnerObject.getString("reason").translate(context, sourceLanguage, targetLanguage))
                }
            }
            
            // Process category_comparison section if it exists
            if (comparisonObject.has("category_comparison")) {
                val categoryArray = comparisonObject.getJSONArray("category_comparison")
                for (i in 0 until categoryArray.length()) {
                    val category = categoryArray.getJSONObject(i)
                    
                    // Translate relevant text fields
                    if (category.has("category")) {
                        category.put("category", category.getString("category").translate(context, sourceLanguage, targetLanguage))
                    }
                    if (category.has("winner_explanation")) {
                        category.put("winner_explanation", category.getString("winner_explanation").translate(context, sourceLanguage, targetLanguage))
                    }
                    if (category.has("product1_details")) {
                        category.put("product1_details", category.getString("product1_details").translate(context, sourceLanguage, targetLanguage))
                    }
                    if (category.has("product2_details")) {
                        category.put("product2_details", category.getString("product2_details").translate(context, sourceLanguage, targetLanguage))
                    }
                }
            }
            
            // Process health_profile_considerations section if it exists
            if (comparisonObject.has("health_profile_considerations")) {
                val healthConsiderationsArray = comparisonObject.getJSONArray("health_profile_considerations")
                for (i in 0 until healthConsiderationsArray.length()) {
                    val consideration = healthConsiderationsArray.getJSONObject(i)
                    
                    // Translate relevant text fields
                    if (consideration.has("consideration")) {
                        consideration.put("consideration", consideration.getString("consideration").translate(context, sourceLanguage, targetLanguage))
                    }
                    if (consideration.has("description")) {
                        consideration.put("description", consideration.getString("description").translate(context, sourceLanguage, targetLanguage))
                    }
                    if (consideration.has("recommendation")) {
                        consideration.put("recommendation", consideration.getString("recommendation").translate(context, sourceLanguage, targetLanguage))
                    }
                }
            }
            
            // Process overall_recommendation if it exists
            if (comparisonObject.has("overall_recommendation")) {
                comparisonObject.put("overall_recommendation", 
                    comparisonObject.getString("overall_recommendation").translate(context, sourceLanguage, targetLanguage))
            }
            
            // Return the modified JSON string
            return jsonObject.toString()
        } catch (e: Exception) {
            Log.e("GeminiApiManager", "Error translating comparison response: ${e.message}")
            // Return the original string if translation fails
            return jsonString
        }
    }

    /**
     * Generate a product comparison with automatic translation
     * @param prompt The prompt to generate the comparison
     * @param context The context for translation
     * @return Translated comparison result or null
     */
    suspend fun generateComparisonWithTranslation(prompt: String, context: Context): String? {
        // Generate the base comparison
        val comparisonResponse = generateComparison(prompt) ?: return null
        
        try {
            // Clean the JSON response (remove any markdown formatting if needed)
            val cleanedResponse = cleanJsonResponse(comparisonResponse)
            
            // Translate the JSON fields directly
            // Note: If the response is not in JSON format (simple text), we'll just translate it as is
            if (cleanedResponse.trim().startsWith("{") && cleanedResponse.trim().endsWith("}")) {
                val jsonObj = JSONObject(cleanedResponse as String)
                
                // Translate common fields
                val fields = listOf("title", "summary", "healthierChoice", "product1Analysis", 
                                   "product2Analysis", "commonIngredients", "differences", 
                                   "userSpecificNotes", "warnings")
                
                for (field in fields) {
                    if (jsonObj.has(field)) {
                        val value = jsonObj.optString(field, "")
                        if (value.isNotEmpty()) {
                            try {
                                val translatedValue = value.translate(context)
                                jsonObj.put(field, translatedValue)
                            } catch (e: Exception) {
                                Log.e("GeminiApiManager", "Error translating field $field: ${e.message}")
                                // Keep original value if translation fails
                            }
                        }
                    }
                }
                
                return jsonObj.toString()
            } else {
                // If it's not JSON, translate the whole text
                return try {
                    comparisonResponse.translate(context)
                } catch (e: Exception) {
                    Log.e("GeminiApiManager", "Error translating comparison text: ${e.message}")
                    comparisonResponse
                }
            }
        } catch (e: Exception) {
            Log.e("GeminiApiManager", "Error processing comparison for translation: ${e.message}")
            return comparisonResponse
        }
    }

    /**
     * Clean up a JSON response that might be wrapped in code blocks or have other prefixes
     * @param response The raw response from the API
     * @return A cleaned JSON string
     */
    private fun cleanJsonResponse(response: String): String {
        // Remove markdown code block markers ```json and ``` if present
        val jsonPattern = Regex("```(?:json)?\\s*(\\{.*?\\})\\s*```", RegexOption.DOT_MATCHES_ALL)
        val jsonMatch = jsonPattern.find(response)
        
        return if (jsonMatch != null) {
            // Extract only the JSON part from the code block
            jsonMatch.groupValues[1].trim()
        } else {
            // If no code block markers, trim any leading/trailing whitespace or non-JSON characters
            response.trim().let {
                val jsonStartIndex = it.indexOf("{")
                val jsonEndIndex = it.lastIndexOf("}") + 1
                
                if (jsonStartIndex >= 0 && jsonEndIndex > jsonStartIndex) {
                    it.substring(jsonStartIndex, jsonEndIndex)
                } else {
                    it // Return as is if no JSON object found
                }
            }
        }
    }

    /**
     * Analyze a product for the entire family based on product details and family members' health profiles
     * @param productDetails Map containing details of the product to analyze
     * @param familyMembers List of family members with health profiles
     * @return JSON string analysis from Gemini with recommendations for each family member
     */
    suspend fun analyzeFamilyProduct(
        productDetails: Map<String, Any>,
        familyMembers: List<com.example.toxitracker.models.FamilyMember>
    ): String {
        return withContext(Dispatchers.IO) {
            try {
                // Extract product information
                val name = productDetails["name"] as? String ?: "Unknown Product"
                val brand = productDetails["brand"] as? String ?: "Unknown Brand"
                val ingredients = productDetails["ingredients"] as? String ?: "Ingredients not available"
                val category = productDetails["category"] as? String ?: "Unknown Category"
                val barcode = productDetails["barcode"] as? String ?: ""
                
                // Extract nutritional information if available
                @Suppress("UNCHECKED_CAST")
                val nutritionalInfo = productDetails["nutritionalInfo"] as? Map<String, String> ?: emptyMap()
                
                // Format the nutritional information for the prompt
                val nutritionalInfoText = if (nutritionalInfo.isNotEmpty()) {
                    nutritionalInfo.entries.joinToString("\n") { "- ${it.key}: ${it.value}" }
                } else {
                    "Not available"
                }
                
                // Format the family members data for the prompt
                val familyMembersData = familyMembers.joinToString("\n\n") { member ->
                    """
                    Family Member: ${member.name}
                    Role: ${member.relationship}
                    Age: ${member.age}
                    Gender: ${member.gender}
                    Food Allergies: ${member.foodAllergies.joinToString(", ") ?: "None"}
                    Health Conditions: ${member.healthConditions.joinToString(", ") ?: "None"}
                    Nutritional Deficiencies: ${member.nutritionalDeficiencies.joinToString(", ") ?: "None"}
                    Dietary Preferences: ${member.dietaryPreferences.joinToString(", ") ?: "None"}
                    Fitness Goals: ${member.fitnessGoals.joinToString(", ") ?: "None"}
                    Activity Level: ${member.activityLevel}
                    Special Considerations: ${member.specialConsiderations.joinToString(", ") ?: "None"}
                    """.trimIndent()
                }
                
                val prompt = """
                    Analyze this product and provide a comprehensive family analysis for all family members:
                    
                    PRODUCT DETAILS:
                    Name: $name
                    Brand: $brand
                    Category: $category
                    Barcode: $barcode
                    Ingredients: $ingredients
                    
                    Nutritional Information:
                    $nutritionalInfoText
                    
                    Family Health Profiles:
                    $familyMembersData
                    
                    Provide a comprehensive analysis in the following JSON format ONLY:
                    
                    {
                      "product_overview": {
                        "name": "product_name",
                        "brand": "product_brand",
                        "ingredients": "key_ingredients_summary",
                        "general_nutrition": "general_nutritional_summary"
                      },
                      "family_analysis": {
                        "overall_recommendation": "suitable/caution/not_recommended",
                        "summary": "one_paragraph_summary_for_the_whole_family",
                        "members": [
                          {
                            "name": "family_member_name",
                            "suitability_score": 0-100,
                            "recommendation": "suitable/caution/not_recommended",
                            "concerns": [
                              {
                                "type": "concern_type",
                                "description": "concern_description",
                                "severity": "high/medium/low"
                              }
                            ],
                            "benefits": [
                              {
                                "nutrient": "nutrient_name",
                                "benefit": "specific_benefit"
                              }
                            ],
                            "personalized_advice": "specific_advice_for_this_family_member"
                          }
                        ]
                      },
                      "alternative_suggestions": [
                        {
                          "name": "alternative_product",
                          "benefits": "why_this_is_better"
                        }
                      ]
                    }
                    
                    DO NOT include explanations, just return the valid JSON.
                """.trimIndent()
                
                val response = generateContent(prompt)
                
                // Clean up the response to handle Markdown code blocks or other prefixes
                return@withContext cleanJsonResponse(response)
            } catch (e: Exception) {
                Log.e("GeminiApiManager", "Error analyzing family product: ${e.message}")
                throw e
            }
        }
    }
    
    /**
     * Analyze a product for the entire family based on barcode and family members' health profiles
     * This method is maintained for backward compatibility
     * @param barcode The product barcode
     * @param familyMembers List of family members with health profiles
     * @return JSON string analysis from Gemini with recommendations for each family member
     */
    suspend fun analyzeFamilyProduct(barcode: String, familyMembers: List<com.example.toxitracker.models.FamilyMember>): String {
        // Create a simple product details map with just the barcode
        val productDetails = mapOf<String, Any>(
            "barcode" to barcode,
            "name" to "Unknown Product",
            "brand" to "Unknown Brand",
            "ingredients" to "Ingredients not available"
        )
        
        // Delegate to the main method
        return analyzeFamilyProduct(productDetails, familyMembers)
    }
} 