package com.example.toxitracker.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Login
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.utils.FirebaseAuthManager
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.example.toxitracker.viewmodels.UserViewModel
import androidx.compose.material3.HorizontalDivider
import com.example.toxitracker.utils.rememberTranslatedText

// Modern UI color scheme
private val ProfileBlue = Color(0xFF64B5F6)
private val ProfileBluePale = Color(0xFFE3F2FD)
private val ProfileGreen = Color(0xFF81C784)
private val ProfileGreenPale = Color(0xFFE8F5E9)
private val ProfilePink = Color(0xFFF48FB1)
private val ProfilePinkPale = Color(0xFFFCE4EC)
private val ProfileYellow = Color(0xFFFFD54F)
private val ProfileYellowPale = Color(0xFFFFFDE7)
private val ProfileGradientStart = Color(0xFF64B5F6)
private val ProfileGradientEnd = Color(0xFF81C784).copy(alpha = 0.7f)
private val ProfileTextDark = Color(0xFF37474F)
private val ProfileTextMedium = Color(0xFF546E7A)
private val ProfileTextLight = Color(0xFF78909C)
private val ProfileDivider = Color(0xFFE0E0E0)
private val ProfileBackground = Color(0xFFF5F7FA)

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
    var profilePhotoUrl by remember { mutableStateOf<String?>(null) }
    
    // Health profile data
    var age by remember { mutableStateOf<Int?>(null) }
    var gender by remember { mutableStateOf("") }
    var ageGroup by remember { mutableStateOf("") }
    var foodAllergies by remember { mutableStateOf<List<String>>(emptyList()) }
    var healthConditions by remember { mutableStateOf<List<String>>(emptyList()) }
    var deficiencies by remember { mutableStateOf<List<String>>(emptyList()) }
    var dietaryPreferences by remember { mutableStateOf<List<String>>(emptyList()) }
    var fitnessGoals by remember { mutableStateOf<List<String>>(emptyList()) }
    var activityLevel by remember { mutableStateOf("") }
    var specialConditions by remember { mutableStateOf<List<String>>(emptyList()) }
    var hasHealthProfile by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        // Get current user
        user = authManager.getCurrentUser()
        
        if (user != null) {
            try {
                // Get profile photo URL from the user object
                profilePhotoUrl = user?.photoUrl?.toString()
                
                // Get user data from Firestore
                val userDoc = firestore.collection("users").document(user!!.uid).get().await()
                
                if (userDoc.exists()) {
                    username = userDoc.getString("username") ?: user!!.displayName ?: "User"
                    
                    // Get profile photo URL from Firestore if it exists and user doesn't have one
                    if (profilePhotoUrl.isNullOrEmpty()) {
                        profilePhotoUrl = userDoc.getString("photoUrl")
                    }
                    
                    // Format joined date
                    val createdAt = userDoc.getLong("createdAt")
                    if (createdAt != null) {
                        val date = java.util.Date(createdAt)
                        val formatter = java.text.SimpleDateFormat("MMMM dd, yyyy", java.util.Locale.getDefault())
                        joinedDate = "Joined on " + formatter.format(date)
                    }
                    
                    // Get health profile data
                    var healthProfileExists = false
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
                            ageGroup = healthProfileDoc.getString("ageGroup") ?: ""
                            foodAllergies = healthProfileDoc.get("foodAllergies") as? List<String> ?: emptyList()
                            healthConditions = healthProfileDoc.get("healthConditions") as? List<String> ?: emptyList()
                            deficiencies = healthProfileDoc.get("deficiencies") as? List<String> ?: emptyList()
                            dietaryPreferences = healthProfileDoc.get("dietaryPreferences") as? List<String> ?: emptyList()
                            fitnessGoals = healthProfileDoc.get("fitnessGoals") as? List<String> ?: emptyList()
                            activityLevel = healthProfileDoc.getString("activityLevel") ?: ""
                            specialConditions = healthProfileDoc.get("specialConditions") as? List<String> ?: emptyList()
                        }
                    } catch (e: Exception) {
                        // Failed to get health profile, but we can still show the user profile
                        Log.e("ProfileScreen", "Error loading health profile: ${e.message}")
                    }
                } else {
                    // If Firestore document doesn't exist but auth user does, create a new document
                    try {
                        // Use info from the auth user
                        username = user?.displayName ?: "User"
                        
                        val userData = hashMapOf<String, Any?>(
                            "email" to user?.email,
                            "username" to username,
                            "photoUrl" to (user?.photoUrl?.toString() ?: ""),
                            "createdAt" to System.currentTimeMillis(),
                            "providerId" to user?.providerData?.firstOrNull()?.providerId,
                            "accountRecreated" to 1 // Mark as recreated account
                        )
                        firestore.collection("users").document(user!!.uid).set(userData).await()
                        
                        val date = java.util.Date(System.currentTimeMillis())
                        val formatter = java.text.SimpleDateFormat("MMMM dd, yyyy", java.util.Locale.getDefault())
                        joinedDate = "Joined on " + formatter.format(date)
                        
                        Log.d("ProfileScreen", "Created new user document for existing Auth user")
                        
                        // Also ensure UserViewModel is updated
                        coroutineScope.launch {
                            try {
                                val userViewModel = UserViewModel(context)
                                userViewModel.updateCurrentUser()
                            } catch (e: Exception) {
                                Log.e("ProfileScreen", "Failed to update UserViewModel: ${e.message}")
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("ProfileScreen", "Error creating user document: ${e.message}")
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
            .background(ProfileBackground)
    ) {
        if (isLoading) {
            // Enhanced loading indicator with modern design
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val circleSize by animateDpAsState(
                        targetValue = 80.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "LoadingCircleSize"
                    )
                    
                    Box(
                        modifier = Modifier
                            .size(circleSize)
                            .background(
                                color = ProfileBluePale,
                                shape = CircleShape
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = ProfileBlue,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "Loading profile...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ProfileTextDark
                    )
                }
            }
        } else if (user == null) {
            // Enhanced not logged in message with new color scheme
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(500)) + 
                        slideInVertically(animationSpec = tween(500)) { it / 2 }
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Not logged in image
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .background(
                                color = ProfileBluePale,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccountCircle,
                            contentDescription = rememberTranslatedText("Not Logged In"),
                            tint = ProfileBlue,
                            modifier = Modifier.size(80.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = rememberTranslatedText("You are not logged in"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = ProfileTextDark
                    )
                    
                    Text(
                        text = rememberTranslatedText("Please log in to view and manage your profile"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ProfileTextMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                    )
                    
                    ElevatedButton(
                        onClick = {
                            navController.navigate(Screen.Login.route)
                        },
                        colors = ButtonDefaults.elevatedButtonColors(
                            containerColor = ProfileBlue
                        ),
                        shape = RoundedCornerShape(24.dp),
                        elevation = ButtonDefaults.elevatedButtonElevation(
                            defaultElevation = 6.dp
                        ),
                        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Login,
                            contentDescription = rememberTranslatedText("Login"),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            rememberTranslatedText("Log In"),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        } else {
            // User profile content with modern design
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile header with modern gradient background
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    ProfileGradientStart,
                                    ProfileGradientEnd
                                )
                            ),
                            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Animated avatar appearance
                        val avatarSize by animateDpAsState(
                            targetValue = 120.dp,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            ),
                            label = "AvatarSize"
                        )
                        
                        // Profile picture with animation and shadow
                        Surface(
                            modifier = Modifier
                                .size(avatarSize)
                                .clip(CircleShape)
                                .border(width = 4.dp, color = Color.White, shape = CircleShape)
                                .shadow(elevation = 10.dp, shape = CircleShape),
                            shape = CircleShape,
                            color = Color.Transparent
                        ) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(animationSpec = tween(500)) + 
                                        slideInVertically(animationSpec = tween(500)) { it / 2 }
                            ) {
                                if (!profilePhotoUrl.isNullOrEmpty()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(profilePhotoUrl)
                                            .transformations(CircleCropTransformation())
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = rememberTranslatedText("Profile Picture"),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(ProfileBluePale),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Person,
                                            contentDescription = rememberTranslatedText("Profile Picture"),
                                            tint = ProfileBlue,
                                            modifier = Modifier.size(64.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                // Username with animation
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = tween(500, 300)) + 
                            slideInVertically(animationSpec = tween(500, 300)) { it / 2 }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 16.dp, start = 24.dp, end = 24.dp)
                    ) {
                        // Username
                        Text(
                            text = username,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = ProfileTextDark
                        )
                        
                        // Email with icon
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Email,
                                contentDescription = rememberTranslatedText("Email"),
                                tint = ProfileTextMedium,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = user?.email ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ProfileTextMedium
                            )
                        }
                        
                        // Joined date with icon
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DateRange,
                                contentDescription = rememberTranslatedText("Joined date"),
                                tint = ProfileTextMedium,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = joinedDate,
                                style = MaterialTheme.typography.bodySmall,
                                color = ProfileTextMedium
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Profile information card with improved design
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = rememberTranslatedText("Your Account"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ProfileTextDark
                        )
                        
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 14.dp),
                            color = ProfileDivider
                        )
                        
                        // Provider info (Email or Google)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rememberTranslatedText("Sign In Method"),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                                color = ProfileTextMedium
                            )
                            
                            val provider = if (user?.providerData?.any { it.providerId == "google.com" } == true) {
                                "Google"
                            } else {
                                rememberTranslatedText("Email")
                            }
                            
                            Text(
                                text = provider,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ProfileBlue
                            )
                        }
                    }
                }
                
                // Health Profile button with appropriate color
                if (hasHealthProfile) {
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Enhanced Health Profile button
                    EnhancedActionButton(
                        text = rememberTranslatedText("Health Profile"),
                        icon = Icons.Outlined.Favorite,
                        color = ProfilePink,
                        backgroundColor = ProfilePinkPale,
                        onClick = {
                            navController.navigate(Screen.HealthProfileView.route)
                        },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                } else {
                    // Show button to create health profile if it doesn't exist
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    EnhancedActionButton(
                        text = rememberTranslatedText("Create Health Profile"),
                        icon = Icons.Outlined.AddCircle,
                        color = ProfileGreen,
                        backgroundColor = ProfileGreenPale,
                        onClick = {
                            navController.navigate(Screen.HealthProfile.route)
                        },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
                
                // Family Health Profile button (if user is logged in)
                if (user != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    ProfileItem(
                        icon = Icons.Outlined.Favorite,
                        text = rememberTranslatedText("Family Health Profiles"),
                        onClick = { navController.navigate(Screen.FamilyHealthProfileList.route) }
                    )
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Action buttons section with animation and improved design
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = tween(500, 900)) + 
                            slideInVertically(animationSpec = tween(500, 900)) { it / 2 }
                ) {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                    ) {
                        Text(
                            text = rememberTranslatedText("Actions"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
                            color = ProfileTextDark
                        )
                        
                        // Action Cards for Scan History and Saved Products with distinct colors
                        EnhancedActionButton(
                            text = rememberTranslatedText("Scan History"),
                            icon = Icons.Outlined.History,
                            color = ProfileBlue,
                            backgroundColor = ProfileBluePale,
                            onClick = {
                                navController.navigate(Screen.ScanHistory.route)
                            }
                        )
                
                        Spacer(modifier = Modifier.height(12.dp))
                
                        EnhancedActionButton(
                            text = rememberTranslatedText("Saved Products"),
                            icon = Icons.Outlined.Bookmark,
                            color = ProfileYellow,
                            backgroundColor = ProfileYellowPale,
                            onClick = {
                                navController.navigate(Screen.SavedProducts.route)
                            }
                        )
                    }
                }
                
                // Account management section with improved design
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = tween(500, 1100)) + 
                            slideInVertically(animationSpec = tween(500, 1100)) { it / 2 }
                ) {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .padding(top = 24.dp, bottom = 40.dp)
                    ) {
                        Text(
                            text = rememberTranslatedText("Account Management"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
                            color = ProfileTextDark
                        )
                        
                        // Language settings button
                        EnhancedActionButton(
                            text = rememberTranslatedText("Language"),
                            icon = Icons.Outlined.Language,
                            color = ProfileGreen,
                            backgroundColor = ProfileGreenPale,
                            onClick = {
                                navController.navigate(Screen.LanguageSettings.route)
                            }
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Logout button with modern design
                        var showLogoutConfirmation by remember { mutableStateOf(false) }
                        
                        OutlinedButton(
                            onClick = { showLogoutConfirmation = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ProfileBlue),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = ProfileBlue
                            ),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ExitToApp,
                                contentDescription = rememberTranslatedText("Logout"),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = rememberTranslatedText("Logout"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        
                        if (showLogoutConfirmation) {
                            AlertDialog(
                                onDismissRequest = { showLogoutConfirmation = false },
                                icon = { 
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ExitToApp,
                                        contentDescription = rememberTranslatedText("Logout"),
                                        tint = ProfileBlue
                                    ) 
                                },
                                title = { 
                                    Text(
                                        rememberTranslatedText("Confirm Logout"),
                                        style = MaterialTheme.typography.headlineSmall,
                                        textAlign = TextAlign.Center
                                    ) 
                                },
                                text = { 
                                    Text(
                                        rememberTranslatedText("Are you sure you want to logout?"),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            showLogoutConfirmation = false
                                            coroutineScope.launch {
                                                authManager.signOut()
                                                navController.navigate(Screen.Login.route) {
                                                    // Clear the entire back stack
                                                    popUpTo(0) {
                                                        inclusive = true
                                                    }
                                                    // Setting this flag prevents going back
                                                    launchSingleTop = true
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ProfileBlue
                                        )
                                    ) {
                                        Text("Logout")
                                    }
                                },
                                dismissButton = {
                                    OutlinedButton(
                                        onClick = { showLogoutConfirmation = false }
                                    ) {
                                        Text(rememberTranslatedText("Cancel"))
                                    }
                                }
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Delete Account button with improved design
                        var showDeleteConfirmation by remember { mutableStateOf(false) }
                        var isDeleting by remember { mutableStateOf(false) }
                        
                        OutlinedButton(
                            onClick = { showDeleteConfirmation = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteForever,
                                contentDescription = rememberTranslatedText("Delete Account"),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = rememberTranslatedText("Delete Account"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        
                        if (showDeleteConfirmation) {
                            AlertDialog(
                                onDismissRequest = { showDeleteConfirmation = false },
                                icon = { 
                                    Icon(
                                        imageVector = Icons.Outlined.Warning,
                                        contentDescription = rememberTranslatedText("Warning"),
                                        tint = MaterialTheme.colorScheme.error
                                    ) 
                                },
                                title = { 
                                    Text(
                                        rememberTranslatedText("Delete Account"),
                                        style = MaterialTheme.typography.headlineSmall,
                                        textAlign = TextAlign.Center
                                    )
                                },
                                text = { 
                                    Text(
                                        rememberTranslatedText("Are you sure you want to delete your account?"),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            isDeleting = true
                                            showDeleteConfirmation = false
                                            
                                            coroutineScope.launch {
                                                val result = authManager.deleteUserAccount()
                                                result.fold(
                                                    onSuccess = {
                                                        Toast.makeText(
                                                            context,
                                                            "Account successfully deleted",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                        navController.navigate(Screen.Login.route) {
                                                            // Clear the entire back stack
                                                            popUpTo(0) {
                                                                inclusive = true
                                                            }
                                                            // Setting this flag prevents going back
                                                            launchSingleTop = true
                                                        }
                                                    },
                                                    onFailure = { error ->
                                                        isDeleting = false
                                                        Toast.makeText(
                                                            context,
                                                            "Failed to delete account: ${error.message}",
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                    }
                                                )
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error
                                        )
                                    ) {
                                        Text("Delete")
                                    }
                                },
                                dismissButton = {
                                    OutlinedButton(
                                        onClick = { showDeleteConfirmation = false }
                                    ) {
                                        Text(rememberTranslatedText("Cancel"))
                                    }
                                }
                            )
                        }
                        
                        if (isDeleting) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(16.dp),
                                    shadowElevation = 8.dp,
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(24.dp)
                                    ) {
                                        CircularProgressIndicator(color = ProfileBlue)
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = rememberTranslatedText("Deleting account"),
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun EnhancedActionButton(
    text: String,
    icon: ImageVector,
    color: Color,
    backgroundColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    
    val buttonBackgroundColor by animateColorAsState(
        targetValue = if (isPressed) 
            color.copy(alpha = 0.15f) 
        else 
            backgroundColor,
        label = "BackgroundColor"
    )
    
    val elevation by animateDpAsState(
        targetValue = if (isPressed) 1.dp else 4.dp,
        label = "Elevation"
    )
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onClick() }
                )
            },
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        colors = CardDefaults.cardColors(containerColor = buttonBackgroundColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = color.copy(alpha = 0.15f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
                color = ProfileTextDark
            )
            
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "Go to $text",
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// Updated profile item components
@Composable
fun ProfileItem(icon: ImageVector, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = ProfileGreen,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = ProfileTextDark
        )
    }
}

@Composable
fun ProfileListSection(title: String, items: List<String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = ProfileGreen,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        val displayItems = items.filter { it != "None" && it != "No Restrictions" }
        if (displayItems.isNotEmpty()) {
            displayItems.forEach { item ->
                Row(
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(ProfileGreen, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ProfileTextDark
                    )
                }
            }
        } else {
            Text(
                text = "None",
                style = MaterialTheme.typography.bodyMedium,
                color = ProfileTextLight,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
} 