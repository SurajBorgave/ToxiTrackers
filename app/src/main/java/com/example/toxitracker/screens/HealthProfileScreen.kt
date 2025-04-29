package com.example.toxitracker.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

@Composable
fun HealthProfileScreen(navController: NavHostController) {
    // State variables for the form
    var age by remember { mutableIntStateOf(25) }
    var selectedGender by remember { mutableStateOf("") }
    
    val healthConditions = listOf(
        "Diabetes", "Hypertension", "PCOD", "Heart Disease", "Cholesterol", "Others"
    )
    val selectedHealthConditions = remember { mutableStateOf(setOf<String>()) }
    
    val allergies = listOf(
        "Nuts", "Gluten", "Lactose", "Soy", "Shellfish", "Eggs"
    )
    val selectedAllergies = remember { mutableStateOf(setOf<String>()) }
    
    val dietaryPreferences = listOf(
        "Vegan", "Vegetarian", "Pescatarian", "Keto", "Paleo", "Low-carb"
    )
    val selectedDietaryPreferences = remember { mutableStateOf(setOf<String>()) }
    
    val context = LocalContext.current
    val authManager = remember { FirebaseAuthManager(context) }
    val firestore = remember { FirebaseFirestore.getInstance() }
    val coroutineScope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    
    val currentUser = authManager.getCurrentUser()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        // Add a spacer at the top to shift content down by 0.3 cm (~9dp)
        Spacer(modifier = Modifier.height(9.dp))
        
        // Header
        Text(
            text = stringResource(id = R.string.setup_health_profile),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Text(
            text = stringResource(id = R.string.health_profile_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        // Age section
        Text(
            text = stringResource(id = R.string.age),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .clip(RoundedCornerShape(8.dp))
                .height(48.dp)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(8.dp)
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Decrease button
            IconButton(
                onClick = { if (age > 1) age-- },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_minus),
                    contentDescription = "Decrease Age",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            
            // Current age
            Text(
                text = age.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Medium
            )
            
            // Increase button
            IconButton(
                onClick = { if (age < 100) age++ },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_plus),
                    contentDescription = "Increase Age",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        
        // Gender section
        Text(
            text = stringResource(id = R.string.gender),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val genderOptions = listOf(
                stringResource(id = R.string.male),
                stringResource(id = R.string.female),
                stringResource(id = R.string.other),
                stringResource(id = R.string.prefer_not_to_say)
            )
            
            genderOptions.forEach { gender ->
                GenderSelectionButton(
                    text = gender,
                    isSelected = selectedGender == gender,
                    onClick = { selectedGender = gender },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        
        // Health Conditions section
        Text(
            text = stringResource(id = R.string.health_conditions),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        
        SelectionGrid(
            items = healthConditions,
            selectedItems = selectedHealthConditions.value,
            onItemClick = { condition ->
                selectedHealthConditions.value = if (selectedHealthConditions.value.contains(condition)) {
                    selectedHealthConditions.value - condition
                } else {
                    selectedHealthConditions.value + condition
                }
            }
        )
        
        // Allergies section
        Text(
            text = stringResource(id = R.string.allergies),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        
        SelectionGrid(
            items = allergies,
            selectedItems = selectedAllergies.value,
            onItemClick = { allergy ->
                selectedAllergies.value = if (selectedAllergies.value.contains(allergy)) {
                    selectedAllergies.value - allergy
                } else {
                    selectedAllergies.value + allergy
                }
            }
        )
        
        // Dietary Preferences section
        Text(
            text = stringResource(id = R.string.dietary_preferences),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        
        SelectionGrid(
            items = dietaryPreferences,
            selectedItems = selectedDietaryPreferences.value,
            onItemClick = { preference ->
                selectedDietaryPreferences.value = if (selectedDietaryPreferences.value.contains(preference)) {
                    selectedDietaryPreferences.value - preference
                } else {
                    selectedDietaryPreferences.value + preference
                }
            }
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Continue button
        ElevatedButton(
            onClick = { 
                coroutineScope.launch {
                    isLoading = true
                    
                    try {
                        if (currentUser != null) {
                            val healthProfileData = hashMapOf(
                                "age" to age,
                                "gender" to selectedGender,
                                "healthConditions" to selectedHealthConditions.value.toList(),
                                "allergies" to selectedAllergies.value.toList(),
                                "dietaryPreferences" to selectedDietaryPreferences.value.toList(),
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
                        
                        // Still navigate to home to avoid trapping the user
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.HealthProfile.route) { inclusive = true }
                        }
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.elevatedButtonColors(
                containerColor = PrimaryGreen
            ),
            shape = RoundedCornerShape(8.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = stringResource(id = R.string.continue_button),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        
        // Skip for now link
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 16.dp),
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
                    text = stringResource(id = R.string.skip_for_now),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun GenderSelectionButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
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
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SelectionGrid(
    items: List<String>,
    selectedItems: Set<String>,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Create a grid with 2 rows
    val rows = items.chunked(2)
    
    Column(modifier = modifier) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { item ->
                    SelectionButton(
                        text = item,
                        isSelected = selectedItems.contains(item),
                        onClick = { onItemClick(item) },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                // Add empty space if the row has only one item
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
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
        modifier = modifier.height(48.dp),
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
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
} 