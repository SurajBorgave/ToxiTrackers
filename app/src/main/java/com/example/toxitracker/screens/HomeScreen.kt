package com.example.toxitracker.screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import coil.compose.rememberAsyncImagePainter
import com.example.toxitracker.R
import com.example.toxitracker.components.RecentScansRow
import com.example.toxitracker.models.ScanHistory
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.navigation.Screen.Companion.createRoute
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.utils.FirebaseAuthManager
import com.example.toxitracker.viewmodel.RecentScansViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.example.toxitracker.ui.theme.LightPurple
import com.example.toxitracker.utils.rememberTranslatedText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController) {
    val scrollState = rememberScrollState()
    var selectedTab by remember { mutableStateOf(0) }
    val context = LocalContext.current
    val authManager = remember { FirebaseAuthManager(context) }
    val firestore = remember { FirebaseFirestore.getInstance() }
    
    // Get current user for scan history
    val currentUser = authManager.getCurrentUser()
    
    // Track user's profile photo URL
    var profilePhotoUrl by remember { mutableStateOf<String?>(null) }
    
    // Recent scans ViewModel
    val recentScansViewModel: RecentScansViewModel = viewModel()
    
    // Track if user has a health profile
    var hasHealthProfile by remember { mutableStateOf(false) }
    
    // Load recent scans for current user and check if health profile exists
    LaunchedEffect(currentUser?.uid) {
        currentUser?.uid?.let { userId ->
            // Only load scans if user is logged in
            if (userId.isNotEmpty()) {
                // Load recent scans
                recentScansViewModel.loadRecentScans(userId)
                
                // Check if health profile exists
                try {
                    val profileDoc = firestore.collection("users")
                        .document(userId)
                        .collection("healthProfile")
                        .document("profile")
                        .get()
                        .await()
                    
                    hasHealthProfile = profileDoc.exists()
                    
                    // Get user profile photo URL
                    try {
                        val userDoc = firestore.collection("users")
                            .document(userId)
                            .get()
                            .await()
                        
                        profilePhotoUrl = userDoc.getString("photoUrl") ?: currentUser.photoUrl?.toString()
                    } catch (e: Exception) {
                        Log.e("HomeScreen", "Error getting profile photo: ${e.message}")
                        profilePhotoUrl = currentUser.photoUrl?.toString()
                    }
                } catch (e: Exception) {
                    Log.e("HomeScreen", "Error checking health profile: ${e.message}")
                }
            }
        }
    }

    Scaffold(
        bottomBar = {
            BottomAppBar(
                containerColor = Color.White,
                contentColor = Color.Black
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    NavigationBarItem(
                        icon = { 
                            Image(
                                painter = painterResource(id = R.drawable.home),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = { Text(text = stringResource(id = R.string.home)) },
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryGreen,
                            selectedTextColor = PrimaryGreen,
                            indicatorColor = Color.Transparent
                        )
                    )

                    NavigationBarItem(
                        icon = { 
                            Image(
                                painter = painterResource(id = R.drawable.compare),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = { Text(text = stringResource(id = R.string.compare)) },
                        selected = selectedTab == 1,
                        onClick = { 
                            selectedTab = 1
                            navController.navigate(Screen.ProductCompare.route)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryGreen,
                            selectedTextColor = PrimaryGreen,
                            indicatorColor = Color.Transparent
                        )
                    )

                    NavigationBarItem(
                        icon = { 
                            Image(
                                painter = painterResource(id = R.drawable.scanning),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = { Text(text = stringResource(id = R.string.scan)) },
                        selected = selectedTab == 2,
                        onClick = { 
                            selectedTab = 2
                            navController.navigate(Screen.BarcodeScanner.route)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryGreen,
                            selectedTextColor = PrimaryGreen,
                            indicatorColor = Color.Transparent
                        )
                    )

                    NavigationBarItem(
                        icon = { 
                            Image(
                                painter = painterResource(id = R.drawable.robot),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = { Text(text = stringResource(id = R.string.bot)) },
                        selected = selectedTab == 3,
                        onClick = { 
                            selectedTab = 3
                            navController.navigate(com.example.toxitracker.navigation.Screen.GeminiChat.route)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryGreen,
                            selectedTextColor = PrimaryGreen,
                            indicatorColor = Color.Transparent
                        )
                    )

                    NavigationBarItem(
                        icon = { 
                            Image(
                                painter = painterResource(id = R.drawable.news),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = { Text(text = stringResource(id = R.string.news)) },
                        selected = selectedTab == 4,
                        onClick = { 
                            selectedTab = 4
                            navController.navigate(com.example.toxitracker.navigation.Screen.News.route)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryGreen,
                            selectedTextColor = PrimaryGreen,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
        ) {
            // Top Bar with Logo and Profile
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Logo and App Name
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "App Logo",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.app_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Profile Image
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                        .clickable { navController.navigate(com.example.toxitracker.navigation.Screen.Profile.route) }
                ) {
                    if (!profilePhotoUrl.isNullOrEmpty()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(profilePhotoUrl)
                                .transformations(CircleCropTransformation())
                                .crossfade(true)
                                .build(),
                            contentDescription = "Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = "Profile",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // Main content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // Scan Button (Circular)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier
                            .size(120.dp)
                            .clickable { 
                                // Navigate to the barcode scanner with the default product_details destination
                                navController.navigate(Screen.BarcodeScanner.route)
                            },
                        color = Color(0xFF7AD9F8),
                        shape = CircleShape
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.scan),
                                contentDescription = "Scan",
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                }

                // "Tap to scan" text
                Text(
                    text = stringResource(id = R.string.tap_to_scan),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    textAlign = TextAlign.Center
                )

                // Recent Scans Section - Use our new component
                RecentScansRow(
                    scans = recentScansViewModel.recentScans.value,
                    formatTimeElapsed = recentScansViewModel::formatTimeElapsed,
                    onViewAllClick = { navController.navigate(Screen.ScanHistory.route) },
                    onScanClick = { scan ->
                        if (scan.analysisJson.isNullOrEmpty()) {
                            // Navigate to product details if no analysis
                            navController.navigate(Screen.ProductDetails.createRoute(scan.barcode))
                        } else {
                            // Navigate to product analysis if analysis exists
                            navController.navigate(
                                Screen.ProductAnalysis.createRoute(
                                    barcode = scan.barcode,
                                    fromHistory = true,
                                    scanId = scan.id
                                )
                            )
                        }
                    },
                    isLoading = recentScansViewModel.isLoading.value,
                    error = recentScansViewModel.error.value
                )

                // Feature Cards Grid - use a more modern layout with consistent spacing
                Text(
                    text = stringResource(id = R.string.features),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 24.dp, bottom = 16.dp)
                )
                
                // Grid of feature cards with consistent spacing
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // First row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Health Profile Card
                        FeatureCard(
                            icon = R.drawable.ic_health_profile,
                            title = stringResource(id = R.string.health_profile),
                            onClick = {
                                if (hasHealthProfile) {
                                    navController.navigate(Screen.HealthProfileView.route)
                                } else {
                                    navController.navigate(Screen.HealthProfile.route)
                                }
                            },
                            modifier = Modifier.weight(1f, fill = true)
                        )
                        // Add Product Card
                        FeatureCard(
                            icon = R.drawable.ic_add_product,
                            title = stringResource(id = R.string.add_product_shortcut),
                            onClick = { 
                                navController.navigate(Screen.AddProduct.createRoute("manual"))
                            },
                            modifier = Modifier.weight(1f, fill = true)
                        )
                    }
                    
                    // Second row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Scan History Card
                        FeatureCard(
                            icon = R.drawable.ic_history,
                            title = stringResource(id = R.string.scan_history),
                            onClick = { navController.navigate(Screen.ScanHistory.route) },
                            modifier = Modifier.weight(1f, fill = true)
                        )
                        
                        // Saved Products Card
                        FeatureCard(
                            icon = R.drawable.bookmark,
                            title = stringResource(id = R.string.saved_products),
                            onClick = { navController.navigate(Screen.SavedProducts.route) },
                            modifier = Modifier.weight(1f, fill = true)
                        )
                    }
                    
                    // Third row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // News & Tips Card
                        FeatureCard(
                            icon = R.drawable.news,
                            title = stringResource(id = R.string.news_tips),
                            onClick = { navController.navigate(Screen.News.route) },
                            modifier = Modifier.weight(1f, fill = true)
                        )
                        // Food Suggestion Card
                        FeatureCard(
                            icon = R.drawable.basket,
                            title = stringResource(id = R.string.food_suggestion),
                            onClick = { navController.navigate(Screen.FoodSuggestion.route) },
                            modifier = Modifier.weight(1f, fill = true)
                        )
                    }
                    
                    // Fourth row - Family Analysis Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Family Analysis Card
                        FeatureCard(
                            icon = R.drawable.robot,
                            title = rememberTranslatedText("Family Analysis"),
                            onClick = { 
                                // Navigate to the family health profile list
                                navController.navigate(Screen.FamilyHealthProfileList.route)
                            },
                            modifier = Modifier.weight(1f, fill = true)
                        )
                        
                        // Empty spacer to balance the layout
                        Spacer(
                            modifier = Modifier.weight(1f, fill = true)
                        )
                    }
                    
                    // Add extra padding at the bottom
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun FeatureCard(
    icon: Int,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Use rememberTranslatedText to enable dynamic translation
    val translatedTitle = rememberTranslatedText(title)
    
    Card(
        modifier = modifier
            .height(100.dp)  // Slightly reduced height
            .fillMaxWidth()  // Ensure cards fill their allocated width
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = LightPurple ,
            contentColor = Color.Black
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = icon),
                    contentDescription = translatedTitle,
                    modifier = Modifier.size(48.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = translatedTitle,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}