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
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.ui.theme.SecondaryGreen
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.toxitracker.api.ProductRepository
import kotlinx.coroutines.launch
import androidx.navigation.compose.rememberNavController
import com.example.toxitracker.screens.OcrResult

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
    
    // For manual barcode entry
    var isManualEntry by remember { mutableStateOf(barcode == "manual") }
    var manualBarcode by remember { mutableStateOf("") }
    
    val coroutineScope = rememberCoroutineScope()
    val productRepository = remember { ProductRepository() }
    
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
    
    // Process OCR results when available
    LaunchedEffect(ocrResult) {
        ocrResult?.let { result ->
            if (result.ingredients.isNotBlank()) {
                ocrIngredientsText = result.ingredients
            }
            
            if (result.nutritionalInfo.isNotBlank()) {
                ocrNutritionalText = result.nutritionalInfo
            }
            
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
                    result.onSuccess {
                        product = it
                        error = null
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
                        Text(text = stringResource(id = R.string.loading_product_details))
                        
                        if (barcode != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${stringResource(id = R.string.barcode)}: $barcode",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                }
            } else if (product != null) {
                // Create a local non-nullable reference to product to avoid smart cast issues
                val nonNullProduct = product!!
                
                // Product Image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    if (nonNullProduct.imageUrl != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(nonNullProduct.imageUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = nonNullProduct.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            error = painterResource(id = R.drawable.sample_burger)
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.sample_burger),
                            contentDescription = nonNullProduct.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    
                    // Add OCR capture button
                    IconButton(
                        onClick = { 
                            navController.navigate("ocr_capture/$barcode") 
                        },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                            .size(48.dp)
                            .background(Color.White.copy(alpha = 0.8f), CircleShape)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.camera_icon),
                            contentDescription = "Scan Packaging",
                            tint = PrimaryGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    // Health Score bubble
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                            .size(60.dp)
                            .background(PrimaryGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${nonNullProduct.healthScore}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                            Text(
                                text = "Score",
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                
                // Product Title and Barcode
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = nonNullProduct.name ?: stringResource(id = R.string.unknown_product),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = "${stringResource(id = R.string.barcode)} $barcode",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = nonNullProduct.brand ?: stringResource(id = R.string.unknown_brand),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Health score card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF5F5F5)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.health_insights),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                HealthIndicator(
                                    title = stringResource(id = R.string.sugar),
                                    value = nonNullProduct.sugarLevel ?: 0,
                                    maxValue = 5,
                                    color = if ((nonNullProduct.sugarLevel ?: 0) > 3) Color.Red else SecondaryGreen
                                )
                                
                                HealthIndicator(
                                    title = stringResource(id = R.string.salt),
                                    value = nonNullProduct.saltLevel ?: 0,
                                    maxValue = 5,
                                    color = if ((nonNullProduct.saltLevel ?: 0) > 3) Color.Red else SecondaryGreen
                                )
                                
                                HealthIndicator(
                                    title = stringResource(id = R.string.fat),
                                    value = nonNullProduct.fatLevel ?: 0,
                                    maxValue = 5,
                                    color = if ((nonNullProduct.fatLevel ?: 0) > 3) Color.Red else SecondaryGreen
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Ingredients Card - Use OCR data if available
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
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
                                
                                // Edit with OCR button
                                IconButton(
                                    onClick = { navController.navigate("ocr_capture/$barcode") },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Ingredients",
                                        tint = PrimaryGreen
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = ocrIngredientsText ?: nonNullProduct.ingredients ?: "Ingredients information not available",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Nutrition Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(id = R.string.nutrition_facts),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                
                                // Edit with OCR button
                                IconButton(
                                    onClick = { navController.navigate("ocr_capture/$barcode") },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Nutrition",
                                        tint = PrimaryGreen
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // If we have OCR nutrition data, display it
                            if (ocrNutritionalText != null) {
                                Text(
                                    text = ocrNutritionalText!!,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            } else {
                                // Display standard nutrition rows
                                NutritionRow(stringResource(id = R.string.calories), "${nonNullProduct.calories ?: 0} ${stringResource(id = R.string.calories_unit)}")
                                NutritionRow(stringResource(id = R.string.protein), "${nonNullProduct.protein ?: 0}g")
                                NutritionRow(stringResource(id = R.string.carbohydrates), "${nonNullProduct.carbs ?: 0}g")
                                NutritionRow(stringResource(id = R.string.fat), "${nonNullProduct.fat ?: 0}g")
                                NutritionRow(stringResource(id = R.string.sugar), "${nonNullProduct.sugar ?: 0}g")
                                NutritionRow(stringResource(id = R.string.salt), "${nonNullProduct.salt ?: 0}g")
                                
                                // If we have more comprehensive nutrition info, display it
                                if (nonNullProduct.completeNutrients?.isNotEmpty() == true) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    // Add a title for detailed nutrition
                                    Text(
                                        text = stringResource(id = R.string.complete_nutrition),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Gray
                                    )
                                    
                                    Spacer(modifier = Modifier.height(4.dp))
                                    
                                    // Basic macro info section
                                    
                                    // Energy (already covered by calories but might have more info)
                                    nonNullProduct.completeNutrients["Energy"]?.let {
                                        NutritionRow(stringResource(id = R.string.energy), it.getFormattedValue())
                                    }
                                    
                                    // Fats section
                                    val hasFatData = nonNullProduct.completeNutrients.keys.any { 
                                        it == "Fat" || it == "Saturated Fat" || it == "Trans Fat" 
                                    }
                                    
                                    if (hasFatData) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = stringResource(id = R.string.fats_category),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Gray
                                        )
                                        
                                        // Fat and sub-categories
                                        nonNullProduct.completeNutrients["Fat"]?.let {
                                            NutritionRow(stringResource(id = R.string.total_fat), it.getFormattedValue())
                                        }
                                        
                                        nonNullProduct.completeNutrients["Saturated Fat"]?.let {
                                            NutritionRow(stringResource(id = R.string.saturated_fat), it.getFormattedValue())
                                        }
                                        
                                        nonNullProduct.completeNutrients["Trans Fat"]?.let {
                                            NutritionRow(stringResource(id = R.string.trans_fat), it.getFormattedValue())
                                        }
                                        
                                        nonNullProduct.completeNutrients["Cholesterol"]?.let {
                                            NutritionRow(stringResource(id = R.string.cholesterol_nutrient), it.getFormattedValue())
                                        }
                                    }
                                    
                                    // Carbs section
                                    val hasCarbData = nonNullProduct.completeNutrients.keys.any { 
                                        it == "Carbohydrates" || it == "Sugars" || it == "Fiber" 
                                    }
                                    
                                    if (hasCarbData) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = stringResource(id = R.string.carbs_category),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Gray
                                        )
                                        
                                        // Carbs and sub-categories
                                        nonNullProduct.completeNutrients["Carbohydrates"]?.let {
                                            NutritionRow(stringResource(id = R.string.total_carbohydrates), it.getFormattedValue())
                                        }
                                        
                                        nonNullProduct.completeNutrients["Sugars"]?.let {
                                            NutritionRow(stringResource(id = R.string.sugars), it.getFormattedValue())
                                        }
                                        
                                        nonNullProduct.completeNutrients["Fiber"]?.let {
                                            NutritionRow(stringResource(id = R.string.fiber), it.getFormattedValue())
                                        }
                                    }
                                    
                                    // Proteins
                                    nonNullProduct.completeNutrients["Proteins"]?.let {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        NutritionRow(stringResource(id = R.string.proteins), it.getFormattedValue())
                                    }
                                    
                                    // Salt and Sodium section
                                    val hasSaltData = nonNullProduct.completeNutrients.keys.any { 
                                        it == "Salt" || it == "Sodium" 
                                    }
                                    
                                    if (hasSaltData) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = stringResource(id = R.string.salt_sodium_category),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Gray
                                        )
                                        
                                        // Salt and sodium
                                        nonNullProduct.completeNutrients["Salt"]?.let {
                                            NutritionRow(stringResource(id = R.string.salt), it.getFormattedValue())
                                        }
                                        
                                        nonNullProduct.completeNutrients["Sodium"]?.let {
                                            NutritionRow(stringResource(id = R.string.sodium), it.getFormattedValue())
                                        }
                                    }
                                    
                                    // Vitamins and Minerals section
                                    val hasVitaminData = nonNullProduct.completeNutrients.keys.any { 
                                        it.contains("Vitamin") || it == "Calcium" || it == "Iron" 
                                    }
                                    
                                    if (hasVitaminData) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = stringResource(id = R.string.vitamins_minerals_category),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Gray
                                        )
                                        
                                        nonNullProduct.completeNutrients["Vitamin A"]?.let {
                                            NutritionRow(stringResource(id = R.string.vitamin_a), it.getFormattedValue())
                                        }
                                        
                                        nonNullProduct.completeNutrients["Vitamin C"]?.let {
                                            NutritionRow(stringResource(id = R.string.vitamin_c), it.getFormattedValue())
                                        }
                                        
                                        nonNullProduct.completeNutrients["Calcium"]?.let {
                                            NutritionRow(stringResource(id = R.string.calcium), it.getFormattedValue())
                                        }
                                        
                                        nonNullProduct.completeNutrients["Iron"]?.let {
                                            NutritionRow(stringResource(id = R.string.iron), it.getFormattedValue())
                                        }
                                    }
                                    
                                    // Alcohol
                                    nonNullProduct.completeNutrients["Alcohol"]?.let {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        NutritionRow(stringResource(id = R.string.alcohol), it.getFormattedValue())
                                    }
                                    
                                    // Display any other nutrients we might have that weren't covered above
                                    val coveredNutrients = listOf(
                                        "Energy", "Fat", "Saturated Fat", "Trans Fat", "Cholesterol",
                                        "Carbohydrates", "Sugars", "Added Sugars", "Fiber", "Proteins",
                                        "Salt", "Sodium", "Vitamin A", "Vitamin C", "Calcium", "Iron", "Alcohol"
                                    )
                                    
                                    // Split other nutrients into additives and regular nutrients
                                    val additiveNutrients = nonNullProduct.completeNutrients.filter { entry -> 
                                        entry.key !in coveredNutrients && 
                                        (entry.key.contains("(") || entry.key.contains("Regulator") || 
                                         entry.key.contains("Stabilizer") || entry.key.contains("Colour") ||
                                         entry.key.contains("Caffeine"))
                                    }
                                    
                                    val otherRegularNutrients = nonNullProduct.completeNutrients.filter { entry -> 
                                        entry.key !in coveredNutrients && entry.key !in additiveNutrients.keys
                                    }
                                    
                                    // Show additives section if present
                                    if (additiveNutrients.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = "Additives & Special Ingredients",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Gray
                                        )
                                        
                                        Spacer(modifier = Modifier.height(4.dp))
                                        
                                        additiveNutrients.forEach { (name, info) ->
                                            NutritionRow(name, info.getFormattedValue())
                                        }
                                    }
                                    
                                    // Show other regular nutrients if present
                                    if (otherRegularNutrients.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = stringResource(id = R.string.other_nutrients_category),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Gray
                                        )
                                        
                                        otherRegularNutrients.forEach { (name, info) ->
                                            NutritionRow(name, info.getFormattedValue())
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Highlighted Ingredients
                    Text(
                        text = stringResource(id = R.string.highlighted_ingredients),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    nonNullProduct.highlightedIngredients?.forEach { ingredient ->
                        HighlightedIngredientItem(
                            name = ingredient.name,
                            description = ingredient.description,
                            warningLevel = ingredient.warningLevel
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Save button
                    Button(
                        onClick = { /* Save product */ },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryGreen
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.save_to_my_products),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                }
            } else {
                // Product not found UI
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
                            tint = Color.Red.copy(alpha = 0.7f),
                            modifier = Modifier.size(80.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = stringResource(id = R.string.product_not_found),
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "${stringResource(id = R.string.barcode_not_found)} $barcode",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        
                        if (error != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Card(
                                modifier = Modifier.fillMaxWidth(0.9f),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.Red.copy(alpha = 0.1f)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = error!!,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Red,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    // Retry loading
                                    isLoading = true
                                    error = null
                                    coroutineScope.launch {
                                        try {
                                            val result = productRepository.getProductByBarcode(barcode ?: "")
                                            result.onSuccess {
                                                product = it
                                                error = null
                                            }.onFailure {
                                                error = it.message
                                            }
                                        } catch (e: Exception) {
                                            error = e.message
                                        } finally {
                                            isLoading = false
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Gray
                                ),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text(text = stringResource(id = R.string.retry))
                            }
                            
                            Button(
                                onClick = { navController.popBackStack() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryGreen
                                )
                            ) {
                                Text(text = stringResource(id = R.string.scan_different_product))
                            }
                        }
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