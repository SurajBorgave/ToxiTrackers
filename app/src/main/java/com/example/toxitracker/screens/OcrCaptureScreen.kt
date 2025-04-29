package com.example.toxitracker.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.toxitracker.R
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.utils.OcrProcessor
import com.google.mlkit.vision.text.Text
import kotlinx.coroutines.launch

@Composable
fun OcrCaptureScreen(
    navController: NavHostController,
    barcode: String?
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    
    var selectedTabIndex by remember { mutableStateOf(0) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var extractedText by remember { mutableStateOf<Text?>(null) }
    
    // State for manually edited text
    var ingredientsText by remember { mutableStateOf("") }
    var nutritionalText by remember { mutableStateOf("") }
    
    // OCR processor
    val ocrProcessor = remember { OcrProcessor(context) }
    
    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && imageUri != null) {
            isProcessing = true
            coroutineScope.launch {
                val ocrResult = ocrProcessor.processImage(imageUri!!)
                extractedText = ocrResult
                
                // Auto-categorize text into ingredients and nutrition
                val text = ocrResult?.text ?: ""
                val (ingredients, nutrition) = categorizeText(text)
                
                if (selectedTabIndex == 0) { // Ingredients tab
                    ingredientsText = ingredients
                } else { // Nutrition tab
                    nutritionalText = nutrition
                }
                
                isProcessing = false
            }
        }
    }
    
    // Gallery launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            imageUri = uri
            isProcessing = true
            coroutineScope.launch {
                val ocrResult = ocrProcessor.processImage(uri)
                extractedText = ocrResult
                
                // Auto-categorize text into ingredients and nutrition
                val text = ocrResult?.text ?: ""
                val (ingredients, nutrition) = categorizeText(text)
                
                if (selectedTabIndex == 0) { // Ingredients tab
                    ingredientsText = ingredients
                } else { // Nutrition tab
                    nutritionalText = nutrition
                }
                
                isProcessing = false
            }
        }
    }
    
    // Create a temporary file for camera capture
    LaunchedEffect(Unit) {
        imageUri = ocrProcessor.createImageUri()
    }
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // App Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryGreen)
                    .padding(8.dp)
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                
                Text(
                    text = stringResource(id = R.string.capture_product_info),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
                
                // Save button
                IconButton(
                    onClick = { 
                        // Save captured data and navigate back
                        navController.previousBackStackEntry?.savedStateHandle?.set(
                            "ocrResult", 
                            OcrResult(
                                ingredients = ingredientsText,
                                nutritionalInfo = nutritionalText,
                                productBarcode = barcode
                            )
                        )
                        navController.popBackStack()
                    },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Save",
                        tint = Color.White
                    )
                }
            }
            
            // Tabs for Ingredients vs Nutrition Facts
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = PrimaryGreen.copy(alpha = 0.7f),
                contentColor = Color.White
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Ingredients") }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Nutrition Facts") }
                )
            }
            
            // Content area
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Display image if available
                imageUri?.let { uri ->
                    Image(
                        painter = rememberAsyncImagePainter(uri),
                        contentDescription = "Captured Image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                }
                
                // Camera and gallery buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = { 
                            imageUri?.let { uri ->
                                cameraLauncher.launch(uri)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.camera_icon),
                            contentDescription = "Take Photo",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Take Photo")
                    }
                    
                    Button(
                        onClick = { galleryLauncher.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.gallery_icon),
                            contentDescription = "Choose Photo",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("From Gallery")
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Loading indicator
                if (isProcessing) {
                    CircularProgressIndicator(color = PrimaryGreen)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Processing image...")
                }
                
                // Editable text field
                if (selectedTabIndex == 0) {
                    Text(
                        text = "Ingredients",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    TextField(
                        value = ingredientsText,
                        onValueChange = { ingredientsText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        placeholder = { Text("Enter or edit ingredients here...") }
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Edit the text above as needed to correct any OCR errors",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                } else {
                    Text(
                        text = "Nutrition Facts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    TextField(
                        value = nutritionalText,
                        onValueChange = { nutritionalText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        placeholder = { Text("Enter or edit nutrition facts here...") }
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Edit the text above as needed to correct any OCR errors",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Help text
                Text(
                    text = "Tips for best results:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "• Ensure good lighting\n• Hold camera steady\n• Capture clear, close-up images\n• Use tab buttons to switch between ingredients and nutrition facts",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// Helper function to categorize extracted text into ingredients and nutrition facts
private fun categorizeText(text: String): Pair<String, String> {
    val lowerText = text.lowercase()
    
    // Common markers for nutritional information
    val nutritionMarkers = listOf(
        "nutrition facts", "nutritional information", "nutrition information",
        "calories", "energy", "protein", "carbohydrate", "fat", "sodium",
        "per 100", "per serving", "servings per", "dietary"
    )
    
    // Common markers for ingredients
    val ingredientMarkers = listOf(
        "ingredients", "contains", "may contain", "allergens", "produced in"
    )
    
    // Split text into paragraphs
    val paragraphs = text.split("\n\n", "\r\n\r\n")
    
    var ingredients = ""
    var nutrition = ""
    
    // Categorize each paragraph
    for (paragraph in paragraphs) {
        val lowerParagraph = paragraph.lowercase()
        
        if (ingredientMarkers.any { marker -> lowerParagraph.contains(marker) }) {
            if (ingredients.isNotEmpty()) ingredients += "\n\n"
            ingredients += paragraph
        } else if (nutritionMarkers.any { marker -> lowerParagraph.contains(marker) }) {
            if (nutrition.isNotEmpty()) nutrition += "\n\n"
            nutrition += paragraph
        } else {
            // Check if this looks more like ingredients or nutrition based on content
            val hasNutritionFormat = paragraph.contains(Regex("\\d+\\s*g|\\d+\\s*mg|\\d+\\s*kcal"))
            
            if (hasNutritionFormat) {
                if (nutrition.isNotEmpty()) nutrition += "\n\n"
                nutrition += paragraph
            } else {
                if (ingredients.isNotEmpty()) ingredients += "\n\n"
                ingredients += paragraph
            }
        }
    }
    
    return Pair(ingredients, nutrition)
}

// Data class to hold OCR results
data class OcrResult(
    val ingredients: String,
    val nutritionalInfo: String,
    val productBarcode: String?
) 