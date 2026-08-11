package com.example.toxitracker.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.repositories.ScanHistoryRepository
import com.example.toxitracker.utils.FirebaseAuthManager
import com.example.toxitracker.utils.GeminiApiManager
import com.example.toxitracker.viewmodel.ProductDetailsViewModel
import com.example.toxitracker.viewmodel.ViewModelFactory
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.*
import android.widget.Toast
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import android.util.Log
import com.example.toxitracker.models.ScanHistory
import com.example.toxitracker.repositories.SavedProductRepository
import com.example.toxitracker.models.SavedProduct
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import com.example.toxitracker.utils.rememberTranslatedText
import com.example.toxitracker.navigation.Screen
import androidx.compose.foundation.BorderStroke
import com.example.toxitracker.navigation.Screen.Companion.createRoute

// These are the colors needed for this screen
// Define color constants here to avoid conflicts with ProductDetailsScreen.kt
val ModernOrange = Color(0xFFF5B041)
val ModernLightRed = Color(0xFFFADBD8)
val ModernLightGreen = Color(0xFFE8F8F5)
val ModernLightYellow = Color(0xFFFEF9E7)
val ModernLightPurple = Color(0xFFF5EEF8)
val ModernLightPink = Color(0xFFFDEDEC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductAnalysisScreen(
    navController: NavHostController,
    barcode: String,
    fromScanHistory: Boolean = false,  // Whether this analysis is opened from history
    scanHistoryId: String? = null      // The ID of the scan history item if coming from history
) {
    val context = LocalContext.current
    val authManager = remember { FirebaseAuthManager(context) }
    val geminiApiManager = remember { GeminiApiManager() }
    val scanHistoryRepository = remember { ScanHistoryRepository() }
    val detailsViewModel: ProductDetailsViewModel = viewModel(
        factory = ViewModelFactory(context.applicationContext as android.app.Application)
    )
    val coroutineScope = rememberCoroutineScope()
    
    // UI state
    var productData by remember { mutableStateOf<Map<String, Any>?>(null) }
    var userHealthProfile by remember { mutableStateOf<Map<String, Any>?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var productAnalysis by remember { mutableStateOf<JSONObject?>(null) }
    var existingScanId by remember { mutableStateOf<String?>(scanHistoryId) }
    // We set hasSaved to true by default since we no longer save to history
    var hasSaved by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var isProductSaved by remember { mutableStateOf(false) }
    val savedProductRepository = remember { SavedProductRepository() }

    // Function to fetch product details and user health profile, then analyze with Gemini
    LaunchedEffect(barcode) {
        try {
            withContext(Dispatchers.IO) {
                // 1. Get current user to access their health profile
                val currentUser = authManager.getCurrentUser()
                if (currentUser == null) {
                    errorMessage = "User not logged in"
                    isLoading = false
                    return@withContext
                }

                // If we don't have a scan history ID from the parameter, check if there's already a history entry for this barcode
                val userId = currentUser.uid
                if (!fromScanHistory && existingScanId == null) {
                    try {
                        val historyResult = scanHistoryRepository.getUserHistory(userId)
                        historyResult.getOrNull()?.forEach { scan ->
                            if (scan.barcode == barcode) {
                                existingScanId = scan.id
                                hasSaved = true
                                return@forEach
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("ProductAnalysisScreen", "Error checking for existing history: ${e.message}")
                    }
                }

                // 2. Fetch product details
                val productDetailsResult = detailsViewModel.getProductDetails(barcode)
                val fetchedProductData = productDetailsResult.getOrNull()
                
                if (fetchedProductData == null) {
                    errorMessage = "Failed to load product details"
                    isLoading = false
                    return@withContext
                }
                
                // Update the outer productData state
                productData = fetchedProductData
                
                // Check if product exists
                val productExists = productData?.get("exists") as? Boolean ?: false
                if (!productExists) {
                    errorMessage = "Product not found in database"
                    isLoading = false
                    return@withContext
                }
                
                // 3. Fetch user health profile
                val firestore = Firebase.firestore
                val healthProfileDoc = try {
                    firestore.collection("users")
                        .document(userId)
                        .collection("healthProfile")
                        .document("profile")
                        .get()
                        .await()
                } catch (e: Exception) {
                    errorMessage = "Failed to load health profile: ${e.message}"
                    isLoading = false
                    return@withContext
                }
                
                if (!healthProfileDoc.exists()) {
                    errorMessage = "Health profile not found"
                    isLoading = false
                    return@withContext
                }
                
                // 4. Extract health profile data
                val age = healthProfileDoc.getLong("age")?.toInt() ?: 0
                val gender = healthProfileDoc.getString("gender") ?: ""
                val foodAllergies = healthProfileDoc.get("foodAllergies") as? List<String> ?: emptyList()
                val healthConditions = healthProfileDoc.get("healthConditions") as? List<String> ?: emptyList()
                val deficiencies = healthProfileDoc.get("deficiencies") as? List<String> ?: emptyList()
                val dietaryPreferences = healthProfileDoc.get("dietaryPreferences") as? List<String> ?: emptyList()
                val fitnessGoals = healthProfileDoc.get("fitnessGoals") as? List<String> ?: emptyList()
                val activityLevel = healthProfileDoc.getString("activityLevel") ?: ""
                val specialConditions = healthProfileDoc.get("specialConditions") as? List<String> ?: emptyList()
                
                // 5. Extract product data
                val localProductData = productData!! // Use non-null assertion since we've already checked it's not null
                val productName = localProductData["name"] as? String ?: "Unknown Product"
                val productBrand = localProductData["brand"] as? String ?: "Unknown Brand"
                val category = localProductData["category"] as? String ?: "Unknown Category"
                val ingredients = localProductData["ingredients"] as? String ?: "Not available"
                val dietaryType = localProductData["dietaryType"] as? String ?: "Unknown"
                val healthScore = (localProductData["healthScore"] as? Number)?.toInt() ?: 0
                
                @Suppress("UNCHECKED_CAST")
                val nutritionalInfo = localProductData["nutritionalInfo"] as? Map<String, String> ?: emptyMap()
                
                // 6. Create a prompt for Gemini that includes:
                //    - Complete product details
                //    - Complete user's health profile
                val prompt = """
                    Analyze this product and the user's health profile:
                    
                    PRODUCT DETAILS:
                    - Barcode: $barcode
                    - Name: $productName
                    - Brand: $productBrand
                    - Category: $category
                    - Ingredients: $ingredients
                    - Dietary Type: $dietaryType
                    - Health Score: $healthScore
                    
                    Nutritional Information:
                    ${nutritionalInfo.entries.joinToString("\n") { "- ${it.key}: ${it.value}" }}
                    
                    USER HEALTH PROFILE:
                    - Age: $age
                    - Gender: $gender
                    - Activity Level: $activityLevel
                    - Food Allergies: ${foodAllergies.joinToString(", ")}
                    - Health Conditions: ${healthConditions.joinToString(", ")}
                    - Nutritional Deficiencies: ${deficiencies.joinToString(", ")}
                    - Dietary Preferences: ${dietaryPreferences.joinToString(", ")}
                    - Fitness Goals: ${fitnessGoals.joinToString(", ")}
                    - Special Conditions: ${specialConditions.joinToString(", ")}
                    
                    Provide a comprehensive analysis in the following JSON format ONLY:
                    
                    {
                      "analysis": {
                        "safety": {
                          "allergen_warnings": [
                            {
                              "type": "allergen_type",
                              "severity": "high/medium/low",
                              "component": "specific_ingredient",
                              "action": "avoid/limit/monitor"
                            }
                          ],
                          "condition_risks": [
                            {
                              "condition": "health_condition",
                              "concern": "specific_concern",
                              "per_serving": "amount",
                              "threshold": "recommended_limit"
                            }
                          ]
                        },
                        "nutrition": {
                          "pros": [
                            {
                              "nutrient": "nutrient_name",
                              "amount": "quantity",
                              "benefit": "specific_benefit"
                            }
                          ],
                          "cons": [
                            {
                              "nutrient": "nutrient_name",
                              "amount": "quantity",
                              "risk": "specific_risk"
                            }
                          ]
                        },
                        "recommendations": {
                          "verdict": "recommended/conditionally_recommended/not_recommended",
                          "alternatives": [
                            {
                              "name": "alternative_product",
                              "type": "alternative_type",
                              "benefits": "specific_benefits"
                            }
                          ],
                          "usage_guidelines": [
                            {
                              "type": "guideline_type",
                              "value": "guideline_recommendation"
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
                            "amount": "quantity",
                            "evaluation": "evaluation_text" 
                          }
                        ]
                      }
                    }
                    
                    DO NOT include explanations, just return the valid JSON.
                """.trimIndent()

                // 7. Call Gemini API
                val response = geminiApiManager.generateContent(prompt)
                
                // 8. Parse the JSON from the Gemini response
                try {
                    // The response from Gemini might contain explanations or backticks
                    // We'll try to extract just the JSON part
                    val jsonPattern = """\{.*\}""".toRegex(RegexOption.DOT_MATCHES_ALL)
                    val match = jsonPattern.find(response)
                    
                    val jsonStr = if (match != null) {
                        match.value
                    } else {
                        // If we couldn't extract JSON, try the whole response
                        response.trim()
                    }
                    
                    // Translate the JSON response
                    val translatedJsonStr = geminiApiManager.translateGeminiResponse(jsonStr, context)
                    
                    val jsonObject = JSONObject(translatedJsonStr)
                    productAnalysis = jsonObject  // Update the outer state variable
                    
                    // 9. Save or update the analysis in history
                    isSaving = true
                    try {
                        // Extract required data for saving to history
                        val analysis = jsonObject.optJSONObject("analysis")
                        if (analysis != null) {
                            val scores = analysis.optJSONObject("scores")
                            val recommendations = analysis.optJSONObject("recommendations")
                            val overallScore = scores?.optInt("overall", 0) ?: 0
                            val verdict = recommendations?.optString("verdict", "") ?: ""
                            
                            // Get product image URL
                            val localProductData = productData // Safe because we already checked it's not null above
                            if (localProductData != null) {
                                val productImages = localProductData["parsedImages"] as? Map<String, Any>
                                val imageUrl = productImages?.get("product") as? String
                                
                                val productName = localProductData["name"] as? String ?: "Unknown Product"
                                val productBrand = localProductData["brand"] as? String ?: "Unknown Brand"
                                
                                // If we have a scan ID and a current user, update the scan record
                                val userId = authManager.getCurrentUser()?.uid
                                if (userId != null && existingScanId != null) {
                                    isSaving = true
                                    
                                    // Update the existing scan with new analysis data
                                    val updateResult = scanHistoryRepository.updateScanWithAnalysis(
                                        userId = userId,
                                        scanId = existingScanId!!,
                                        overallScore = overallScore,
                                        verdict = verdict,
                                        analysisJson = jsonObject.toString()
                                    )
                                    
                                    updateResult.fold(
                                        onSuccess = {
                                            Log.d("ProductAnalysisScreen", "Successfully updated scan record with analysis")
                                            hasSaved = true
                                            isSaving = false
                                        },
                                        onFailure = { error ->
                                            Log.e("ProductAnalysisScreen", "Failed to update scan: ${error.message}")
                                            isSaving = false
                                            // We still set hasSaved to true to prevent redundant saving attempts
                                            hasSaved = true
                                        }
                                    )
                                } else {
                                    // No existing scan ID, just mark as saved
                                    hasSaved = true
                                    Log.d("ProductAnalysisScreen", "No scan ID or user available to update")
                                }
                            } else {
                                // Product data missing but we don't save to history anymore
                                hasSaved = true  // Prevent save button from showing
                                Log.d("ProductAnalysisScreen", "Product data not available - not saving to history")
                            }
                        } else {
                            // Analysis parsing failed but we don't save to history anymore
                            hasSaved = true  // Prevent save button from showing
                            Log.d("ProductAnalysisScreen", "Analysis parsing had issues - not saving to history")
                        }
                    } catch (e: Exception) {
                        // Log error but don't fail the entire analysis
                        println("Analysis process had an issue: ${e.message}")
                    } finally {
                        isSaving = false
                    }
                    
                    isLoading = false
                } catch (e: Exception) {
                    errorMessage = "Failed to parse Gemini response: ${e.message}"
                    isLoading = false
                }
            }
        } catch (e: Exception) {
            errorMessage = "Error analyzing product: ${e.message}"
            isLoading = false
        }
    }

    // Check if the product is already saved when the screen loads
    LaunchedEffect(barcode) {
        try {
            withContext(Dispatchers.IO) {
                // Get current user
                val currentUser = authManager.getCurrentUser()
                if (currentUser == null) {
                    return@withContext
                }

                // Check if product is already saved by this user
                val checkResult = savedProductRepository.isProductSaved(
                    userId = currentUser.uid,
                    barcode = barcode,
                    sourceType = "analysis"
                )
                
                checkResult.getOrNull()?.let { saved ->
                    isProductSaved = saved
                }
            }
        } catch (e: Exception) {
            Log.e("ProductAnalysisScreen", "Error checking if product is saved", e)
        }
    }

    // Function to save product analysis
    fun saveProductAnalysis() {
        coroutineScope.launch {
            try {
                // Get current user
                val currentUser = authManager.getCurrentUser() ?: return@launch
                
                if (isSaving) return@launch
                isSaving = true
                
                Log.d("ProductAnalysisScreen", "Starting save process for barcode: $barcode")
                Log.d("ProductAnalysisScreen", "productData is ${if (productData != null) "available" else "null"}")
                Log.d("ProductAnalysisScreen", "productAnalysis is ${if (productAnalysis != null) "available" else "null"}")
                
                if (productData == null) {
                    Log.e("ProductAnalysisScreen", "Cannot save product - product data not available")
                    Toast.makeText(context, "Cannot save - product data not loaded yet", Toast.LENGTH_SHORT).show()
                    isSaving = false
                    return@launch
                }
                
                if (productAnalysis == null) {
                    Log.e("ProductAnalysisScreen", "Cannot save product - analysis not available")
                    Toast.makeText(context, "Cannot save - analysis not completed yet", Toast.LENGTH_SHORT).show()
                    isSaving = false
                    return@launch
                }
                
                // Create a local copy that can be safely cast
                val localProductData = productData!!
                val localAnalysis = productAnalysis!!
                
                // Extract necessary data for the saved product
                val productName = localProductData["name"] as? String ?: "Unknown Product"
                val productBrand = localProductData["brand"] as? String ?: "Unknown Brand"
                val productCategory = localProductData["category"] as? String ?: "Unknown Category"
                val healthScore = (localProductData["healthScore"] as? Number)?.toInt() ?: 0
                val ingredientsText = localProductData["ingredients"] as? String
                val imageUrl = localProductData["imageUrl"] as? String
                val nutritionalInfo = localProductData["nutritionalInfo"] as? Map<String, String> ?: mapOf()
                
                Log.d("ProductAnalysisScreen", "Preparing to save product: $productName, imageUrl: $imageUrl")
                
                // Create saved product object
                val savedProduct = SavedProduct(
                    userId = currentUser.uid,
                    barcode = barcode,
                    productName = productName, 
                    brand = productBrand,
                    category = productCategory,
                    healthScore = healthScore,
                    ingredientsText = ingredientsText,
                    imageUrl = imageUrl,
                    nutritionalInfo = nutritionalInfo,
                    analysisJson = localAnalysis.toString(),
                    sourceType = "analysis"
                )
                
                // Save to repository
                val result = savedProductRepository.saveProduct(currentUser.uid, savedProduct)
                
                result.fold(
                    onSuccess = { 
                        Log.d("ProductAnalysisScreen", "Product saved successfully with ID: $it")
                        isProductSaved = true
                        Toast.makeText(context, "Product saved successfully", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { e ->
                        Log.e("ProductAnalysisScreen", "Failed to save product: ${e.message}", e)
                        Toast.makeText(context, "Error saving product: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                )
                
                isSaving = false
            } catch (e: Exception) {
                Log.e("ProductAnalysisScreen", "Error saving product", e)
                Toast.makeText(context, "Error saving product: ${e.message}", Toast.LENGTH_SHORT).show()
                isSaving = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(rememberTranslatedText("Product Analysis")) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = rememberTranslatedText("Back")
                        )
                    }
                },
                actions = {
                    if (productAnalysis != null) {
                    IconButton(
                            onClick = { 
                                if (!isProductSaved) {
                                    // Save analysis
                                    coroutineScope.launch {
                                        if (isSaving) return@launch
                                        isSaving = true
                                        
                                        try {
                                            // Get current user
                                            val currentUser = authManager.getCurrentUser()
                                            if (currentUser == null) {
                                                Toast.makeText(context, getTranslatedText("User not logged in"), Toast.LENGTH_SHORT).show()
                                                isSaving = false
                                                return@launch
                                            }
                                            
                                            if (productData == null) {
                                                Toast.makeText(context, getTranslatedText("Cannot save - product data not loaded yet"), Toast.LENGTH_SHORT).show()
                                                isSaving = false
                                                return@launch
                                            }
                                            
                                            if (productAnalysis == null) {
                                                Toast.makeText(context, getTranslatedText("Cannot save - analysis not completed yet"), Toast.LENGTH_SHORT).show()
                                                isSaving = false
                                                return@launch
                                            }
                                            
                                            // Create local copies that can be safely cast
                                            val localProductData = productData!!
                                            val localProductAnalysis = productAnalysis!!
                                            
                                            // Extract necessary data
                                            val productName = localProductData["name"] as? String ?: getTranslatedText("Unknown Product")
                                            val productBrand = localProductData["brand"] as? String ?: getTranslatedText("Unknown Brand")
                                            val productCategory = localProductData["category"] as? String ?: getTranslatedText("Unknown Category")
                                            val productScore = (localProductData["healthScore"] as? Number)?.toInt() ?: 0
                                            val productImage = localProductData["imageUrl"] as? String
                                            
                                            // Get verdict from analysis
                                            val verdict = localProductAnalysis.optJSONObject("analysis")
                                                ?.optJSONObject("recommendations")
                                                ?.optString("verdict", "unknown")
                                            
                                            // Create saved product object
                                            val savedProduct = SavedProduct(
                                                userId = currentUser.uid,
                                                barcode = barcode,
                                                productName = productName, 
                                                brand = productBrand,
                                                category = productCategory,
                                                healthScore = productScore,
                                                imageUrl = productImage,
                                                analysisJson = localProductAnalysis.toString(),
                                                sourceType = "analysis"
                                            )
                                            
                                            // Save to repository
                                            val result = savedProductRepository.saveProduct(currentUser.uid, savedProduct)
                                            
                                            result.fold(
                                                onSuccess = { 
                                                    isProductSaved = true
                                                    Toast.makeText(context, getTranslatedText("Analysis saved successfully"), Toast.LENGTH_SHORT).show()
                                                },
                                                onFailure = { e ->
                                                    Toast.makeText(context, getTranslatedText("Error saving analysis: ${e.message}"), Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                        } catch (e: Exception) {
                                            Toast.makeText(context, getTranslatedText("Failed to save analysis: ${e.localizedMessage}"), Toast.LENGTH_SHORT).show()
                                        } finally {
                                            isSaving = false
                                        }
                                    }
                        } else {
                                    Toast.makeText(context, getTranslatedText("This analysis is already saved"), Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isProductSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = rememberTranslatedText("Save analysis"),
                                tint = if (isProductSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        floatingActionButton = {
            // Family Analysis Button
            if (productAnalysis != null) {
                ExtendedFloatingActionButton(
                    onClick = {
                        navController.navigate("family_product_analysis/$barcode")
                    },
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.robot),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    text = {
                        Text(
                            text = rememberTranslatedText("Family Analysis"),
                            fontWeight = FontWeight.Medium
                        )
                    },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = errorMessage ?: "Unknown error",
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = { 
                                isLoading = true
                                errorMessage = null
                                // Re-trigger LaunchedEffect by creating a new key
                                val newBarcode = "$barcode-retry-${UUID.randomUUID()}"
                                navController.navigate("product_analysis/$newBarcode") {
                                    popUpTo("product_analysis/$barcode") { inclusive = true }
                                }
                            }
                        ) {
                            Text("Retry Analysis")
                        }
                    }
                }
                isSaving -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .align(Alignment.TopCenter)
                    ) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    
                    // Continue showing analysis content below
                    if (productAnalysis != null) {
                        val analysis = productAnalysis!!.optJSONObject("analysis")
                        if (analysis != null) {
                            // Show analysis content...
                            // ... existing analysis display code
                        }
                    }
                }
                productAnalysis != null -> {
                    val analysis = productAnalysis!!.optJSONObject("analysis")
                    if (analysis != null) {
                        val scores = analysis.optJSONObject("scores")
                        val safety = analysis.optJSONObject("safety")
                        
                        // We no longer show the "Analysis saved to history" message
                        // since we don't save analysis to history anymore
                        
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                        ) {
                            // Overall score card
                            if (scores != null) {
                                ScoreCard(scores)
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Safety warnings
                            if (safety != null) {
                                SafetyWarnings(safety)
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Nutrition analysis
                            analysis.optJSONObject("nutrition")?.let { nutrition ->
                                NutritionAnalysis(nutrition)
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Recommendations
                            analysis.optJSONObject("recommendations")?.let { recommendations ->
                                Recommendations(recommendations)
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Detailed nutrition
                            analysis.optJSONArray("detailed_nutrition")?.let { detailedNutrition ->
                                DetailedNutrition(detailedNutrition)
                            }
                        }
                    } else {
                        Text(
                            text = "Invalid analysis data",
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScoreCard(
    scores: JSONObject
) {
    val overallScore = scores.optInt("overall", 0)
    val breakdown = scores.optJSONObject("breakdown")
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Overall score circle
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = when {
                                overallScore >= 80 -> listOf(com.example.toxitracker.screens.ModernGreen, com.example.toxitracker.screens.ModernGreen.copy(alpha = 0.7f))
                                overallScore >= 60 -> listOf(com.example.toxitracker.screens.ModernBlue, com.example.toxitracker.screens.ModernBlue.copy(alpha = 0.7f))
                                overallScore >= 40 -> listOf(com.example.toxitracker.screens.ModernYellow, com.example.toxitracker.screens.ModernYellow.copy(alpha = 0.7f))
                                overallScore >= 20 -> listOf(ModernOrange, ModernOrange.copy(alpha = 0.7f))
                                else -> listOf(com.example.toxitracker.screens.ModernRed, com.example.toxitracker.screens.ModernRed.copy(alpha = 0.7f))
                            }
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = overallScore.toString(),
                        color = Color.White,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Score",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Overall Score",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = com.example.toxitracker.screens.ModernDarkText,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            if (breakdown != null) {
                Text(
                    text = "Score Breakdown",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = com.example.toxitracker.screens.ModernDarkText
                    ),
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(bottom = 8.dp)
                )
                
                // First Row of Scores
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Safety Score
                    ScoreCardItem(
                        title = "Safety",
                        score = breakdown.optInt("safety", 0),
                        iconRes = R.drawable.ic_warning,
                        iconTint = com.example.toxitracker.screens.ModernRed,
                        backgroundColor = com.example.toxitracker.screens.ModernLightRed,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Macro Fit Score
                    ScoreCardItem(
                        title = "Macro Fit",
                        score = breakdown.optInt("macro_fit", 0),
                        iconRes = R.drawable.ic_check,
                        iconTint = com.example.toxitracker.screens.ModernGreen,
                        backgroundColor = com.example.toxitracker.screens.ModernLightGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Second Row of Scores
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Micro Fit Score
                    ScoreCardItem(
                        title = "Micro Fit",
                        score = breakdown.optInt("micro_fit", 0),
                        iconRes = R.drawable.ic_leaf,
                        iconTint = com.example.toxitracker.screens.ModernYellow,
                        backgroundColor = com.example.toxitracker.screens.ModernLightYellow,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Processing Score
                    ScoreCardItem(
                        title = "Processing",
                        score = breakdown.optInt("processing", 0),
                        iconRes = R.drawable.ic_health_profile,
                        iconTint = com.example.toxitracker.screens.ModernPurple,
                        backgroundColor = com.example.toxitracker.screens.ModernLightPurple,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun ScoreCardItem(
    title: String,
    score: Int,
    iconRes: Int,
    iconTint: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "$score",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = com.example.toxitracker.screens.ModernDarkText
            )
            
            Text(
                text = title,
                fontSize = 12.sp,
                color = com.example.toxitracker.screens.ModernDarkText.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun SafetyWarnings(
    safety: JSONObject
) {
    val allergenWarnings = safety.optJSONArray("allergen_warnings")
    val conditionRisks = safety.optJSONArray("condition_risks")
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Safety Alerts",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 8.dp)
        )
        
        // Allergen Warnings
        if (allergenWarnings != null && allergenWarnings.length() > 0) {
            for (i in 0 until allergenWarnings.length()) {
                val warning = allergenWarnings.getJSONObject(i)
                AlertCard(
                    title = "Allergen: ${warning.getString("type")}",
                    description = "Contains ${warning.getString("component")}. ${warning.getString("action").capitalize(Locale.getDefault())}.",
                    severity = warning.getString("severity")
                )
            }
        }
        
        // Condition Risks
        if (conditionRisks != null && conditionRisks.length() > 0) {
            for (i in 0 until conditionRisks.length()) {
                val risk = conditionRisks.getJSONObject(i)
                AlertCard(
                    title = "Health Condition: ${risk.getString("condition")}",
                    description = "${risk.getString("concern").capitalize(Locale.getDefault())}: ${risk.getString("per_serving")} (Threshold: ${risk.getString("threshold")})",
                    severity = "medium"
                )
            }
        }
    }
}

@Composable
fun NutritionAnalysis(
    nutrition: JSONObject
) {
    val pros = nutrition.optJSONArray("pros")
    val cons = nutrition.optJSONArray("cons")
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Nutrition Analysis",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 8.dp)
        )
        
        // Pros
        if (pros != null && pros.length() > 0) {
            for (i in 0 until pros.length()) {
                val pro = pros.getJSONObject(i)
                NutritionCard(
                    nutrient = "${pro.getString("nutrient").capitalize(Locale.getDefault())}: ${pro.getString("amount")}",
                    description = pro.getString("benefit"),
                    isPositive = true
                )
            }
        }
        
        // Cons
        if (cons != null && cons.length() > 0) {
            for (i in 0 until cons.length()) {
                val con = cons.getJSONObject(i)
                NutritionCard(
                    nutrient = "${con.getString("nutrient").capitalize(Locale.getDefault())}: ${con.getString("amount")}",
                    description = con.getString("risk"),
                    isPositive = false
                )
            }
        }
        
        Divider(
            color = Color.LightGray,
            thickness = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
    }
}

@Composable
fun Recommendations(
    recommendations: JSONObject
) {
    val verdict = recommendations.optString("verdict", "")
    val alternatives = recommendations.optJSONArray("alternatives")
    val usageGuidelines = recommendations.optJSONArray("usage_guidelines")
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Recommendations",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 8.dp)
        )
        
        Text(
            text = "Verdict: $verdict",
            fontSize = 14.sp,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 8.dp)
        )
        
        // Usage Guidelines
        if (usageGuidelines != null && usageGuidelines.length() > 0) {
            for (i in 0 until usageGuidelines.length()) {
                val guideline = usageGuidelines.getJSONObject(i)
                GuidelineItem(
                    title = "${guideline.getString("type").capitalize(Locale.getDefault())}: ${guideline.getString("value")}",
                    iconRes = R.drawable.ic_info
                )
            }
        }
        
        // Recommended Alternative
        if (alternatives != null && alternatives.length() > 0) {
            for (i in 0 until alternatives.length()) {
                val alternative = alternatives.getJSONObject(i)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF5F5F5)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = alternative.getString("name"),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${alternative.getString("type").capitalize(Locale.getDefault())}",
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Benefits: ${alternative.getString("benefits")}",
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailedNutrition(
    detailedNutrition: JSONArray
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Detailed Nutrition Analysis",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 8.dp)
        )
        
        for (i in 0 until detailedNutrition.length()) {
            val nutrient = detailedNutrition.getJSONObject(i)
            val nutrientName = nutrient.getString("nutrient").capitalize(Locale.getDefault())
            val amount = nutrient.getString("amount")
            val evaluation = nutrient.getString("evaluation")
            
            // Determine if positive based on evaluation text
            val isPositive = !evaluation.contains("exceed") && 
                            !evaluation.contains("high") &&
                            !evaluation.contains("low") &&
                            !evaluation.contains("risk") &&
                            !evaluation.contains("avoid")
            
            NutritionCard(
                nutrient = "$nutrientName: $amount",
                description = evaluation,
                isPositive = isPositive
            )
        }
    }
}

@Composable
fun AlertCard(
    title: String,
    description: String,
    severity: String
) {
    val backgroundColor = when (severity) {
        "high" -> Color(0xFFFFE6E6)
        "medium" -> Color(0xFFFFF3E0)
        else -> Color(0xFFE3F2FD)
    }
    
    val iconTint = when (severity) {
        "high" -> Color.Red
        "medium" -> Color(0xFFFFA000)
        else -> Color.Blue
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(
                    id = when (severity) {
                        "high" -> R.drawable.ic_warning
                        else -> R.drawable.ic_info
                    }
                ),
                contentDescription = "Alert",
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun NutritionCard(
    nutrient: String,
    description: String,
    isPositive: Boolean
) {
    val backgroundColor = if (isPositive) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
    val iconTint = if (isPositive) Color.Green else Color.Red
    val iconRes = if (isPositive) R.drawable.ic_check else R.drawable.ic_warning
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = "Nutrition",
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Text(
                    text = nutrient,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun GuidelineItem(
    title: String,
    iconRes: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = "Guideline",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Text(text = title)
    }
}

@Composable
fun ProductAnalysisContent(
    productData: Map<String, Any>,
    analysisData: JSONObject
) {
    val scrollState = rememberScrollState()
    
    // Extract data from JSON before using in composables
    // For recommendations section
    val recommendationsObj = try {
        analysisData.getJSONObject("analysis").getJSONObject("recommendations")
    } catch (e: Exception) {
        null
    }
    
    val verdict = if (recommendationsObj != null) {
        try { 
            recommendationsObj.getString("verdict") 
        } catch (e: Exception) { 
            "unknown" 
        }
    } else {
        "unknown"
    }
    
    val explanation = if (recommendationsObj != null) {
        try {
            recommendationsObj.getString("explanation")
        } catch (e: Exception) {
            ""
        }
    } else {
        ""
    }
    
    // For safety section
    val safetyObj = try {
        analysisData.getJSONObject("analysis").getJSONObject("safety")
    } catch (e: Exception) {
        null
    }
    
    val allergenWarningsArray = if (safetyObj != null) {
        try {
            safetyObj.getJSONArray("allergen_warnings")
        } catch (e: Exception) {
            null
        }
    } else {
        null
    }
    
    val conditionRisksArray = if (safetyObj != null) {
        try {
            safetyObj.getJSONArray("condition_risks")
        } catch (e: Exception) {
            null
        }
    } else {
        null
    }
    
    // For nutrition section
    val nutritionObj = try {
        analysisData.getJSONObject("analysis").getJSONObject("nutrition")
    } catch (e: Exception) {
        null
    }
    
    val prosArray = if (nutritionObj != null) {
        try {
            nutritionObj.getJSONArray("pros")
        } catch (e: Exception) {
            null
        }
    } else {
        null
    }
    
    val consArray = if (nutritionObj != null) {
        try {
            nutritionObj.getJSONArray("cons")
        } catch (e: Exception) {
            null
        }
    } else {
        null
    }
    
    // For alternatives section
    val alternativesArray = if (recommendationsObj != null) {
        try {
            recommendationsObj.getJSONArray("alternatives")
        } catch (e: Exception) {
            null
        }
    } else {
        null
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Product title section
        Text(
            text = rememberTranslatedText(productData["name"] as? String ?: "Unknown Product"),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        
        Text(
            text = rememberTranslatedText(productData["brand"] as? String ?: "Unknown Brand"),
            style = MaterialTheme.typography.titleMedium
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Verdict section
        if (recommendationsObj != null) {            
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when (verdict) {
                        "recommended" -> Color(0xFFE8F5E9) // Light green
                        "conditionally_recommended" -> Color(0xFFFFF8E1) // Light amber
                        "not_recommended" -> Color(0xFFFFEBEE) // Light red
                        else -> MaterialTheme.colorScheme.surface
                    }
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = rememberTranslatedText("Recommendation"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = rememberTranslatedText(
                            when (verdict) {
                                "recommended" -> "✅ Recommended for you"
                                "conditionally_recommended" -> "⚠️ Conditionally recommended"
                                "not_recommended" -> "❌ Not recommended for you"
                                else -> "⚠️ No clear recommendation"
                            }
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    
                    // Display explanation if available
                    if (explanation.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = rememberTranslatedText(explanation),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // Safety concerns section
        if (safetyObj != null) {
            // Allergen warnings
            if (allergenWarningsArray != null && allergenWarningsArray.length() > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE) // Light red
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = rememberTranslatedText("Allergen Warnings"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD32F2F) // Dark red
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        for (i in 0 until allergenWarningsArray.length()) {
                            val warning = allergenWarningsArray.getJSONObject(i)
                            AllergenWarningItem(warning)
                            
                            if (i < allergenWarningsArray.length() - 1) {
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Health condition risks
            if (conditionRisksArray != null && conditionRisksArray.length() > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF8E1) // Light amber
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = rememberTranslatedText("Health Condition Considerations"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100) // Dark orange
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        for (i in 0 until conditionRisksArray.length()) {
                            val risk = conditionRisksArray.getJSONObject(i)
                            ConditionRiskItem(risk)
                            
                            if (i < conditionRisksArray.length() - 1) {
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
        
        // Nutritional analysis section
        if (nutritionObj != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = rememberTranslatedText("Nutritional Analysis"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Nutritional pros
                    if (prosArray != null && prosArray.length() > 0) {
                        Text(
                            text = rememberTranslatedText("Nutritional Benefits"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF388E3C) // Dark green
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        for (i in 0 until prosArray.length()) {
                            val pro = prosArray.getJSONObject(i)
                            NutrientItem(
                                pro, 
                                isPositive = true
                            )
                            
                            if (i < prosArray.length() - 1) {
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                            }
                        }
                        
                        if (nutritionObj.has("cons")) {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                    
                    // Nutritional cons
                    if (consArray != null && consArray.length() > 0) {
                        Text(
                            text = rememberTranslatedText("Nutritional Concerns"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD32F2F) // Dark red
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        for (i in 0 until consArray.length()) {
                            val con = consArray.getJSONObject(i)
                            NutrientItem(
                                con, 
                                isPositive = false
                            )
                            
                            if (i < consArray.length() - 1) {
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // Alternatives section
        if (alternativesArray != null && alternativesArray.length() > 0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = rememberTranslatedText("Alternative Recommendations"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    for (i in 0 until alternativesArray.length()) {
                        val alternative = alternativesArray.getJSONObject(i)
                        AlternativeItem(alternative)
                        
                        if (i < alternativesArray.length() - 1) {
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // Disclaimer
        Text(
            text = rememberTranslatedText("Disclaimer: This analysis is AI-generated and for informational purposes only. Consult with healthcare professionals for medical advice."),
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AllergenWarningItem(warning: JSONObject) {
    // Extract data before composables
    val allergenType = try { warning.getString("type") } catch (e: Exception) { "" }
    val severity = try { warning.getString("severity") } catch (e: Exception) { "medium" }
    val component = try { warning.getString("component") } catch (e: Exception) { "" }
    val action = try { warning.getString("action") } catch (e: Exception) { "" }
    
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Severity indicator
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(
                        when (severity) {
                            "high" -> Color.Red
                            "medium" -> Color(0xFFFFA000) // Amber
                            else -> Color(0xFF4CAF50) // Green
                        },
                        shape = CircleShape
                    )
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Text(
                text = rememberTranslatedText(allergenType.capitalize()),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        if (component.isNotBlank()) {
            Text(
                text = rememberTranslatedText("Found in: $component"),
                style = MaterialTheme.typography.bodyMedium
            )
            
            Spacer(modifier = Modifier.height(4.dp))
        }
        
        if (action.isNotBlank()) {
            Text(
                text = rememberTranslatedText("Recommendation: ${action.capitalize()}"),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = when (action) {
                    "avoid" -> Color.Red
                    "limit" -> Color(0xFFFFA000) // Amber
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

@Composable
fun ConditionRiskItem(risk: JSONObject) {
    // Extract data before composables
    val condition = try { risk.getString("condition") } catch (e: Exception) { "" }
    val concern = try { risk.getString("concern") } catch (e: Exception) { "" }
    val perServing = try { risk.getString("per_serving") } catch (e: Exception) { "" }
    val threshold = try { risk.getString("threshold") } catch (e: Exception) { "" }
    
    Column {
        Text(
            text = rememberTranslatedText(condition.capitalize()),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        if (concern.isNotBlank()) {
            Text(
                text = rememberTranslatedText("Concern: $concern"),
                style = MaterialTheme.typography.bodyMedium
            )
            
            Spacer(modifier = Modifier.height(4.dp))
        }
        
        if (perServing.isNotBlank() && threshold.isNotBlank()) {
            Text(
                text = rememberTranslatedText("Contains $perServing per serving (Recommended limit: $threshold)"),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun NutrientItem(nutrient: JSONObject, isPositive: Boolean) {
    // Extract data before composables
    val name = try { nutrient.getString("nutrient") } catch (e: Exception) { "" }
    val amount = try { nutrient.getString("amount") } catch (e: Exception) { "" }
    val benefit = if (isPositive) {
        try { nutrient.getString("benefit") } catch (e: Exception) { "" }
    } else {
        ""
    }
    val risk = if (!isPositive) {
        try { nutrient.getString("risk") } catch (e: Exception) { "" }
    } else {
        ""
    }
    
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon indicator
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        if (isPositive) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isPositive) "+" else "-",
                    color = if (isPositive) Color(0xFF388E3C) else Color(0xFFD32F2F),
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Text(
                text = rememberTranslatedText(name.capitalize()),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        if (amount.isNotBlank()) {
            Text(
                text = rememberTranslatedText("Amount: $amount"),
                style = MaterialTheme.typography.bodyMedium
            )
            
            Spacer(modifier = Modifier.height(4.dp))
        }
        
        if (isPositive && benefit.isNotBlank()) {
            Text(
                text = rememberTranslatedText("Benefit: $benefit"),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF388E3C) // Dark green
            )
        } else if (!isPositive && risk.isNotBlank()) {
            Text(
                text = rememberTranslatedText("Risk: $risk"),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD32F2F) // Dark red
            )
        }
    }
}

@Composable
fun AlternativeItem(alternative: JSONObject) {
    // Extract data before composables
    val name = try { alternative.getString("name") } catch (e: Exception) { "" }
    val reason = try { alternative.getString("reason") } catch (e: Exception) { "" }
    
    Column {
        Text(
            text = rememberTranslatedText(name),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        if (reason.isNotBlank()) {
            Text(
                text = rememberTranslatedText(reason),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// Add this non-composable function for translations in non-composable contexts
private fun getTranslatedText(text: String): String {
    // Since we can't use rememberTranslatedText in non-composable contexts,
    // we'll just return the original text for now
    // In a real implementation, you might want to use a different translation mechanism
    return text
} 