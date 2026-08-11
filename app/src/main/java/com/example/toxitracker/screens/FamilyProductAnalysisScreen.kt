package com.example.toxitracker.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.models.FamilyMember
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.utils.FamilyHealthProfileManager
import com.example.toxitracker.utils.GeminiApiManager
import com.example.toxitracker.utils.rememberTranslatedText
import com.example.toxitracker.viewmodel.ProductDetailsViewModel
import com.example.toxitracker.viewmodel.ViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyProductAnalysisScreen(navController: NavHostController, barcode: String) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val familyManager = remember { FamilyHealthProfileManager() }
    val geminiManager = remember { GeminiApiManager(context) }
    val detailsViewModel: ProductDetailsViewModel = viewModel(
        factory = ViewModelFactory(context.applicationContext as android.app.Application)
    )
    
    var isLoading by remember { mutableStateOf(true) }
    var familyMembers by remember { mutableStateOf<List<FamilyMember>>(emptyList()) }
    var analysisJson by remember { mutableStateOf<String?>(null) }
    var analysisResult by remember { mutableStateOf<Map<String, Any>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var productData by remember { mutableStateOf<Map<String, Any>?>(null) }
    
    // Load family members and product details, then analyze
    LaunchedEffect(Unit) {
        try {
            // Load family members
            val members = familyManager.getFamilyMembers()
            if (members.isEmpty()) {
                error = "No family members found. Please add family members first."
                isLoading = false
                return@LaunchedEffect
            }
            
            familyMembers = members
            
            // Fetch product details
            val productDetailsResult = withContext(Dispatchers.IO) {
                detailsViewModel.getProductDetails(barcode)
            }
            
            val fetchedProductData = productDetailsResult.getOrNull()
            if (fetchedProductData == null) {
                error = "Failed to load product details"
                isLoading = false
                return@LaunchedEffect
            }
            
            // Check if product exists
            val productExists = fetchedProductData["exists"] as? Boolean ?: false
            if (!productExists) {
                error = "Product not found with barcode: $barcode"
                isLoading = false
                return@LaunchedEffect
            }
            
            productData = fetchedProductData
            
            // Now analyze the product for the family using the new method
            try {
                val analysis = geminiManager.analyzeFamilyProduct(fetchedProductData, members)
                analysisJson = analysis
                
                // Parse the JSON
                try {
                    // Log the raw JSON for debugging
                    Log.d("FamilyAnalysis", "Raw JSON response: $analysis")
                    
                    val jsonObject = JSONObject(analysis)
                    
                    // Extract product information
                    val productOverview = jsonObject.optJSONObject("product_overview")
                    val productName = productOverview?.optString("name") ?: "Unknown Product"
                    val productBrand = productOverview?.optString("brand") ?: "Unknown Brand"
                    val ingredients = productOverview?.optString("ingredients") ?: "Ingredients not available"
                    val generalNutrition = productOverview?.optString("general_nutrition") ?: "Nutrition information not available"
                    
                    // Extract family analysis
                    val familyAnalysis = jsonObject.optJSONObject("family_analysis")
                    val overallRecommendation = familyAnalysis?.optString("overall_recommendation") ?: "Not specified"
                    val summary = familyAnalysis?.optString("summary") ?: "No summary available"
                    
                    // Extract member-specific analyses
                    val memberAnalyses = mutableListOf<Map<String, Any>>()
                    val membersArray = familyAnalysis?.optJSONArray("members")
                    if (membersArray != null) {
                        for (i in 0 until membersArray.length()) {
                            val memberObj = membersArray.getJSONObject(i)
                            val memberMap = mutableMapOf<String, Any>()
                            
                            memberMap["name"] = memberObj.optString("name", "Unknown")
                            memberMap["suitability_score"] = memberObj.optInt("suitability_score", 0)
                            memberMap["recommendation"] = memberObj.optString("recommendation", "Not specified")
                            memberMap["personalized_advice"] = memberObj.optString("personalized_advice", "No advice available")
                            
                            // Extract concerns
                            val concernsList = mutableListOf<Map<String, String>>()
                            val concernsArray = memberObj.optJSONArray("concerns")
                            if (concernsArray != null) {
                                for (j in 0 until concernsArray.length()) {
                                    val concernObj = concernsArray.getJSONObject(j)
                                    concernsList.add(
                                        mapOf(
                                            "type" to concernObj.optString("type", "Unknown"),
                                            "description" to concernObj.optString("description", "No description"),
                                            "severity" to concernObj.optString("severity", "medium")
                                        )
                                    )
                                }
                            }
                            memberMap["concerns"] = concernsList
                            
                            // Extract benefits
                            val benefitsList = mutableListOf<Map<String, String>>()
                            val benefitsArray = memberObj.optJSONArray("benefits")
                            if (benefitsArray != null) {
                                for (j in 0 until benefitsArray.length()) {
                                    val benefitObj = benefitsArray.getJSONObject(j)
                                    benefitsList.add(
                                        mapOf(
                                            "nutrient" to benefitObj.optString("nutrient", "Unknown"),
                                            "benefit" to benefitObj.optString("benefit", "No description")
                                        )
                                    )
                                }
                            }
                            memberMap["benefits"] = benefitsList
                            
                            memberAnalyses.add(memberMap)
                        }
                    }
                    
                    // Extract alternative suggestions
                    val alternativesList = mutableListOf<Map<String, String>>()
                    val alternativesArray = jsonObject.optJSONArray("alternative_suggestions")
                    if (alternativesArray != null) {
                        for (i in 0 until alternativesArray.length()) {
                            val alternativeObj = alternativesArray.getJSONObject(i)
                            alternativesList.add(
                                mapOf(
                                    "name" to alternativeObj.optString("name", "Unknown"),
                                    "benefits" to alternativeObj.optString("benefits", "No benefits specified")
                                )
                            )
                        }
                    }
                    
                    // Create the final analysis result map
                    analysisResult = mapOf(
                        "product" to mapOf(
                            "name" to productName,
                            "brand" to productBrand,
                            "ingredients" to ingredients,
                            "general_nutrition" to generalNutrition
                        ),
                        "family_analysis" to mapOf(
                            "overall_recommendation" to overallRecommendation,
                            "summary" to summary
                        ),
                        "member_analyses" to memberAnalyses,
                        "alternatives" to alternativesList
                    )
                    
                } catch (e: JSONException) {
                    Log.e("FamilyAnalysis", "Error parsing JSON: ${e.message}", e)
                    // Log the raw JSON that caused the error
                    Log.e("FamilyAnalysis", "Raw JSON that caused error: $analysisJson")
                    error = "Error parsing analysis result: ${e.message}"
                }
                
            } catch (e: Exception) {
                Log.e("FamilyAnalysis", "Error analyzing product: ${e.message}", e)
                error = "Error analyzing product: ${e.message}"
            }
            
            isLoading = false
        } catch (e: Exception) {
            Log.e("FamilyAnalysis", "Error loading family members or product details: ${e.message}", e)
            error = "Error loading data: ${e.message}"
            isLoading = false
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = rememberTranslatedText("Family Analysis"),
                        fontWeight = FontWeight.SemiBold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F7FA)),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = PrimaryGreen)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = rememberTranslatedText("Analyzing product for your family..."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }
                error != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = rememberTranslatedText("Error"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = error ?: "Unknown error",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { navController.navigateUp() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryGreen
                            )
                        ) {
                            Text(text = rememberTranslatedText("Go Back"))
                        }
                    }
                }
                analysisResult != null -> {
                    val result = analysisResult!!
                    
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        // Product Information Section
                        item {
                            val product = result["product"] as Map<*, *>
                            
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = product["name"] as String,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = rememberTranslatedText("Ingredients"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    
                                    Text(
                                        text = product["ingredients"] as String,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = rememberTranslatedText("Nutritional Summary"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    
                                    Text(
                                        text = product["general_nutrition"] as String,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                        
                        // Family Analysis Summary Section
                        item {
                            val familyAnalysis = result["family_analysis"] as Map<*, *>
                            val overallRecommendation = familyAnalysis["overall_recommendation"] as String
                            val summary = familyAnalysis["summary"] as String
                            
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = when (overallRecommendation.toLowerCase()) {
                                        "suitable" -> Color(0xFFE0F2F1) // Light teal for suitable
                                        "caution" -> Color(0xFFFFF8E1) // Light amber for caution
                                        "not_recommended" -> Color(0xFFFFEBEE) // Light red for not recommended
                                        else -> Color.White
                                    }
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = rememberTranslatedText("Family Analysis Summary"),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    // Overall Recommendation Badge
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    when (overallRecommendation.toLowerCase()) {
                                                        "suitable" -> Color(0xFF4CAF50) // Green for suitable
                                                        "caution" -> Color(0xFFFFC107) // Amber for caution
                                                        "not_recommended" -> Color(0xFFF44336) // Red for not recommended
                                                        else -> Color.Gray
                                                    }
                                                )
                                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = when (overallRecommendation.toLowerCase()) {
                                                    "suitable" -> rememberTranslatedText("Suitable for family")
                                                    "caution" -> rememberTranslatedText("Use with caution")
                                                    "not_recommended" -> rememberTranslatedText("Not recommended")
                                                    else -> overallRecommendation
                                                },
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = summary,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                        
                        // Member Analysis Section
                        item {
                            Text(
                                text = rememberTranslatedText("Individual Family Member Analysis"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }
                        
                        // Individual member analysis cards
                        @Suppress("UNCHECKED_CAST")
                        val memberAnalyses = result["member_analyses"] as List<Map<String, Any>>
                        items(memberAnalyses) { memberAnalysis ->
                            ExpandableMemberAnalysisCard(memberAnalysis = memberAnalysis)
                        }
                        
                        // Alternative Suggestions Section
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text(
                                text = rememberTranslatedText("Alternative Suggestions"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                            
                            @Suppress("UNCHECKED_CAST")
                            val alternatives = result["alternatives"] as List<Map<String, String>>
                            
                            if (alternatives.isEmpty()) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color.White
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = rememberTranslatedText("No alternative suggestions available"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            } else {
                                alternatives.forEach { alternative ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = Color.White
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp)
                                        ) {
                                            Text(
                                                text = alternative["name"] ?: "Unknown Alternative",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            
                                            Spacer(modifier = Modifier.height(4.dp))
                                            
                                            Text(
                                                text = alternative["benefits"] ?: "No benefits specified",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        
                        // Bottom padding
                        item {
                            Spacer(modifier = Modifier.height(32.dp))
                        }
                    }
                }
                else -> {
                    // Fallback if there's no result and no error
                    Text(
                        text = rememberTranslatedText("No analysis results available"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun ExpandableMemberAnalysisCard(memberAnalysis: Map<String, Any>) {
    var expanded by remember { mutableStateOf(false) }
    
    val name = memberAnalysis["name"] as String
    val score = memberAnalysis["suitability_score"] as Int
    val recommendation = memberAnalysis["recommendation"] as String
    val personalizedAdvice = memberAnalysis["personalized_advice"] as String
    val concerns = memberAnalysis["concerns"] as List<Map<String, String>>
    val benefits = memberAnalysis["benefits"] as List<Map<String, String>>
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header row with name, score, and expand/collapse icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Member name and avatar
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar based on recommendation
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                when (recommendation.toLowerCase()) {
                                    "suitable" -> Color(0xFF4CAF50) // Green for suitable
                                    "caution" -> Color(0xFFFFC107) // Amber for caution
                                    "not_recommended" -> Color(0xFFF44336) // Red for not recommended
                                    else -> Color.Gray
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // Suitability score and expand/collapse icon
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Suitability score badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                when {
                                    score >= 70 -> Color(0xFF4CAF50) // Green for high score
                                    score >= 40 -> Color(0xFFFFC107) // Amber for medium score
                                    else -> Color(0xFFF44336) // Red for low score
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$score",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Expand/collapse icon
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        tint = Color.Gray
                    )
                }
            }
            
            // Expandable content
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    // Recommendation section
                    Text(
                        text = rememberTranslatedText("Recommendation"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Text(
                        text = when (recommendation.toLowerCase()) {
                            "suitable" -> rememberTranslatedText("Suitable")
                            "caution" -> rememberTranslatedText("Use with caution")
                            "not_recommended" -> rememberTranslatedText("Not recommended")
                            else -> recommendation
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = when (recommendation.toLowerCase()) {
                            "suitable" -> Color(0xFF4CAF50) // Green for suitable
                            "caution" -> Color(0xFFFFC107) // Amber for caution
                            "not_recommended" -> Color(0xFFF44336) // Red for not recommended
                            else -> Color.Gray
                        },
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Personalized advice section
                    Text(
                        text = rememberTranslatedText("Personalized Advice"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Text(
                        text = personalizedAdvice,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Concerns section
                    if (concerns.isNotEmpty()) {
                        Text(
                            text = rememberTranslatedText("Concerns"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        concerns.forEach { concern ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                // Severity indicator
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (concern["severity"]?.toLowerCase()) {
                                                "high" -> Color(0xFFF44336) // Red for high severity
                                                "medium" -> Color(0xFFFFC107) // Amber for medium severity
                                                "low" -> Color(0xFF4CAF50) // Green for low severity
                                                else -> Color.Gray
                                            }
                                        )
                                        .align(Alignment.Top)
                                        .padding(top = 4.dp)
                                )
                                
                                Spacer(modifier = Modifier.width(8.dp))
                                
                                Column {
                                    Text(
                                        text = concern["type"] ?: "Unknown concern",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    
                                    Text(
                                        text = concern["description"] ?: "No description",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    
                    // Benefits section
                    if (benefits.isNotEmpty()) {
                        Text(
                            text = rememberTranslatedText("Benefits"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        benefits.forEach { benefit ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                // Benefit indicator
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF4CAF50)) // Green for benefits
                                        .align(Alignment.Top)
                                        .padding(top = 4.dp)
                                )
                                
                                Spacer(modifier = Modifier.width(8.dp))
                                
                                Column {
                                    Text(
                                        text = benefit["nutrient"] ?: "Unknown nutrient",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    
                                    Text(
                                        text = benefit["benefit"] ?: "No description",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
} 