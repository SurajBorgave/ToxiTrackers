package com.example.toxitracker.utils

import android.content.Context
import android.util.Log
import com.example.toxitracker.models.ProductAnalysisResponse
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Class responsible for analyzing products using the Gemini API
 */
class GeminiProductAnalyzer(private val context: Context) {
    
    private companion object {
        private const val TAG = "GeminiProductAnalyzer"
        private const val MODEL_NAME = "gemini-1.5-flash"
        private const val TEMPERATURE = 0.3f // Lower temperature for more focused/deterministic responses
        
        // Prompt template for product analysis with comprehensive data
        private const val PROMPT_TEMPLATE = """
            You are a health assistant AI that analyzes food products based on ingredient and nutrition data, tailoring your response to individual health conditions.
            
            Please analyze the food product using the inputs provided below.
            
            ### Inputs:
            - **Product Information**:
              - Name: {product_name}
              - Brand: {brand}
              - Categories: {categories}
              - Quantity: {quantity}
              - Packaging: {packaging}
              
            - **Ingredients** (as listed on the label): {ingredients}
            
            - **Nutritional Information**:
              {nutritional_info}
              
            - **Health Scores**:
              - Nutri-Score: {nutriscore}
              - NOVA Group (Processing Level): {nova_group}
              - Eco-Score: {ecoscore}
              
            - **Allergens**: {allergens}
            
            - **Additives**: {additives}
            
            - **Labels/Certifications**: {labels}
            
            - **User Profile**: {profile}
              - Example: "Type 2 diabetes (A1C 7.2), hypertension (140/90), high cholesterol (LDL 160)"
            
            ### Tasks:
            1. Identify ingredients that may negatively impact this user's health profile.
            2. For each such ingredient, include:
               - `name`: The ingredient name.
               - `concern`: Why it's a concern for this user.
               - `daily_limit`: Recommended limit per day.
               - `amount_per_serving`: Estimated or extracted amount in one serving.
            3. Compute a `health_score` between 0 to 100 based on the user profile (100 = best fit).
            4. Provide a `suggestion`: One of ["Safe to Eat", "Consume in Moderation", "Avoid"].
            5. Include a `serving_recommendation`, e.g., "1 serving per day", "Avoid entirely", etc.
            6. Recommend 1–2 `alternatives` that better match the user's needs.
            7. List any `key_allergens` found.
            
            ### Output Format:
            Return ONLY the following JSON with no additional text, markdown formatting, or backticks:
            
            {
              "harmful_ingredients": [
                {
                  "name": "Ingredient name",
                  "concern": "Why it's a concern",
                  "daily_limit": "Recommended daily limit",
                  "amount_per_serving": "Estimated per serving"
                }
              ],
              "health_score": 85,
              "suggestion": "Consume in Moderation",
              "serving_recommendation": "Limit to one serving per day",
              "alternatives": ["Product A", "Product B"],
              "key_allergens": ["Allergen 1", "Allergen 2"]
            }
            
            IMPORTANT: Return ONLY pure JSON without any markdown code blocks or additional formatting.
        """
    }
    
    private val gson = Gson()
    private val geminiApiManager = GeminiApiManager(context)
    private val userProfileManager = UserProfileManager(context)
    
    /**
     * Analyzes a product using comprehensive data from the OpenFoodFacts API
     * 
     * @param productData Comprehensive product data map
     * @param ingredients The product ingredients list (manually entered or OCR)
     * @param packageInfo Package information like serving size (manually entered or OCR)
     * @return A ProductAnalysisResponse object with the analysis results
     */
    suspend fun analyzeProductWithComprehensiveData(
        productData: Map<String, Any>?,
        ingredients: String,
        packageInfo: String
    ): Result<ProductAnalysisResponse> {
        return withContext(Dispatchers.IO) {
            try {
                // Get API key and user profile
                val apiKey = geminiApiManager.apiKeyFlow.first()
                val userProfile = userProfileManager.getFormattedProfileForGemini().first()
                
                // Configure the generative model
                val generativeModel = GenerativeModel(
                    modelName = MODEL_NAME,
                    apiKey = apiKey,
                    generationConfig = generationConfig {
                        temperature = TEMPERATURE
                        topK = 40
                        topP = 0.95f
                        maxOutputTokens = 1000
                    }
                )
                
                // Prepare the nutritional information text
                val nutritionalInfoBuilder = StringBuilder()
                productData?.get("nutriments")?.let { nutriments ->
                    @Suppress("UNCHECKED_CAST")
                    val nutrientsMap = nutriments as? Map<String, Any>
                    nutrientsMap?.forEach { (key, value) ->
                        nutritionalInfoBuilder.appendLine("  - $key: $value")
                    }
                }
                
                // Extract other product information
                val productName = productData?.get("product_name") as? String ?: "Unknown Product"
                val brand = productData?.get("brands") as? String ?: "Unknown Brand"
                val categories = productData?.get("categories") as? String ?: "Unknown"
                val quantity = productData?.get("quantity") as? String ?: "Unknown"
                val packaging = productData?.get("packaging") as? String ?: "Unknown"
                val nutriScore = productData?.get("nutriscore_grade") as? String ?: "Unknown"
                val novaGroup = productData?.get("nova_group") as? Int ?: 0
                val ecoScore = productData?.get("ecoscore") as? String ?: "Unknown"
                
                // Extract allergens and additives
                // Use the formatted values from the repository if available, otherwise extract them here
                val allergens = productData?.get("formatted_allergens") as? String 
                    ?: productData?.get("allergens") as? String 
                    ?: (productData?.get("allergens_tags") as? List<String>)?.joinToString(", ") 
                    ?: "None listed"
                    
                val additives = productData?.get("formatted_additives") as? String 
                    ?: productData?.get("additives") as? String 
                    ?: (productData?.get("additives_tags") as? List<String>)?.joinToString(", ") 
                    ?: "None listed"
                    
                val labels = productData?.get("formatted_labels") as? String 
                    ?: productData?.get("labels") as? String 
                    ?: (productData?.get("labels_tags") as? List<String>)?.joinToString(", ") 
                    ?: "None listed"
                
                // Use provided ingredients or fallback to API data
                val finalIngredients = if (ingredients.isBlank()) {
                    productData?.get("ingredients_text") as? String ?: "Unknown Ingredients"
                } else {
                    ingredients
                }
                
                // Prepare the prompt by replacing placeholders
                val prompt = PROMPT_TEMPLATE
                    .replace("{product_name}", productName)
                    .replace("{brand}", brand)
                    .replace("{categories}", categories)
                    .replace("{quantity}", quantity)
                    .replace("{packaging}", packaging)
                    .replace("{ingredients}", finalIngredients)
                    .replace("{nutritional_info}", nutritionalInfoBuilder.toString())
                    .replace("{nutriscore}", nutriScore)
                    .replace("{nova_group}", novaGroup.toString())
                    .replace("{ecoscore}", ecoScore)
                    .replace("{allergens}", allergens)
                    .replace("{additives}", additives)
                    .replace("{labels}", labels)
                    .replace("{profile}", userProfile)
                
                Log.d(TAG, "Sending prompt to Gemini API: $prompt")
                
                // Generate content
                val response = generativeModel.generateContent(prompt)
                val responseText = response.text?.trim() ?: ""
                
                Log.d(TAG, "Received response from Gemini API: $responseText")
                
                if (responseText.isNotEmpty()) {
                    try {
                        // Clean up the response - remove markdown code block markers and other formatting
                        val cleanResponse = responseText
                            .replace("```json", "")
                            .replace("```javascript", "")
                            .replace("```js", "")
                            .replace("```", "")
                            .trim()
                            .let {
                                // If response is still wrapped in backticks, remove them
                                if (it.startsWith("`") && it.endsWith("`")) {
                                    it.substring(1, it.length - 1)
                                } else {
                                    it
                                }
                            }
                        
                        Log.d(TAG, "Cleaned JSON response: $cleanResponse")
                        
                        // Parse the JSON response
                        val analysisResponse = gson.fromJson(cleanResponse, ProductAnalysisResponse::class.java)
                        Result.success(analysisResponse)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing Gemini API response", e)
                        Result.failure(Exception("Invalid response format: ${e.message}"))
                    }
                } else {
                    Result.failure(Exception("Empty response from Gemini API"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error calling Gemini API", e)
                Result.failure(e)
            }
        }
    }
    
    /**
     * Legacy method for basic product analysis
     * Uses the new comprehensive method with null productData
     */
    suspend fun analyzeProduct(
        ingredients: String,
        packageInfo: String
    ): Result<ProductAnalysisResponse> {
        return analyzeProductWithComprehensiveData(null, ingredients, packageInfo)
    }
} 