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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.utils.FirebaseAuthManager
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import androidx.compose.foundation.clickable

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
    
    // Food allergies options
    val commonAllergiesList = listOf(
        "Milk/Lactose", "Eggs", "Peanuts", "Tree nuts", "Shellfish", "Fish", 
        "Wheat/Gluten", "Soy", "Sesame", "Corn", "Berries", "Citrus fruits"
    )
    
    // Health conditions options
    val commonHealthConditionsList = listOf(
        "Diabetes", "Hypertension", "Heart disease", "Celiac disease", 
        "GERD/Acid reflux", "IBS", "Crohn's disease", "Ulcerative colitis", 
        "Kidney disease", "Liver disease", "Asthma/COPD", "Osteoporosis", 
        "Arthritis", "Cancer", "Autoimmune disorder", "Depression/Anxiety"
    )
    val femaleOnlyConditions = listOf(
        "PCOS", "Endometriosis", "Menopause"
    )
    
    // Deficiencies options
    val deficienciesList = listOf(
        "Iron", "Vitamin D", "Vitamin B12", "Calcium", "Magnesium", 
        "Zinc", "Folate", "Vitamin A", "Vitamin C", "Vitamin E", 
        "Potassium", "Iodine", "Omega-3 fatty acids", "Protein"
    )
    
    // Dietary preferences options
    val dietaryPreferencesList = listOf(
        "Vegetarian", "Vegan", "Pescatarian", "Flexitarian", 
        "Keto", "Paleo", "Low-carb", "Low-fat", "Mediterranean", 
        "DASH diet", "Gluten-free", "Dairy-free", "Halal", "Kosher"
    )
    
    // Fitness goals options
    val commonFitnessGoalsList = listOf(
        "Weight loss", "Weight gain", "Maintain weight", "Build muscle", 
        "Improve endurance", "Increase energy", "Improve athletic performance", 
        "Prepare for event/competition", "General health improvement"
    )
    val femaleOnlyFitnessGoals = listOf(
        "Postpartum recovery", "Pregnancy support"
    )
    val maleOnlyFitnessGoals = listOf(
        "Increase testosterone"
    )
    
    // Activity level options
    val activityLevelOptions = listOf(
        "Sedentary (little to no exercise)",
        "Lightly active (light exercise 1-3 days/week)",
        "Moderately active (moderate exercise 3-5 days/week)",
        "Very active (hard exercise 6-7 days/week)",
        "Extremely active (very hard exercise, physical job, or training twice/day)"
    )
    
    // Special conditions options
    val commonSpecialConditionsList = listOf(
        "None", "Pregnant", "Breastfeeding/Lactating", "Post-surgery", 
        "Undergoing cancer treatment", "On medication affecting appetite/metabolism", 
        "Recovering from illness", "Chronic fatigue syndrome", "Anemia", 
        "Thyroid disorder", "Adrenal fatigue", "Immune system disorder", "Stress/burnout"
    )
    val femaleOnlySpecialConditions = listOf(
        "Pregnant", "Breastfeeding", "Menstruation"
    )
    
    // Filter appropriate options based on gender selections
    val displayedHealthConditions by remember(selectedGender) {
        derivedStateOf {
            when (selectedGender) {
                "Female" -> commonHealthConditionsList + femaleOnlyConditions
                else -> commonHealthConditionsList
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
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        // Progress indicator
        LinearProgressIndicator(
            progress = currentStep.toFloat() / totalSteps,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        )
        
        // Step indicator text
        Text(
            text = "Step $currentStep of $totalSteps",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // Step title
        Text(
            text = when (currentStep) {
                1 -> "Tell us about yourself"
                2 -> "Food Allergies"
                3 -> "Health Conditions"
                4 -> "Nutritional Deficiencies"
                5 -> "Dietary Preferences"
                6 -> "Fitness Goals"
                7 -> "Activity Level"
                8 -> "Special Considerations"
                else -> "Complete Your Profile"
            },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = PrimaryGreen,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Step description
        Text(
            text = when (currentStep) {
                1 -> "This information helps us personalize recommendations for your needs."
                2 -> "Select any food allergies you have. This helps us warn you about potential allergens."
                3 -> "Select any health conditions you have. We'll customize recommendations accordingly."
                4 -> "Select any nutritional deficiencies you're aware of."
                5 -> "Tell us about your dietary preferences or restrictions."
                6 -> "What are your current fitness or health goals?"
                7 -> "How would you describe your typical activity level?"
                8 -> "Are there any special health considerations we should know about?"
                else -> "Review your information below."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        // Step content based on current step
        when (currentStep) {
            1 -> {
                // Step 1: Basic information (Gender, Age)
                StepCard(title = "Gender") {
                    // Gender selection
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        genderOptions.forEach { gender ->
                            OutlinedButton(
                                onClick = { selectedGender = gender },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selectedGender == gender) 
                                        PrimaryGreen 
                                    else 
                                        MaterialTheme.colorScheme.outline
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (selectedGender == gender) 
                                        PrimaryGreen.copy(alpha = 0.1f) 
                                    else 
                                        Color.Transparent
                                )
                            ) {
                                Text(
                                    text = gender,
                                    color = if (selectedGender == gender) 
                                        PrimaryGreen 
                                    else 
                                        MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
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
            
            2 -> {
                // Step 2: Food Allergies
                MultiSelectCard(
                    title = "Food Allergies",
                    options = commonAllergiesList,
                    selectedOptions = foodAllergies.value,
                    onSelectionChanged = { foodAllergies.value = it },
                    emptyMessage = "No food allergies selected"
                )
            }
            
            3 -> {
                // Step 3: Health Conditions
                MultiSelectCard(
                    title = "Health Conditions",
                    options = displayedHealthConditions,
                    selectedOptions = healthConditions.value,
                    onSelectionChanged = { healthConditions.value = it },
                    emptyMessage = "No health conditions selected"
                )
            }
            
            4 -> {
                // Step 4: Nutritional Deficiencies
                MultiSelectCard(
                    title = "Nutritional Deficiencies",
                    options = deficienciesList,
                    selectedOptions = deficiencies.value,
                    onSelectionChanged = { deficiencies.value = it },
                    emptyMessage = "No deficiencies selected"
                )
            }
            
            5 -> {
                // Step 5: Dietary Preferences
                MultiSelectCard(
                    title = "Dietary Preferences",
                    options = dietaryPreferencesList,
                    selectedOptions = dietaryPreferences.value,
                    onSelectionChanged = { dietaryPreferences.value = it },
                    emptyMessage = "No dietary preferences selected"
                )
            }
            
            6 -> {
                // Step 6: Fitness Goals
                MultiSelectCard(
                    title = "Fitness Goals",
                    options = displayedFitnessGoals,
                    selectedOptions = fitnessGoals.value,
                    onSelectionChanged = { fitnessGoals.value = it },
                    emptyMessage = "No fitness goals selected"
                )
            }
            
            7 -> {
                // Step 7: Activity Level
                StepCard(title = "Activity Level") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        activityLevelOptions.forEach { option ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .border(
                                        width = 1.dp,
                                        color = if (activityLevel == option) 
                                            PrimaryGreen 
                                        else 
                                            Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .background(
                                        color = if (activityLevel == option) 
                                            PrimaryGreen.copy(alpha = 0.1f) 
                                        else 
                                            Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { activityLevel = option }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (activityLevel == option) 
                                        PrimaryGreen 
                                    else 
                                        MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
            
            8 -> {
                // Step 8: Special Considerations
                MultiSelectCard(
                    title = "Special Considerations",
                    options = displayedSpecialConditions,
                    selectedOptions = specialConditions.value,
                    onSelectionChanged = { specialConditions.value = it },
                    emptyMessage = "No special conditions selected"
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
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
                    border = BorderStroke(1.dp, PrimaryGreen),
                    enabled = !isLoading
                ) {
                    Text(
                        text = "Previous",
                        style = MaterialTheme.typography.bodyLarge,
                        color = PrimaryGreen
                    )
                }
            } else {
                // Empty spacer for first step
                Spacer(modifier = Modifier.weight(1f))
            }
            
            // Next button (for steps 1-7) or Save button (for last step)
            if (currentStep < totalSteps) {
                ElevatedButton(
                    onClick = { currentStep++ },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .padding(start = 8.dp),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = PrimaryGreen
                    ),
                    shape = RoundedCornerShape(8.dp),
                    enabled = when (currentStep) {
                        1 -> selectedGender.isNotEmpty() && isAgeValid
                        2 -> true // food allergies can be empty
                        3 -> true // health conditions can be empty
                        4 -> true // deficiencies can be empty
                        5 -> true // dietary preferences can be empty
                        6 -> true // fitness goals can be empty
                        7 -> activityLevel.isNotEmpty()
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
        }
    }
}

@Composable
fun StepCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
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
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            Divider(modifier = Modifier.padding(bottom = 16.dp))
            
            content()
        }
    }
}

@Composable
fun MultiSelectCard(
    title: String,
    options: List<String>,
    selectedOptions: Set<String>,
    onSelectionChanged: (Set<String>) -> Unit,
    emptyMessage: String
) {
    StepCard(title = title) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Helper text
            Text(
                text = "Select all that apply:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            // Options grid
            options.forEach { option ->
                val isSelected = selectedOptions.contains(option)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .background(
                            color = if (isSelected) PrimaryGreen.copy(alpha = 0.1f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            val updatedSelection = selectedOptions.toMutableSet()
                            if (isSelected) {
                                updatedSelection.remove(option)
                            } else {
                                updatedSelection.add(option)
                            }
                            onSelectionChanged(updatedSelection)
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            // Empty selection message
            if (selectedOptions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emptyMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        }
    }
} 