package com.example.toxitracker.screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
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
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Observer
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.models.HighlightedIngredient
import com.example.toxitracker.models.NutrientInfo
import com.example.toxitracker.models.Product
<<<<<<< HEAD
import com.example.toxitracker.models.ProductAnalysisResponse
import com.example.toxitracker.models.ProductResponse
=======
import com.example.toxitracker.models.ProductImages
>>>>>>> e30ec68 (Initial commit)
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.ui.theme.SecondaryGreen
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.toxitracker.api.ProductRepository
<<<<<<< HEAD
import com.example.toxitracker.utils.GeminiProductAnalyzer
=======
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.navigation.Screen.Companion.createRoute
>>>>>>> e30ec68 (Initial commit)
import kotlinx.coroutines.launch
import com.example.toxitracker.screens.OcrResult
<<<<<<< HEAD
import kotlinx.coroutines.CoroutineScope

data class OcrResult(
    val ingredients: String = "",
    val nutritionalInfo: String = "",
    val productBarcode: String? = null
)

// Update the function to analyze product with Gemini using comprehensive data
private fun analyzeProductWithGemini(
    product: Product?,
    productResponse: ProductResponse?,
    ingredients: String,
    packageInfo: String,
    geminiProductAnalyzer: GeminiProductAnalyzer,
    productRepository: ProductRepository,
    onAnalysisStarted: () -> Unit,
    onAnalysisComplete: (ProductAnalysisResponse) -> Unit,
    onAnalysisError: (String) -> Unit,
    coroutineScope: CoroutineScope
) {
    if (ingredients.isBlank() && product?.ingredients.isNullOrBlank()) {
        onAnalysisError("No ingredient data available")
        return
    }
    
    onAnalysisStarted()
    
    coroutineScope.launch {
        // Extract comprehensive product data if available
        val productData = productResponse?.let { 
            productRepository.extractProductDataForGeminiAnalysis(it) 
        }
        
        // Use the new comprehensive analysis method
        geminiProductAnalyzer.analyzeProductWithComprehensiveData(
            productData = productData,
            ingredients = ingredients.ifBlank { product?.ingredients ?: "" },
            packageInfo = packageInfo
        )
            .onSuccess { response ->
                onAnalysisComplete(response)
            }
            .onFailure { e ->
                onAnalysisError(e.message ?: "Unknown error during analysis")
            }
    }
}
=======
import com.example.toxitracker.models.parseNutritionData
import com.example.toxitracker.viewmodel.ProductDetailsViewModel
import com.example.toxitracker.viewmodel.ViewModelFactory
import com.example.toxitracker.util.ImageDisplayUtil
import com.example.toxitracker.utils.rememberTranslatedText

// Modern UI color palette
val ModernBlue = Color(0xFF5B9BD5)
val ModernLightBlue = Color(0xFFD6EAF8)
val ModernYellow = Color(0xFFF7DC6F)
val ModernPurple = Color(0xFFBB8FCE)
val ModernRed = Color(0xFFEC7063)
val ModernPink = Color(0xFFF5B7B1)
val ModernGreen = Color(0xFF7DCEA0)
val ModernDarkText = Color(0xFF212F3D)

// Icons for the new sections (will be replaced with actual icons)
val ic_warning = R.drawable.ic_info // Placeholder for warning icon
val ic_eco = R.drawable.ic_leaf // Placeholder for eco icon
val ic_compare = R.drawable.ic_analyze // Placeholder for compare icon
>>>>>>> e30ec68 (Initial commit)

@Composable
fun ProductDetailsScreen(
    barcode: String,
    onNavigateBack: () -> Unit,
    navController: NavHostController? = null
) {
    val context = LocalContext.current
    val detailsViewModel: ProductDetailsViewModel = viewModel(
        factory = ViewModelFactory(context.applicationContext as android.app.Application)
    )
    
    var isLoading by remember { mutableStateOf(true) }
<<<<<<< HEAD
    var error by remember { mutableStateOf<String?>(null) }
    
    // States for OCR data
    var ocrIngredientsText by remember { mutableStateOf<String?>(null) }
    var ocrNutritionalText by remember { mutableStateOf<String?>(null) }
    
<<<<<<< HEAD
    // For manual barcode entry
    var isManualEntry by remember { mutableStateOf(barcode == "manual") }
    var manualBarcode by remember { mutableStateOf("") }
=======
    // State for product analysis
    var isAnalyzing by remember { mutableStateOf(false) }
    var productAnalysis by remember { mutableStateOf<ProductAnalysisResponse?>(null) }
    var analysisError by remember { mutableStateOf<String?>(null) }
>>>>>>> 06c4488 (Processing of food)
    
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val productRepository = remember { ProductRepository() }
    val geminiProductAnalyzer = remember { GeminiProductAnalyzer(context) }
    
    // For OCR result state
    var ocrResult by remember { mutableStateOf<OcrResult?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current
    
    // Setup observer for OCR results
    val ocrResultLiveData = navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getLiveData<OcrResult>("ocrResult")
    
    // Use DisposableEffect to manage the LiveData observer
    DisposableEffect(ocrResultLiveData) {
        val observer = Observer<OcrResult> { result ->
            ocrResult = result
        }
        
        ocrResultLiveData?.observe(lifecycleOwner, observer)
        
        onDispose {
            ocrResultLiveData?.removeObserver(observer)
        }
    }
    
    var productResponse by remember { mutableStateOf<ProductResponse?>(null) }
    
    // Process OCR results when available
    LaunchedEffect(ocrResult) {
        ocrResult?.let { result ->
            if (result.ingredients.isNotBlank()) {
                ocrIngredientsText = result.ingredients
            }
            
            if (result.nutritionalInfo.isNotBlank()) {
                ocrNutritionalText = result.nutritionalInfo
            }
            
            // Analyze product with Gemini when OCR data is available
            analyzeProductWithGemini(
                product = product,
                productResponse = productResponse,
                ingredients = ocrIngredientsText ?: product?.ingredients ?: "",
                packageInfo = ocrNutritionalText ?: "Unknown",
                geminiProductAnalyzer = geminiProductAnalyzer,
                productRepository = productRepository,
                onAnalysisStarted = { isAnalyzing = true },
                onAnalysisComplete = { response -> 
                    productAnalysis = response
                    isAnalyzing = false
                    analysisError = null
                },
                onAnalysisError = { error -> 
                    analysisError = error
                    isAnalyzing = false
                },
                coroutineScope = coroutineScope
            )
            
            // Clear the saved state to avoid reprocessing
            navController.currentBackStackEntry?.savedStateHandle?.remove<OcrResult>("ocrResult")
        }
    }
=======
    var productData by remember { mutableStateOf<Map<String, Any>?>(null) }
    var productImages by remember { mutableStateOf<ProductImages?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
>>>>>>> e30ec68 (Initial commit)
    
    // Fetch product data
    LaunchedEffect(barcode) {
<<<<<<< HEAD
        if (barcode != null && barcode != "manual") {
            coroutineScope.launch {
                try {
                    isLoading = true
                    val result = productRepository.getProductByBarcode(barcode)
                    result.onSuccess { productResult ->
                        product = productResult
                        error = null
                        
                        // When product loads, try to analyze it if we have ingredients
                        if (!productResult.ingredients.isNullOrBlank() && productAnalysis == null && !isAnalyzing) {
                            // Store the raw API response for comprehensive analysis
                            productResponse = productRepository.getRawProductResponse(barcode)
                            
                            analyzeProductWithGemini(
                                product = productResult,
                                productResponse = productResponse,
                                ingredients = productResult.ingredients,
                                packageInfo = "Serving size: Unknown",
                                geminiProductAnalyzer = geminiProductAnalyzer,
                                productRepository = productRepository,
                                onAnalysisStarted = { isAnalyzing = true },
                                onAnalysisComplete = { response -> 
                                    productAnalysis = response
                                    isAnalyzing = false
                                    analysisError = null
                                },
                                onAnalysisError = { errorMsg -> 
                                    analysisError = errorMsg
                                    isAnalyzing = false
                                },
                                coroutineScope = coroutineScope
                            )
                        }
                    }.onFailure {
                        error = it.message
=======
        try {
            val result = detailsViewModel.getProductDetails(barcode)
            result.fold(
                onSuccess = { data -> 
                    productData = data
                    
                    // Check if product exists
                    val productExists = data["exists"] as? Boolean ?: false
                    if (!productExists) {
                        errorMessage = "Product not found with barcode: $barcode"
                        isLoading = false
                        return@fold
>>>>>>> e30ec68 (Initial commit)
                    }
                    
                    productImages = data["parsedImages"] as? ProductImages
                    isLoading = false
                },
                onFailure = { error ->
                    errorMessage = "Error loading product: ${error.message}"
                    isLoading = false
                }
            )
        } catch (e: Exception) {
            errorMessage = "Unexpected error: ${e.message}"
            isLoading = false
        }
    }
    
    // Modern Surface as the screen background
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        // Content area
        Box(modifier = Modifier.fillMaxSize()) {
            // Main content
            if (!isLoading && errorMessage == null && productData != null) {
                val nonNullProductImages = productImages
                ProductDetailsContent(
                    productData = productData!!,
                    productImages = nonNullProductImages,
                    barcode = barcode,
                    navController = navController,
                    onNavigateBack = onNavigateBack
                )
            }
            
            // States overlays (loading, error)
            when {
                isLoading -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = ModernBlue,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
<<<<<<< HEAD
                        
                        Text(
                            text = stringResource(id = R.string.loading_product_details),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            } else if (error != null) {
                // Error UI
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(80.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = stringResource(id = R.string.product_not_found),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "${stringResource(id = R.string.barcode_not_found)} $barcode",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Button(
                            onClick = { navController.popBackStack() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryGreen
                            )
                        ) {
                            Text(
                                text = stringResource(id = R.string.scan_different_product),
                                color = Color.White
                            )
                        }
                    }
                }
            } else if (product != null) {
                // Product Details UI
                product?.let { productData ->
                    // Product image
                    if (productData.imageUrl != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(productData.imageUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = productData.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        )
                    } else {
                        // Placeholder for missing image
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(80.dp)
                            )
                        }
                    }
                    
                    // Product info section
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = productData.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Text(
                            text = productData.brand,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        if (barcode != null) {
                            Text(
                                text = "${stringResource(id = R.string.barcode)} $barcode",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        
                        // Health Analysis Section
                        if (isAnalyzing) {
                            // Show loading for analysis
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 2.dp
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Analyzing Product for Health Insights",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    
                                    Spacer(modifier = Modifier.height(16.dp))
                                    
                                    CircularProgressIndicator(
                                        color = PrimaryGreen,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = "This may take a moment...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else if (productAnalysis != null) {
                            // Show analysis results
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 2.dp
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Health Analysis",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        
                                        // Health Score
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(productAnalysis!!.getHealthScoreColor()),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = productAnalysis!!.healthScore.toString(),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(16.dp))
                                    
                                    // Suggestion Badge
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(productAnalysis!!.getSuggestionColor())
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = productAnalysis!!.suggestion,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    // Serving Recommendation
                                    Text(
                                        text = productAnalysis!!.servingRecommendation,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                    
                                    // Harmful Ingredients
                                    if (productAnalysis!!.harmfulIngredients.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        
                                        Text(
                                            text = "Potentially Harmful Ingredients",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        productAnalysis!!.harmfulIngredients.forEach { ingredient ->
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
                                                )
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(
                                                            text = ingredient.name,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        
                                                        Text(
                                                            text = ingredient.amountPerServing,
                                                            style = MaterialTheme.typography.bodyMedium
                                                        )
                                                    }
                                                    
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    
                                                    Text(
                                                        text = ingredient.concern,
                                                        style = MaterialTheme.typography.bodyMedium
                                                    )
                                                    
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    
                                                    Text(
                                                        text = "Daily Limit: ${ingredient.dailyLimit}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    
                                    // Allergens
                                    if (productAnalysis!!.keyAllergens.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        
                                        Text(
                                            text = "Allergens",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            productAnalysis!!.keyAllergens.forEach { allergen ->
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(MaterialTheme.colorScheme.errorContainer)
                                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                                ) {
                                                    Text(
                                                        text = allergen,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onErrorContainer
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    
                                    // Alternative Products
                                    if (productAnalysis!!.alternatives.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        
                                        Text(
                                            text = "Better Alternatives",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        productAnalysis!!.alternatives.forEach { alternative ->
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                                        contentDescription = null,
                                                        tint = PrimaryGreen,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                    
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    
                                                    Text(
                                                        text = alternative,
                                                        style = MaterialTheme.typography.bodyLarge
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (analysisError != null) {
                            // Show analysis error
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Unable to Analyze Product",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = analysisError ?: "Unknown error",
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center
                                    )
                                    
                                    Spacer(modifier = Modifier.height(16.dp))
                                    
                                    Button(
                                        onClick = {
                                            analyzeProductWithGemini(
                                                product = product,
                                                productResponse = productResponse,
                                                ingredients = ocrIngredientsText ?: productData.ingredients,
                                                packageInfo = ocrNutritionalText ?: "Unknown serving size",
                                                geminiProductAnalyzer = geminiProductAnalyzer,
                                                productRepository = productRepository,
                                                onAnalysisStarted = { isAnalyzing = true },
                                                onAnalysisComplete = { response -> 
                                                    productAnalysis = response
                                                    isAnalyzing = false
                                                    analysisError = null
                                                },
                                                onAnalysisError = { errorMsg -> 
                                                    analysisError = errorMsg
                                                    isAnalyzing = false
                                                },
                                                coroutineScope = coroutineScope
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = PrimaryGreen
                                        )
                                    ) {
                                        Text(
                                            text = "Try Again",
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        } else {
                            // Button to analyze product
                            Button(
                                onClick = {
                                    analyzeProductWithGemini(
                                        product = product,
                                        productResponse = productResponse,
                                        ingredients = ocrIngredientsText ?: productData.ingredients,
                                        packageInfo = ocrNutritionalText ?: "Unknown serving size",
                                        geminiProductAnalyzer = geminiProductAnalyzer,
                                        productRepository = productRepository,
                                        onAnalysisStarted = { isAnalyzing = true },
                                        onAnalysisComplete = { response -> 
                                            productAnalysis = response
                                            isAnalyzing = false
                                            analysisError = null
                                        },
                                        onAnalysisError = { errorMsg -> 
                                            analysisError = errorMsg
                                            isAnalyzing = false
                                        },
                                        coroutineScope = coroutineScope
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryGreen
                                )
                            ) {
                                Text(
                                    text = "Analyze Product for My Health",
                                    color = Color.White
                                )
                            }
=======
                        Text(
                            text = rememberTranslatedText(stringResource(id = R.string.loading_product_details)),
                            style = MaterialTheme.typography.bodyMedium.copy(color = ModernDarkText)
                        )
                    }
                }
                errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_error),
                            contentDescription = "Error",
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = rememberTranslatedText(stringResource(id = R.string.product_not_found)),
                            style = MaterialTheme.typography.titleLarge.copy(color = ModernDarkText),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMessage ?: stringResource(id = R.string.unknown_error),
                            textAlign = TextAlign.Center,
                            color = ModernDarkText.copy(alpha = 0.7f)
                        )
                    }
                }
                productData == null && !isLoading -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_error),
                            contentDescription = "Not Found",
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = rememberTranslatedText(stringResource(id = R.string.product_not_found)),
                            style = MaterialTheme.typography.titleLarge.copy(color = ModernDarkText),
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductDetailsContent(
    productData: Map<String, Any>,
    productImages: ProductImages?,
    barcode: String,
    navController: NavHostController?,
    onNavigateBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 16.dp, bottom = 24.dp, start = 16.dp, end = 16.dp)
    ) {
        // Modern Product Header with image if available
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp , top=16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ModernLightBlue)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Back button row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Back button
                        Card(
                            modifier = Modifier
                                .size(40.dp)
                                .shadow(2.dp, CircleShape),
                            shape = CircleShape,
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            IconButton(
                                onClick = onNavigateBack,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_back),
                                    contentDescription = "Back",
                                    tint = ModernDarkText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        
                        // Barcode as a small badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.6f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.scan),
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = ModernDarkText.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = rememberTranslatedText(barcode),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = ModernDarkText.copy(alpha = 0.6f)
                                )
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Product image if available
                    if (productImages?.product != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .align(Alignment.CenterHorizontally)
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(productImages.product)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Product Image",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    
                    // Title section
                    Text(
                        text = rememberTranslatedText(productData["name"] as? String ?: stringResource(id = R.string.unknown_product)),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = ModernDarkText,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    Text(
                        text = rememberTranslatedText(productData["brand"] as? String ?: stringResource(id = R.string.unknown_brand)),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = ModernDarkText.copy(alpha = 0.8f)
                        )
                    )
                }
            }
        }
        
        // Add Analyze Product Button
        if (navController != null) {
            Button(
                onClick = {
                    navController.navigate(Screen.ProductAnalysis.createRoute(barcode))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ModernBlue
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_analyze),
                    contentDescription = rememberTranslatedText("Analyze"),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = rememberTranslatedText("Analyze for Your Health Profile"),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Compare products button
            Button(
                onClick = {
                    navController.navigate(Screen.ProductCompareScanner.createRoute(barcode))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ModernPurple
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    painter = painterResource(id = ic_compare),
                    contentDescription = rememberTranslatedText("Compare"),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = rememberTranslatedText("Compare with Another Product"),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
        
        // Images section with modern gallery style
        if (productImages != null && productImages.getAllImageUrls().isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Product Images",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = ModernDarkText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Product image
                        productImages.product?.let { url ->
                            ModernProductImagePreview(
                                imageUrl = url,
                                label = "Product",
                                modifier = Modifier.weight(1f),
                                color = ModernLightBlue
                            )
                        }
                        
                        // Ingredients image
                        productImages.ingredients?.let { url ->
                            ModernProductImagePreview(
                                imageUrl = url,
                                label = "Ingredients",
                                modifier = Modifier.weight(1f),
                                color = ModernYellow.copy(alpha = 0.3f)
                            )
                        }
                        
                        // Nutrition image
                        productImages.nutrition?.let { url ->
                            ModernProductImagePreview(
                                imageUrl = url,
                                label = "Nutrition",
                                modifier = Modifier.weight(1f),
                                color = ModernGreen.copy(alpha = 0.3f)
                            )
>>>>>>> e30ec68 (Initial commit)
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Divider()
                        
                        // Ingredients section
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(id = R.string.ingredients),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            
                            // OCR button
                            IconButton(
                                onClick = {
                                    barcode?.let {
                                        navController.navigate(
                                            com.example.toxitracker.navigation.Screen.OcrCapture.createRoute(it)
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Scan ingredients",
                                    tint = PrimaryGreen
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Show OCR ingredients text if available, otherwise use product ingredients
                        Text(
                            text = ocrIngredientsText ?: productData.ingredients,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Rest of the product details UI...
                    }
                }
            }
        }
        
        // Product details with modern card
        ModernDetailSection(
            title = "Product Details",
            titleIcon = R.drawable.ic_info,
            containerColor = ModernLightBlue,
            content = {
                DetailItem(label = "Category", value = productData["category"] as? String ?: "")
                DetailItem(label = "Quantity", value = productData["quantity"] as? String ?: "")
                DetailItem(label = "Dietary Type", value = productData["dietaryType"] as? String ?: "")
            }
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Ingredients section with modern styling
        ModernIngredientSection(productData)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Allergens information
        ModernAllergensSection(productData)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Additives information
        ModernAdditivesSection(productData)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Nutritional information with modern table
        ModernNutritionSection(productData)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Not Recommended For section
        ModernNotRecommendedForSection(productData)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Environmental impact
        ModernEnvironmentalSection(productData)
    }
}

@Composable
private fun ModernDetailSection(
    title: String,
    titleIcon: Int? = null,
    containerColor: Color = ModernLightBlue,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (titleIcon != null) {
                    Icon(
                        painter = painterResource(id = titleIcon),
                        contentDescription = null,
                        tint = ModernDarkText,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = ModernDarkText,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = ModernDarkText.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(16.dp))
            
            content()
        }
    }
}

@Composable
private fun DetailItem(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = ModernDarkText,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.weight(1f)
        )
        
        Text(
            text = value.ifEmpty { "Not provided" },
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if (value.isEmpty()) ModernDarkText.copy(alpha = 0.5f) else ModernDarkText
            ),
            modifier = Modifier.weight(2f)
        )
    }
}

@Composable
private fun ModernProductImagePreview(
    imageUrl: String,
    label: String,
    modifier: Modifier = Modifier,
    color: Color
) {
    Column(
        modifier = modifier.padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color)
                .padding(8.dp)
        ) {
            // Use the ProductImage composable from ImageDisplayUtil
            ImageDisplayUtil.ProductImage(
                imageUrl = imageUrl,
                contentDescription = label,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Fit
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = ModernDarkText,
                fontWeight = FontWeight.Medium
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun HealthIndicator(
    title: String,
    value: Int,
    maxValue: Int,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Row {
            for (i in 1..maxValue) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .size(16.dp)
                        .background(
                            if (i <= value) color else Color.LightGray,
                            CircleShape
                        )
                )
            }
        }
    }
}

@Composable
fun NutritionTable(nutritionData: Map<String, NutrientInfo>, servingSize: String? = null) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Serving size info if available
            servingSize?.let {
                Text(
                    text = "Serving Size: $it",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Table header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(vertical = 8.dp, horizontal = 16.dp)
            ) {
                Text(
                    text = "Nutrient",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(2f)
                )
                Text(
                    text = "Amount",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }
            
            // Group nutrients by category
            val energyNutrients = nutritionData.filter { it.key == "Energy" }
            val macroNutrients = nutritionData.filter { 
                it.key in listOf("Fat", "Saturated Fat", "Trans Fat", "Carbohydrates", "Sugars", "Fiber", "Protein", "Salt", "Sodium") 
            }
            val vitaminNutrients = nutritionData.filter { 
                it.key.contains("Vitamin", ignoreCase = true) || it.key.contains("Mineral", ignoreCase = true)
            }
            val otherNutrients = nutritionData.filter { 
                it.key !in energyNutrients.keys && it.key !in macroNutrients.keys && it.key !in vitaminNutrients.keys
            }
            
            // Display energy nutrients
            for ((name, info) in energyNutrients) {
                NutritionRow(name, info.getFormattedValue(), true)
            }
            
            if (macroNutrients.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Divider(thickness = 0.5.dp)
                
                // Display macronutrients
                for ((name, info) in macroNutrients) {
                    NutritionRow(name, info.getFormattedValue())
                }
            }
            
            if (vitaminNutrients.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Divider(thickness = 0.5.dp)
                
                // Section title
                Text(
                    text = "Vitamins & Minerals",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                
                // Display vitamins and minerals
                for ((name, info) in vitaminNutrients) {
                    NutritionRow(name, info.getFormattedValue())
                }
            }
            
            if (otherNutrients.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Divider(thickness = 0.5.dp)
                
                // Section title
                Text(
                    text = "Other Nutrients",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                
                // Display other nutrients
                for ((name, info) in otherNutrients) {
                    NutritionRow(name, info.getFormattedValue())
                }
            }
        }
    }
}

@Composable
fun NutritionRow(name: String, value: String, isHighlighted: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 16.dp)
            .background(
                if (isHighlighted) MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                else Color.Transparent
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(2f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ModernIngredientSection(productData: Map<String, Any>) {
    val ingredientsText = productData["ingredients"] as? String
    
    if (!ingredientsText.isNullOrEmpty()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ModernYellow.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_leaf),
                        contentDescription = null,
                        tint = ModernDarkText,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = rememberTranslatedText(stringResource(id = R.string.ingredients)),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = ModernDarkText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Show highlighted ingredients if available
                @Suppress("UNCHECKED_CAST")
                val highlightedIngredients = productData["highlightedIngredients"] as? List<Map<String, Any>>
                
                if (highlightedIngredients != null && highlightedIngredients.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = rememberTranslatedText("Key Ingredients:"),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = ModernDarkText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            highlightedIngredients.forEach { ingredient ->
                                val name = ingredient["name"] as? String ?: ""
                                val level = ingredient["level"] as? String
                                val description = ingredient["description"] as? String
                                
                                if (name.isNotEmpty()) {
                                    ModernHighlightedIngredientItem(
                                        name = name,
                                        level = level,
                                        description = description
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }
                        }
                    }
                }
                
                Text(
                    text = rememberTranslatedText("Full Ingredients List:"),
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = ModernDarkText,
                        fontWeight = FontWeight.Bold
                    )
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = rememberTranslatedText(ingredientsText),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = ModernDarkText
                        ),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ModernHighlightedIngredientItem(
    name: String,
    level: String?,
    description: String?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Visual indicator based on level
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(
                    when (level?.lowercase()) {
                        "high" -> ModernRed
                        "medium" -> ModernYellow
                        "low" -> ModernGreen
                        else -> Color.Gray
                    }
                )
                .align(Alignment.CenterVertically)
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Column {
            // Ingredient name
            Text(
                text = rememberTranslatedText(name),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = ModernDarkText,
                    fontWeight = FontWeight.Bold
                )
            )
            
            if (level != null) {
                Text(
                    text = "${rememberTranslatedText(level)} level",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = when (level.lowercase()) {
                            "high" -> ModernRed
                            "medium" -> Color(0xFFF57C00) // Dark Orange
                            "low" -> ModernGreen
                            else -> ModernDarkText.copy(alpha = 0.7f)
                        },
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            
            if (!description.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = rememberTranslatedText(description),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = ModernDarkText.copy(alpha = 0.7f)
                    )
                )
            }
        }
    }
}

@Composable
fun ModernNutritionSection(productData: Map<String, Any>) {
    // Check if we have nutrition data
    @Suppress("UNCHECKED_CAST")
    val nutritionalInfo = productData["nutritionalInfo"] as? Map<String, String>
    
    if (nutritionalInfo != null && nutritionalInfo.isNotEmpty()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ModernGreen.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_leaf),
                        contentDescription = null,
                        tint = ModernDarkText,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = rememberTranslatedText("Nutrition Information"),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = ModernDarkText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Modern nutrition table
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Table header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ModernLightBlue, RoundedCornerShape(8.dp))
                                .padding(vertical = 12.dp, horizontal = 16.dp)
                        ) {
                            Text(
                                text = rememberTranslatedText("Nutrient"),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = ModernDarkText,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.weight(2f)
                            )
                            Text(
                                text = rememberTranslatedText("Amount"),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = ModernDarkText,
                                    fontWeight = FontWeight.Bold
                                ),
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Display each nutrition item
                        nutritionalInfo.entries.forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp, horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = rememberTranslatedText(entry.key),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = ModernDarkText
                                    ),
                                    modifier = Modifier.weight(2f)
                                )
                                Text(
                                    text = entry.value,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = ModernDarkText,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Divider(
                                color = ModernDarkText.copy(alpha = 0.1f),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModernHealthScoreSection(productData: Map<String, Any>) {
    val healthScore = (productData["healthScore"] as? Number)?.toInt() ?: 0
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ModernPurple.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_health_profile),
                    contentDescription = null,
                    tint = ModernDarkText,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = rememberTranslatedText("Health Score"),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = ModernDarkText,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Modern circular health score display
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape)
                    .shadow(8.dp, CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = when {
                                healthScore >= 80 -> listOf(ModernGreen, ModernGreen.copy(alpha = 0.7f))
                                healthScore >= 60 -> listOf(Color(0xFF8BC34A), Color(0xFF8BC34A).copy(alpha = 0.7f))
                                healthScore >= 40 -> listOf(ModernYellow, ModernYellow.copy(alpha = 0.7f))
                                healthScore >= 20 -> listOf(Color(0xFFFF9800), Color(0xFFFF9800).copy(alpha = 0.7f))
                                else -> listOf(ModernRed, ModernRed.copy(alpha = 0.7f))
                            }
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = healthScore.toString(),
                        color = Color.White,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Score",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Health rating
            Text(
                text = rememberTranslatedText(
                    when {
                        healthScore >= 80 -> "Excellent"
                        healthScore >= 60 -> "Good"
                        healthScore >= 40 -> "Average"
                        healthScore >= 20 -> "Below Average"
                        else -> "Poor"
                    }
                ),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = when {
                        healthScore >= 80 -> ModernGreen
                        healthScore >= 60 -> Color(0xFF8BC34A)
                        healthScore >= 40 -> ModernYellow
                        healthScore >= 20 -> Color(0xFFFF9800)
                        else -> ModernRed
                    },
                    fontWeight = FontWeight.Bold
                )
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Health description
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = rememberTranslatedText(
                        when {
                            healthScore >= 80 -> "This product has excellent nutritional value and is considered very healthy."
                            healthScore >= 60 -> "This product has good nutritional quality and is a healthy choice."
                            healthScore >= 40 -> "This product has average nutritional quality. Consume in moderation."
                            healthScore >= 20 -> "This product has suboptimal nutritional quality. Limit consumption."
                            else -> "This product has poor nutritional quality. Consider healthier alternatives."
                        }
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(color = ModernDarkText),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

// New section for allergens info
@Composable
fun ModernAllergensSection(productData: Map<String, Any>) {
    val allergens = productData["allergens"] as? String
    val traces = productData["traces"] as? String
    
    if (!allergens.isNullOrEmpty() || !traces.isNullOrEmpty()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ModernRed.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = ic_warning),
                        contentDescription = null,
                        tint = ModernRed,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = rememberTranslatedText("Allergen Information"),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = ModernDarkText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = ModernDarkText.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(16.dp))
                
                // Allergens
                if (!allergens.isNullOrEmpty()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = rememberTranslatedText("Contains:"),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = ModernDarkText,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = rememberTranslatedText(allergens),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = ModernDarkText
                                ),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                
                // May contain traces
                if (!traces.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = rememberTranslatedText("May Contain Traces of:"),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = ModernDarkText,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = rememberTranslatedText(traces),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = ModernDarkText
                                ),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// New section for additives
@Composable
fun ModernAdditivesSection(productData: Map<String, Any>) {
    val additives = productData["additives"] as? String
    val additivesCount = productData["additivesCount"] as? Number
    val additivesText = productData["additivesText"] as? String
    
    if (!additives.isNullOrEmpty() || !additivesText.isNullOrEmpty() || (additivesCount != null && additivesCount.toInt() > 0)) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ModernYellow.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_info), // Should be replaced with a proper additives icon
                        contentDescription = null,
                        tint = Color(0xFFFF9800), // Orange for additives
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = rememberTranslatedText("Additives"),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = ModernDarkText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    
                    if (additivesCount != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFF9800)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = additivesCount.toString(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = ModernDarkText.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(16.dp))
                
                if (!additives.isNullOrEmpty() || !additivesText.isNullOrEmpty()) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            if (!additivesText.isNullOrEmpty()) {
                                Text(
                                    text = rememberTranslatedText(additivesText),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = ModernDarkText
                                    )
                                )
                            } else if (!additives.isNullOrEmpty()) {
                                Text(
                                    text = rememberTranslatedText(additives),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = ModernDarkText
                                    )
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = rememberTranslatedText("This product contains additives, but detailed information is not available."),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = ModernDarkText.copy(alpha = 0.7f)
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

// New section for not recommended for
@Composable
fun ModernNotRecommendedForSection(productData: Map<String, Any>) {
    @Suppress("UNCHECKED_CAST")
    val notRecommendedFor = productData["notRecommendedFor"] as? List<String>
    val notRecommendedText = productData["notRecommendedText"] as? String
    
    if (!notRecommendedFor.isNullOrEmpty() || !notRecommendedText.isNullOrEmpty()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ModernPink.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = ic_warning),
                        contentDescription = null,
                        tint = ModernPink,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = rememberTranslatedText("Not Recommended For"),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = ModernDarkText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = ModernDarkText.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(16.dp))
                
                if (!notRecommendedText.isNullOrEmpty()) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = rememberTranslatedText(notRecommendedText),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ModernDarkText
                            ),
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else if (!notRecommendedFor.isNullOrEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(16.dp)
                    ) {
                        notRecommendedFor.forEach { condition ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(ModernPink, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = rememberTranslatedText(condition),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = ModernDarkText
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// New section for environmental impact
@Composable
fun ModernEnvironmentalSection(productData: Map<String, Any>) {
    val ecoscore = productData["ecoscore"] as? String
    val ecoscoreGrade = productData["ecoscoreGrade"] as? String
    val packagingText = productData["packaging"] as? String
    
    if (!ecoscore.isNullOrEmpty() || !ecoscoreGrade.isNullOrEmpty() || !packagingText.isNullOrEmpty()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ModernGreen.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = ic_eco),
                        contentDescription = null,
                        tint = ModernGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = rememberTranslatedText("Environmental Impact"),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = ModernDarkText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = ModernDarkText.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(16.dp))
                
                // Eco-score
                if (!ecoscoreGrade.isNullOrEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Eco-score grade
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    when (ecoscoreGrade.uppercase()) {
                                        "A" -> Color(0xFF3D9970)
                                        "B" -> Color(0xFF8CC054)
                                        "C" -> Color(0xFFFFDC00)
                                        "D" -> Color(0xFFFF9E36)
                                        "E" -> Color(0xFFE63E11)
                                        else -> Color.Gray
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ecoscoreGrade.uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rememberTranslatedText("Eco-Score"),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = ModernDarkText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            
                            Text(
                                text = when (ecoscoreGrade.uppercase()) {
                                    "A" -> "Very low environmental impact"
                                    "B" -> "Low environmental impact"
                                    "C" -> "Moderate environmental impact"
                                    "D" -> "High environmental impact"
                                    "E" -> "Very high environmental impact"
                                    else -> "Unknown environmental impact"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = ModernDarkText.copy(alpha = 0.7f)
                                )
                            )
                        }
                    }
                }
                
                // Packaging information
                if (!packagingText.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = rememberTranslatedText("Packaging:"),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = ModernDarkText,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = rememberTranslatedText(packagingText),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = ModernDarkText
                                ),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
} 