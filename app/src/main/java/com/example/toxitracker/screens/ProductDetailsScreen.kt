package com.example.toxitracker.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Observer
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.models.HighlightedIngredient
import com.example.toxitracker.models.Product
import com.example.toxitracker.models.ProductAnalysisResponse
import com.example.toxitracker.models.ProductResponse
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.ui.theme.SecondaryGreen
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.toxitracker.api.ProductRepository
import com.example.toxitracker.utils.GeminiProductAnalyzer
import kotlinx.coroutines.launch
import androidx.navigation.compose.rememberNavController
import com.example.toxitracker.screens.OcrResult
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

@Composable
fun ProductDetailsScreen(
    navController: NavHostController,
    barcode: String?
) {
    val scrollState = rememberScrollState()
    var product by remember { mutableStateOf<Product?>(null) }
    var isLoading by remember { mutableStateOf(true) }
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
    
    LaunchedEffect(barcode) {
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
                    }
                } catch (e: Exception) {
                    error = e.message
                } finally {
                    isLoading = false
                }
            }
        } else if (barcode != "manual") {
            error = "Invalid barcode"
            isLoading = false
        } else {
            // Manual entry mode
            isLoading = false
        }
    }
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Top Bar with back button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryGreen)
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                
                Text(
                    text = stringResource(id = R.string.product_details),
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
            
            if (isManualEntry) {
                // Manual barcode entry UI
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(id = R.string.manual_barcode_entry),
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        androidx.compose.material3.OutlinedTextField(
                            value = manualBarcode,
                            onValueChange = { manualBarcode = it.trim() },
                            label = { Text(stringResource(id = R.string.enter_barcode)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Button(
                            onClick = {
                                if (manualBarcode.isNotEmpty()) {
                                    // Navigate to product details with entered barcode
                                    navController.navigate(
                                        com.example.toxitracker.navigation.Screen.ProductDetails.createRoute(manualBarcode)
                                    ) {
                                        // Pop the current manual entry screen
                                        popUpTo(navController.currentBackStackEntry?.destination?.route ?: "") { 
                                            inclusive = true 
                                        }
                                    }
                                }
                            },
                            enabled = manualBarcode.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryGreen,
                                disabledContainerColor = Color.Gray
                            )
                        ) {
                            Text(stringResource(id = R.string.search))
                        }
                    }
                }
            } else if (isLoading) {
                // Loading UI
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = PrimaryGreen,
                            modifier = Modifier.size(50.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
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
fun NutritionRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
    
    Divider(modifier = Modifier.padding(vertical = 4.dp))
}

@Composable
fun HighlightedIngredientItem(
    name: String,
    description: String,
    warningLevel: Int
) {
    val backgroundColor = when (warningLevel) {
        3 -> Color.Red.copy(alpha = 0.1f)
        2 -> Color(0xFFFFA500).copy(alpha = 0.1f) // Orange
        else -> Color.Yellow.copy(alpha = 0.1f)
    }
    
    val textColor = when (warningLevel) {
        3 -> Color.Red
        2 -> Color(0xFFFFA500) // Orange
        else -> Color(0xFFFFD700) // Gold
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(24.dp)
                )
                
                Spacer(modifier = Modifier.size(8.dp))
                
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
} 