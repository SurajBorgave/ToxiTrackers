package com.example.toxitracker.screens

import android.net.Uri
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.toxitracker.R
import com.example.toxitracker.models.NewProductSubmission
import com.example.toxitracker.models.NutritionalValue
import com.example.toxitracker.models.ProductImages
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.util.ImageDisplayUtil
import com.example.toxitracker.viewmodel.SubmissionStatus
import kotlinx.coroutines.flow.StateFlow

@Composable
fun ReviewStep(
    productSubmission: NewProductSubmission,
    nutritionalValues: List<NutritionalValue>,
    healthScore: Int,
    selectedAllergens: List<String>,
    selectedAdditives: List<String>,
    selectedLabels: List<String>,
    submissionStatus: StateFlow<SubmissionStatus>,
    productImageUri: Uri?,
    ingredientsImageUri: Uri?,
    nutritionImageUri: Uri?,
    onSubmitClicked: () -> Unit,
    onPreviousClicked: () -> Unit,
    onSuccessNavigate: () -> Unit
) {
    val context = LocalContext.current
    val status by submissionStatus.collectAsStateWithLifecycle()
    var showFirebaseHelpDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(status) {
        if (status is SubmissionStatus.Success) {
            onSuccessNavigate()
        }
    }
    
    // Check if any images are present
    val hasImages = productImageUri != null || ingredientsImageUri != null || nutritionImageUri != null
    var imageBBReady by remember { mutableStateOf(true) }
    
    // Check ImageBB connectivity if images are present
    LaunchedEffect(hasImages) {
        if (hasImages) {
            imageBBReady = try {
                val connection = java.net.URL("https://api.imgbb.com/").openConnection() as java.net.HttpURLConnection
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.requestMethod = "GET"
                
                val responseCode = connection.responseCode
                Log.d("ReviewStep", "ImageBB connectivity check - response code: $responseCode")
                
                // Any response from the server is good enough to know it's reachable
                responseCode in 200..599
            } catch (e: Exception) {
                Log.e("ReviewStep", "ImageBB connectivity check failed", e)
                false
            }
        }
    }
    
    // Firebase diagnostics dialog
    if (showFirebaseHelpDialog) {
        var diagnosticReport by remember { mutableStateOf("Running diagnostics...") }
        
        LaunchedEffect(Unit) {
            diagnosticReport = com.example.toxitracker.util.FirebaseDebugTools.runDiagnostic(context)
        }
        
        AlertDialog(
            onDismissRequest = { showFirebaseHelpDialog = false },
            title = { Text("Firebase Diagnostics") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = diagnosticReport,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showFirebaseHelpDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Title
        Text(
            text = stringResource(id = R.string.review_submission),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Firebase warning if storage isn't ready but images are present
        if (hasImages && !imageBBReady) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)),
                border = BorderStroke(1.dp, Color(0xFFFFD766)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "⚠️ Image Upload Warning",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF856404)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "There appears to be an issue connecting to the image hosting service (ImageBB). Your product information will be saved, but images may not be uploaded.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF856404)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    TextButton(
                        onClick = { showFirebaseHelpDialog = true },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Color(0xFF856404)
                        )
                    ) {
                        Text("Show Diagnostics")
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // Basic Info Card
        ReviewCard(
            title = "Product Information",
            content = {
                ReviewItem(label = "Barcode", value = productSubmission.barcode)
                ReviewItem(label = "Name", value = productSubmission.name)
                ReviewItem(label = "Brand", value = productSubmission.brand)
                ReviewItem(label = "Category", value = productSubmission.category)
                ReviewItem(label = "Quantity", value = productSubmission.quantity)
            }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Images Card
        ReviewCard(
            title = "Product Images",
            content = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly
                ) {
                    // Product Image
                    if (productImageUri != null) {
                        ImagePreview(
                            imageUri = productImageUri,
                            label = "Product",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    
                    // Ingredient Image
                    if (ingredientsImageUri != null) {
                        ImagePreview(
                            imageUri = ingredientsImageUri,
                            label = "Ingredients",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    
                    // Nutrition Image
                    if (nutritionImageUri != null) {
                        ImagePreview(
                            imageUri = nutritionImageUri,
                            label = "Nutrition",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                
                if (productImageUri == null && ingredientsImageUri == null && nutritionImageUri == null) {
                    Text(
                        text = "No images provided",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Ingredients Card
        ReviewCard(
            title = "Ingredients",
            content = {
                Text(
                    text = productSubmission.ingredients.ifEmpty { "No ingredients provided" },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Nutritional Values Card
        ReviewCard(
            title = "Nutritional Information",
            content = {
                // Serving size
                if (productSubmission.servingInfo.size.isNotEmpty()) {
                    Text(
                        text = "Serving Size: ${productSubmission.servingInfo.size} ${productSubmission.servingInfo.unit}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                }
                
                // Nutritional values table
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Table header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "Nutrient",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(2f)
                        )
                        Text(
                            text = "Value",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End
                        )
                    }
                    
                    // Show all nutritional values with content
                    nutritionalValues.filter { it.value.isNotEmpty() }.forEach { nutrient ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = nutrient.name,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(2f)
                            )
                            Text(
                                text = "${nutrient.value} ${nutrient.unit}",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    
                    if (nutritionalValues.none { it.value.isNotEmpty() }) {
                        Text(
                            text = "No nutritional values provided",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Additional Information Card
        if (productSubmission.dietaryType != com.example.toxitracker.models.DietaryType.NOT_SPECIFIED || 
            selectedAllergens.isNotEmpty() || 
            selectedAdditives.isNotEmpty() || 
            productSubmission.notRecommendedFor.isNotEmpty() || 
            productSubmission.certifications.isNotEmpty()) {
            
            ReviewCard(
                title = "Additional Information",
                content = {
                    // Dietary Type
                    if (productSubmission.dietaryType != com.example.toxitracker.models.DietaryType.NOT_SPECIFIED) {
                        ReviewItem(
                            label = "Dietary Type", 
                            value = when(productSubmission.dietaryType) {
                                com.example.toxitracker.models.DietaryType.VEGETARIAN -> "Vegetarian"
                                com.example.toxitracker.models.DietaryType.NON_VEGETARIAN -> "Non-Vegetarian"
                                com.example.toxitracker.models.DietaryType.VEGAN -> "Vegan"
                                else -> ""
                            }
                        )
                    }
                    
                    // Allergens
                    if (selectedAllergens.isNotEmpty()) {
                        Text(
                            text = "Allergens",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        
                        Text(
                            text = selectedAllergens.joinToString(", "),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    
                    // Additives
                    if (selectedAdditives.isNotEmpty()) {
                        Text(
                            text = "Additives",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        
                        Text(
                            text = selectedAdditives.joinToString(", "),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    
                    // Not Recommended For
                    if (productSubmission.notRecommendedFor.isNotEmpty()) {
                        Text(
                            text = "Not Recommended For",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        
                        Text(
                            text = productSubmission.notRecommendedFor.joinToString(", "),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    
                    // Certifications
                    if (productSubmission.certifications.isNotEmpty()) {
                        Text(
                            text = "Certifications",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        
                        Text(
                            text = productSubmission.certifications.joinToString(", "),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // Health Score Card
        ReviewCard(
            title = "Health Score",
            content = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(
                                when {
                                    healthScore < 30 -> Color.Red
                                    healthScore < 60 -> Color(0xFFFFA500) // Orange
                                    else -> PrimaryGreen
                                },
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = healthScore.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Text(
                        text = when {
                            healthScore < 30 -> "Unhealthy"
                            healthScore < 60 -> "Moderately Healthy"
                            else -> "Healthy"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Submission status
        when (status) {
            is SubmissionStatus.Submitting -> {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = PrimaryGreen)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Submitting product...",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
            is SubmissionStatus.Error -> {
                val error = (status as SubmissionStatus.Error).message
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Red.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Error",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Red
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            else -> {
                // Navigation Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onPreviousClicked,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Text(text = stringResource(id = R.string.previous))
                    }
                    
                    Button(
                        onClick = onSubmitClicked,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryGreen
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp)
                    ) {
                        Text(text = "Submit Product")
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))
            
            content()
        }
    }
}

@Composable
private fun ReviewItem(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        
        Text(
            text = value.ifEmpty { "Not provided" },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(2f)
        )
    }
}

@Composable
private fun ImagePreview(
    imageUri: Uri,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Use the ProductImage composable from ImageDisplayUtil
        ImageDisplayUtil.ProductImage(
            imageUrl = imageUri,
            contentDescription = label,
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center
        )
    }
}

// Define the AlertDialog composable
@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    shape: Shape = MaterialTheme.shapes.medium,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    tonalElevation: Dp = 6.dp,
    iconContentColor: Color = MaterialTheme.colorScheme.primary
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        modifier = modifier,
        dismissButton = dismissButton,
        title = title,
        text = text,
        shape = shape,
        tonalElevation = tonalElevation
    )
} 