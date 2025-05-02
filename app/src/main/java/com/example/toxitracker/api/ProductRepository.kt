package com.example.toxitracker.api

import com.example.toxitracker.models.NutrientInfo
import com.example.toxitracker.models.Product
import com.example.toxitracker.models.ProductResponse
import com.example.toxitracker.models.HighlightedIngredient
import com.example.toxitracker.models.Nutriments
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class ProductRepository {
    private val openFoodFactsService: OpenFoodFactsService
    private val productCache = ConcurrentHashMap<String, Product>()
    
    init {
        val loggingInterceptor = HttpLoggingInterceptor().apply { 
            level = HttpLoggingInterceptor.Level.BODY 
        }
        
        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
        
        val retrofit = Retrofit.Builder()
            .baseUrl("https://world.openfoodfacts.org/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        
        openFoodFactsService = retrofit.create(OpenFoodFactsService::class.java)
    }
    
    suspend fun getProductByBarcode(barcode: String): Result<Product> {
        return withContext(Dispatchers.IO) {
            // Check cache first
            productCache[barcode]?.let {
                return@withContext Result.success(it)
            }
            
            var lastException: Exception? = null
            // Try up to 3 times with exponential backoff
            for (attempt in 1..3) {
                try {
                    val response = openFoodFactsService.getProductByBarcode(barcode)
                    
                    if (response.isSuccessful && response.body()?.product != null) {
                        val productResponse = response.body()!!.product!!
                        
                        // Debug: Log all the data for Pepsi or any product
                        logProductDetails(productResponse)
                        
                        val product = mapToProduct(productResponse)
                        
                        // Cache the result
                        productCache[barcode] = product
                        
                        return@withContext Result.success(product)
                    } else if (response.code() == 404) {
                        return@withContext Result.failure(Exception("Product not found in database"))
                    } else {
                        lastException = Exception("API error: ${response.code()}")
                        // Don't retry on client errors (4xx)
                        if (response.code() in 400..499) {
                            break
                        }
                    }
                } catch (e: Exception) {
                    lastException = e
                }
                
                // Exponential backoff before retry (except on last attempt)
                if (attempt < 3) {
                    delay(1000L * (1 shl (attempt - 1)))
                }
            }
            
            Result.failure(lastException ?: Exception("Unknown error occurred"))
        }
    }
    
    private fun logProductDetails(product: ProductResponse) {
        val sb = StringBuilder()
        sb.appendLine("===== PRODUCT DETAILS =====")
        sb.appendLine("Name: ${product.productName ?: product.productNameEn ?: "Unknown"}")
        sb.appendLine("Brand: ${product.brands ?: "Unknown"}")
        
        sb.appendLine("\n----- INGREDIENTS -----")
        sb.appendLine("Raw Ingredients Text: ${product.ingredientsText ?: "None"}")
        sb.appendLine("Parsed Ingredients:")
        product.ingredients?.forEach { ingredient ->
            sb.appendLine("  - ${ingredient.text ?: "Unknown"} (ID: ${ingredient.id ?: "N/A"})")
        }
        
        sb.appendLine("\nAdditives Tags:")
        product.additivesTags?.forEach { tag ->
            sb.appendLine("  - $tag")
        }
        
        sb.appendLine("\n----- NUTRIENTS -----")
        val nutriments = product.nutriments
        if (nutriments != null) {
            sb.appendLine("Energy: ${nutriments.energy_kcal_100g ?: nutriments.energy_kcal ?: "N/A"} ${nutriments.energy_unit ?: "kcal"}")
            sb.appendLine("Carbs: ${nutriments.carbohydrates_100g ?: "N/A"}g")
            sb.appendLine("Sugars: ${nutriments.sugars_100g ?: "N/A"}g")
            sb.appendLine("Added Sugars: ${nutriments.addedSugars100g ?: "N/A"}g")
            sb.appendLine("Fat: ${nutriments.fat_100g ?: "N/A"}g")
            sb.appendLine("Saturated Fat: ${nutriments.saturatedFat100g ?: "N/A"}g")
            sb.appendLine("Trans Fat: ${nutriments.transFat100g ?: "N/A"}g")
            sb.appendLine("Protein: ${nutriments.proteins_100g ?: "N/A"}g")
            sb.appendLine("Salt: ${nutriments.salt_100g ?: "N/A"}g")
            sb.appendLine("Sodium: ${nutriments.sodium_100g ?: "N/A"}g")
            sb.appendLine("Caffeine: ${nutriments.caffeine_100g ?: "N/A"}mg")
            sb.appendLine("pH: ${nutriments.ph ?: "N/A"}")
            
            sb.appendLine("\nAll Available Nutrients:")
            // Use reflection to get all properties
            nutriments.javaClass.declaredFields.forEach { field ->
                field.isAccessible = true
                val value = field.get(nutriments)
                if (value != null) {
                    sb.appendLine("  ${field.name}: $value")
                }
            }
        } else {
            sb.appendLine("No nutriment data available")
        }
        
        sb.appendLine("===== END PRODUCT DETAILS =====")
        
        // Log the details - in a real app you would use proper logging
        println(sb.toString())
    }
    
    private fun mapToProduct(productResponse: ProductResponse): Product {
        val nutriments = productResponse.nutriments
        
        // Calculate health score based on nutritional data
        val healthScore = calculateHealthScore(productResponse)
        
        // Determine sugar, salt, and fat levels (1-5 scale)
        val sugarLevel = calculateNutrientLevel(nutriments?.sugars_100g, 5.0f, 10.0f, 20.0f, 40.0f)
        val saltLevel = calculateNutrientLevel(nutriments?.salt_100g, 0.3f, 0.6f, 1.0f, 1.5f)
        val fatLevel = calculateNutrientLevel(nutriments?.fat_100g, 3.0f, 10.0f, 20.0f, 30.0f)
        
        // Extract ingredients text with better formatting
        val formattedIngredients = formatIngredients(productResponse)
        
        // Extract highlighted ingredients (additives, allergens, etc.)
        val highlightedIngredients = extractHighlightedIngredients(productResponse)
        
        return Product(
            name = productResponse.productName ?: productResponse.productNameEn ?: "Unknown Product",
            brand = productResponse.brands ?: "Unknown Brand",
            healthScore = healthScore,
            sugarLevel = sugarLevel,
            saltLevel = saltLevel,
            fatLevel = fatLevel,
            ingredients = formattedIngredients,
            calories = nutriments?.energy_kcal_100g?.toInt() ?: nutriments?.energy_kcal?.toInt() ?: 0,
            protein = nutriments?.proteins_100g?.toInt() ?: 0,
            carbs = nutriments?.carbohydrates_100g?.toInt() ?: 0,
            fat = nutriments?.fat_100g?.toInt() ?: 0,
            sugar = nutriments?.sugars_100g?.toInt() ?: 0,
            salt = nutriments?.salt_100g ?: 0f,
            highlightedIngredients = highlightedIngredients,
            imageUrl = productResponse.imageFrontUrl ?: productResponse.imageUrl,
            completeNutrients = extractCompleteNutrients(nutriments)
        )
    }
    
    private fun calculateHealthScore(productResponse: ProductResponse): Int {
        // Start with a base score
        var score = 50
        
        // If we have a Nutri-Score, use it as a basis
        when (productResponse.nutriscoreGrade) {
            "a" -> score = 90
            "b" -> score = 75
            "c" -> score = 60
            "d" -> score = 40
            "e" -> score = 20
        }
        
        // Adjust for NOVA group (processing level)
        when (productResponse.novaGroup) {
            1 -> score += 20 // Unprocessed or minimally processed foods
            2 -> score += 10 // Processed culinary ingredients
            3 -> score -= 10 // Processed foods
            4 -> score -= 20 // Ultra-processed foods
        }
        
        // Cap the score between 0 and 100
        return score.coerceIn(0, 100)
    }
    
    private fun calculateNutrientLevel(value: Float?, low: Float, medium: Float, high: Float, veryHigh: Float): Int {
        if (value == null) return 0
        
        return when {
            value <= low -> 1
            value <= medium -> 2
            value <= high -> 3
            value <= veryHigh -> 4
            else -> 5
        }
    }
    
    private fun extractHighlightedIngredients(productResponse: ProductResponse): List<HighlightedIngredient> {
        val highlightedIngredients = mutableListOf<HighlightedIngredient>()
        
        // Check for controversial ingredients in the regular ingredients list
        productResponse.ingredients?.forEach { ingredient ->
            val text = ingredient.text?.lowercase() ?: return@forEach
            
            // Check for common controversial ingredients
            when {
                text.contains("msg") || text.contains("monosodium glutamate") -> {
                    highlightedIngredients.add(
                        HighlightedIngredient(
                            name = "MSG (Monosodium Glutamate)",
                            description = "Flavor enhancer that may cause headaches, flushing, or sweating in some people.",
                            warningLevel = 2
                        )
                    )
                }
                text.contains("high fructose corn syrup") || text.contains("hfcs") -> {
                    highlightedIngredients.add(
                        HighlightedIngredient(
                            name = "High Fructose Corn Syrup",
                            description = "Sweetener linked to various health concerns including obesity, diabetes, and heart disease when consumed in large amounts.",
                            warningLevel = 2
                        )
                    )
                }
                text.contains("artificial") && (text.contains("color") || text.contains("colour")) -> {
                    highlightedIngredients.add(
                        HighlightedIngredient(
                            name = "Artificial Colors",
                            description = "May cause allergic reactions or hyperactivity in sensitive individuals, especially children.",
                            warningLevel = 2
                        )
                    )
                }
                text.contains("hydrogenated") -> {
                    highlightedIngredients.add(
                        HighlightedIngredient(
                            name = "Hydrogenated Oils",
                            description = "May contain trans fats, which are linked to heart disease and increased LDL (bad) cholesterol.",
                            warningLevel = 3
                        )
                    )
                }
                text.contains("bha") || text.contains("bht") -> {
                    highlightedIngredients.add(
                        HighlightedIngredient(
                            name = "BHA/BHT",
                            description = "Preservatives with potential endocrine-disrupting effects and classified as possible human carcinogens.",
                            warningLevel = 3
                        )
                    )
                }
            }
        }
        
        // Check additives
        productResponse.additivesTags?.let { additives ->
            additives.take(5).forEach { additive ->
                // Extract the additive code (e.g., "en:e330" becomes "E330")
                val code = additive.substringAfter(":")
                    .uppercase()
                    .replace("E", "E-")
                
                highlightedIngredients.add(
                    HighlightedIngredient(
                        name = "Additive $code",
                        description = getAdditiveDescription(code),
                        warningLevel = getAdditiveWarningLevel(code)
                    )
                )
            }
        }
        
        // Check for potentially problematic ingredients from analysis tags
        productResponse.ingredientsAnalysisTags?.forEach { tag ->
            when {
                tag.contains("palm-oil") -> {
                    highlightedIngredients.add(
                        HighlightedIngredient(
                            name = "Palm Oil",
                            description = "Palm oil is high in saturated fat and its production is linked to deforestation.",
                            warningLevel = 2
                        )
                    )
                }
                tag.contains("vegetarian") && tag.contains("no") -> {
                    highlightedIngredients.add(
                        HighlightedIngredient(
                            name = "Non-Vegetarian Ingredients",
                            description = "This product contains ingredients that are not suitable for vegetarians.",
                            warningLevel = 1
                        )
                    )
                }
                tag.contains("vegan") && tag.contains("no") -> {
                    highlightedIngredients.add(
                        HighlightedIngredient(
                            name = "Non-Vegan Ingredients",
                            description = "This product contains ingredients that are not suitable for vegans.",
                            warningLevel = 1
                        )
                    )
                }
                tag.contains("gluten") && !tag.contains("no") -> {
                    highlightedIngredients.add(
                        HighlightedIngredient(
                            name = "Contains Gluten",
                            description = "This product contains gluten, which should be avoided by those with celiac disease or gluten sensitivity.",
                            warningLevel = 2
                        )
                    )
                }
                tag.contains("sulfite") || tag.contains("sulphite") -> {
                    highlightedIngredients.add(
                        HighlightedIngredient(
                            name = "Contains Sulfites",
                            description = "Preservatives that can cause allergic reactions in sensitive individuals, especially those with asthma.",
                            warningLevel = 2
                        )
                    )
                }
            }
        }
        
        // Filter out duplicates (by name)
        val uniqueIngredients = highlightedIngredients.distinctBy { it.name }
        
        // If no highlighted ingredients were found, add a default entry
        if (uniqueIngredients.isEmpty()) {
            return listOf(
                HighlightedIngredient(
                    name = "No highlighted ingredients",
                    description = "No specific ingredients of concern were identified in this product.",
                    warningLevel = 0
                )
            )
        }
        
        return uniqueIngredients
    }
    
    private fun getAdditiveDescription(code: String): String {
        return when {
            code.contains("E-102") || code.contains("E-104") || code.contains("E-110") ||
            code.contains("E-122") || code.contains("E-124") || code.contains("E-129") -> 
                "Artificial color that may cause hyperactivity in sensitive individuals, especially children."
            
            code.contains("E-621") -> 
                "Monosodium glutamate (MSG), a flavor enhancer that may cause headaches, flushing, or sweating in some people."
            
            code.contains("E-951") -> 
                "Aspartame, an artificial sweetener that should be avoided by people with phenylketonuria (PKU)."
            
            code.contains("E-211") || code.contains("E-212") || code.contains("E-213") -> 
                "Benzoate preservative that may cause allergic reactions in some people and has been linked to hyperactivity."
            
            code.contains("E-250") || code.contains("E-251") || code.contains("E-252") -> 
                "Nitrate or nitrite preservative used in processed meats, which may form potentially carcinogenic compounds."
            
            else -> "Food additive that may affect some individuals. Research this specific additive for more information."
        }
    }
    
    private fun getAdditiveWarningLevel(code: String): Int {
        return when {
            // High concern additives (controversial or potentially harmful)
            code.contains("E-102") || code.contains("E-104") || code.contains("E-110") ||
            code.contains("E-122") || code.contains("E-124") || code.contains("E-129") ||
            code.contains("E-211") || code.contains("E-250") || code.contains("E-251") ||
            code.contains("E-252") || code.contains("E-621") || code.contains("E-951") -> 3
            
            // Medium concern additives
            code.contains("E-2") || code.contains("E-3") || code.contains("E-4") ||
            code.contains("E-5") -> 2
            
            // Low concern additives
            else -> 1
        }
    }
    
    private fun formatIngredients(productResponse: ProductResponse): String {
        // Start with the raw ingredients text
        val ingredientsText = productResponse.ingredientsText
        
        // Special handling for common products with known formats
        if (!ingredientsText.isNullOrBlank()) {
            // Convert additive codes in text to clearer format
            val enhancedText = enhanceIngredientsText(ingredientsText)
            
            // Process additives if they exist
            if (!productResponse.additivesTags.isNullOrEmpty()) {
                val additivesList = processAdditivesTags(productResponse.additivesTags)
                
                // If there are additives and they're not already in the text, append them
                if (additivesList.isNotEmpty() && !enhancedText.contains(additivesList.first(), ignoreCase = true)) {
                    return "$enhancedText\n\nAdditives: ${additivesList.joinToString(", ")}"
                }
                
                return enhancedText
            }
            
            return enhancedText
        }
        
        // If there's no ingredients text but there are ingredient objects
        if (!productResponse.ingredients.isNullOrEmpty()) {
            // Format ingredients from the ingredients list with percentages when available
            val formattedIngredients = productResponse.ingredients.mapNotNull { ingredient ->
                val text = ingredient.text ?: return@mapNotNull null
                
                // Add percentage if available
                val percentText = when {
                    ingredient.percent_estimate != null && ingredient.percent_estimate > 0 -> 
                        " (${ingredient.percent_estimate.toInt()}%)"
                    ingredient.percent_min != null && ingredient.percent_max != null -> 
                        " (${ingredient.percent_min.toInt()}-${ingredient.percent_max.toInt()}%)"
                    else -> ""
                }
                
                // Add vegan/vegetarian status if available
                val dietText = when {
                    ingredient.vegan == "no" -> " (non-vegan)"
                    ingredient.vegetarian == "no" -> " (non-vegetarian)"
                    else -> ""
                }
                
                // Add additive code if available
                val additiveText = ingredient.id?.let { id ->
                    if (id.startsWith("en:e") || id.startsWith("en:E")) {
                        " (${id.substringAfter(":").uppercase()})"
                    } else ""
                } ?: ""
                
                "$text$percentText$dietText$additiveText"
            }.joinToString(", ")
            
            return formattedIngredients
        }
        
        return "Ingredients information not available"
    }
    
    // Helper function to enhance ingredients text with better formatting for additives
    private fun enhanceIngredientsText(text: String): String {
        // Example formats: "colour(150d)", "acidity regulator(338)", "stabilizer (436)"
        // Step 1: Detect and format common patterns for additives with codes
        var enhancedText = text
        
        // Match patterns like "color(150d)" and replace with "color (E150d)"
        val additiveRegex = Regex("(colou?r|acidity regulator|stabiliz[eo]r|emulsifier|sweetener|preservative|flavou?r)\\s*\\(([^)]+)\\)", RegexOption.IGNORE_CASE)
        enhancedText = additiveRegex.replace(enhancedText) { matchResult ->
            val additiveType = matchResult.groupValues[1]
            val code = matchResult.groupValues[2]
            
            // Format the code to include 'E' if it's a number
            val formattedCode = if (code.first().isDigit() && !code.startsWith("E", ignoreCase = true)) {
                "E$code"
            } else {
                code
            }
            
            "$additiveType ($formattedCode)"
        }
        
        return enhancedText
    }
    
    // Helper function to process additives tags into a more readable format
    private fun processAdditivesTags(additivesTags: List<String>): List<String> {
        return additivesTags.map { tag ->
            // Convert tags like "en:e150d" to "E150d"
            val code = tag.substringAfter(":")
                .uppercase()
                .let { if (it.startsWith("E", ignoreCase = true)) it.uppercase() else "E$it" }
            
            // Add additive name if we know it
            when {
                code.contains("E150") -> "$code (Caramel color)"
                code.contains("E338") -> "$code (Phosphoric acid)"
                code.contains("E436") -> "$code (Polysorbate 65)"
                else -> code
            }
        }
    }
    
    private fun extractCompleteNutrients(nutriments: Nutriments?): Map<String, NutrientInfo> {
        val result = mutableMapOf<String, NutrientInfo>()
        
        if (nutriments == null) return result
        
        // Energy
        nutriments.energy_kcal_100g?.let {
            result["Energy"] = NutrientInfo(
                value = it,
                unit = nutriments.energy_unit ?: "kcal",
                per100g = true
            )
        } ?: nutriments.energy_kcal?.let {
            result["Energy"] = NutrientInfo(
                value = it,
                unit = nutriments.energy_unit ?: "kcal",
                per100g = false
            )
        }
        
        // Total Fat
        nutriments.fat_100g?.let {
            result["Fat"] = NutrientInfo(
                value = it,
                unit = nutriments.fat_unit ?: "g",
                per100g = true
            )
        }
        
        // Saturated fat - even if fat is 0, this might be present
        nutriments.saturatedFat100g?.let { satFat ->
            result["Saturated Fat"] = NutrientInfo(
                value = satFat,
                unit = "g",
                per100g = true
            )
        }
        
        // Trans fat - even if fat is 0, this might be present
        nutriments.transFat100g?.let { transFat ->
            result["Trans Fat"] = NutrientInfo(
                value = transFat,
                unit = "g",
                per100g = true
            )
        }
        
        // Carbohydrates
        nutriments.carbohydrates_100g?.let {
            result["Carbohydrates"] = NutrientInfo(
                value = it,
                unit = nutriments.carbohydrates_unit ?: "g",
                per100g = true
            )
        }
        
        // Sugars - even if carbs are 0, this might be present
        nutriments.sugars_100g?.let { sugars ->
            result["Sugars"] = NutrientInfo(
                value = sugars,
                unit = nutriments.sugars_unit ?: "g",
                per100g = true
            )
        }
        
        // Added sugars - especially important for soft drinks
        if (hasAddedSugars(nutriments)) {
            // If we have explicit added sugars data, use it
            val addedSugarsValue = nutriments.addedSugars100g ?: nutriments.sugars_100g ?: 0f
            result["Added Sugars"] = NutrientInfo(
                value = addedSugarsValue,
                unit = nutriments.sugars_unit ?: "g",
                per100g = true
            )
        }
        
        // Fiber
        nutriments.fiber_100g?.let { fiber ->
            result["Fiber"] = NutrientInfo(
                value = fiber,
                unit = nutriments.fiber_unit ?: "g",
                per100g = true
            )
        }
        
        // Proteins
        nutriments.proteins_100g?.let {
            result["Proteins"] = NutrientInfo(
                value = it,
                unit = nutriments.proteins_unit ?: "g",
                per100g = true
            )
        }
        
        // Salt
        nutriments.salt_100g?.let {
            result["Salt"] = NutrientInfo(
                value = it,
                unit = nutriments.salt_unit ?: "g",
                per100g = true
            )
        }
        
        // Sodium - might be available even if salt isn't
        nutriments.sodium_100g?.let { sodium ->
            result["Sodium"] = NutrientInfo(
                value = sodium,
                unit = "mg", // Usually measured in mg
                per100g = true
            )
        }
        
        // Caffeine - critical for soft drinks like Pepsi
        extractCaffeineInfo(nutriments)?.let {
            result["Caffeine"] = it
        }
        
        // Cholesterol
        nutriments.cholesterol_100g?.let {
            result["Cholesterol"] = NutrientInfo(
                value = it, 
                unit = nutriments.cholesterol_unit ?: "mg",
                per100g = true
            )
        }
        
        // Common additives in Pepsi-like products
        extractAdditivesInfo(nutriments).forEach { (name, info) ->
            result[name] = info
        }
        
        // Vitamins and minerals
        extractVitaminsAndMinerals(nutriments).forEach { (name, info) ->
            result[name] = info
        }
        
        return result
    }
    
    // Helper to extract caffeine information
    private fun extractCaffeineInfo(nutriments: Nutriments): NutrientInfo? {
        // Try common ways caffeine might be specified
        return when {
            nutriments.caffeine_100g != null -> {
                NutrientInfo(
                    value = nutriments.caffeine_100g,
                    unit = nutriments.caffeine_unit ?: "mg",
                    per100g = true
                )
            }
            else -> {
                // Look in Java reflection for any field containing "caffeine"
                findNutrientByNamePattern(nutriments, "caffeine")?.let { value ->
                    NutrientInfo(
                        value = value,
                        unit = "mg",
                        per100g = true
                    )
                }
            }
        }
    }
    
    // Helper to extract common additives in soft drinks
    private fun extractAdditivesInfo(nutriments: Nutriments): Map<String, NutrientInfo> {
        val additives = mutableMapOf<String, NutrientInfo>()
        
        // Phosphoric acid (E338) - common acidity regulator in colas
        nutriments.phosphorus100g?.let {
            additives["Phosphoric Acid (E338)"] = NutrientInfo(
                value = it,
                unit = "mg",
                per100g = true
            )
        }
        
        // Look for other common additives
        addCommonAdditives(additives, nutriments, "Acidity Regulator (E338)", "acidity|regulator|phosphoric|338")
        addCommonAdditives(additives, nutriments, "Caramel Color (E150d)", "colou?r|150|caramel")
        addCommonAdditives(additives, nutriments, "Stabilizer (E436)", "stabiliz[eo]r|436|polysorbate")
        
        return additives
    }
    
    // Helper to extract vitamins and minerals
    private fun extractVitaminsAndMinerals(nutriments: Nutriments): Map<String, NutrientInfo> {
        val result = mutableMapOf<String, NutrientInfo>()
        
        // Vitamin A
        nutriments.vitaminA100g?.let {
            result["Vitamin A"] = NutrientInfo(
                value = it,
                unit = "μg",
                per100g = true
            )
        }
        
        // Vitamin C
        nutriments.vitaminC100g?.let {
            result["Vitamin C"] = NutrientInfo(
                value = it,
                unit = "mg",
                per100g = true
            )
        }
        
        // Calcium
        nutriments.calcium_100g?.let {
            result["Calcium"] = NutrientInfo(
                value = it,
                unit = nutriments.calcium_unit ?: "mg",
                per100g = true
            )
        }
        
        // Iron
        nutriments.iron_100g?.let {
            result["Iron"] = NutrientInfo(
                value = it,
                unit = nutriments.iron_unit ?: "mg",
                per100g = true
            )
        }
        
        return result
    }
    
    // Helper to add common additives looking through field reflection
    private fun addCommonAdditives(
        additives: MutableMap<String, NutrientInfo>,
        nutriments: Nutriments,
        additiveName: String,
        pattern: String
    ) {
        if (!additives.containsKey(additiveName)) {
            findNutrientByNamePattern(nutriments, pattern)?.let { value ->
                additives[additiveName] = NutrientInfo(
                    value = value,
                    unit = determineUnitForAdditive(additiveName),
                    per100g = true
                )
            }
        }
    }
    
    // Helper to find a nutrient using Java reflection
    private fun findNutrientByNamePattern(nutriments: Nutriments, pattern: String): Float? {
        val regex = pattern.toRegex(RegexOption.IGNORE_CASE)
        
        nutriments.javaClass.declaredFields.forEach { field ->
            field.isAccessible = true
            
            if (field.name.matches(regex)) {
                val value = field.get(nutriments)
                if (value is Float) {
                    return value
                } else if (value is Number) {
                    return value.toFloat()
                } else if (value is String) {
                    return try {
                        value.toFloat()
                    } catch (e: Exception) {
                        null
                    }
                }
            }
        }
        
        return null
    }
    
    // Check if this nutrient set has added sugars info
    private fun hasAddedSugars(nutriments: Nutriments): Boolean {
        // Check for explicit added sugars field
        if (nutriments.addedSugars100g != null || nutriments.addedSugars != null) {
            return true
        }
        
        // For soft drinks like Pepsi, all sugars are typically added
        if (nutriments.sugars_100g != null) {
            return true
        }
        
        return false
    }
    
    // Extension function to determine the appropriate unit for an additive
    private fun determineUnitForAdditive(key: String): String {
        return when {
            key.contains("caffeine") -> "mg"
            key.contains("phosphate") || key.contains("phosphorus") -> "mg"
            key.contains("acid") -> "mg"
            key.contains("stabilizer") || key.contains("stabiliser") || 
            key.contains("regulator") -> "mg"
            else -> ""
        }
    }
    
    /**
     * Extracts comprehensive data from a product for Gemini analysis
     * Includes ingredients, nutrition facts, allergens, additives, and other relevant information
     */
    fun extractProductDataForGeminiAnalysis(productResponse: ProductResponse): Map<String, Any> {
        val dataMap = mutableMapOf<String, Any>()
        
        // Basic product information
        dataMap["product_name"] = productResponse.productName ?: productResponse.productNameEn ?: "Unknown Product"
        dataMap["brands"] = productResponse.brands ?: "Unknown Brand"
        dataMap["code"] = productResponse.id ?: "Unknown Barcode"
        dataMap["quantity"] = "Unknown Quantity" // Not in the model
        dataMap["packaging"] = "Unknown Packaging" // Not in the model
        dataMap["categories"] = "Unknown Categories" // Not in the model
        
        // Ingredients information
        dataMap["ingredients_text"] = productResponse.ingredientsText ?: "Unknown Ingredients"
        
        // Extract detailed ingredients if available
        val detailedIngredients = productResponse.ingredients?.mapNotNull { ingredient ->
            ingredient.text?.let { text ->
                mapOf(
                    "name" to text,
                    "vegetarian" to (ingredient.vegetarian ?: "unknown"),
                    "vegan" to (ingredient.vegan ?: "unknown"),
                    "from_palm_oil" to false // Not in the model
                )
            }
        }
        if (!detailedIngredients.isNullOrEmpty()) {
            dataMap["detailed_ingredients"] = detailedIngredients
        }
        
        // Nutritional information
        productResponse.nutriments?.let { nutriments ->
            val nutritionMap = mutableMapOf<String, Any>()
            
            // Energy values
            nutriments.energy_kcal_100g?.let { nutritionMap["energy_kcal_100g"] = it }
            nutriments.energy_100g?.let { nutritionMap["energy_100g"] = it }
            
            // Macronutrients
            nutriments.carbohydrates_100g?.let { nutritionMap["carbohydrates_100g"] = it }
            nutriments.sugars_100g?.let { nutritionMap["sugars_100g"] = it }
            nutriments.fat_100g?.let { nutritionMap["fat_100g"] = it }
            nutriments.saturatedFat100g?.let { nutritionMap["saturated_fat_100g"] = it }
            nutriments.transFat100g?.let { nutritionMap["trans_fat_100g"] = it }
            nutriments.proteins_100g?.let { nutritionMap["proteins_100g"] = it }
            nutriments.fiber_100g?.let { nutritionMap["fiber_100g"] = it }
            
            // Salt and sodium
            nutriments.salt_100g?.let { nutritionMap["salt_100g"] = it }
            nutriments.sodium_100g?.let { nutritionMap["sodium_100g"] = it }
            
            // Other nutrients
            nutriments.caffeine_100g?.let { nutritionMap["caffeine_100g"] = it }
            nutriments.cholesterol_100g?.let { nutritionMap["cholesterol_100g"] = it }
            nutriments.alcohol?.let { nutritionMap["alcohol"] = it }
            
            dataMap["nutriments"] = nutritionMap
        }
        
        // Nutrition and health scores
        productResponse.nutriscoreGrade?.let { dataMap["nutriscore_grade"] = it }
        productResponse.novaGroup?.let { dataMap["nova_group"] = it }
        dataMap["ecoscore"] = "Unknown" // Not in the model
        
        // Allergens and additives - these aren't in the model as fields
        dataMap["allergens"] = "Unknown"
        
        // Use the tags which are in the model
        productResponse.additivesTags?.let { dataMap["additives_tags"] = it }
        
        // Labels - not in the model
        dataMap["labels"] = "Unknown"
        productResponse.ingredientsAnalysisTags?.let { dataMap["analysis_tags"] = it }
        
        // Format and store allergens, additives, and labels for friendly display
        val formattedAllergens = "None listed" // No allergens tag in the model
        
        @Suppress("UNCHECKED_CAST")
        val formattedAdditives = productResponse.additivesTags?.let { tags ->
            tags.joinToString(", ") { tag ->
                val code = tag.substringAfter(":")
                if (code.startsWith("e", ignoreCase = true)) {
                    "E${code.substring(1).uppercase()}" 
                } else {
                    code.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                }
            }
        } ?: "None listed"
        
        val formattedLabels = productResponse.ingredientsAnalysisTags?.joinToString(", ") { tag ->
            tag.substringAfter(":").replace("-", " ")
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        } ?: "None listed"
        
        // Store the formatted values
        dataMap["formatted_allergens"] = formattedAllergens
        dataMap["formatted_additives"] = formattedAdditives  
        dataMap["formatted_labels"] = formattedLabels
        
        return dataMap
    }

    /**
     * Retrieves the raw product response from the API without mapping to Product
     */
    suspend fun getRawProductResponse(barcode: String): ProductResponse? {
        return withContext(Dispatchers.IO) {
            try {
                val response = openFoodFactsService.getProductByBarcode(barcode)
                
                if (response.isSuccessful && response.body()?.product != null) {
                    response.body()!!.product
                } else {
                    null
                }
            } catch (e: Exception) {
                null
            }
        }
    }
} 