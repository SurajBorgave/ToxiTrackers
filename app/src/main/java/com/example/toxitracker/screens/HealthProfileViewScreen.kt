package com.example.toxitracker.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.components.ProfileItem
import com.example.toxitracker.components.ProfileListSection
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.utils.rememberTranslatedText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// Modern UI color scheme
private val HealthBlue = Color(0xFF64B5F6)
private val HealthBluePale = Color(0xFFE3F2FD)
private val HealthGreen = Color(0xFF81C784)
private val HealthGreenPale = Color(0xFFE8F5E9)
private val HealthPink = Color(0xFFF48FB1)
private val HealthPinkPale = Color(0xFFFCE4EC)
private val HealthYellow = Color(0xFFFFD54F)
private val HealthYellowPale = Color(0xFFFFFDE7)
private val HealthBrown = Color(0xFFBCAAA4)
private val HealthBrownPale = Color(0xFFEFEBE9)
private val HealthGradientStart = Color(0xFF81C784)
private val HealthGradientEnd = Color(0xFF64B5F6).copy(alpha = 0.7f)
private val HealthTextDark = Color(0xFF37474F)
private val HealthTextMedium = Color(0xFF546E7A)
private val HealthTextLight = Color(0xFF78909C)
private val HealthDivider = Color(0xFFE0E0E0)
private val HealthBackground = Color(0xFFF5F7FA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthProfileViewScreen(navController: NavHostController) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val userId = auth.currentUser?.uid
    
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    
    // Health profile data
    var age by remember { mutableStateOf<Long?>(null) }
    var ageGroup by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var activityLevel by remember { mutableStateOf("") }
    var healthConditions by remember { mutableStateOf(listOf<String>()) }
    var foodAllergies by remember { mutableStateOf(listOf<String>()) }
    var deficiencies by remember { mutableStateOf(listOf<String>()) }
    var dietaryPreferences by remember { mutableStateOf(listOf<String>()) }
    var fitnessGoals by remember { mutableStateOf(listOf<String>()) }
    var specialConditions by remember { mutableStateOf(listOf<String>()) }
    
    // When loading the profile data:
    LaunchedEffect(userId) {
        if (userId != null) {
            isLoading = true
            try {
                // Access Firestore directly instead of using HealthProfileManager
                val profileDoc = firestore.collection("users")
                    .document(userId)
                    .collection("healthProfile")
                    .document("profile")
                    .get()
                    .await()
                
                if (profileDoc.exists()) {
                    val profileData = profileDoc.data ?: emptyMap()
                    
                    // Process the data
                    age = profileData["age"] as? Long
                    ageGroup = profileData["ageGroup"] as? String ?: ""
                    gender = profileData["gender"] as? String ?: ""
                    activityLevel = profileData["activityLevel"] as? String ?: ""
                    
                    // For sensitive data in lists, get raw values but note they are hashed
                    // The UI will need to show appropriate messages for sensitive fields
                    val rawHealthConditions = profileData["healthConditions"] as? List<*> ?: emptyList<Any>()
                    val rawFoodAllergies = profileData["foodAllergies"] as? List<*> ?: emptyList<Any>()
                    val rawDeficiencies = profileData["deficiencies"] as? List<*> ?: emptyList<Any>()
                    
                    // For non-sensitive data, display normally
                    dietaryPreferences = profileData["dietaryPreferences"] as? List<String> ?: emptyList()
                    fitnessGoals = profileData["fitnessGoals"] as? List<String> ?: emptyList()
                    specialConditions = profileData["specialConditions"] as? List<String> ?: emptyList()
                    
                    // Process sensitive data - here we just check if present
                    healthConditions = if (rawHealthConditions.isNotEmpty()) {
                        listOf("• Your health conditions are securely stored")
                    } else {
                        emptyList()
                    }
                    
                    foodAllergies = if (rawFoodAllergies.isNotEmpty()) {
                        listOf("• Your food allergies are securely stored")
                    } else {
                        emptyList()
                    }
                    
                    deficiencies = if (rawDeficiencies.isNotEmpty()) {
                        listOf("• Your deficiencies are securely stored")
                    } else {
                        emptyList()
                    }
                } else {
                    error = "Failed to load health profile"
                }
            } catch (e: Exception) {
                Log.e("HealthProfileViewScreen", "Error loading health profile: ${e.message}", e)
                error = "Error: ${e.message}"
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
                        text = rememberTranslatedText(stringResource(id = R.string.health_profile)),
                        color = HealthTextDark,
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.back),
                            tint = HealthGreen
                        )
                    }
                },
                actions = {
                    // Edit button in top bar
                    IconButton(
                        onClick = {
                            navigateToEditProfile(
                                navController,
                                gender,
                                age,
                                foodAllergies,
                                healthConditions,
                                deficiencies,
                                dietaryPreferences,
                                fitnessGoals,
                                activityLevel,
                                specialConditions
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = rememberTranslatedText("Edit Health Profile"),
                            tint = HealthGreen
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = HealthBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(HealthBackground)
        ) {
            when {
                isLoading -> {
                    // Show loading indicator with improved design
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .background(
                                        color = HealthGreenPale,
                                        shape = CircleShape
                                    )
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = HealthGreen,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text(
                                text = rememberTranslatedText("Loading health profile..."),
                                style = MaterialTheme.typography.bodyLarge,
                                color = HealthTextDark
                            )
                        }
                    }
                }
                error != null -> {
                    // Show error with improved design
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(
                                    color = Color(0xFFFFEBEE),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = Color(0xFFE57373),
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = rememberTranslatedText(error ?: stringResource(id = R.string.unknown_error)),
                            color = Color(0xFFE57373),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Button(
                            onClick = { navController.navigate(Screen.HealthProfile.route) },
                            colors = ButtonDefaults.buttonColors(containerColor = HealthGreen),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.padding(horizontal = 32.dp)
                        ) {
                            Text(
                                rememberTranslatedText(stringResource(id = R.string.create_health_profile)),
                                modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp)
                            )
                        }
                    }
                }
                else -> {
                    // Show health profile data with modern design
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp)
                    ) {
                        // Header with gradient background
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            HealthGradientStart,
                                            HealthGradientEnd
                                        )
                                    )
                                )
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = rememberTranslatedText("Your Health Profile"),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        // Basic information card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Text(
                                    text = rememberTranslatedText("Basic Information"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = HealthBlue,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                                
                                // Age and Gender info
                                if (age != null) {
                                    HealthProfileItem(label = rememberTranslatedText(stringResource(id = R.string.age)), value = age.toString())
                                }
                                
                                if (ageGroup.isNotEmpty()) {
                                    HealthProfileItem(label = rememberTranslatedText("Age Group"), value = rememberTranslatedText(ageGroup))
                                }
                                
                                if (gender.isNotEmpty()) {
                                    HealthProfileItem(label = rememberTranslatedText(stringResource(id = R.string.gender)), value = rememberTranslatedText(gender))
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Activity Level card
                        if (activityLevel.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Text(
                                        text = rememberTranslatedText("Activity Level"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = HealthGreen,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                    
                                    Text(
                                        text = rememberTranslatedText(activityLevel),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = HealthTextDark
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        
                        // Allergies section card
                        if (foodAllergies.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    HealthProfileListSection(
                                        title = rememberTranslatedText(stringResource(id = R.string.allergies)),
                                        items = foodAllergies.map { rememberTranslatedText(it) },
                                        titleColor = HealthPink,
                                        bulletColor = HealthPink
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        
                        // Health conditions section card
                        if (healthConditions.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    HealthProfileListSection(
                                        title = rememberTranslatedText(stringResource(id = R.string.health_conditions)),
                                        items = healthConditions.map { rememberTranslatedText(it) },
                                        titleColor = HealthYellow,
                                        bulletColor = HealthYellow
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        
                        // Deficiencies section card
                        if (deficiencies.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    HealthProfileListSection(
                                        title = rememberTranslatedText("Nutrient Deficiencies"),
                                        items = deficiencies.map { rememberTranslatedText(it) },
                                        titleColor = HealthBrown,
                                        bulletColor = HealthBrown
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        
                        // Dietary preferences section card
                        if (dietaryPreferences.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    HealthProfileListSection(
                                        title = rememberTranslatedText(stringResource(id = R.string.dietary_preferences)),
                                        items = dietaryPreferences.map { rememberTranslatedText(it) },
                                        titleColor = HealthGreen,
                                        bulletColor = HealthGreen
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        
                        // Fitness goals section card
                        if (fitnessGoals.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    HealthProfileListSection(
                                        title = rememberTranslatedText("Fitness Goals"),
                                        items = fitnessGoals.map { rememberTranslatedText(it) },
                                        titleColor = HealthBlue,
                                        bulletColor = HealthBlue
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        
                        // Special conditions section card
                        if (specialConditions.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    HealthProfileListSection(
                                        title = rememberTranslatedText("Special Conditions"),
                                        items = specialConditions.map { rememberTranslatedText(it) },
                                        titleColor = HealthPink,
                                        bulletColor = HealthPink
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                        
                        // Edit button with improved styling
                        Button(
                            onClick = {
                                navigateToEditProfile(
                                    navController,
                                    gender,
                                    age,
                                    foodAllergies,
                                    healthConditions,
                                    deficiencies,
                                    dietaryPreferences,
                                    fitnessGoals,
                                    activityLevel,
                                    specialConditions
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HealthGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(elevation = 4.dp, shape = RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = rememberTranslatedText("Edit"),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                rememberTranslatedText("Edit Health Profile"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

/**
 * Custom Profile Item component for Health Profile
 */
@Composable
fun HealthProfileItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodyMedium,
            color = HealthTextMedium,
            modifier = Modifier.weight(1f)
        )
        
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = HealthTextDark
        )
    }
}

/**
 * Custom Profile List Section for Health Profile with color parameters
 */
@Composable
fun HealthProfileListSection(
    title: String,
    items: List<String>,
    titleColor: Color,
    bulletColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = titleColor,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        val displayItems = items.filter { it != "None" && it != "No Restrictions" }
        if (displayItems.isNotEmpty()) {
            displayItems.forEach { item ->
                Row(
                    modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(bulletColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodyMedium,
                        color = HealthTextDark
                    )
                }
            }
        } else {
            Text(
                text = "None",
                style = MaterialTheme.typography.bodyMedium,
                color = HealthTextLight,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

/**
 * Helper function to navigate to the HealthProfileScreen with the current profile data
 */
private fun navigateToEditProfile(
    navController: NavHostController,
    gender: String,
    age: Long?,
    foodAllergies: List<String>,
    healthConditions: List<String>,
    deficiencies: List<String>,
    dietaryPreferences: List<String>,
    fitnessGoals: List<String>,
    activityLevel: String,
    specialConditions: List<String>
) {
    navController.navigate(Screen.HealthProfileEdit.route)
} 