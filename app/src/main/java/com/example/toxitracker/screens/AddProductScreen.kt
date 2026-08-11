package com.example.toxitracker.screens

import android.net.Uri
import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.toxitracker.R
import com.example.toxitracker.models.CommonNutritionalValues
import com.example.toxitracker.models.FoodCategories
import com.example.toxitracker.models.ProductSubmissionStep
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.ui.theme.DeepBlue
import com.example.toxitracker.ui.theme.DeepGreen
import com.example.toxitracker.ui.theme.DeepPink
import com.example.toxitracker.ui.theme.DeepYellow
import com.example.toxitracker.viewmodel.SubmissionStatus
import com.example.toxitracker.viewmodel.ProductSubmissionViewModel
import androidx.compose.material3.TextButton
import com.example.toxitracker.models.ServingInfo
import androidx.compose.ui.window.Dialog
import com.example.toxitracker.models.DietaryType
import com.example.toxitracker.models.NotRecommendedGroups
import com.example.toxitracker.models.FoodCertifications
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import com.example.toxitracker.models.CommonAllergens
import com.example.toxitracker.models.CommonAdditives
import com.example.toxitracker.viewmodel.ProductSubmissionViewModelFactory
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.navigation.Screen.Companion.createRoute

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    navController: NavHostController,
    barcode: String
) {
    // Debug log to verify barcode
    Log.d("AddProductScreen", "AddProductScreen launched with barcode: '$barcode'")

    // Create the viewModel with the initial barcode value - force a key to re-create when barcode changes
    val viewModel: ProductSubmissionViewModel = viewModel(
        factory = ProductSubmissionViewModelFactory(LocalContext.current.applicationContext as android.app.Application),
        key = "product_submission_$barcode"
    )
    
    // Debug log to check viewModel's initial state
    Log.d("AddProductScreen", "Initial viewModel barcode value: '${viewModel.productSubmission.barcode}'")
    
    // Colors for different steps
    val stepColors = listOf(
        Color(0xFF4FC3F7), // Light Blue for Barcode
        Color(0xFF66BB6A), // Light Green for Basic Info 
        Color(0xFFF06292), // Light Pink for Photos
        Color(0xFFFFD54F), // Light Yellow for Ingredients
        Color(0xFF4FC3F7), // Light Blue for Nutritional Info
        Color(0xFF66BB6A), // Light Green for Additional Info
        Color(0xFFF06292)  // Light Pink for Review
    )
    
    // Background color based on current step
    val backgroundColor = when(viewModel.currentStep) {
        ProductSubmissionStep.BARCODE_ENTRY -> Color(0xFFE1F5FE).copy(alpha = 0.3f) // Soft Blue
        ProductSubmissionStep.BASIC_INFO -> Color(0xFFE8F5E9).copy(alpha = 0.3f) // Soft Green
        ProductSubmissionStep.PHOTOS -> Color(0xFFFCE4EC).copy(alpha = 0.3f) // Soft Pink
        ProductSubmissionStep.INGREDIENTS -> Color(0xFFFFFDE7).copy(alpha = 0.3f) // Soft Yellow
        ProductSubmissionStep.NUTRITIONAL_INFO -> Color(0xFFE1F5FE).copy(alpha = 0.3f) // Soft Blue
        ProductSubmissionStep.ADDITIONAL_INFO -> Color(0xFFE8F5E9).copy(alpha = 0.3f) // Soft Green
        ProductSubmissionStep.REVIEW -> Color(0xFFFCE4EC).copy(alpha = 0.3f) // Soft Pink
    }
    
    // Set barcode when screen is created - this ensures it's set immediately
    LaunchedEffect(barcode) {
        Log.d("AddProductScreen", "LaunchedEffect triggered with barcode: '$barcode'")
        viewModel.setBarcode(barcode)
        Log.d("AddProductScreen", "After setBarcode, viewModel barcode value: '${viewModel.productSubmission.barcode}'")
    }
    
    Scaffold(
        topBar = {
            AddProductTopBar(
                currentStep = viewModel.currentStep,
                onBackClicked = {
                    if (viewModel.currentStep == ProductSubmissionStep.BARCODE_ENTRY) {
                        navController.popBackStack()
                    } else {
                        viewModel.previousStep()
                    }
                }
            )
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(backgroundColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .background(backgroundColor)
            ) {
                // Progress indicator
                val progress = remember(viewModel.currentStep) {
                    when (viewModel.currentStep) {
                        ProductSubmissionStep.BARCODE_ENTRY -> 0.125f
                        ProductSubmissionStep.BASIC_INFO -> 0.25f
                        ProductSubmissionStep.PHOTOS -> 0.375f
                        ProductSubmissionStep.INGREDIENTS -> 0.5f
                        ProductSubmissionStep.NUTRITIONAL_INFO -> 0.625f
                        ProductSubmissionStep.ADDITIONAL_INFO -> 0.75f
                        ProductSubmissionStep.REVIEW -> 1f
                    }
                }
                
                // Modern step indicator
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Background progress bar
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = stepColors[viewModel.currentStep.ordinal],
                        trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    )
                    
                    // Step indicator dots
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ProductSubmissionStep.values().forEachIndexed { index, step ->
                            val isCompleted = index <= viewModel.currentStep.ordinal
                            val isCurrent = index == viewModel.currentStep.ordinal
                            
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isCompleted) stepColors[index] 
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    )
                                    .border(
                                        width = if (isCurrent) 2.dp else 0.dp,
                                        color = if (isCurrent) stepColors[index] else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCompleted && !isCurrent) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(10.dp)
                                    )
                                } else if (isCurrent) {
                                    // Current step number
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Title
                Text(
                    text = when(viewModel.currentStep) {
                        ProductSubmissionStep.BARCODE_ENTRY -> stringResource(id = R.string.add_product)
                        ProductSubmissionStep.BASIC_INFO -> stringResource(id = R.string.basic_info)
                        ProductSubmissionStep.PHOTOS -> stringResource(id = R.string.product_photos)
                        ProductSubmissionStep.INGREDIENTS -> stringResource(id = R.string.ingredient_list)
                        ProductSubmissionStep.NUTRITIONAL_INFO -> stringResource(id = R.string.nutritional_info)
                        ProductSubmissionStep.ADDITIONAL_INFO -> stringResource(id = R.string.additional_info)
                        ProductSubmissionStep.REVIEW -> stringResource(id = R.string.review_submission)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = stepColors[viewModel.currentStep.ordinal]
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Description
                Text(
                    text = stringResource(id = R.string.add_product_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Content based on current step
                when (viewModel.currentStep) {
                    ProductSubmissionStep.BARCODE_ENTRY -> {
                        Log.d("AddProductScreen", "Rendering BARCODE_ENTRY step, viewModel barcode: '${viewModel.productSubmission.barcode}', barcode param: '$barcode'")
                        BarcodeEntryStep(
                            barcode = barcode,
                            productExists = viewModel.productExists,
                            isLoading = viewModel.isLoading,
                            onBarcodeChanged = { newBarcode ->
                                Log.d("AddProductScreen", "onBarcodeChanged called with: '$newBarcode'")
                                viewModel.setBarcode(newBarcode)
                            },
                            onScanBarcode = { 
                                // Navigate to the dedicated barcode scanner for adding products
                                Log.d("AddProductScreen", "onScanBarcode called, navigating to scanner")
                                navController.navigate(Screen.AddNewProductBarcodeScanner.route)
                            },
                            onContinue = { viewModel.nextStep() },
                            onEditExisting = { /* Navigate to edit product */ },
                            onSubmitAnyway = { viewModel.submitProduct() },
                            navController = navController
                        )
                    }
                    ProductSubmissionStep.BASIC_INFO -> {
                        BasicInfoStep(
                            name = viewModel.productSubmission.name,
                            brand = viewModel.productSubmission.brand,
                            category = viewModel.productSubmission.category,
                            quantity = viewModel.productSubmission.quantity,
                            onNameChanged = { name -> viewModel.setBasicInfo(name, viewModel.productSubmission.brand, viewModel.productSubmission.category, viewModel.productSubmission.quantity) },
                            onBrandChanged = { brand -> viewModel.setBasicInfo(viewModel.productSubmission.name, brand, viewModel.productSubmission.category, viewModel.productSubmission.quantity) },
                            onCategoryChanged = { category -> viewModel.setBasicInfo(viewModel.productSubmission.name, viewModel.productSubmission.brand, category, viewModel.productSubmission.quantity) },
                            onQuantityChanged = { quantity -> viewModel.setBasicInfo(viewModel.productSubmission.name, viewModel.productSubmission.brand, viewModel.productSubmission.category, quantity) },
                            onNextClicked = { viewModel.nextStep() },
                            onPreviousClicked = { viewModel.previousStep() }
                        )
                    }
                    ProductSubmissionStep.PHOTOS -> {
                        PhotosStep(
                            productImageUri = viewModel.productImageUri,
                            ingredientsImageUri = viewModel.ingredientsImageUri,
                            nutritionImageUri = viewModel.nutritionImageUri,
                            onProductImageSelected = { uri -> viewModel.setProductImage(uri) },
                            onIngredientsImageSelected = { uri -> viewModel.setIngredientsImage(uri) },
                            onNutritionImageSelected = { uri -> viewModel.setNutritionImage(uri) },
                            onNextClicked = { viewModel.nextStep() },
                            onPreviousClicked = { viewModel.previousStep() }
                        )
                    }
                    ProductSubmissionStep.INGREDIENTS -> {
                        IngredientsStep(
                            ingredients = viewModel.productSubmission.ingredients,
                            onIngredientsChanged = { ingredients -> viewModel.setIngredients(ingredients) },
                            onNextClicked = { viewModel.nextStep() },
                            onPreviousClicked = { viewModel.previousStep() }
                        )
                    }
                    ProductSubmissionStep.NUTRITIONAL_INFO -> {
                        NutritionalInfoStep(
                            nutritionalValues = viewModel.nutritionalValues,
                            onValueChanged = { index, value -> viewModel.updateNutritionalValue(index, value) },
                            onNextClicked = { viewModel.nextStep() },
                            onPreviousClicked = { viewModel.previousStep() }
                        )
                    }
                    ProductSubmissionStep.ADDITIONAL_INFO -> {
                        AdditionalInfoStep(
                            dietaryType = viewModel.dietaryType,
                            selectedAllergens = viewModel.selectedAllergens,
                            selectedAdditives = viewModel.selectedAdditives,
                            selectedNotRecommendedGroups = viewModel.selectedNotRecommendedGroups,
                            selectedCertifications = viewModel.selectedCertifications,
                            onDietaryTypeChanged = { viewModel.updateDietaryType(it) },
                            onAllergenToggled = { viewModel.toggleAllergen(it) },
                            onAdditiveToggled = { viewModel.toggleAdditive(it) },
                            onNotRecommendedGroupToggled = { viewModel.toggleNotRecommendedGroup(it) },
                            onCertificationToggled = { viewModel.toggleCertification(it) },
                            onNextClicked = { viewModel.nextStep() },
                            onPreviousClicked = { viewModel.previousStep() }
                        )
                    }
                    ProductSubmissionStep.REVIEW -> {
                        ReviewStepReference(
                            productSubmission = viewModel.productSubmission,
                            nutritionalValues = viewModel.nutritionalValues,
                            healthScore = viewModel.healthScore,
                            selectedAllergens = viewModel.selectedAllergens,
                            selectedAdditives = viewModel.selectedAdditives,
                            selectedLabels = viewModel.selectedLabels,
                            submissionStatus = viewModel.submissionStatus,
                            productImageUri = viewModel.productImageUri,
                            ingredientsImageUri = viewModel.ingredientsImageUri,
                            nutritionImageUri = viewModel.nutritionImageUri,
                            onSubmitClicked = { viewModel.submitProduct() },
                            onPreviousClicked = { viewModel.previousStep() },
                            onSuccessNavigate = {
                                // Navigate back to product details screen with the new barcode
                                navController.navigate(Screen.ProductDetails.createRoute(viewModel.productSubmission.barcode)) {
                                    popUpTo(Screen.AddProduct.route) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddProductTopBar(
    currentStep: ProductSubmissionStep,
    onBackClicked: () -> Unit
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = when (currentStep) {
                        ProductSubmissionStep.BARCODE_ENTRY -> stringResource(id = R.string.add_product)
                        ProductSubmissionStep.BASIC_INFO -> stringResource(id = R.string.basic_info)
                        ProductSubmissionStep.PHOTOS -> stringResource(id = R.string.product_photos)
                        ProductSubmissionStep.INGREDIENTS -> stringResource(id = R.string.ingredient_list)
                        ProductSubmissionStep.NUTRITIONAL_INFO -> stringResource(id = R.string.nutritional_info)
                        ProductSubmissionStep.ADDITIONAL_INFO -> stringResource(id = R.string.additional_info)
                        ProductSubmissionStep.REVIEW -> stringResource(id = R.string.review_submission)
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                // Subtitle for context
                Text(
                    text = "Step ${
                        when (currentStep) {
                            ProductSubmissionStep.BARCODE_ENTRY -> "1"
                            ProductSubmissionStep.BASIC_INFO -> "2" 
                            ProductSubmissionStep.PHOTOS -> "3"
                            ProductSubmissionStep.INGREDIENTS -> "4"
                            ProductSubmissionStep.NUTRITIONAL_INFO -> "5"
                            ProductSubmissionStep.ADDITIONAL_INFO -> "6"
                            ProductSubmissionStep.REVIEW -> "7"
                        }
                    } of 7",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.8f)
                    )
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onBackClicked) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = PrimaryGreen,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White
        ),
        modifier = Modifier.shadow(
            elevation = 8.dp,
            spotColor = Color.Black.copy(alpha = 0.1f),
            ambientColor = Color.Black.copy(alpha = 0.1f)
        )
    )
}

@Composable
fun BarcodeEntryStep(
    barcode: String,
    productExists: Boolean,
    isLoading: Boolean,
    onBarcodeChanged: (String) -> Unit,
    onScanBarcode: () -> Unit,
    onContinue: () -> Unit,
    onEditExisting: () -> Unit,
    onSubmitAnyway: () -> Unit,
    navController: NavHostController
) {
    val isManualEntry = barcode == "manual"
    
    // Log the incoming parameters
    Log.d("AddProductScreen", "BarcodeEntryStep: received barcode='$barcode', isManualEntry=$isManualEntry")
    
    // Use a mutable state that's initialized from and stays in sync with the barcode parameter
    var enteredBarcode by remember(barcode) { 
        Log.d("AddProductScreen", "Initializing enteredBarcode state with barcode: '$barcode'")
        // If barcode changes, immediately notify the parent
        if (!isManualEntry) {
            onBarcodeChanged(barcode)
        }
        mutableStateOf(if (isManualEntry) "" else barcode) 
    }
    
    // Log the initial state of enteredBarcode
    Log.d("AddProductScreen", "BarcodeEntryStep: initial enteredBarcode='$enteredBarcode'")
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.manual_barcode_entry),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4FC3F7) // Deep Blue
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Barcode input field - make sure this TextField properly updates
                OutlinedTextField(
                    value = enteredBarcode,
                    onValueChange = { 
                        Log.d("AddProductScreen", "TextField onValueChange: '$enteredBarcode' -> '$it'")
                        enteredBarcode = it
                        onBarcodeChanged(it)
                    },
                    label = { Text(stringResource(id = R.string.enter_barcode)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFF4FC3F7),
                        cursorColor = Color(0xFF4FC3F7),
                        focusedLabelColor = Color(0xFF4FC3F7)
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Scan barcode button - modern design
                Button(
                    onClick = onScanBarcode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4FC3F7)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 2.dp,
                        pressedElevation = 8.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.scan_barcode),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
                
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF4FC3F7),
                        modifier = Modifier.size(48.dp),
                        strokeWidth = 4.dp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "Checking product database...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF4FC3F7)
                    )
                }
            }
        }
        
        if (productExists) {
            // Show product exists message - modern card design
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFCE4EC).copy(alpha = 0.7f) // Soft pink for warning
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFFF06292), // Deep pink for warning icon
                            modifier = Modifier.size(24.dp)
                        )
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Text(
                            text = stringResource(id = R.string.product_exists),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF06292)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "This product is already in our database. You can edit the existing product or submit a new entry anyway.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onEditExisting,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFF06292)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFF06292)
                            )
                        ) {
                            Text(
                                text = stringResource(id = R.string.edit_existing),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                        
                        Button(
                            onClick = onSubmitAnyway,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF06292)
                            )
                        ) {
                            Text(
                                text = stringResource(id = R.string.submit_anyway),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }
        } else if (enteredBarcode.isNotEmpty() && enteredBarcode.length >= 8) {
            // Continue button - modern floating style
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF66BB6A)  // Deep green for continue
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 8.dp
                )
            ) {
                Text(
                    text = stringResource(id = R.string.continue_button),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
fun BasicInfoStep(
    name: String,
    brand: String,
    category: String,
    quantity: String,
    onNameChanged: (String) -> Unit,
    onBrandChanged: (String) -> Unit,
    onCategoryChanged: (String) -> Unit,
    onQuantityChanged: (String) -> Unit,
    onNextClicked: () -> Unit,
    onPreviousClicked: () -> Unit
) {
    var quantityValue by remember { mutableStateOf(quantity.split(" ").firstOrNull() ?: "") }
    var quantityUnit by remember { mutableStateOf(quantity.split(" ").getOrNull(1) ?: "g") }
    
    // Update the parent's quantity value when either quantityValue or quantityUnit changes
    LaunchedEffect(quantityValue, quantityUnit) {
        if (quantityValue.isNotBlank()) {
            onQuantityChanged("$quantityValue $quantityUnit")
        } else {
            onQuantityChanged("")
        }
    }
    
    // Initialize from the parent's quantity string if needed
    LaunchedEffect(quantity) {
        if (quantity.isNotBlank() && !quantity.contains(" ")) {
            // If quantity doesn't have a unit yet, just update the value part
            quantityValue = quantity
            onQuantityChanged("$quantity $quantityUnit")
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        // Modern card layout for input fields
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Product Name
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChanged,
                    label = { Text(stringResource(id = R.string.product_name_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFF66BB6A),
                        cursorColor = Color(0xFF66BB6A),
                        focusedLabelColor = Color(0xFF66BB6A)
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Brand Name
                OutlinedTextField(
                    value = brand,
                    onValueChange = onBrandChanged,
                    label = { Text(stringResource(id = R.string.brand_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFF66BB6A),
                        cursorColor = Color(0xFF66BB6A),
                        focusedLabelColor = Color(0xFF66BB6A)
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Category Dropdown - modernized
                Text(
                    text = stringResource(id = R.string.category),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE8F5E9).copy(alpha = 0.5f)
                    )
                ) {
                    CategoryDropdown(
                        selectedCategory = category,
                        onCategorySelected = onCategoryChanged
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Quantity section
                Text(
                    text = stringResource(id = R.string.quantity),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = quantityValue,
                        onValueChange = { quantityValue = it },
                        label = { Text("Amount") },
                        modifier = Modifier.weight(2f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedBorderColor = Color(0xFF66BB6A),
                            cursorColor = Color(0xFF66BB6A),
                            focusedLabelColor = Color(0xFF66BB6A)
                        )
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Unit dropdown
                    var unitExpanded by remember { mutableStateOf(false) }
                    
                    Box(modifier = Modifier.weight(1f)) {
                        ExposedDropdownMenuBox(
                            expanded = unitExpanded,
                            onExpandedChange = { unitExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = quantityUnit,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Unit") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                                modifier = Modifier.menuAnchor(),
                                shape = RoundedCornerShape(12.dp),
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    focusedBorderColor = Color(0xFF66BB6A),
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                )
                            )
                            
                            ExposedDropdownMenu(
                                expanded = unitExpanded,
                                onDismissRequest = { unitExpanded = false }
                            ) {
                                listOf("g", "kg", "ml", "L", "oz", "lb", "pieces").forEach { unit ->
                                    DropdownMenuItem(
                                        text = { Text(unit) },
                                        onClick = {
                                            quantityUnit = unit
                                            unitExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f, fill = true).height(100.dp))
        
        // Use our navigation buttons component
        NavigationButtons(
            onPreviousClicked = onPreviousClicked,
            onNextClicked = onNextClicked,
            nextEnabled = name.isNotBlank() && brand.isNotBlank() && category.isNotBlank() && quantityValue.isNotBlank(),
            nextColor = Color(0xFF66BB6A), // Deep Green for Basic Info step
            previousColor = Color(0xFF66BB6A)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var showCustomCategoryField by remember { mutableStateOf(selectedCategory.isNotBlank() && !FoodCategories.categories.contains(selectedCategory) && selectedCategory != "Other") }
    var customCategory by remember { mutableStateOf(if (showCustomCategoryField) selectedCategory else "") }
    
    // Update category selection when Other is chosen
    LaunchedEffect(showCustomCategoryField) {
        if (showCustomCategoryField && customCategory.isBlank()) {
            customCategory = ""
        } else if (!showCustomCategoryField && selectedCategory == "Other") {
            // When first switching to Other, don't overwrite the selected category yet
            // We'll do that once the user enters a custom category
        } else if (!showCustomCategoryField && customCategory.isNotBlank()) {
            customCategory = ""
        }
    }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedCategory,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(id = R.string.category)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
            )
            
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                // Add "Biscuit" to the top of the categories list
                val categoriesWithExtras = listOf("Biscuit") + FoodCategories.categories.filter { it != "Biscuit" } + listOf("Other")
                
                categoriesWithExtras.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(text = category) },
                        onClick = {
                            if (category == "Other") {
                                showCustomCategoryField = true
                            } else {
                                showCustomCategoryField = false
                                customCategory = ""
                            }
                            onCategorySelected(category)
                            expanded = false
                        }
                    )
                }
            }
        }
        
        // Show custom category field when "Other" is selected
        if (showCustomCategoryField) {
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = customCategory,
                onValueChange = { 
                    customCategory = it
                    if (it.isNotBlank()) {
                        onCategorySelected(it)
                    }
                },
                label = { Text("Specify Category") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
    }
}

@Composable
fun PhotosStep(
    productImageUri: Uri?,
    ingredientsImageUri: Uri?,
    nutritionImageUri: Uri?,
    onProductImageSelected: (Uri?) -> Unit,
    onIngredientsImageSelected: (Uri?) -> Unit,
    onNutritionImageSelected: (Uri?) -> Unit,
    onNextClicked: () -> Unit,
    onPreviousClicked: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var hasPermissions by remember { mutableStateOf(false) }
    var pendingCameraAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    
    // Image pickers for each type of image - create these regardless of permissions
    val productImagePickers = com.example.toxitracker.util.ImageCaptureUtil.rememberImagePickers(
        context = context,
        onImageCaptured = { uri ->
            Log.d("AddProductScreen", "Product image captured: $uri")
            onProductImageSelected(uri)
        }
    )
    
    val ingredientsImagePickers = com.example.toxitracker.util.ImageCaptureUtil.rememberImagePickers(
        context = context,
        onImageCaptured = { uri ->
            Log.d("AddProductScreen", "Ingredients image captured: $uri")
            onIngredientsImageSelected(uri)
        }
    )
    
    val nutritionImagePickers = com.example.toxitracker.util.ImageCaptureUtil.rememberImagePickers(
        context = context,
        onImageCaptured = { uri ->
            Log.d("AddProductScreen", "Nutrition image captured: $uri")
            onNutritionImageSelected(uri)
        }
    )
    
    // Handle pending actions after permissions are granted
    LaunchedEffect(hasPermissions) {
        if (hasPermissions && pendingCameraAction != null) {
            Log.d("AddProductScreen", "Executing pending camera action after permissions granted")
            pendingCameraAction?.invoke()
            pendingCameraAction = null
        }
    }
    
    // Request camera and storage permissions
    com.example.toxitracker.util.RequestCameraAndStoragePermissions(
        context = context,
        onAllPermissionsGranted = { 
            Log.d("AddProductScreen", "All permissions granted")
            hasPermissions = true 
        },
        onPermissionsDenied = { 
            Log.e("AddProductScreen", "Permissions denied")
            hasPermissions = false 
        }
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        if (!hasPermissions) {
            // Modern permission required card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Warning icon with shadow
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color(0xFFFCE4EC))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFFF06292),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = "Camera and Storage Access Required",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFF06292),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "To capture and save product photos, ToxiTrackers needs permission to access your camera and storage.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Button(
                        onClick = {
                            // This will trigger a re-composition and the permission request
                            hasPermissions = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF06292)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 3.dp
                        )
                    ) {
                        Text(
                            "Grant Permissions",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        } else {
            // Information about mandatory photos - modern card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFCE4EC).copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFFF06292),
                        modifier = Modifier.size(24.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Text(
                        text = "All three photos are required for product submission",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFF06292),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Product photo
            PhotoSection(
                title = stringResource(id = R.string.product_photo),
                imageUri = productImageUri,
                onTakePhotoClicked = { 
                    Log.d("AddProductScreen", "Take product photo clicked")
                    if (hasPermissions) {
                        productImagePickers.launchCamera()
                    } else {
                        // Store the action to execute after permissions are granted
                        pendingCameraAction = { productImagePickers.launchCamera() }
                        // Request permissions again
                        hasPermissions = false
                    }
                },
                onSelectFromGalleryClicked = { 
                    Log.d("AddProductScreen", "Select product photo clicked")
                    if (hasPermissions) {
                        productImagePickers.launchGallery()
                    } else {
                        // Store the action to execute after permissions are granted
                        pendingCameraAction = { productImagePickers.launchGallery() }
                        // Request permissions again
                        hasPermissions = false
                    }
                },
                onRemovePhotoClicked = { 
                    Log.d("AddProductScreen", "Remove product photo clicked")
                    onProductImageSelected(null) 
                },
                isRequired = true
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Ingredients photo
            PhotoSection(
                title = stringResource(id = R.string.ingredient_photo),
                imageUri = ingredientsImageUri,
                onTakePhotoClicked = { 
                    Log.d("AddProductScreen", "Take ingredients photo clicked")
                    if (hasPermissions) {
                        ingredientsImagePickers.launchCamera()
                    } else {
                        // Store the action to execute after permissions are granted
                        pendingCameraAction = { ingredientsImagePickers.launchCamera() }
                        // Request permissions again
                        hasPermissions = false
                    }
                },
                onSelectFromGalleryClicked = { 
                    Log.d("AddProductScreen", "Select ingredients photo clicked")
                    if (hasPermissions) {
                        ingredientsImagePickers.launchGallery()
                    } else {
                        // Store the action to execute after permissions are granted
                        pendingCameraAction = { ingredientsImagePickers.launchGallery() }
                        // Request permissions again
                        hasPermissions = false
                    }
                },
                onRemovePhotoClicked = { 
                    Log.d("AddProductScreen", "Remove ingredients photo clicked")
                    onIngredientsImageSelected(null) 
                },
                isRequired = true
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Nutrition photo
            PhotoSection(
                title = stringResource(id = R.string.nutrition_photo),
                imageUri = nutritionImageUri,
                onTakePhotoClicked = { 
                    Log.d("AddProductScreen", "Take nutrition photo clicked")
                    if (hasPermissions) {
                        nutritionImagePickers.launchCamera()
                    } else {
                        // Store the action to execute after permissions are granted
                        pendingCameraAction = { nutritionImagePickers.launchCamera() }
                        // Request permissions again
                        hasPermissions = false
                    }
                },
                onSelectFromGalleryClicked = { 
                    Log.d("AddProductScreen", "Select nutrition photo clicked")
                    if (hasPermissions) {
                        nutritionImagePickers.launchGallery()
                    } else {
                        // Store the action to execute after permissions are granted
                        pendingCameraAction = { nutritionImagePickers.launchGallery() }
                        // Request permissions again
                        hasPermissions = false
                    }
                },
                onRemovePhotoClicked = { 
                    Log.d("AddProductScreen", "Remove nutrition photo clicked")
                    onNutritionImageSelected(null) 
                },
                isRequired = true
            )
            
            // Warning if not all mandatory photos are provided
            if (productImageUri == null || ingredientsImageUri == null || nutritionImageUri == null) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE).copy(alpha = 0.7f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = null,
                            tint = Color.Red.copy(alpha = 0.8f),
                            modifier = Modifier.size(24.dp)
                        )
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Text(
                            text = "All photos are required to proceed to the next step",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFD32F2F),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Use our new navigation buttons component
        NavigationButtons(
            onPreviousClicked = onPreviousClicked,
            onNextClicked = onNextClicked,
            nextEnabled = (productImageUri != null && ingredientsImageUri != null && nutritionImageUri != null) || !hasPermissions,
            nextColor = Color(0xFFF06292), // Pink for Photos step
            previousColor = Color(0xFFF06292)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun PhotoSection(
    title: String,
    imageUri: Uri?,
    onTakePhotoClicked: () -> Unit,
    onSelectFromGalleryClicked: () -> Unit,
    onRemovePhotoClicked: () -> Unit,
    isRequired: Boolean = false
) {
    // Determine the color theme based on title
    val themeColor = when {
        title.contains("Product") -> Color(0xFF4FC3F7) // Light Blue for product
        title.contains("Ingredient") -> Color(0xFFFFD54F) // Light Yellow for ingredients
        title.contains("Nutrition") -> Color(0xFF66BB6A) // Light Green for nutrition
        else -> Color(0xFFF06292) // Light Pink as default
    }
    
    val lightThemeColor = when {
        title.contains("Product") -> Color(0xFFE1F5FE).copy(alpha = 0.6f) // Soft Blue
        title.contains("Ingredient") -> Color(0xFFFFFDE7).copy(alpha = 0.6f) // Soft Yellow
        title.contains("Nutrition") -> Color(0xFFE8F5E9).copy(alpha = 0.6f) // Soft Green
        else -> Color(0xFFFCE4EC).copy(alpha = 0.6f) // Soft Pink
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header row with title and required indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Small colored dot indicator
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(themeColor, CircleShape)
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = themeColor
                    )
                    
                    if (isRequired) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "*",
                            color = Color.Red,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                if (imageUri == null && isRequired) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFFEBEE).copy(alpha = 0.7f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Required",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Red
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (imageUri != null) {
                // Image display with shadow and proper styling
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .shadow(
                            elevation = 4.dp,
                            shape = RoundedCornerShape(12.dp),
                            spotColor = themeColor.copy(alpha = 0.3f)
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .background(lightThemeColor)
                ) {
                    // Image preview with Coil
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(imageUri)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                    
                    // Modern remove button with icon
                    IconButton(
                        onClick = onRemovePhotoClicked,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(36.dp)
                            .shadow(
                                elevation = 2.dp,
                                shape = CircleShape
                            )
                            .background(
                                color = Color.White.copy(alpha = 0.9f),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove",
                            tint = themeColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Add options to change the photo - more modern design
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Change photo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = themeColor,
                        fontWeight = FontWeight.Medium
                    )
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Camera button
                        Button(
                            onClick = onTakePhotoClicked,
                            contentPadding = PaddingValues(
                                horizontal = 12.dp,
                                vertical = 8.dp
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = themeColor
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Camera")
                        }
                        
                        // Gallery button
                        OutlinedButton(
                            onClick = onSelectFromGalleryClicked,
                            contentPadding = PaddingValues(
                                horizontal = 12.dp,
                                vertical = 8.dp
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, themeColor),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = themeColor
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Collections,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Gallery")
                        }
                    }
                }
            } else {
                // Empty state with modern design and proper animation feel
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .shadow(
                            elevation = 2.dp, 
                            shape = RoundedCornerShape(16.dp),
                            spotColor = themeColor.copy(alpha = 0.2f)
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .background(lightThemeColor)
                        .clickable(onClick = onTakePhotoClicked)
                        .border(
                            width = 1.dp,
                            color = themeColor.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        // Icon with larger size and themed color
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .shadow(
                                    elevation = 3.dp,
                                    shape = CircleShape,
                                    spotColor = themeColor.copy(alpha = 0.3f)
                                )
                                .clip(CircleShape)
                                .background(
                                    color = themeColor.copy(alpha = 0.15f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (title.contains("Product")) Icons.Default.PhotoCamera
                                    else if (title.contains("Ingredient")) Icons.Default.Info
                                    else Icons.Default.Info,
                                contentDescription = null,
                                tint = themeColor,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Tap to add $title",
                            style = MaterialTheme.typography.bodyLarge,
                            color = themeColor,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = if (isRequired) "This photo is required" else "Tap to add a photo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Camera and gallery buttons in a row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Camera button - filled style
                    Button(
                        onClick = onTakePhotoClicked,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            horizontal = 12.dp,
                            vertical = 10.dp
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = themeColor
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 2.dp,
                            pressedElevation = 4.dp
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Camera",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    // Gallery button - outlined style
                    OutlinedButton(
                        onClick = onSelectFromGalleryClicked,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            horizontal = 12.dp,
                            vertical = 10.dp
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, themeColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = themeColor
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Collections,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Gallery",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IngredientsStep(
    ingredients: String,
    onIngredientsChanged: (String) -> Unit,
    onNextClicked: () -> Unit,
    onPreviousClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Information card for instructions
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFFDE7).copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFFFFD54F), // Deep Yellow
                            modifier = Modifier.size(24.dp)
                        )
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Text(
                            text = stringResource(id = R.string.comma_separated),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6D4C41) // Brown text for better contrast on yellow
                        )
                    }
                }
                
                // Ingredients text field
                OutlinedTextField(
                    value = ingredients,
                    onValueChange = onIngredientsChanged,
                    label = { Text(stringResource(id = R.string.ingredients)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    minLines = 5,
                    maxLines = 10,
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFFFFD54F), // Deep Yellow
                        cursorColor = Color(0xFFFFD54F),
                        focusedLabelColor = Color(0xFFFFD54F)
                    )
                )
                
                // Example ingredients suggestion
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Example: Water, Sugar, Citric Acid, Natural Flavors",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.weight(1f, fill = true).height(100.dp))
        
        // Use the navigation buttons component 
        NavigationButtons(
            onPreviousClicked = onPreviousClicked,
            onNextClicked = onNextClicked,
            nextColor = Color(0xFFFFD54F), // Deep Yellow for Ingredients step
            previousColor = Color(0xFFFFD54F)
        )
    }
}

@Composable
fun NutritionalInfoStep(
    nutritionalValues: List<com.example.toxitracker.models.NutritionalValue>,
    onValueChanged: (Int, String) -> Unit,
    onNextClicked: () -> Unit,
    onPreviousClicked: () -> Unit
) {
    val viewModel: ProductSubmissionViewModel = viewModel()
    
    // Force use the ViewModel's nutritional values directly
    val currentNutritionalValues = viewModel.nutritionalValues
    
    var servingSize by remember { mutableStateOf(viewModel.servingSize) }
    var servingUnit by remember { mutableStateOf(viewModel.servingUnit) }
    var isPer100g by remember { mutableStateOf(viewModel.isPer100g) }
    
    // Dialog state for adding custom nutrient
    var showAddNutrientDialog by remember { mutableStateOf(false) }
    var customNutrientName by remember { mutableStateOf("") }
    var customNutrientValue by remember { mutableStateOf("") }
    var customNutrientUnit by remember { mutableStateOf("g") }
    
    // Add a trigger for refreshing the UI when a new nutrient is added
    var refreshTrigger by remember { mutableStateOf(0) }
    
    // Keep track of all custom added nutrients separately
    var customNutrients by remember { mutableStateOf(listOf<com.example.toxitracker.models.NutritionalValue>()) }
    
    // Create a structured list of nutrient values for grouped display
    val structuredNutrients = remember(currentNutritionalValues, refreshTrigger) {
        android.util.Log.d("NutritionalInfoStep", "Rebuilding structured nutrients, count: ${currentNutritionalValues.size}")
        
        // Map to easily find nutrients by name
        val nutrientMap = currentNutritionalValues.associateBy { it.name }
        
        // Create our structure based on request specification
        val structuredList = mutableListOf<Any>()
        
        // 1. Calories (Energy)
        structuredList.add("Energy")
        nutrientMap["Energy"]?.let { structuredList.add(it) }
        
        // 2. Macronutrients header
        structuredList.add("Macronutrients")
        
        // 2.1 Total Fat
        nutrientMap["Fat"]?.let { structuredList.add(it) }
        
        // 2.1.1 Saturated Fat (indented)
        nutrientMap["Saturated Fat"]?.let { structuredList.add(Pair(1, it)) }
        
        // 2.1.2 Trans Fat (indented)
        nutrientMap["Trans Fat"]?.let { structuredList.add(Pair(1, it)) }
        
        // 2.2 Carbohydrates header
        structuredList.add("Carbohydrates")
        
        // 2.2.1 Total Carbohydrates
        nutrientMap["Carbohydrates"]?.let { structuredList.add(it) }
        
        // 2.2.2 Dietary Fiber (indented)
        nutrientMap["Fiber"]?.let { structuredList.add(Pair(1, it)) }
        
        // 2.2.3 Sugars (indented)
        nutrientMap["Sugars"]?.let { structuredList.add(Pair(1, it)) }
        
        // 2.2.3.1 Natural Sugars (double indented)
        nutrientMap["Natural Sugars"]?.let { structuredList.add(Pair(2, it)) }
        
        // 2.2.3.2 Added Sugars (double indented)
        nutrientMap["Added Sugars"]?.let { structuredList.add(Pair(2, it)) }
        
        // 2.3 Protein
        structuredList.add("Protein")
        nutrientMap["Protein"]?.let { structuredList.add(it) }
        
        // 3 Sodium (Salt)
        structuredList.add("Minerals")
        nutrientMap["Salt"]?.let { structuredList.add(it) } 
        nutrientMap["Sodium"]?.let { structuredList.add(it) }
        
        // Find custom nutrients that aren't part of the standard structure
        val standardNutrientNames = setOf(
            "Energy", "Fat", "Saturated Fat", "Carbohydrates", "Fiber",
            "Sugars", "Natural Sugars", "Added Sugars", "Protein", "Salt", "Sodium",
            "Trans Fat"
        )
        
        // Get custom nutrients
        val newCustomNutrients = currentNutritionalValues.filter { 
            it.name !in standardNutrientNames 
        }
        
        // Update the custom nutrients list
        if (newCustomNutrients.isNotEmpty()) {
            customNutrients = newCustomNutrients
            android.util.Log.d("NutritionalInfoStep", "Found ${newCustomNutrients.size} custom nutrients")
        }
        
        structuredList
    }
    
    // Update viewModel on changes
    LaunchedEffect(servingSize) {
        viewModel.updateServingSize(servingSize)
    }
    
    LaunchedEffect(servingUnit) {
        viewModel.updateServingUnit(servingUnit)
    }
    
    LaunchedEffect(isPer100g) {
        viewModel.updatePer100g(isPer100g)
    }
    
    // Dialog for adding custom nutrient
    if (showAddNutrientDialog) {
        Dialog(
            onDismissRequest = { showAddNutrientDialog = false }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Add Custom Nutrient",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = customNutrientName,
                        onValueChange = { customNutrientName = it },
                        label = { Text("Nutrient Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Value input field
                    OutlinedTextField(
                        value = customNutrientValue,
                        onValueChange = { customNutrientValue = it },
                        label = { Text("Value") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Unit selection dropdown
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = customNutrientUnit,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Unit") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            listOf("g", "mg", "µg", "kcal", "kJ", "IU", "%").forEach { unit ->
                                DropdownMenuItem(
                                    text = { Text(unit) },
                                    onClick = {
                                        customNutrientUnit = unit
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { showAddNutrientDialog = false }
                        ) {
                            Text("Cancel")
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        Button(
                            onClick = {
                                if (customNutrientName.isNotBlank()) {
                                    // Create a new nutrient directly in our composable state
                                    val newNutrient = com.example.toxitracker.models.NutritionalValue(
                                        name = customNutrientName,
                                        value = customNutrientValue.trim(),
                                        unit = customNutrientUnit,
                                        per100g = isPer100g
                                    )
                                    
                                    // Update our local list of custom nutrients
                                    customNutrients = customNutrients + newNutrient
                                    
                                    // Also add to the ViewModel for persistence
                                    try {
                                        viewModel.addCustomNutrientWithValue(
                                            name = customNutrientName,
                                            value = customNutrientValue.trim(),
                                            unit = customNutrientUnit,
                                            per100g = isPer100g
                                        )
                                        
                                        // Increment the refresh trigger to force recomposition
                                        refreshTrigger += 1
                                        
                                        // Reset the fields and close dialog
                                        customNutrientName = ""
                                        customNutrientValue = ""
                                        showAddNutrientDialog = false
                                        
                                        // Log the addition for debugging
                                        android.util.Log.d("NutritionalInfoStep", "Added custom nutrient locally: ${newNutrient.name} = ${newNutrient.value} ${newNutrient.unit}")
                                        android.util.Log.d("NutritionalInfoStep", "Custom nutrients count: ${customNutrients.size}")
                                        
                                    } catch (e: Exception) {
                                        // Log the error but continue - don't crash the app
                                        android.util.Log.e("AddProductScreen", "Error adding custom nutrient", e)
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepBlue
                            ),
                            enabled = customNutrientName.isNotBlank()
                        ) {
                            Text("Add")
                        }
                    }
                }
            }
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Modern card layout for nutritional info
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Title
                Text(
                    text = "Nutritional Information",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DeepBlue
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Enter the nutritional values of the product",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Serving information card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE1F5FE).copy(alpha = 0.5f) // Soft blue background
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Serving Information",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepBlue
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Row for serving size
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = servingSize,
                                onValueChange = { servingSize = it },
                                label = { Text("Serving Size") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number
                                ),
                                shape = RoundedCornerShape(12.dp),
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    focusedBorderColor = DeepBlue,
                                    cursorColor = DeepBlue,
                                    focusedLabelColor = DeepBlue
                                )
                            )
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            // Dropdown for unit
                            var expanded by remember { mutableStateOf(false) }
                            
                            Box(modifier = Modifier.width(100.dp)) {
                                ExposedDropdownMenuBox(
                                    expanded = expanded,
                                    onExpandedChange = { expanded = it }
                                ) {
                                    OutlinedTextField(
                                        value = servingUnit,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Unit") },
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                        },
                                        modifier = Modifier.menuAnchor(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = TextFieldDefaults.outlinedTextFieldColors(
                                            focusedBorderColor = DeepBlue,
                                            cursorColor = DeepBlue,
                                            focusedLabelColor = DeepBlue
                                        )
                                    )
                                    
                                    ExposedDropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = { expanded = false }
                                    ) {
                                        val units = listOf("g", "ml", "oz", "serving")
                                        units.forEach { unit ->
                                            DropdownMenuItem(
                                                text = { Text(unit) },
                                                onClick = { 
                                                    servingUnit = unit
                                                    expanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Toggle for per 100g/100ml vs per serving
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Values are per:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Color(0xFFE1F5FE))
                                    .padding(4.dp)
                            ) {
                                // Per 100g option
                                Box(
                                    modifier = Modifier
                                        .clickable { isPer100g = true }
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            if (isPer100g) DeepBlue else Color.Transparent
                                        )
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "100g/100ml",
                                        color = if (isPer100g) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                
                                // Per serving option
                                Box(
                                    modifier = Modifier
                                        .clickable { isPer100g = false }
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            if (!isPer100g) DeepBlue else Color.Transparent
                                        )
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Serving",
                                        color = if (!isPer100g) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Nutritional values table with modern styling
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Color(0xFFE1F5FE).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = Color(0xFFE1F5FE).copy(alpha = 0.8f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Nutritional Values",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepBlue
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Table header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = DeepBlue.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Nutrient",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(2f),
                            color = DeepBlue
                        )
                        Text(
                            text = "Value",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            color = DeepBlue
                        )
                        Text(
                            text = "Unit",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            color = DeepBlue
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Render each section and nutrient
                    var currentSection = ""
                    structuredNutrients.forEachIndexed { index, item ->
                        when (item) {
                            is String -> {
                                // Section header
                                currentSection = item
                                Spacer(modifier = Modifier.height(if (index > 0) 16.dp else 8.dp))
                                Text(
                                    text = item,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            color = DeepBlue.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    color = DeepBlue
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            is com.example.toxitracker.models.NutritionalValue -> {
                                // Regular nutrient row
                                val nutrientIndex = nutritionalValues.indexOf(item)
                                if (nutrientIndex >= 0) {
                                    NutrientRow(
                                        nutrient = item,
                                        onValueChanged = { onValueChanged(nutrientIndex, it) },
                                        indentLevel = 0
                                    )
                                    if (index < structuredNutrients.size - 1 && 
                                        structuredNutrients[index + 1] !is String) {
                                        Divider(thickness = 0.5.dp, color = Color.LightGray)
                                    }
                                }
                            }
                            is Pair<*, *> -> {
                                // Indented nutrient row
                                val indentLevel = (item.first as? Int) ?: 0
                                val nutrient = (item.second as? com.example.toxitracker.models.NutritionalValue)
                                
                                if (nutrient != null) {
                                    val nutrientIndex = nutritionalValues.indexOf(nutrient)
                                    if (nutrientIndex >= 0) {
                                        NutrientRow(
                                            nutrient = nutrient,
                                            onValueChanged = { onValueChanged(nutrientIndex, it) },
                                            indentLevel = indentLevel
                                        )
                                        if (index < structuredNutrients.size - 1 && 
                                            structuredNutrients[index + 1] !is String) {
                                            Divider(thickness = 0.5.dp, color = Color.LightGray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    // Render custom nutrients section separately if any exist
                    if (customNutrients.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Other Nutrients",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = DeepBlue.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            color = DeepBlue
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Display each custom nutrient
                        customNutrients.forEachIndexed { index, nutrient ->
                            val nutrientIndex = nutritionalValues.indexOfFirst { 
                                it.name == nutrient.name && it.unit == nutrient.unit 
                            }
                            
                            if (nutrientIndex >= 0) {
                                NutrientRow(
                                    nutrient = nutrient,
                                    onValueChanged = { onValueChanged(nutrientIndex, it) },
                                    indentLevel = 0
                                )
                                
                                if (index < customNutrients.size - 1) {
                                    Divider(thickness = 0.5.dp, color = Color.LightGray)
                                }
                            } else {
                                // If not in main list for some reason, still show but don't allow edits
                                NutrientRowReadOnly(nutrient = nutrient)
                                
                                if (index < customNutrients.size - 1) {
                                    Divider(thickness = 0.5.dp, color = Color.LightGray)
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Add custom nutrient button
                    Button(
                        onClick = { showAddNutrientDialog = true },
                        modifier = Modifier.align(Alignment.End),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepBlue
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Custom Nutrient")
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Use navigation buttons component
        NavigationButtons(
            onPreviousClicked = onPreviousClicked,
            onNextClicked = onNextClicked,
            nextColor = DeepBlue,
            previousColor = DeepBlue
        )
    }
} 

@Composable
fun AdditionalInfoStep(
    dietaryType: DietaryType,
    selectedAllergens: List<String>,
    selectedAdditives: List<String>,
    selectedNotRecommendedGroups: List<String>,
    selectedCertifications: List<String>,
    onDietaryTypeChanged: (DietaryType) -> Unit,
    onAllergenToggled: (String) -> Unit,
    onAdditiveToggled: (String) -> Unit,
    onNotRecommendedGroupToggled: (String) -> Unit,
    onCertificationToggled: (String) -> Unit,
    onNextClicked: () -> Unit,
    onPreviousClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Title
        Text(
            text = stringResource(id = R.string.additional_info),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Dietary Type Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Dietary Type",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Radio buttons for dietary types
                DietaryType.values().forEach { type ->
                    if (type != DietaryType.NOT_SPECIFIED) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onDietaryTypeChanged(type) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = dietaryType == type,
                                onClick = { onDietaryTypeChanged(type) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = PrimaryGreen
                                )
                            )
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            Text(
                                text = when (type) {
                                    DietaryType.VEGETARIAN -> "Vegetarian"
                                    DietaryType.NON_VEGETARIAN -> "Non-Vegetarian"
                                    DietaryType.VEGAN -> "Vegan"
                                    else -> ""
                                },
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Allergens Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Allergens",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Select all allergens present in this product",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Grid of allergens using LazyVerticalGrid
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(200.dp)
                ) {
                    items(CommonAllergens.allergens) { allergen ->
                        ChipItem(
                            text = allergen,
                            isSelected = selectedAllergens.contains(allergen),
                            onToggle = { onAllergenToggled(allergen) }
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Additives Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Additives",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Select all additives present in this product",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Grid of additives using LazyVerticalGrid
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(200.dp)
                ) {
                    items(CommonAdditives.additives) { additive ->
                        ChipItem(
                            text = additive,
                            isSelected = selectedAdditives.contains(additive),
                            onToggle = { onAdditiveToggled(additive) }
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Not Recommended For Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Not Recommended For",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Select groups for whom this product is not recommended",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // List of groups
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    NotRecommendedGroups.groups.forEach { group ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNotRecommendedGroupToggled(group) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = selectedNotRecommendedGroups.contains(group),
                                onCheckedChange = { onNotRecommendedGroupToggled(group) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = PrimaryGreen
                                )
                            )
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            Text(
                                text = group,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Certifications Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Certifications",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Select all certifications applicable to this product",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Grid of certifications using LazyVerticalGrid
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(200.dp)
                ) {
                    items(FoodCertifications.certifications) { certification ->
                        ChipItem(
                            text = certification,
                            isSelected = selectedCertifications.contains(certification),
                            onToggle = { onCertificationToggled(certification) }
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Navigation Buttons at the bottom
        NavigationButtons(
            onPreviousClicked = onPreviousClicked,
            onNextClicked = onNextClicked,
            nextEnabled = dietaryType != DietaryType.NOT_SPECIFIED,
            nextText = stringResource(id = R.string.next),
            previousText = stringResource(id = R.string.previous)
        )
    }
}

@Composable
private fun ChipItem(
    text: String,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable { onToggle() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun ReviewStepReference(
    productSubmission: com.example.toxitracker.models.NewProductSubmission,
    nutritionalValues: List<com.example.toxitracker.models.NutritionalValue>,
    healthScore: Int,
    selectedAllergens: List<String>,
    selectedAdditives: List<String>,
    selectedLabels: List<String>,
    submissionStatus: kotlinx.coroutines.flow.StateFlow<com.example.toxitracker.viewmodel.SubmissionStatus>,
    productImageUri: android.net.Uri?,
    ingredientsImageUri: android.net.Uri?,
    nutritionImageUri: android.net.Uri?,
    onSubmitClicked: () -> Unit,
    onPreviousClicked: () -> Unit,
    onSuccessNavigate: () -> Unit
) {
    ReviewStep(
        productSubmission = productSubmission,
        nutritionalValues = nutritionalValues,
        healthScore = healthScore,
        selectedAllergens = selectedAllergens,
        selectedAdditives = selectedAdditives,
        selectedLabels = selectedLabels,
        submissionStatus = submissionStatus,
        productImageUri = productImageUri,
        ingredientsImageUri = ingredientsImageUri,
        nutritionImageUri = nutritionImageUri,
        onSubmitClicked = onSubmitClicked,
        onPreviousClicked = onPreviousClicked,
        onSuccessNavigate = onSuccessNavigate
    )
}

@Composable
fun NavigationButtons(
    onPreviousClicked: () -> Unit,
    onNextClicked: () -> Unit,
    nextEnabled: Boolean = true,
    nextText: String = stringResource(id = R.string.next),
    previousText: String = stringResource(id = R.string.previous),
    nextColor: Color = Color(0xFF66BB6A), // Default to green
    previousColor: Color = nextColor
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onPreviousClicked,
            modifier = Modifier
                .weight(1f)
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, previousColor),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = previousColor
            )
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = previousText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                )
            )
        }
        
        Button(
            onClick = onNextClicked,
            modifier = Modifier
                .weight(1f)
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = nextColor
            ),
            enabled = nextEnabled
        ) {
            Text(
                text = nextText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun NutrientRow(
    nutrient: com.example.toxitracker.models.NutritionalValue,
    onValueChanged: (String) -> Unit,
    indentLevel: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Add indentation based on level
        if (indentLevel > 0) {
            Spacer(modifier = Modifier.width((indentLevel * 16).dp))
        }
        
        Text(
            text = nutrient.name,
            modifier = Modifier.weight(2f),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (indentLevel == 0) FontWeight.SemiBold else FontWeight.Normal
            )
        )
        
        OutlinedTextField(
            value = nutrient.value,
            onValueChange = { onValueChanged(it) },
            modifier = Modifier.weight(1f),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center)
        )
        
        Text(
            text = nutrient.unit,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun NutrientRowReadOnly(
    nutrient: com.example.toxitracker.models.NutritionalValue
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = nutrient.name,
            modifier = Modifier.weight(2f),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold
            )
        )
        
        Text(
            text = nutrient.value,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )
        
        Text(
            text = nutrient.unit,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
    }
}