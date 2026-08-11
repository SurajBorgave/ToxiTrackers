package com.example.toxitracker.screens

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.utils.FirebaseAuthManager
import com.example.toxitracker.utils.GeminiApiManager
import com.example.toxitracker.utils.rememberTranslatedText
import com.example.toxitracker.utils.translate
import com.example.toxitracker.viewmodel.ProductDetailsViewModel
import com.example.toxitracker.viewmodel.ViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.example.toxitracker.repositories.SavedProductRepository
import com.example.toxitracker.models.SavedProduct
import android.widget.Toast
import kotlinx.coroutines.launch
import org.json.JSONArray
import com.example.toxitracker.util.ImageDisplayUtil

// Modern UI color palette
private val CompareAppBar = Color(0xFF5B9BD5)
private val CompareBluePrimary = Color(0xFF4FC3F7)
private val CompareBluePale = Color(0xFFE1F5FE)
private val CompareProduct1 = Color(0xFF66BB6A)  // Green
private val CompareProduct1Light = Color(0xFFA1CDF1)
private val CompareProduct2 = Color(0xFFA1CDF1)  // Blue
private val CompareProduct2Light = Color(0xFFFCB958)
private val CompareSummaryBg = Color(0xFFCDF3F8)  // Light cyan
private val CompareHighlightBg = Color(0xFFC7F1CA)  // Light green
private val CompareNotesBg = Color(0xFFFFF8E1)  // Light amber
private val CompareWarningBg = Color(0xFFFFEBEE)  // Light red
private val CompareWarningText = Color(0xFFE53935)  // Darker red
private val CompareDarkText = Color(0xFF37474F)
private val CompareLightText = Color(0xFF78909C)
private val CompareHeading = Color(0xFFEFD6B0)

// Constants for text wrapping
private const val CATEGORY_MAX_WIDTH = 16
private const val PRODUCT_COLUMN_MAX_WIDTH = 18

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductCompareResultsScreen(
    navController: NavHostController,
    barcode1: String,
    barcode2: String
) {
    val context = LocalContext.current
    val authManager = remember { FirebaseAuthManager(context) }
    val geminiApiManager = remember { GeminiApiManager() }
    val detailsViewModel: ProductDetailsViewModel = viewModel(
        factory = ViewModelFactory(context.applicationContext as android.app.Application)
    )
    val coroutineScope = rememberCoroutineScope()
    val savedProductRepository = remember { SavedProductRepository() }
    
    // UI state
    var product1Data by remember { mutableStateOf<Map<String, Any>?>(null) }
    var product2Data by remember { mutableStateOf<Map<String, Any>?>(null) }
    var userHealthProfile by remember { mutableStateOf<Map<String, Any>?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var comparisonResult by remember { mutableStateOf<JSONObject?>(null) }
    var translatedComparisonResult by remember { mutableStateOf<Map<String, String>?>(null) }
    var isProductSaved by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    
    // Check if the comparison is already saved
    LaunchedEffect(barcode1, barcode2) {
        try {
            withContext(Dispatchers.IO) {
                // Get current user
                val currentUser = authManager.getCurrentUser()
                if (currentUser == null) {
                    return@withContext
                }

                // Check if this comparison is already saved
                val checkResult = savedProductRepository.isProductSaved(
                    userId = currentUser.uid,
                    barcode = barcode1,
                    comparedWithBarcode = barcode2,
                    sourceType = "comparison"
                )
                
                checkResult.getOrNull()?.let { saved ->
                    isProductSaved = saved
                }
            }
        } catch (e: Exception) {
            Log.e("ProductCompareResultsScreen", "Error checking if comparison is saved", e)
        }
    }
    
    // Save comparison function to be called from the UI
    val saveComparisonAction = {
        coroutineScope.launch {
            if (isSaving) return@launch
            isSaving = true
            
            try {
                // Get current user
                val currentUser = authManager.getCurrentUser()
                if (currentUser == null) {
                    Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
                    isSaving = false
                    return@launch
                }
                
                Log.d("ProductCompareResultsScreen", "Starting save process for comparison: $barcode1 vs $barcode2")
                
                if (product1Data == null) {
                    Toast.makeText(context, "Cannot save - first product data not loaded yet", Toast.LENGTH_SHORT).show()
                    isSaving = false
                    return@launch
                }
                
                if (product2Data == null) {
                    Toast.makeText(context, "Cannot save - second product data not loaded yet", Toast.LENGTH_SHORT).show()
                    isSaving = false
                    return@launch
                }
                
                if (comparisonResult == null) {
                    Toast.makeText(context, "Cannot save - comparison not completed yet", Toast.LENGTH_SHORT).show()
                    isSaving = false
                    return@launch
                }
                
                // Create local copies that can be safely cast
                val localProduct1Data = product1Data!!
                val localComparisonResult = comparisonResult!!
                
                // Extract necessary data for product 1
                val product1Name = localProduct1Data["name"] as? String ?: "Unknown Product"
                val product1Brand = localProduct1Data["brand"] as? String ?: "Unknown Brand"
                val product1Category = localProduct1Data["category"] as? String ?: "Unknown Category"
                val product1Score = (localProduct1Data["healthScore"] as? Number)?.toInt() ?: 0
                val product1Image = localProduct1Data["imageUrl"] as? String
                
                // Create saved product object
                val savedProduct = SavedProduct(
                    userId = currentUser.uid,
                    barcode = barcode1,
                    productName = product1Name, 
                    brand = product1Brand,
                    category = product1Category,
                    healthScore = product1Score,
                    imageUrl = product1Image,
                    comparisonJson = localComparisonResult.toString(),
                    comparedWithBarcode = barcode2,
                    sourceType = "comparison"
                )
                
                // Save to repository
                val result = savedProductRepository.saveProduct(currentUser.uid, savedProduct)
                
                result.fold(
                    onSuccess = { 
                        isProductSaved = true
                        Toast.makeText(context, "Comparison saved successfully", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { e ->
                        Log.e("ProductCompareResultsScreen", "Error saving comparison", e)
                        Toast.makeText(context, "Error saving comparison: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                )
            } catch (e: Exception) {
                Log.e("ProductCompareResultsScreen", "Error in save process", e)
                Toast.makeText(context, "Failed to save comparison: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            } finally {
                isSaving = false
            }
        }
    }
    
    // Load product data and generate comparison
    LaunchedEffect(barcode1, barcode2) {
            withContext(Dispatchers.IO) {
            try {
                isLoading = true
                errorMessage = null
                
                // Get current user
                val currentUser = authManager.getCurrentUser()
                
                // Load product 1 data
                val product1Doc = Firebase.firestore
                    .collection("products")
                    .document(barcode1)
                    .get()
                    .await()
                
                if (product1Doc.exists()) {
                    product1Data = product1Doc.data
                } else {
                    errorMessage = "First product data not found"
                    isLoading = false
                    return@withContext
                }
                
                // Load product 2 data
                val product2Doc = Firebase.firestore
                    .collection("products")
                    .document(barcode2)
                    .get()
                    .await()
                
                if (product2Doc.exists()) {
                    product2Data = product2Doc.data
                } else {
                    errorMessage = "Second product data not found"
                    isLoading = false
                    return@withContext
                }
                
                // Load user health profile if available
                if (currentUser != null) {
                    try {
                        val profileDoc = Firebase.firestore
                            .collection("users")
                        .document(currentUser.uid)
                        .collection("healthProfile")
                        .document("profile")
                        .get()
                        .await()
                        
                        if (profileDoc.exists()) {
                            userHealthProfile = profileDoc.data
                        }
                } catch (e: Exception) {
                        Log.e("ProductCompareResultsScreen", "Error loading health profile", e)
                        // Continue without health profile - not critical
                    }
                }
                
                // Generate comparison using Gemini API
                val product1Name = product1Data?.get("name") as? String ?: "Unknown Product 1"
                val product1Brand = product1Data?.get("brand") as? String ?: ""
                val product1Ingredients = product1Data?.get("ingredients") as? String ?: ""
                
                val product2Name = product2Data?.get("name") as? String ?: "Unknown Product 2" 
                val product2Brand = product2Data?.get("brand") as? String ?: ""
                val product2Ingredients = product2Data?.get("ingredients") as? String ?: ""
                
                // Extract health profile data if available
                val healthConditions = userHealthProfile?.get("healthConditions") as? List<String> ?: emptyList()
                val allergies = userHealthProfile?.get("foodAllergies") as? List<String> ?: emptyList()
                val dietaryPreferences = userHealthProfile?.get("dietaryPreferences") as? List<String> ?: emptyList()
                
                // Construct the prompt
                val prompt = """
                    I need a detailed comparison between these two food products:
                    
                    PRODUCT 1:
                    Name: $product1Name
                    Brand: $product1Brand
                    Ingredients: $product1Ingredients
                    
                    PRODUCT 2:
                    Name: $product2Name
                    Brand: $product2Brand
                    Ingredients: $product2Ingredients
                    
                    ${if (healthConditions.isNotEmpty()) "User has these health conditions: ${healthConditions.joinToString(", ")}" else ""}
                    ${if (allergies.isNotEmpty()) "User has these allergies: ${allergies.joinToString(", ")}" else ""}
                    ${if (dietaryPreferences.isNotEmpty()) "User has these dietary preferences: ${dietaryPreferences.joinToString(", ")}" else ""}
                    
                    Compare these products and return the result in a JSON format with the following fields:
                    1. "title": A title for the comparison
                    2. "summary": A short general comparison summary
                    3. "healthierChoice": Which product is healthier and why (brief)
                    4. "product1Analysis": Brief analysis of product 1
                    5. "product2Analysis": Brief analysis of product 2
                    6. "commonIngredients": List of important common ingredients
                    7. "differences": A structured format for key differences between the products. This should be formatted as an array of objects, where each object has the following structure:
                       {
                         "category": "The basis of comparison (e.g., 'Sugar Content', 'Additives', 'Nutritional Value')",
                         "product1": "The specifics for product 1",
                         "product2": "The specifics for product 2"
                       }
                    8. "userSpecificNotes": Any specific notes based on the user's health profile (if provided)
                    9. "warnings": Any potential warnings based on ingredients
                    
                    Return ONLY valid JSON with no additional text. Keep each field concise.
                """.trimIndent()
                
                // Call Gemini API with translation
                val comparisonResponse = geminiApiManager.generateComparisonWithTranslation(prompt, context)
                
                // Parse the JSON result
                if (comparisonResponse != null) {
                    try {
                        // No need to clean the response as it's already done in the generateComparisonWithTranslation method
                        comparisonResult = JSONObject(comparisonResponse)
                        
                        // No need for additional translation as the fields are already translated
                        // Just convert to the expected format for the UI
                        val translated = mutableMapOf<String, String>()
                        val fields = listOf("title", "summary", "healthierChoice", "product1Analysis", 
                                           "product2Analysis", "commonIngredients", "differences", 
                                           "userSpecificNotes", "warnings")
                        
                        fields.forEach { field ->
                            if (comparisonResult?.has(field) == true) {
                                val value = comparisonResult?.optString(field, "")
                                if (value != null) {
                                    translated[field] = value
                                }
                            }
                        }
                        
                        translatedComparisonResult = translated
                } catch (e: Exception) {
                        Log.e("ProductCompareResultsScreen", "Error parsing JSON", e)
                        errorMessage = "Failed to parse comparison result: ${e.localizedMessage}"
                    }
                } else {
                    errorMessage = "Failed to generate comparison"
            }
        } catch (e: Exception) {
                Log.e("ProductCompareResultsScreen", "Error in comparison process", e)
                errorMessage = "Error: ${e.localizedMessage}"
            } finally {
            isLoading = false
        }
    }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = rememberTranslatedText("Product Comparison"),
                        color = CompareDarkText,
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = rememberTranslatedText("Back"),
                            tint = CompareBluePrimary
                        )
                    }
                },
                actions = {
                    if (comparisonResult != null) {
                        IconButton(
                            onClick = { 
                                if (!isProductSaved) {
                                    saveComparisonAction()
                                } else {
                                    Toast.makeText(context, "This comparison is already saved", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isProductSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = rememberTranslatedText("Save comparison"),
                                tint = if (isProductSaved) CompareProduct1 else CompareDarkText
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                ),
                modifier = Modifier.shadow(elevation = 4.dp)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            if (isLoading) {
                    // Show loading state
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                    CircularProgressIndicator(color = PrimaryGreen)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                        text = rememberTranslatedText("Generating comparison..."),
                            style = MaterialTheme.typography.bodyLarge
                        )
                }
            } else if (errorMessage != null) {
                // Show error state
                    Column(
                    modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                        text = errorMessage ?: rememberTranslatedText("Unknown error"),
                        style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }
            } else if (translatedComparisonResult != null) {
                // Show comparison result
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                    ) {
                    // Title and products being compared
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = CompareHeading),                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                text = translatedComparisonResult?.get("title") ?: rememberTranslatedText("Product Comparison"),
                                    style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                                )
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                            // Product Names
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Product 1
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    val imageUrl = product1Data?.get("imageUrl") as? String
                                    
                                    if (imageUrl != null && imageUrl.isNotEmpty()) {
                                        // Use ProductImage to display the actual image
                                        ImageDisplayUtil.ProductImage(
                                            imageUrl = imageUrl,
                                            contentDescription = product1Data?.get("name") as? String ?: rememberTranslatedText("Unknown"),
                                            modifier = Modifier
                                                .size(80.dp)
                                                .shadow(elevation = 4.dp, shape = CircleShape)
                                                .clip(CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        // Fallback to CircleProduct if no image available
                                        CircleProduct(
                                            name = product1Data?.get("name") as? String ?: rememberTranslatedText("Unknown"),
                                            color = Color(0xFF63D568) // Light green
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = product1Data?.get("name") as? String ?: rememberTranslatedText("Unknown"),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.width(100.dp),
                                        color = CompareDarkText
                                    )
                                }
                                
                                // VS
                                Text(
                                    text = "VS",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = Color.Gray
                                )
                                
                                // Product 2
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    val imageUrl = product2Data?.get("imageUrl") as? String
                                    
                                    if (imageUrl != null && imageUrl.isNotEmpty()) {
                                        // Use ProductImage to display the actual image
                                        ImageDisplayUtil.ProductImage(
                                            imageUrl = imageUrl,
                                            contentDescription = product2Data?.get("name") as? String ?: rememberTranslatedText("Unknown"),
                                            modifier = Modifier
                                                .size(80.dp)
                                                .shadow(elevation = 4.dp, shape = CircleShape)
                                                .clip(CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        // Fallback to CircleProduct if no image available
                                        CircleProduct(
                                            name = product2Data?.get("name") as? String ?: rememberTranslatedText("Unknown"),
                                            color = Color(0xFF59A6E5) // Light blue
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = product2Data?.get("name") as? String ?: rememberTranslatedText("Unknown"),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.width(100.dp),
                                        color = CompareDarkText
                                    )
                                }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                    // Summary
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(elevation = 4.dp, shape = RoundedCornerShape(12.dp)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = CompareSummaryBg
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Summary icon
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(CompareBluePrimary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "i",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp
                                            )
                                        }
                                        
                                        Spacer(modifier = Modifier.width(12.dp))
                                        
                                        Text(
                                            text = rememberTranslatedText("Summary"),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = CompareDarkText
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                            Text(
                                text = translatedComparisonResult?.get("summary") ?: "",
                                style = MaterialTheme.typography.bodyLarge,
                                color = CompareDarkText
                            )
                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(16.dp))
                                    
                    // Healthier Choice
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(elevation = 4.dp, shape = RoundedCornerShape(12.dp)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = CompareHighlightBg
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Trophy icon
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(CompareProduct1),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "★",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                                
                                Spacer(modifier = Modifier.width(12.dp))
                                
                                Text(
                                    text = rememberTranslatedText("Healthier Choice"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CompareDarkText
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            val healthierChoice = translatedComparisonResult?.get("healthierChoice") ?: ""
                            Text(
                                text = healthierChoice,
                                style = MaterialTheme.typography.bodyLarge,
                                color = CompareDarkText
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Individual Product Analysis
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(elevation = 4.dp, shape = RoundedCornerShape(12.dp)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = rememberTranslatedText("Individual Analysis"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CompareDarkText
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Product 1 Analysis Card
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = CompareProduct1Light),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Product 1 indicator
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(CompareProduct1),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "1",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        
                                        Spacer(modifier = Modifier.width(12.dp))
                                        
                                        Text(
                                            text = (product1Data?.get("name") as? String ?: rememberTranslatedText("Product 1")),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = CompareDarkText
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = translatedComparisonResult?.get("product1Analysis") ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CompareDarkText
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Product 2 Analysis Card
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = CompareProduct2Light),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Product 2 indicator
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(CompareProduct2),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "2",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        
                                        Spacer(modifier = Modifier.width(12.dp))
                                        
                                        Text(
                                            text = (product2Data?.get("name") as? String ?: rememberTranslatedText("Product 2")),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = CompareDarkText
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = translatedComparisonResult?.get("product2Analysis") ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CompareDarkText
                                    )
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Key Differences
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(elevation = 4.dp, shape = RoundedCornerShape(12.dp)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = rememberTranslatedText("Key Differences"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CompareDarkText
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Parse and display differences in tabular format
                            val differencesText = translatedComparisonResult?.get("differences") ?: ""
                            val differenceItems = parseDifferencesForTable(differencesText)
                            
                            // Only display if we have differences to show
                            if (differenceItems.isNotEmpty()) {
                                // Table header with product names
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Empty cell for the category column
                                    Box(
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .padding(4.dp)
                                    )
                                    
                                    // Product 1 column header
                                    Box(
                                        modifier = Modifier
                                            .weight(1.8f)
                                            .padding(4.dp)
                                            .background(CompareProduct1Light, RoundedCornerShape(8.dp))
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = product1Data?.get("name") as? String ?: rememberTranslatedText("Product 1"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = CompareDarkText,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    
                                    // Product 2 column header
                                    Box(
                                        modifier = Modifier
                                            .weight(1.8f)
                                            .padding(4.dp)
                                            .background(CompareProduct2Light, RoundedCornerShape(8.dp))
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = product2Data?.get("name") as? String ?: rememberTranslatedText("Product 2"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = CompareDarkText,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                // Table rows
                                differenceItems.forEach { item ->
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        // Category column
                                        Box(
                                            modifier = Modifier
                                                .weight(1.2f)
                                                .padding(4.dp)
                                                .background(CompareLightText.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                                .padding(8.dp)
                                                .heightIn(min = 24.dp)
                                        ) {
                                            Text(
                                                text = item.category,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = CompareDarkText,
                                                lineHeight = 18.sp,
                                                softWrap = true,
                                                overflow = TextOverflow.Visible
                                            )
                                        }
                                        
                                        // Product 1 column
                                        Box(
                                            modifier = Modifier
                                                .weight(1.8f)
                                                .padding(4.dp)
                                                .background(Color.White, RoundedCornerShape(4.dp))
                                                .border(1.dp, CompareProduct1Light, RoundedCornerShape(4.dp))
                                                .padding(8.dp)
                                                .heightIn(min = 24.dp)
                                        ) {
                                            Text(
                                                text = item.product1,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CompareDarkText,
                                                lineHeight = 18.sp,
                                                softWrap = true,
                                                overflow = TextOverflow.Visible
                                            )
                                        }
                                        
                                        // Product 2 column
                                        Box(
                                            modifier = Modifier
                                                .weight(1.8f)
                                                .padding(4.dp)
                                                .background(Color.White, RoundedCornerShape(4.dp))
                                                .border(1.dp, CompareProduct2Light, RoundedCornerShape(4.dp))
                                                .padding(8.dp)
                                                .heightIn(min = 24.dp)
                                        ) {
                                            Text(
                                                text = item.product2,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CompareDarkText,
                                                lineHeight = 18.sp,
                                                softWrap = true,
                                                overflow = TextOverflow.Visible
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                }
                            } else {
                                // Fallback for old format or if parsing fails
                                Text(
                                    text = differencesText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CompareDarkText
                                )
                            }
                        }
                    }
                    
                    // Show user-specific notes if available
                    val userNotes = translatedComparisonResult?.get("userSpecificNotes")
                    if (!userNotes.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(elevation = 4.dp, shape = RoundedCornerShape(12.dp)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = CompareNotesBg
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Profile icon
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFFA726)), // Orange
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "👤",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.width(12.dp))
                                    
                                    Text(
                                        text = rememberTranslatedText("Health Profile Insights"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CompareDarkText
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Text(
                                    text = userNotes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CompareDarkText
                                )
                            }
                        }
                    }
                    

                   // Show warnings if available
                    val warnings = translatedComparisonResult?.get("warnings")
                    if (!warnings.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
            
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(elevation = 4.dp, shape = RoundedCornerShape(12.dp)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = CompareWarningBg)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(CompareWarningText),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "!",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.width(12.dp))
                                    
                                    Text(
                                        text = rememberTranslatedText("Warnings"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CompareWarningText
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                // Parse and format warnings
                                val formattedWarnings = formatWarningsText(warnings)
                                
                                // Display formatted warnings
                                formattedWarnings.forEach { warning ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                    ) {
                                        // Warning bullet
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(CompareWarningText)
                                                .align(Alignment.CenterVertically)
                                        )
                                        
                                        Spacer(modifier = Modifier.width(12.dp))
                                        
                                        // Warning text
                                        Text(
                                            text = warning,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CompareDarkText
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Disclaimer
                    Text(
                        text = rememberTranslatedText("Disclaimer: This analysis is generated by AI and should not replace professional advice. Always consult with a healthcare professional about dietary concerns."),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun CircleProduct(name: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .shadow(elevation = 4.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color,
                            color.copy(alpha = 0.7f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.take(1).uppercase(),
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                color = Color.White
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(100.dp),
            color = CompareDarkText
        )
    }
}

// Helper function to format differences text
private fun formatDifferencesText(text: String): List<String> {
    // Remove any JSON array notation and extra whitespace
    val cleanText = text.trim()
        .replace(Regex("^\\[|\\]$"), "")  // Remove opening/closing brackets
        .replace(Regex("\""), "")         // Remove quotes
    
    // Split by common delimiters that might be in the response
    return if (cleanText.contains(", ")) {
        // Split by comma if present
        cleanText.split(", ").map { it.trim() }
    } else if (cleanText.contains(" • ")) {
        // Split by bullet points if present
        cleanText.split(" • ").map { it.trim() }
    } else if (cleanText.contains("\n")) {
        // Split by newlines if present
        cleanText.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
    } else {
        // Return as single item if no obvious delimiters
        listOf(cleanText)
    }
}

// Helper function to format warnings text
private fun formatWarningsText(text: String): List<String> {
    // Remove any JSON array notation and extra whitespace
    val cleanText = text.trim()
        .replace(Regex("^\\[|\\]$"), "")  // Remove opening/closing brackets
        .replace(Regex("\""), "")         // Remove quotes
    
    // Split by common delimiters that might be in the response
    return if (cleanText.contains(", ")) {
        // Split by comma if present
        cleanText.split(", ").map { it.trim() }
    } else if (cleanText.contains(" • ")) {
        // Split by bullet points if present
        cleanText.split(" • ").map { it.trim() }
    } else if (cleanText.contains("\n")) {
        // Split by newlines if present
        cleanText.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
    } else {
        // Return as single item if no obvious delimiters
        listOf(cleanText)
    }
}

// Helper function to parse differences for table format
private fun parseDifferencesForTable(text: String): List<DifferenceItem> {
    val items = mutableListOf<DifferenceItem>()
    
    try {
        // First try to parse as JSON array
        if (text.trim().startsWith("[")) {
            val jsonArray = JSONArray(text)
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val category = formatTextWithWordWrap(jsonObject.optString("category", ""), CATEGORY_MAX_WIDTH)
                val product1 = formatTextWithWordWrap(jsonObject.optString("product1", ""), PRODUCT_COLUMN_MAX_WIDTH)
                val product2 = formatTextWithWordWrap(jsonObject.optString("product2", ""), PRODUCT_COLUMN_MAX_WIDTH)
                
                if (category.isNotEmpty()) {
                    items.add(DifferenceItem(category, product1, product2))
                }
            }
            return items
        }
    } catch (e: Exception) {
        Log.d("ProductCompareResultsScreen", "Error parsing differences as JSON: ${e.message}")
        // Fall back to simpler parsing
    }
    
    // Simple fallback parsing logic
    try {
        // Get individual lines
        val lines = text.split("\n")
        
        // Process each line
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            
            // Check for "Category: Product1 vs Product2" format
            if (trimmed.contains(":") && trimmed.lowercase().contains(" vs ")) {
                val colonIndex = trimmed.indexOf(':')
                if (colonIndex > 0) {
                    val category = formatTextWithWordWrap(trimmed.substring(0, colonIndex).trim(), CATEGORY_MAX_WIDTH)
                    val details = trimmed.substring(colonIndex + 1).trim()
                    
                    val vsIndex = details.lowercase().indexOf(" vs ")
                    if (vsIndex > 0) {
                        val product1 = formatTextWithWordWrap(details.substring(0, vsIndex).trim(), PRODUCT_COLUMN_MAX_WIDTH)
                        val product2 = formatTextWithWordWrap(details.substring(vsIndex + 4).trim(), PRODUCT_COLUMN_MAX_WIDTH)
                        items.add(DifferenceItem(category, product1, product2))
                        continue
                    }
                }
            }
            
            // Add as simple difference
            items.add(DifferenceItem(
                formatTextWithWordWrap("Difference", CATEGORY_MAX_WIDTH),
                formatTextWithWordWrap(trimmed, PRODUCT_COLUMN_MAX_WIDTH),
                formatTextWithWordWrap(trimmed, PRODUCT_COLUMN_MAX_WIDTH)
            ))
        }
    } catch (e: Exception) {
        Log.e("ProductCompareResultsScreen", "Error parsing differences: ${e.message}")
        // Last fallback - return at least one item with the raw text
        if (items.isEmpty()) {
            items.add(DifferenceItem(
                formatTextWithWordWrap("Differences", CATEGORY_MAX_WIDTH),
                formatTextWithWordWrap(text, PRODUCT_COLUMN_MAX_WIDTH),
                formatTextWithWordWrap(text, PRODUCT_COLUMN_MAX_WIDTH)
            ))
        }
    }
    
    return items
}

data class DifferenceItem(val category: String, val product1: String, val product2: String)

// Helper function to add line breaks to ensure words don't break across lines
private fun formatTextWithWordWrap(text: String, maxCharsPerLine: Int): String {
    if (text.isEmpty() || text.length <= maxCharsPerLine) return text
    
    val words = text.split(" ")
    val resultBuilder = StringBuilder()
    var currentLineLength = 0
    
    for (word in words) {
        if (currentLineLength + word.length > maxCharsPerLine) {
            if (resultBuilder.isNotEmpty()) {
                resultBuilder.append("\n")
            }
            resultBuilder.append(word)
            currentLineLength = word.length
        } else {
            if (resultBuilder.isNotEmpty()) {
                resultBuilder.append(" ")
                currentLineLength++
            }
            resultBuilder.append(word)
            currentLineLength += word.length
        }
    }
    
    return resultBuilder.toString()
} 