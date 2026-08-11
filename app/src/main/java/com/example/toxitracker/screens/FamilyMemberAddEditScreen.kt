package com.example.toxitracker.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.models.FamilyMember
import com.example.toxitracker.models.FamilyRelationship
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.navigation.Screen.Companion.createRoute
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.utils.FamilyHealthProfileManager
import com.example.toxitracker.utils.rememberTranslatedText
import kotlinx.coroutines.launch

// Modern UI color scheme from HealthProfileScreen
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyMemberAddEditScreen(
    navController: NavHostController,
    familyMemberId: String? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val familyManager = remember { FamilyHealthProfileManager() }
    val scrollState = rememberScrollState()
    
    // State variables for form fields
    var isLoading by remember { mutableStateOf(familyMemberId != null) }
    var name by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var relationship by remember { mutableStateOf("") }
    val foodAllergies = remember { mutableStateOf(mutableSetOf<String>()) }
    val healthConditions = remember { mutableStateOf(mutableSetOf<String>()) }
    val nutritionalDeficiencies = remember { mutableStateOf(mutableSetOf<String>()) }
    val dietaryPreferences = remember { mutableStateOf(mutableSetOf<String>()) }
    val fitnessGoals = remember { mutableStateOf(mutableSetOf<String>()) }
    var activityLevel by remember { mutableStateOf("") }
    val specialConsiderations = remember { mutableStateOf(mutableSetOf<String>()) }
    
    // Dropdown menu state
    var showGenderMenu by remember { mutableStateOf(false) }
    var showRelationshipMenu by remember { mutableStateOf(false) }
    var showActivityLevelMenu by remember { mutableStateOf(false) }
    var showHealthCategoryMenu by remember { mutableStateOf(false) }
    
    // Validation state
    var nameError by remember { mutableStateOf(false) }
    var ageError by remember { mutableStateOf(false) }
    var genderError by remember { mutableStateOf(false) }
    var relationshipError by remember { mutableStateOf(false) }
    
    // Add a custom health condition field
    var customHealthCondition by remember { mutableStateOf("") }

    // Add a category filter for health conditions
    var selectedHealthCategory by remember { mutableStateOf("All") }
    val healthCategories = listOf("All", "Cardiovascular", "Digestive", "Metabolic", "Respiratory", "Mental", "Other")
    
    // Health condition suggestions grouped by category
    val healthConditionsByCategory = mapOf(
        "Cardiovascular" to listOf("Hypertension", "Heart Disease", "High Cholesterol", "Arrhythmia"),
        "Digestive" to listOf("IBS", "Celiac Disease", "Crohn's Disease", "Acid Reflux", "Colitis"),
        "Metabolic" to listOf("Diabetes", "Thyroid Disorder", "Obesity", "PCOS"),
        "Respiratory" to listOf("Asthma", "COPD", "Sleep Apnea", "Allergic Rhinitis"),
        "Mental" to listOf("Depression", "Anxiety", "ADHD", "Bipolar Disorder"),
        "Other" to listOf("Arthritis", "Migraines", "Anemia", "Osteoporosis", "Eczema")
    )
    
    // Additional notes field
    var healthNotes by remember { mutableStateOf("") }
    
    // Activity level descriptions
    val activityLevelDescriptions = mapOf(
        "Sedentary" to "Little to no exercise, desk job",
        "Lightly Active" to "Light exercise 1-3 days/week",
        "Moderately Active" to "Moderate exercise 3-5 days/week",
        "Very Active" to "Hard exercise 6-7 days/week",
        "Extremely Active" to "Professional athlete level or physical job"
    )
    
    // Load existing data if editing
    LaunchedEffect(familyMemberId) {
        if (familyMemberId != null) {
            try {
                val members = familyManager.getFamilyMembers()
                val member = members.find { it.id == familyMemberId }
                
                if (member != null) {
                    // Populate form fields
                    name = member.name
                    ageText = member.age.toString()
                    gender = member.gender
                    relationship = member.relationship
                    foodAllergies.value = member.foodAllergies.toMutableSet()
                    healthConditions.value = member.healthConditions.toMutableSet()
                    nutritionalDeficiencies.value = member.nutritionalDeficiencies.toMutableSet()
                    dietaryPreferences.value = member.dietaryPreferences.toMutableSet()
                    fitnessGoals.value = member.fitnessGoals.toMutableSet()
                    activityLevel = member.activityLevel
                    specialConsiderations.value = member.specialConsiderations.toMutableSet()
                } else {
                    Toast.makeText(
                        context, 
                        "Family member not found", 
                        Toast.LENGTH_SHORT
                    ).show()
                    navController.navigateUp()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Error loading family member: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
                navController.navigateUp()
            } finally {
                isLoading = false
            }
        }
    }
    
    // Define the options for dropdown menus
    val genderOptions = listOf(
        stringResource(id = R.string.male),
        stringResource(id = R.string.female),
        stringResource(id = R.string.prefer_not_to_say)
    )
    
    val relationshipOptions = FamilyRelationship.values().map { it.displayName }
    
    val activityLevelOptions = listOf(
        "Sedentary",
        "Lightly Active",
        "Moderately Active",
        "Very Active",
        "Extremely Active"
    )
    
    // Function to validate form inputs
    fun validateInputs(): Boolean {
        var isValid = true
        
        if (name.isBlank()) {
            nameError = true
            isValid = false
        } else {
            nameError = false
        }
        
        if (ageText.isBlank() || ageText.toIntOrNull() == null || ageText.toInt() < 0 || ageText.toInt() > 120) {
            ageError = true
            isValid = false
        } else {
            ageError = false
        }
        
        if (gender.isBlank()) {
            genderError = true
            isValid = false
        } else {
            genderError = false
        }
        
        if (relationship.isBlank()) {
            relationshipError = true
            isValid = false
        } else {
            relationshipError = false
        }
        
        return isValid
    }
    
    // Function to save the family member
    fun saveFamilyMember() {
        if (!validateInputs()) {
            Toast.makeText(
                context,
                "Please fill in all required fields",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        
        val age = ageText.toIntOrNull() ?: 0
        
        // Create a map of additional information
        val additionalInfo = mutableMapOf<String, Any>()
        if (healthNotes.isNotEmpty()) {
            additionalInfo["healthNotes"] = healthNotes
        }
        
        // Create the family member object
        val familyMember = FamilyMember(
            id = familyMemberId ?: "",
            name = name,
            age = age,
            gender = gender,
            relationship = relationship,
            foodAllergies = foodAllergies.value.toList(),
            healthConditions = healthConditions.value.toList(),
            nutritionalDeficiencies = nutritionalDeficiencies.value.toList(),
            dietaryPreferences = dietaryPreferences.value.toList(),
            fitnessGoals = fitnessGoals.value.toList(),
            activityLevel = activityLevel,
            specialConsiderations = specialConsiderations.value.toList(),
            additionalInfo = additionalInfo
        )
        
        coroutineScope.launch {
            try {
                isLoading = true
                val result = if (familyMemberId == null) {
                    // Add new family member
                    familyManager.addFamilyMember(familyMember)
                } else {
                    // Update existing family member
                    familyManager.updateFamilyMember(familyMember)
                }
                
                if (result.success) {
                    Toast.makeText(
                        context,
                        if (familyMemberId == null) "Family member added successfully" else "Family member updated successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    navController.navigateUp()
                } else {
                    Toast.makeText(
                        context,
                        "Error: ${result.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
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
                        text = rememberTranslatedText(
                            if (familyMemberId == null) "Add Family Member" else "Edit Family Member"
                        ),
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
                actions = {
                    IconButton(onClick = { saveFamilyMember() }) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Save",
                            tint = PrimaryGreen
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
                .background(HealthBackground)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryGreen)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(16.dp)
                ) {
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
                                text = rememberTranslatedText(
                                    if (familyMemberId == null) "Add Family Member" else "Edit Family Member"
                                ),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = rememberTranslatedText(
                                    "Create a health profile for your family member to get personalized recommendations."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Basic Information Section
                    FamilyStepCard(title = rememberTranslatedText("Basic Information")) {
                        // Name Field
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; nameError = false },
                            label = { Text(rememberTranslatedText("Name *")) },
                            isError = nameError,
                            supportingText = if (nameError) {
                                { Text(rememberTranslatedText("Name is required")) }
                            } else null,
                            modifier = Modifier.fillMaxWidth(),
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                focusedBorderColor = HealthBlue,
                                focusedLabelColor = HealthBlue,
                                unfocusedBorderColor = Color.Gray,
                                errorBorderColor = MaterialTheme.colorScheme.error
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Age Field
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { 
                                if (it.isEmpty() || it.matches(Regex("\\d*"))) {
                                    ageText = it
                                    ageError = false
                                }
                            },
                            label = { Text(rememberTranslatedText("Age *")) },
                            isError = ageError,
                            supportingText = if (ageError) {
                                { Text(rememberTranslatedText("Enter a valid age between 0-120")) }
                            } else null,
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                focusedBorderColor = HealthYellow,
                                focusedLabelColor = HealthYellow,
                                unfocusedBorderColor = Color.Gray,
                                errorBorderColor = MaterialTheme.colorScheme.error
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Gender Dropdown
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = gender,
                                onValueChange = {},
                                label = { Text(rememberTranslatedText("Gender *")) },
                                isError = genderError,
                                supportingText = if (genderError) {
                                    { Text(rememberTranslatedText("Gender selection is required")) }
                                } else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showGenderMenu = true },
                                readOnly = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Select Gender"
                                    )
                                },
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    focusedBorderColor = HealthPink,
                                    focusedLabelColor = HealthPink,
                                    unfocusedBorderColor = Color.Gray,
                                    errorBorderColor = MaterialTheme.colorScheme.error
                                )
                            )
                            
                            DropdownMenu(
                                expanded = showGenderMenu,
                                onDismissRequest = { showGenderMenu = false },
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .background(Color.White)
                            ) {
                                genderOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            gender = option
                                            genderError = false
                                            showGenderMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Relationship Dropdown
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = if (relationship.isNotEmpty()) {
                                    when (relationship) {
                                        "parent_male" -> FamilyRelationship.PARENT_MALE.displayName
                                        "parent_female" -> FamilyRelationship.PARENT_FEMALE.displayName
                                        "child_male" -> FamilyRelationship.CHILD_MALE.displayName
                                        "child_female" -> FamilyRelationship.CHILD_FEMALE.displayName
                                        else -> FamilyRelationship.OTHER.displayName
                                    }
                                } else "",
                                onValueChange = {},
                                label = { Text(rememberTranslatedText("Relationship *")) },
                                isError = relationshipError,
                                supportingText = if (relationshipError) {
                                    { Text(rememberTranslatedText("Relationship selection is required")) }
                                } else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showRelationshipMenu = true },
                                readOnly = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Select Relationship"
                                    )
                                },
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    focusedBorderColor = HealthBlue,
                                    focusedLabelColor = HealthBlue,
                                    unfocusedBorderColor = Color.Gray,
                                    errorBorderColor = MaterialTheme.colorScheme.error
                                )
                            )
                            
                            DropdownMenu(
                                expanded = showRelationshipMenu,
                                onDismissRequest = { showRelationshipMenu = false },
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .background(Color.White)
                            ) {
                                FamilyRelationship.values().forEach { familyRelationship ->
                                    DropdownMenuItem(
                                        text = { Text(familyRelationship.displayName) },
                                        onClick = {
                                            relationship = when (familyRelationship) {
                                                FamilyRelationship.PARENT_MALE -> "parent_male"
                                                FamilyRelationship.PARENT_FEMALE -> "parent_female"
                                                FamilyRelationship.CHILD_MALE -> "child_male"
                                                FamilyRelationship.CHILD_FEMALE -> "child_female"
                                                FamilyRelationship.OTHER -> "other"
                                            }
                                            relationshipError = false
                                            showRelationshipMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Health Information Section
                    FamilyStepCard(title = rememberTranslatedText("Health Information")) {
                        // Health category filter for conditions
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = selectedHealthCategory,
                                onValueChange = {},
                                label = { Text(rememberTranslatedText("Health Condition Category")) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showHealthCategoryMenu = true },
                                readOnly = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Select Health Category"
                                    )
                                },
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    focusedBorderColor = HealthBlue,
                                    focusedLabelColor = HealthBlue,
                                    unfocusedBorderColor = Color.Gray
                                )
                            )
                            
                            DropdownMenu(
                                expanded = showHealthCategoryMenu,
                                onDismissRequest = { showHealthCategoryMenu = false },
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .background(Color.White)
                            ) {
                                healthCategories.forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text(category) },
                                        onClick = {
                                            selectedHealthCategory = category
                                            showHealthCategoryMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Health Conditions
                        FamilyMultiSelectField(
                            title = rememberTranslatedText("Health Conditions") + 
                                if (selectedHealthCategory != "All") " (${selectedHealthCategory})" else "",
                            selectedItems = healthConditions.value,
                            suggestions = if (selectedHealthCategory == "All") {
                                healthConditionsByCategory.values.flatten()
                            } else {
                                healthConditionsByCategory[selectedHealthCategory] ?: emptyList()
                            },
                            onItemToggle = { item, selected ->
                                healthConditions.value = if (selected) {
                                    healthConditions.value.apply { add(item) }
                                } else {
                                    healthConditions.value.apply { remove(item) }
                                }
                            },
                            themeColor = HealthBlue,
                            allowCustomEntry = true
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Health Notes
                        OutlinedTextField(
                            value = healthNotes,
                            onValueChange = { healthNotes = it },
                            label = { Text(rememberTranslatedText("Additional Health Notes")) },
                            placeholder = { Text(rememberTranslatedText("Enter any additional health information...")) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                focusedBorderColor = HealthBlue,
                                focusedLabelColor = HealthBlue,
                                unfocusedBorderColor = Color.Gray
                            )
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Food Allergies Section
                    FamilyStepCard(title = rememberTranslatedText("Food Allergies")) {
                        FamilyMultiSelectField(
                            title = rememberTranslatedText("Food Allergies"),
                            selectedItems = foodAllergies.value,
                            suggestions = listOf(
                                "Dairy", "Eggs", "Peanuts", "Tree Nuts", "Fish", "Shellfish",
                                "Wheat", "Soy", "Sesame", "Gluten", "Corn", "Fruit", "Meat"
                            ),
                            onItemToggle = { item, selected ->
                                foodAllergies.value = if (selected) {
                                    foodAllergies.value.apply { add(item) }
                                } else {
                                    foodAllergies.value.apply { remove(item) }
                                }
                            },
                            themeColor = HealthRed,
                            allowCustomEntry = true
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Nutritional Information Section
                    FamilyStepCard(title = rememberTranslatedText("Nutritional Information")) {
                        // Nutritional Deficiencies
                        FamilyMultiSelectField(
                            title = rememberTranslatedText("Nutritional Deficiencies"),
                            selectedItems = nutritionalDeficiencies.value,
                            suggestions = listOf(
                                "Iron", "Vitamin D", "Vitamin B12", "Folate", "Calcium",
                                "Magnesium", "Zinc", "Vitamin A", "Vitamin C", "Potassium"
                            ),
                            onItemToggle = { item, selected ->
                                nutritionalDeficiencies.value = if (selected) {
                                    nutritionalDeficiencies.value.apply { add(item) }
                                } else {
                                    nutritionalDeficiencies.value.apply { remove(item) }
                                }
                            },
                            themeColor = HealthBrown,
                            allowCustomEntry = true
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Dietary Preferences
                        FamilyMultiSelectField(
                            title = rememberTranslatedText("Dietary Preferences"),
                            selectedItems = dietaryPreferences.value,
                            suggestions = listOf(
                                "Vegetarian", "Vegan", "Pescatarian", "Keto", "Low-Carb",
                                "Mediterranean", "Paleo", "Dairy-Free", "Gluten-Free",
                                "Low-Fat", "Low-Sugar", "Halal", "Kosher"
                            ),
                            onItemToggle = { item, selected ->
                                dietaryPreferences.value = if (selected) {
                                    dietaryPreferences.value.apply { add(item) }
                                } else {
                                    dietaryPreferences.value.apply { remove(item) }
                                }
                            },
                            themeColor = HealthGreen,
                            allowCustomEntry = true
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Fitness & Activity Section
                    FamilyStepCard(title = rememberTranslatedText("Fitness & Activity")) {
                        // Fitness Goals
                        FamilyMultiSelectField(
                            title = rememberTranslatedText("Fitness Goals"),
                            selectedItems = fitnessGoals.value,
                            suggestions = listOf(
                                "Weight Loss", "Weight Gain", "Muscle Building", "Endurance",
                                "General Health", "Strength", "Flexibility", "Cardiovascular Health",
                                "Sports Performance", "Maintenance"
                            ),
                            onItemToggle = { item, selected ->
                                fitnessGoals.value = if (selected) {
                                    fitnessGoals.value.apply { add(item) }
                                } else {
                                    fitnessGoals.value.apply { remove(item) }
                                }
                            },
                            themeColor = HealthYellow,
                            allowCustomEntry = true
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Activity Level Dropdown
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = activityLevel,
                                onValueChange = {},
                                label = { Text(rememberTranslatedText("Activity Level")) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showActivityLevelMenu = true },
                                readOnly = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Select Activity Level"
                                    )
                                },
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    focusedBorderColor = HealthBlue,
                                    focusedLabelColor = HealthBlue,
                                    unfocusedBorderColor = Color.Gray
                                )
                            )
                            
                            DropdownMenu(
                                expanded = showActivityLevelMenu,
                                onDismissRequest = { showActivityLevelMenu = false },
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .background(Color.White)
                                    .heightIn(max = 300.dp)
                            ) {
                                listOf(
                                    "Sedentary",
                                    "Lightly Active",
                                    "Moderately Active",
                                    "Very Active",
                                    "Extremely Active"
                                ).forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(option)
                                                Text(
                                                    text = activityLevelDescriptions[option] ?: "",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.Gray
                                                )
                                            }
                                        },
                                        onClick = {
                                            activityLevel = option
                                            showActivityLevelMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Special Considerations
                        FamilyMultiSelectField(
                            title = rememberTranslatedText("Special Considerations"),
                            selectedItems = specialConsiderations.value,
                            suggestions = listOf(
                                "Pregnancy", "Breastfeeding", "Post-Surgery", "Recovery",
                                "Growth Spurt", "Medication Interactions", "Elderly",
                                "Athletic Training", "Stress Management"
                            ),
                            onItemToggle = { item, selected ->
                                specialConsiderations.value = if (selected) {
                                    specialConsiderations.value.apply { add(item) }
                                } else {
                                    specialConsiderations.value.apply { remove(item) }
                                }
                            },
                            themeColor = HealthPink,
                            allowCustomEntry = true
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Save Button
                    Button(
                        onClick = { saveFamilyMember() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HealthGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = rememberTranslatedText(
                                if (familyMemberId == null) "Add Family Member" else "Update Family Member"
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun FamilyStepCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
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
        }
    }
}

@Composable
fun FamilyMultiSelectField(
    title: String,
    selectedItems: Set<String>,
    suggestions: List<String>,
    onItemToggle: (String, Boolean) -> Unit,
    themeColor: Color,
    allowCustomEntry: Boolean = false
) {
    var searchText by remember { mutableStateOf("") }
    var showingAddCustom by remember { mutableStateOf(false) }
    var customEntry by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            if (allowCustomEntry) {
                TextButton(onClick = { showingAddCustom = !showingAddCustom }) {
                    Text(
                        text = if (showingAddCustom) "Cancel" else "Add Custom",
                        color = themeColor
                    )
                }
            }
        }
        
        // Custom entry field
        if (showingAddCustom && allowCustomEntry) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customEntry,
                    onValueChange = { customEntry = it },
                    placeholder = { Text("Enter custom item") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = themeColor,
                        focusedLabelColor = themeColor,
                        unfocusedBorderColor = Color.Gray
                    )
                )
                
                IconButton(
                    onClick = {
                        if (customEntry.isNotEmpty()) {
                            onItemToggle(customEntry, true)
                            customEntry = ""
                            showingAddCustom = false
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add",
                        tint = themeColor
                    )
                }
            }
        }
        
        // Search field for longer lists
        if (suggestions.size > 6) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                placeholder = { Text("Search ${title.lowercase()}...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                singleLine = true,
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = themeColor,
                    focusedLabelColor = themeColor,
                    unfocusedBorderColor = Color.Gray
                )
            )
        }
        
        // Show selected items as chips
        if (selectedItems.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Create rows of chips
                for (i in selectedItems.chunked(3).indices) {
                    val chunk = selectedItems.toList().chunked(3)[i]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chunk.forEach { item ->
                            InputChip(
                                selected = true,
                                onClick = { onItemToggle(item, false) },
                                label = { Text(item) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected"
                                    )
                                },
                                colors = InputChipDefaults.inputChipColors(
                                    selectedContainerColor = themeColor.copy(alpha = 0.1f),
                                    selectedLabelColor = themeColor,
                                    selectedLeadingIconColor = themeColor,
                                    selectedTrailingIconColor = themeColor
                                ),
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        // Fill remaining space if needed
                        repeat(3 - chunk.size) {
                            Spacer(modifier = Modifier.weight(1f, fill = false))
                        }
                    }
                    
                    if (i < selectedItems.chunked(3).size - 1) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        // Filter suggestions based on search text
        val filteredSuggestions = suggestions.filter { 
            it !in selectedItems && it.contains(searchText, ignoreCase = true) 
        }
        
        // Show suggestions the user can select
        if (filteredSuggestions.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Create rows of suggestion chips
                for (i in filteredSuggestions.chunked(3).take(4).indices) {
                    val chunk = filteredSuggestions.chunked(3).take(4)[i]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chunk.forEach { suggestion ->
                            SuggestionChip(
                                onClick = { onItemToggle(suggestion, true) },
                                label = { Text(suggestion) },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = Color.LightGray.copy(alpha = 0.3f),
                                    labelColor = HealthTextDark
                                ),
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        // Fill remaining space if needed
                        repeat(3 - chunk.size) {
                            Spacer(modifier = Modifier.weight(1f, fill = false))
                        }
                    }
                    
                    if (i < filteredSuggestions.chunked(3).take(4).size - 1) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        } else if (searchText.isNotEmpty() && filteredSuggestions.isEmpty()) {
            // Show no results message
            Text(
                text = "No matching ${title.lowercase()} found",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
} 