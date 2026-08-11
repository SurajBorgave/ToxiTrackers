package com.example.toxitracker.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
<<<<<<< HEAD
=======
import androidx.compose.ui.res.painterResource
>>>>>>> 06c4488 (Processing of food)
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.ui.theme.PrimaryGreen
<<<<<<< HEAD
import com.example.toxitracker.utils.FirebaseAuthManager
import com.example.toxitracker.utils.HealthProfileManager
import com.example.toxitracker.utils.rememberTranslatedText
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
=======
import com.example.toxitracker.utils.UserProfileManager
import kotlinx.coroutines.launch
>>>>>>> 06c4488 (Processing of food)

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
private val HealthRed = Color(0xFFE57373)
private val HealthRedPale = Color(0xFFFFEBEE)
private val HealthGradientStart = Color(0xFF81C784)
private val HealthGradientEnd = Color(0xFF64B5F6).copy(alpha = 0.7f)
private val HealthTextDark = Color(0xFF37474F)
private val HealthTextMedium = Color(0xFF546E7A)
private val HealthTextLight = Color(0xFF78909C)
private val HealthDivider = Color(0xFFE0E0E0)
private val HealthBackground = Color(0xFFF5F7FA)

@Composable
fun HealthProfileScreen(
    navController: NavHostController,
    isUpdate: Boolean = false
) {
    val context = LocalContext.current
    val authManager = remember { FirebaseAuthManager(context) }
    val firestore = remember { FirebaseFirestore.getInstance() }
    val coroutineScope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(true) }
    val currentUser = authManager.getCurrentUser()
    
    // State to track current step in the multi-step form
    var currentStep by remember { mutableIntStateOf(1) }
    val totalSteps = 8
    
    // Gender state (controls visibility of certain options)
    var selectedGender by remember { mutableStateOf("") }
    
    // Age input state (manual)
    var age by remember { mutableStateOf("") }
    
    // Food Allergies state
    val foodAllergies = remember { mutableStateOf(setOf<String>()) }
    
    // Health Conditions state
    val healthConditions = remember { mutableStateOf(setOf<String>()) }
    
    // Deficiencies state
    val deficiencies = remember { mutableStateOf(setOf<String>()) }
    
    // Dietary Preferences state
    val dietaryPreferences = remember { mutableStateOf(setOf<String>()) }
    
    // Fitness Goals state
    val fitnessGoals = remember { mutableStateOf(setOf<String>()) }
    
    // Activity Level state
    var activityLevel by remember { mutableStateOf("") }
    
    // Special Conditions state
    val specialConditions = remember { mutableStateOf(setOf<String>()) }
    
    // Load existing profile data if in update mode, or check if health profile exists
    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            try {
                val profileDoc = firestore.collection("users")
                    .document(currentUser.uid)
                    .collection("healthProfile")
                    .document("profile")
                    .get()
                    .await()
                
                if (profileDoc.exists()) {
                    if (isUpdate) {
                        // In update mode, load the existing data
                        selectedGender = profileDoc.getString("gender") ?: ""
                        age = profileDoc.getLong("age")?.toString() ?: ""
                        
                        // Extract list data with safe casting
                        foodAllergies.value = (profileDoc.get("foodAllergies") as? List<String>)?.toSet() ?: emptySet()
                        healthConditions.value = (profileDoc.get("healthConditions") as? List<String>)?.toSet() ?: emptySet()
                        deficiencies.value = (profileDoc.get("deficiencies") as? List<String>)?.toSet() ?: emptySet()
                        dietaryPreferences.value = (profileDoc.get("dietaryPreferences") as? List<String>)?.toSet() ?: emptySet()
                        fitnessGoals.value = (profileDoc.get("fitnessGoals") as? List<String>)?.toSet() ?: emptySet()
                        activityLevel = profileDoc.getString("activityLevel") ?: ""
                        specialConditions.value = (profileDoc.get("specialConditions") as? List<String>)?.toSet() ?: emptySet()
                        
                        isLoading = false
                    } else {
                        // If not in update mode and profile exists, redirect to view screen
                        navController.navigate(Screen.HealthProfileView.route) {
                            popUpTo(Screen.HealthProfile.route) { inclusive = true }
                        }
                        return@LaunchedEffect
                    }
                } else {
                    // No profile exists, continue with empty form
                    isLoading = false
                }
            } catch (e: Exception) {
                Log.e("HealthProfileScreen", "Error checking for existing profile: ${e.message}")
                isLoading = false
            }
        } else {
            isLoading = false
        }
    }
    
    // Define the lists for each category
    val genderOptions = listOf(
        stringResource(id = R.string.male),
        stringResource(id = R.string.female),
        stringResource(id = R.string.prefer_not_to_say)
    )
    
    // Function to determine age group based on age input
    fun getAgeGroup(age: Int): String {
        return when {
            age in 0..12 -> "Child (0–12)"
            age in 13..17 -> "Teenager (13–17)"
            age in 18..64 -> "Adult (18–64)"
            else -> "Senior (65+)"
        }
    }
    
    val allergiesList = listOf(
        "Dairy (Milk, Cheese, etc.)",
        "Eggs",
        "Peanuts",
        "Tree Nuts",
        "Shellfish / Fish",
        "Gluten / Wheat",
        "Soy",
        "None"
    )
    
    // Base health conditions for everyone
    val commonHealthConditionsList = listOf(
        "Diabetes",
        "High Blood Pressure",
        "High Cholesterol",
        "Thyroid Issues",
        "Lactose Intolerance",
        "Celiac Disease",
        "None"
    )
    
    // Gender-specific health conditions
    val femaleOnlyHealthConditions = listOf("PCOS")
    val maleOnlyHealthConditions = listOf<String>() // Removed Prostate Issues as it's not relevant
    
    // Common deficiencies
    val deficienciesList = listOf(
        "Vitamin D Deficiency",
        "Vitamin B12 Deficiency",
        "Iron Deficiency / Anemia",
        "Calcium Deficiency",
        "Magnesium Deficiency",
        "Potassium Deficiency",
        "Protein Deficiency",
        "Omega-3 Deficiency",
        "Zinc Deficiency",
        "None"
    )
    
    // Gender-specific deficiencies
    val femaleOnlyDeficiencies = listOf("Folic Acid Deficiency")
    
    // Step 4 - Consolidate dietary restrictions with preferences to avoid duplicates
    val dietaryRestrictionsList = listOf(
        "No Restrictions"
    )
    
    // Comprehensive list of dietary preferences including restrictions
    val dietaryPreferencesList = listOf(
        "Vegetarian",
        "Vegan",
        "Pescatarian",
        "Gluten-free",
        "Dairy-free",
        "Nut-free",
        "Keto",
        "Low-carb",
        "High-protein",
        "Low-fat",
        "Intermittent Fasting",
        "Low-sugar",
        "Paleo",
        "FODMAP",
        "Halal",
        "Kosher",
        "No Restrictions"
    )
    
    // Common fitness goals
    val commonFitnessGoalsList = listOf(
        "Weight Loss",
        "Muscle Gain",
        "Improve Stamina",
        "Maintain Weight",
        "Lower Blood Sugar",
        "Lower Cholesterol",
        "Improve Digestion",
        "Increase Energy Levels",
        "Anti-inflammatory Diet",
        "General Health & Wellness"
    )
    
    // Gender-specific fitness goals
    val femaleOnlyFitnessGoals = listOf("Postpartum Recovery", "Reduce Menstrual Symptoms")
    val maleOnlyFitnessGoals = listOf("Increase Testosterone")
    
    val activityLevelsList = listOf(
        "Sedentary (little to no exercise)",
        "Lightly Active (light exercise/sports 1–3 days/week)",
        "Moderately Active (moderate exercise 3–5 days/week)",
        "Very Active (hard exercise 6–7 days/week)",
        "Athlete / Training Professional"
    )
    
    // Common special conditions
    val commonSpecialConditionsList = listOf(
        "Recovering from illness/surgery",
        "None"
    )
    
    // Gender-specific special conditions
    val femaleOnlySpecialConditions = listOf(
        "Pregnant (1st trimester)",
        "Pregnant (2nd trimester)",
        "Pregnant (3rd trimester)",
        "Breastfeeding",
        "Menopause"
    )
    
    // Filter lists based on gender
    val displayedHealthConditions by remember(selectedGender) {
        derivedStateOf {
            when (selectedGender) {
                "Female" -> commonHealthConditionsList + femaleOnlyHealthConditions
                "Male" -> commonHealthConditionsList + maleOnlyHealthConditions
                else -> commonHealthConditionsList
            }
        }
    }
    
    val displayedDeficiencies by remember(selectedGender) {
        derivedStateOf {
            when (selectedGender) {
                "Female" -> deficienciesList + femaleOnlyDeficiencies
                else -> deficienciesList
            }
        }
    }
    
    val displayedFitnessGoals by remember(selectedGender) {
        derivedStateOf {
            when (selectedGender) {
                "Female" -> commonFitnessGoalsList + femaleOnlyFitnessGoals
                "Male" -> commonFitnessGoalsList + maleOnlyFitnessGoals
                else -> commonFitnessGoalsList
            }
        }
    }
    
    val displayedSpecialConditions by remember(selectedGender) {
        derivedStateOf {
            when (selectedGender) {
                "Female" -> commonSpecialConditionsList + femaleOnlySpecialConditions
                else -> commonSpecialConditionsList
            }
        }
    }
    
    // Validation for age input
    val ageError = remember(age) {
        when {
            age.isEmpty() -> ""
            age.toIntOrNull() == null -> "Please enter a valid number"
            age.toInt() < 0 -> "Age cannot be negative"
            age.toInt() > 120 -> "Please enter a valid age"
            else -> ""
        }
    }
    
    val isAgeValid = age.isNotEmpty() && ageError.isEmpty()
    
    // Add coroutine scope and user profile manager
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val userProfileManager = remember { UserProfileManager(context) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HealthBackground)
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        // Modern progress indicator
        Text(
            text = rememberTranslatedText("Step $currentStep of $totalSteps"),
            style = MaterialTheme.typography.bodyMedium,
            color = HealthTextMedium,
            modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
        )
        
        LinearProgressIndicator(
            progress = { currentStep.toFloat() / totalSteps },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = HealthGreen,
            trackColor = HealthGreenPale
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Header with gradient background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            HealthGreen,
                            HealthBlue.copy(alpha = 0.7f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = rememberTranslatedText(stringResource(id = R.string.setup_health_profile)),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = rememberTranslatedText(stringResource(id = R.string.health_profile_description)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Content based on current step
        when (currentStep) {
            1 -> {
                // Gender Selection with blue/pink theme
                StepCard(title = rememberTranslatedText(stringResource(id = R.string.gender))) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        genderOptions.forEach { gender ->
                            SelectionButton(
                                text = rememberTranslatedText(gender),
                                isSelected = selectedGender == gender,
                                onClick = { selectedGender = gender },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            )
                        }
                    }
                }
            }
            
            2 -> {
                // Age Input with yellow theme
                StepCard(title = rememberTranslatedText(stringResource(id = R.string.age))) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Age input field with enhanced styling
                        OutlinedTextField(
                            value = age,
                            onValueChange = { age = it.trim() },
                            label = { Text(rememberTranslatedText("Enter your age")) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = if (ageError.isNotEmpty()) 4.dp else 16.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = ageError.isNotEmpty(),
                            singleLine = true,
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                focusedBorderColor = HealthYellow,
                                focusedLabelColor = HealthYellow,
                                cursorColor = HealthYellow
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        
                        // Error message for age input
                        if (ageError.isNotEmpty()) {
                            Text(
                                text = rememberTranslatedText(ageError),
                                color = HealthRed,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 8.dp, bottom = 16.dp)
                            )
                        }
                        
                        // Show the detected age group with improved styling
                        if (isAgeValid) {
                            val ageGroup = getAgeGroup(age.toInt())
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(HealthYellowPale)
                                    .padding(vertical = 12.dp, horizontal = 16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(HealthYellow, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = rememberTranslatedText("Age Group: ${rememberTranslatedText(ageGroup)}"),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = HealthTextDark,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            3 -> {
                // Food Allergies with red theme
                StepCard(title = rememberTranslatedText(stringResource(id = R.string.allergies))) {
                    MultiSelectionGrid(
                        items = allergiesList,
                        selectedItems = foodAllergies.value,
                        themeColor = HealthRed,
                        onItemClick = { allergy ->
                            if (allergy == "None") {
                                // If "None" is selected, clear other selections
                                foodAllergies.value = if (foodAllergies.value.contains("None")) 
                                    emptySet() else setOf("None")
                            } else {
                                // If any other is selected, remove "None" from selection
                                val newSet = foodAllergies.value.toMutableSet()
                                if (newSet.contains("None")) {
                                    newSet.remove("None")
                                }
                                
                                if (newSet.contains(allergy)) {
                                    newSet.remove(allergy)
                                } else {
                                    newSet.add(allergy)
                                }
                                
                                foodAllergies.value = newSet
                            }
                        }
                    )
                }
            }
            
            4 -> {
                // Health Conditions with blue theme
                StepCard(title = rememberTranslatedText(stringResource(id = R.string.health_conditions))) {
                    MultiSelectionGrid(
                        items = displayedHealthConditions,
                        selectedItems = healthConditions.value,
                        themeColor = HealthBlue,
                        onItemClick = { condition ->
                            if (condition == "None") {
                                // If "None" is selected, clear other selections
                                healthConditions.value = if (healthConditions.value.contains("None")) 
                                    emptySet() else setOf("None")
                            } else {
                                // If any other is selected, remove "None" from selection
                                val newSet = healthConditions.value.toMutableSet()
                                if (newSet.contains("None")) {
                                    newSet.remove("None")
                                }
                                
                                if (newSet.contains(condition)) {
                                    newSet.remove(condition)
                                } else {
                                    newSet.add(condition)
                                }
                                
                                healthConditions.value = newSet
                            }
                        }
                    )
                }
            }
            
            5 -> {
                // Deficiencies with brown theme
                StepCard(title = rememberTranslatedText("Deficiencies")) {
                    MultiSelectionGrid(
                        items = displayedDeficiencies,
                        selectedItems = deficiencies.value,
                        themeColor = HealthBrown,
                        onItemClick = { deficiency ->
                            if (deficiency == "None") {
                                // If "None" is selected, clear other selections
                                deficiencies.value = if (deficiencies.value.contains("None")) 
                                    emptySet() else setOf("None")
                            } else {
                                // If any other is selected, remove "None" from selection
                                val newSet = deficiencies.value.toMutableSet()
                                if (newSet.contains("None")) {
                                    newSet.remove("None")
                                }
                                
                                if (newSet.contains(deficiency)) {
                                    newSet.remove(deficiency)
                                } else {
                                    newSet.add(deficiency)
                                }
                                
                                deficiencies.value = newSet
                            }
                        }
                    )
                }
            }
            
            6 -> {
                // Dietary Preferences with green theme
                StepCard(title = rememberTranslatedText(stringResource(id = R.string.dietary_preferences))) {
                    MultiSelectionGrid(
                        items = dietaryPreferencesList,
                        selectedItems = dietaryPreferences.value,
                        themeColor = HealthGreen,
                        onItemClick = { preference ->
                            if (preference == "No Restrictions") {
                                // If "No Restrictions" is selected, clear other selections
                                dietaryPreferences.value = if (dietaryPreferences.value.contains("No Restrictions")) 
                                    emptySet() else setOf("No Restrictions")
                            } else {
                                // If any other is selected, remove "No Restrictions" from selection
                                val newSet = dietaryPreferences.value.toMutableSet()
                                if (newSet.contains("No Restrictions")) {
                                    newSet.remove("No Restrictions")
                                }
                                
                                if (newSet.contains(preference)) {
                                    newSet.remove(preference)
                                } else {
                                    newSet.add(preference)
                                }
                                
                                dietaryPreferences.value = newSet
                            }
                        }
                    )
                }
            }
            
            7 -> {
                // Fitness Goals with yellow theme
                StepCard(title = rememberTranslatedText("Fitness Goals")) {
                    MultiSelectionGrid(
                        items = displayedFitnessGoals,
                        selectedItems = fitnessGoals.value,
                        themeColor = HealthYellow,
                        onItemClick = { goal ->
                            val newSet = fitnessGoals.value.toMutableSet()
                            if (newSet.contains(goal)) {
                                newSet.remove(goal)
                            } else {
                                newSet.add(goal)
                            }
                            fitnessGoals.value = newSet
                        }
                    )
                }
            }
            
            8 -> {
                // Activity Level and Special Conditions with blue and pink themes
                StepCard(title = rememberTranslatedText("Activity Level")) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        activityLevelsList.forEach { level ->
                            SelectionButton(
                                text = rememberTranslatedText(level),
                                isSelected = activityLevel == level,
                                onClick = { activityLevel = level },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                StepCard(title = rememberTranslatedText("Special Conditions / Life Stage")) {
                    MultiSelectionGrid(
                        items = displayedSpecialConditions,
                        selectedItems = specialConditions.value,
                        themeColor = HealthPink,
                        onItemClick = { condition ->
                            if (condition == "None") {
                                // If "None" is selected, clear other selections
                                specialConditions.value = if (specialConditions.value.contains("None")) 
                                    emptySet() else setOf("None")
                            } else {
                                // If any other is selected, remove "None" from selection
                                val newSet = specialConditions.value.toMutableSet()
                                if (newSet.contains("None")) {
                                    newSet.remove("None")
                                }
                                
                                if (newSet.contains(condition)) {
                                    newSet.remove(condition)
                                } else {
                                    newSet.add(condition)
                                }
                                
                                specialConditions.value = newSet
                            }
                        }
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
<<<<<<< HEAD
<<<<<<< HEAD
        // Navigation buttons
=======
        // Navigation buttons with improved design
>>>>>>> e30ec68 (Initial commit)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Back button
            OutlinedButton(
                onClick = {
                    if (currentStep > 1) {
                        currentStep--
                    }
                },
                enabled = currentStep > 1 && !isLoading,
                modifier = Modifier
                    .width(120.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (currentStep > 1) HealthBlue else HealthTextLight.copy(alpha = 0.3f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (currentStep > 1) HealthBlue else HealthTextLight
                )
            ) {
                Text(
                    text = rememberTranslatedText(stringResource(id = R.string.previous)),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            if (currentStep < totalSteps) {
                // Next button
                ElevatedButton(
                    onClick = { currentStep++ },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .shadow(4.dp, RoundedCornerShape(12.dp)),
                    enabled = when (currentStep) {
                        1 -> selectedGender.isNotEmpty() // Gender selection required
                        2 -> isAgeValid // Valid age required
                        3 -> foodAllergies.value.isNotEmpty() // At least one option selected
                        4 -> healthConditions.value.isNotEmpty() // At least one option selected
                        5 -> deficiencies.value.isNotEmpty() // At least one option selected
                        6 -> dietaryPreferences.value.isNotEmpty() // At least one option selected
                        7 -> fitnessGoals.value.isNotEmpty() // At least one option selected
                        else -> true
                    },
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = HealthBlue,
                        disabledContainerColor = HealthBluePale
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = rememberTranslatedText(stringResource(id = R.string.continue_button)),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                // Save button (final step)
                ElevatedButton(
                    onClick = {
                        // Only proceed if we have the minimum required data
                        if (selectedGender.isNotEmpty() && isAgeValid) {
                            // Set loading state
                            isLoading = true
                            
                            coroutineScope.launch {
                                try {
                                    // Get current user
                                    val currentUser = authManager.getCurrentUser()
                                    
                                    if (currentUser != null) {
                                        // Direct Firebase save method (since we're having issues with the HealthProfileManager)
                                        val ageGroup = getAgeGroup(age.toIntOrNull() ?: 0)
                                        
                                        // Create map entries one by one to avoid Serializable conflicts
                                        val profileData = HashMap<String, Any>()
                                        profileData["age"] = age.toIntOrNull() ?: 0
                                        profileData["gender"] = selectedGender
                                        profileData["foodAllergies"] = foodAllergies.value.toList()
                                        profileData["healthConditions"] = healthConditions.value.toList()
                                        profileData["deficiencies"] = deficiencies.value.toList()
                                        profileData["dietaryPreferences"] = dietaryPreferences.value.toList()
                                        profileData["fitnessGoals"] = fitnessGoals.value.toList()
                                        profileData["activityLevel"] = activityLevel
                                        profileData["specialConditions"] = specialConditions.value.toList()
                                        profileData["ageGroup"] = ageGroup
                                        profileData["createdAt"] = System.currentTimeMillis()
                                        profileData["updatedAt"] = System.currentTimeMillis()
                                        
                                        // Save directly to Firestore
                                        try {
                                            firestore.collection("users")
                                                .document(currentUser.uid)
                                                .collection("healthProfile")
                                                .document("profile")
                                                .set(profileData)
                                                .await()
                                            
                                            // Show success message
                                            Toast.makeText(
                                                context,
                                                getTranslatedMessage(context, if (isUpdate) "Health profile updated successfully!" 
                                                else "Health profile saved successfully!"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            
                                            // Navigate to appropriate screen after success
                                            if (isUpdate) {
                                                navController.navigate(Screen.HealthProfileView.route) {
                                                    popUpTo(Screen.HealthProfile.route) { inclusive = true }
                                                }
                                            } else {
                                                // Always navigate to home screen for new profiles
                                                navController.navigate(Screen.Home.route) {
                                                    popUpTo(Screen.HealthProfile.route) { inclusive = true }
                                                }
                                            }
                                            
                                            return@launch
                                        } catch (e: Exception) {
                                            Log.e("HealthProfileScreen", "Error saving health profile: ${e.message}", e)
                                            Toast.makeText(
                                                context,
                                                getTranslatedMessage(context, "An error occurred. Please try again."),
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    } else {
                                        // Not logged in
                                        Toast.makeText(
                                            context,
                                            getTranslatedMessage(context, "Sign in failed. Please try again."),
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                } catch (e: Exception) {
                                    Log.e("HealthProfileScreen", "Error: ${e.message}", e)
                                    Toast.makeText(
                                        context,
                                        getTranslatedMessage(context, "An error occurred. Please try again."),
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                                
                                isLoading = false
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .shadow(4.dp, RoundedCornerShape(12.dp)),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = HealthGreen,
                        disabledContainerColor = HealthGreenPale
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isLoading && activityLevel.isNotEmpty() && specialConditions.value.isNotEmpty()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = rememberTranslatedText(stringResource(id = R.string.save)),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
        
        // Skip button with new styling
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!isUpdate) {
                TextButton(
                    onClick = { 
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.HealthProfile.route) { inclusive = true }
                        }
                    },
                    enabled = !isLoading
                ) {
                    Text(
                        text = rememberTranslatedText(stringResource(id = R.string.skip_for_now)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = HealthTextMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
=======
        // Continue button
        ElevatedButton(
            onClick = { 
                // Save profile data using UserProfileManager
                coroutineScope.launch {
                    userProfileManager.saveAge(age)
                    userProfileManager.saveGender(selectedGender)
                    userProfileManager.saveHealthConditions(selectedHealthConditions.value)
                    userProfileManager.saveAllergies(selectedAllergies.value)
                    userProfileManager.saveDietaryPreferences(selectedDietaryPreferences.value)
                    
                    // Navigate to home screen
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.HealthProfile.route) { inclusive = true }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.elevatedButtonColors(
                containerColor = PrimaryGreen
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = stringResource(id = R.string.continue_button),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }
        
        // Skip button
        TextButton(
            onClick = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.HealthProfile.route) { inclusive = true }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = stringResource(id = R.string.skip_for_now),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
>>>>>>> 06c4488 (Processing of food)
        }
    }
}

@Composable
fun StepCard(
    title: String,
    content: @Composable () -> Unit
) {
<<<<<<< HEAD
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp))
            .padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Card Title with accent color and modern design
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Colorful indicator dot
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(HealthBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(Color.White, CircleShape)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HealthTextDark
                )
            }
            
            Divider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                color = HealthDivider,
                thickness = 1.dp
            )
            
            // Card content
            content()
=======
    SelectionButton(
        text = text,
        isSelected = isSelected,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun SelectionGrid(
    items: List<String>,
    selectedItems: Set<String>,
    onItemClick: (String) -> Unit
) {
    // Wrap items in a way that fits different screen sizes
    val rows = (items.size + 1) / 2 // Calculate number of rows needed
    
    LazyHorizontalGrid(
        rows = GridCells.Fixed(rows),
        modifier = Modifier
            .fillMaxWidth()
            .height((rows * 56).dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items) { item ->
            SelectionButton(
                text = item,
                isSelected = selectedItems.contains(item),
                onClick = { onItemClick(item) },
                modifier = Modifier.width(120.dp)
            )
>>>>>>> 06c4488 (Processing of food)
        }
    }
}

@Composable
fun SelectionButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonColor = when {
        text.contains("Male") -> HealthBlue
        text.contains("Female") -> HealthPink
        text.contains("Vegetarian") || text.contains("Vegan") -> HealthGreen
        text.contains("Allergies") || text.contains("Gluten") -> HealthRed
        text.contains("Weight Loss") || text.contains("Muscle") -> HealthYellow
        text.contains("Pregnant") || text.contains("Breastfeeding") -> HealthPink
        text.contains("Athlete") || text.contains("Active") -> HealthBlue
        text.contains("Deficiency") -> HealthBrown
        else -> HealthGreen
    }
    
    val backgroundColor = if (isSelected) buttonColor.copy(alpha = 0.15f) else Color.White
    
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(if (isSelected) 4.dp else 1.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = backgroundColor,
            contentColor = if (isSelected) buttonColor else HealthTextMedium
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) buttonColor else HealthDivider
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun MultiSelectionGrid(
    items: List<String>,
    selectedItems: Set<String>,
    themeColor: Color,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        for (item in items) {
            val isSelected = selectedItems.contains(item)
            val isMutuallyExclusive = item == "None" || item == "No Restrictions"
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .shadow(if (isSelected) 4.dp else 1.dp, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isSelected) {
                            if (isMutuallyExclusive) HealthGreenPale else themeColor.copy(alpha = 0.15f)
                        } else Color.White
                    )
                    .border(
                        width = 1.dp,
                        color = if (isSelected) {
                            if (isMutuallyExclusive) HealthGreen else themeColor
                        } else HealthDivider,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onItemClick(item) }
                    .padding(vertical = 16.dp, horizontal = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Selection indicator
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .border(
                                width = 2.dp,
                                color = if (isSelected) {
                                    if (isMutuallyExclusive) HealthGreen else themeColor
                                } else HealthDivider,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(
                                        if (isMutuallyExclusive) HealthGreen else themeColor,
                                        CircleShape
                                    )
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Text(
                        text = rememberTranslatedText(item),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                        color = if (isSelected) {
                            if (isMutuallyExclusive) HealthGreen else themeColor
                        } else HealthTextMedium
                    )
                }
            }
        }
    }
}

// Make the clickable extension function
fun Modifier.clickable(onClick: () -> Unit): Modifier {
    return this.then(
        Modifier.pointerInput(Unit) {
            detectTapGestures { onClick() }
        }
    )
}

// First, add a helper function at the class level for non-composable contexts
private fun getTranslatedMessage(context: android.content.Context, message: String): String {
    // This is a simplified version - in a real app, you might want to use Android's string resources 
    // or another translation mechanism for non-composable contexts
    return message
} 