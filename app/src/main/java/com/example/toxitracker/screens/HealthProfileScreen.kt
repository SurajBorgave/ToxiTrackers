package com.example.toxitracker.screens

import android.util.Log
import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
<<<<<<< HEAD
=======
import androidx.compose.ui.res.painterResource
>>>>>>> 06c4488 (Processing of food)
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.ui.theme.PrimaryGreen
<<<<<<< HEAD
import com.example.toxitracker.utils.FirebaseAuthManager
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
=======
import com.example.toxitracker.utils.UserProfileManager
import kotlinx.coroutines.launch
>>>>>>> 06c4488 (Processing of food)

@Composable
fun HealthProfileScreen(navController: NavHostController) {
    val context = LocalContext.current
    val authManager = remember { FirebaseAuthManager(context) }
    val firestore = remember { FirebaseFirestore.getInstance() }
    val coroutineScope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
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
    
    // Define the lists for each category
    val genderOptions = listOf("Male", "Female", "Prefer not to say")
    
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
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        // Progress indicator
        Text(
            text = "Step $currentStep of $totalSteps",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
        )
        
        LinearProgressIndicator(
            progress = { currentStep.toFloat() / totalSteps },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .padding(bottom = 16.dp),
            color = PrimaryGreen
        )
        
        // Header
        Text(
            text = "Setup Your Health Profile",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Text(
            text = "This information helps us provide personalized recommendations for your health.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        // Content based on current step
        when (currentStep) {
            1 -> {
                // Gender Selection
                StepCard(title = "Gender") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        genderOptions.forEach { gender ->
                            SelectionButton(
                                text = gender,
                                isSelected = selectedGender == gender,
                                onClick = { selectedGender = gender },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            )
                        }
                    }
                }
            }
            
            2 -> {
                // Age Input
                StepCard(title = "Age") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Age input field
                        OutlinedTextField(
                            value = age,
                            onValueChange = { age = it.trim() },
                            label = { Text("Enter your age") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = if (ageError.isNotEmpty()) 4.dp else 16.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = ageError.isNotEmpty(),
                            singleLine = true
                        )
                        
                        // Error message for age input
                        if (ageError.isNotEmpty()) {
                            Text(
                                text = ageError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 8.dp, bottom = 16.dp)
                            )
                        }
                        
                        // Show the detected age group
                        if (isAgeValid) {
                            val ageGroup = getAgeGroup(age.toInt())
                            Text(
                                text = "Age Group: $ageGroup",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PrimaryGreen,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                    }
                }
            }
            
            3 -> {
                // Food Allergies
                StepCard(title = "Food Allergies") {
                    MultiSelectionGrid(
                        items = allergiesList,
                        selectedItems = foodAllergies.value,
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
                // Health Conditions
                StepCard(title = "Relevant Health Conditions") {
                    MultiSelectionGrid(
                        items = displayedHealthConditions,
                        selectedItems = healthConditions.value,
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
                // Deficiencies
                StepCard(title = "Deficiencies") {
                    MultiSelectionGrid(
                        items = displayedDeficiencies,
                        selectedItems = deficiencies.value,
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
                // Dietary Preferences
                StepCard(title = "Dietary Preferences / Restrictions") {
                    MultiSelectionGrid(
                        items = dietaryPreferencesList,
                        selectedItems = dietaryPreferences.value,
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
                // Fitness Goals
                StepCard(title = "Fitness / Health Goals") {
                    MultiSelectionGrid(
                        items = displayedFitnessGoals,
                        selectedItems = fitnessGoals.value,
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
                // Activity Level and Special Conditions
                StepCard(title = "Activity Level") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        activityLevelsList.forEach { level ->
                            SelectionButton(
                                text = level,
                                isSelected = activityLevel == level,
                                onClick = { activityLevel = level },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                StepCard(title = "Special Conditions / Life Stage") {
                    MultiSelectionGrid(
                        items = displayedSpecialConditions,
                        selectedItems = specialConditions.value,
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
        // Navigation buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Back button (except on first step)
            if (currentStep > 1) {
                OutlinedButton(
                    onClick = { currentStep-- },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .padding(end = 8.dp),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !isLoading
                ) {
                    Text("Previous")
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
            
            // Next/Finish button
            if (currentStep < totalSteps) {
                ElevatedButton(
                    onClick = { currentStep++ },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .padding(start = if (currentStep > 1) 8.dp else 0.dp),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = PrimaryGreen
                    ),
                    shape = RoundedCornerShape(8.dp),
                    enabled = when (currentStep) {
                        1 -> selectedGender.isNotEmpty()
                        2 -> isAgeValid
                        3 -> foodAllergies.value.isNotEmpty()
                        4 -> healthConditions.value.isNotEmpty()
                        5 -> deficiencies.value.isNotEmpty()
                        6 -> dietaryPreferences.value.isNotEmpty()
                        7 -> fitnessGoals.value.isNotEmpty()
                        8 -> activityLevel.isNotEmpty() && specialConditions.value.isNotEmpty()
                        else -> true
                    }
                ) {
                    Text(
                        text = "Next",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                // Save button on last step
                ElevatedButton(
                    onClick = { 
                        coroutineScope.launch {
                            isLoading = true
                            
                            try {
                                if (currentUser != null) {
                                    val ageInt = age.toIntOrNull() ?: 0
                                    val ageGroup = getAgeGroup(ageInt)
                                    
                                    val healthProfileData = hashMapOf(
                                        "gender" to selectedGender,
                                        "age" to ageInt,
                                        "ageGroup" to ageGroup,
                                        "foodAllergies" to foodAllergies.value.toList(),
                                        "healthConditions" to healthConditions.value.toList(),
                                        "deficiencies" to deficiencies.value.toList(),
                                        "dietaryPreferences" to dietaryPreferences.value.toList(),
                                        "fitnessGoals" to fitnessGoals.value.toList(),
                                        "activityLevel" to activityLevel,
                                        "specialConditions" to specialConditions.value.toList(),
                                        "updatedAt" to System.currentTimeMillis()
                                    )
                                    
                                    // Try to save the health profile data
                                    try {
                                        firestore.collection("users")
                                            .document(currentUser.uid)
                                            .collection("healthProfile")
                                            .document("profile")
                                            .set(healthProfileData)
                                            .await()
                                        
                                        // Show success message
                                        Toast.makeText(
                                            context,
                                            "Health profile saved successfully!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } catch (e: Exception) {
                                        // Show error message but continue to home screen
                                        Log.e("HealthProfileScreen", "Failed to save health profile: ${e.message}")
                                        Toast.makeText(
                                            context,
                                            "Failed to save health profile. You can try again later.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                } else {
                                    // Not logged in
                                    Toast.makeText(
                                        context,
                                        "Sign in failed. Please try again.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                                
                                // Always navigate to home screen, even if there was an error
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.HealthProfile.route) { inclusive = true }
                                }
                            } catch (e: Exception) {
                                Log.e("HealthProfileScreen", "Error: ${e.message}", e)
                                Toast.makeText(
                                    context,
                                    "An error occurred. Please try again.",
                                    Toast.LENGTH_LONG
                                ).show()
                                
                                isLoading = false
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .padding(start = 8.dp),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = PrimaryGreen
                    ),
                    shape = RoundedCornerShape(8.dp),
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
                            text = "Save & Continue",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
        
        // Skip button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            TextButton(
                onClick = { 
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.HealthProfile.route) { inclusive = true }
                    }
                },
                enabled = !isLoading
            ) {
                Text(
                    text = "Skip for now",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(16.dp),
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
            // Card Title with accent color
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(PrimaryGreen, RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            Divider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant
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
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isSelected) PrimaryGreen.copy(alpha = 0.1f) else Color.Transparent,
            contentColor = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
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
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        for (item in items) {
            SelectionButton(
                text = item,
                isSelected = selectedItems.contains(item),
                onClick = { onItemClick(item) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
        }
    }
} 