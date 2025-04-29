package com.example.toxitracker.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.utils.FirebaseAuthManager
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun ProfileScreen(navController: NavHostController) {
    val context = LocalContext.current
    val authManager = remember { FirebaseAuthManager(context) }
    val firestore = remember { FirebaseFirestore.getInstance() }
    val coroutineScope = rememberCoroutineScope()
    
    var isLoading by remember { mutableStateOf(true) }
    var user by remember { mutableStateOf<FirebaseUser?>(null) }
    var username by remember { mutableStateOf("") }
    var joinedDate by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Add these state variables for health profile data
    var age by remember { mutableStateOf<Int?>(null) }
    var gender by remember { mutableStateOf("") }
    var healthConditions by remember { mutableStateOf<List<String>>(emptyList()) }
    var allergies by remember { mutableStateOf<List<String>>(emptyList()) }
    var dietaryPreferences by remember { mutableStateOf<List<String>>(emptyList()) }
    var hasHealthProfile by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        // Get current user
        user = authManager.getCurrentUser()
        
        if (user != null) {
            try {
                // Get user data from Firestore
                val userDoc = firestore.collection("users").document(user!!.uid).get().await()
                
                if (userDoc.exists()) {
                    username = userDoc.getString("username") ?: user!!.displayName ?: "User"
                    
                    // Format joined date
                    val createdAt = userDoc.getLong("createdAt")
                    if (createdAt != null) {
                        val date = java.util.Date(createdAt)
                        val formatter = java.text.SimpleDateFormat("MMMM dd, yyyy", java.util.Locale.getDefault())
                        joinedDate = "Joined on " + formatter.format(date)
                    }
                    
                    // Get health profile data
                    try {
                        val healthProfileDoc = firestore.collection("users")
                            .document(user!!.uid)
                            .collection("healthProfile")
                            .document("profile")
                            .get()
                            .await()
                            
                        if (healthProfileDoc.exists()) {
                            hasHealthProfile = true
                            age = healthProfileDoc.getLong("age")?.toInt()
                            gender = healthProfileDoc.getString("gender") ?: ""
                            healthConditions = healthProfileDoc.get("healthConditions") as? List<String> ?: emptyList()
                            allergies = healthProfileDoc.get("allergies") as? List<String> ?: emptyList()
                            dietaryPreferences = healthProfileDoc.get("dietaryPreferences") as? List<String> ?: emptyList()
                        }
                    } catch (e: Exception) {
                        // Failed to get health profile, but we can still show the user profile
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load user data: ${e.message}"
            }
        } else {
            // Not logged in, redirect to login screen
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Profile.route) { inclusive = true }
            }
        }
        
        isLoading = false
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (isLoading) {
            // Loading indicator
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = PrimaryGreen
            )
        } else if (user == null) {
            // Not logged in message
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "You are not logged in",
                    style = MaterialTheme.typography.headlineSmall
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = {
                        navController.navigate(Screen.Login.route)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryGreen
                    )
                ) {
                    Text("Log In")
                }
            }
        } else {
            // User profile content
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile header
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
                
                // Profile picture
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(PrimaryGreen.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile Picture",
                        tint = PrimaryGreen,
                        modifier = Modifier.size(64.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Username
                Text(
                    text = username,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                // Email
                Text(
                    text = user?.email ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                
                // Joined date
                Text(
                    text = joinedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Profile information card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Account Information",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        
                        // Provider info (Email or Google)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Sign in method:",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            
                            val provider = if (user?.providerData?.any { it.providerId == "google.com" } == true) {
                                "Google"
                            } else {
                                "Email"
                            }
                            
                            Text(
                                text = provider,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                
                // Add this after the Account Information card
                if (hasHealthProfile) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Health Profile card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Health Profile",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            
                            // Age and Gender info
                            if (age != null) {
                                ProfileItem(label = "Age", value = age.toString())
                            }
                            
                            if (gender.isNotEmpty()) {
                                ProfileItem(label = "Gender", value = gender)
                            }
                            
                            // Health conditions
                            if (healthConditions.isNotEmpty()) {
                                Text(
                                    text = "Health Conditions",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                )
                                
                                Text(
                                    text = healthConditions.joinToString(", "),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            
                            // Allergies
                            if (allergies.isNotEmpty()) {
                                Text(
                                    text = "Allergies",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                )
                                
                                Text(
                                    text = allergies.joinToString(", "),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            
                            // Dietary preferences
                            if (dietaryPreferences.isNotEmpty()) {
                                Text(
                                    text = "Dietary Preferences",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                )
                                
                                Text(
                                    text = dietaryPreferences.joinToString(", "),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Edit health profile button
                            Button(
                                onClick = {
                                    navController.navigate(Screen.HealthProfile.route)
                                },
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .padding(top = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryGreen
                                )
                            ) {
                                Text("Edit Profile")
                            }
                        }
                    }
                } else {
                    // Show button to create health profile if it doesn't exist
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = {
                            navController.navigate(Screen.HealthProfile.route)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryGreen
                        )
                    ) {
                        Text("Set Up Health Profile")
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Sign out button
                Button(
                    onClick = {
                        // Sign out
                        authManager.signOut()
                        Toast.makeText(context, "Signed out successfully", Toast.LENGTH_SHORT).show()
                        
                        // Navigate to login screen
                        navController.navigate(Screen.Login.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red.copy(alpha = 0.8f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Sign Out",
                        modifier = Modifier.size(18.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text("Sign Out")
                }
                
                // Error message
                errorMessage?.let {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = it,
                        color = Color.Red,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// Add this helper composable
@Composable
fun ProfileItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
} 