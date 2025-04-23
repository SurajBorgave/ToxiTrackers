package com.example.toxitracker.screens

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.toxitracker.R
import com.example.toxitracker.ui.theme.PrimaryGreen
import androidx.compose.ui.graphics.ColorFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController) {
    val scrollState = rememberScrollState()
    var selectedTab by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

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
                                painter = painterResource(id = R.drawable.ic_home),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                colorFilter = if (selectedTab == 0)
                                    ColorFilter.tint(PrimaryGreen)
                                else
                                    ColorFilter.tint(Color.Gray)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(id = R.string.home),
                                color = if (selectedTab == 0) PrimaryGreen else Color.Gray
                            )
                        },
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
                                painter = painterResource(id = R.drawable.ic_scan),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                colorFilter = if (selectedTab == 1)
                                    ColorFilter.tint(PrimaryGreen)
                                else
                                    ColorFilter.tint(Color.Gray)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(id = R.string.scan),
                                color = if (selectedTab == 1) PrimaryGreen else Color.Gray
                            )
                        },
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryGreen,
                            selectedTextColor = PrimaryGreen,
                            indicatorColor = Color.Transparent
                        )
                    )

                    NavigationBarItem(
                        icon = {
                            Image(
                                painter = painterResource(id = R.drawable.ic_search),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                colorFilter = if (selectedTab == 2)
                                    ColorFilter.tint(PrimaryGreen)
                                else
                                    ColorFilter.tint(Color.Gray)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(id = R.string.search),
                                color = if (selectedTab == 2) PrimaryGreen else Color.Gray
                            )
                        },
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryGreen,
                            selectedTextColor = PrimaryGreen,
                            indicatorColor = Color.Transparent
                        )
                    )

                    NavigationBarItem(
                        icon = {
                            Image(
                                painter = painterResource(id = R.drawable.ic_profile),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                colorFilter = if (selectedTab == 3)
                                    ColorFilter.tint(PrimaryGreen)
                                else
                                    ColorFilter.tint(Color.Gray)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(id = R.string.profile),
                                color = if (selectedTab == 3) PrimaryGreen else Color.Gray
                            )
                        },
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryGreen,
                            selectedTextColor = PrimaryGreen,
                            indicatorColor = Color.Transparent
                        )
                    )

                    NavigationBarItem(
                        icon = {
                            Image(
                                painter = painterResource(id = R.drawable.ic_menu),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                colorFilter = if (selectedTab == 4)
                                    ColorFilter.tint(PrimaryGreen)
                                else
                                    ColorFilter.tint(Color.Gray)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(id = R.string.menu),
                                color = if (selectedTab == 4) PrimaryGreen else Color.Gray
                            )
                        },
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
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
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
            ) {
                // Logo and App Name
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_leaf),
                        contentDescription = "App Logo",
                        modifier = Modifier.size(28.dp),
                        colorFilter = ColorFilter.tint(PrimaryGreen)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.app_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Icons section (search and profile)
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Search icon
                    IconButton(
                        onClick = { /* Open search */ },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_search),
                            contentDescription = "Search",
                            modifier = Modifier.size(24.dp),
                            colorFilter = ColorFilter.tint(Color.Gray)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Profile Image
                    Surface(
                        shape = CircleShape,
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { /* Open profile */ },
                        color = Color(0xFFEEEEEE)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_profile),
                            contentDescription = "Profile",
                            modifier = Modifier
                                .padding(8.dp)
                                .fillMaxSize(),
                            colorFilter = ColorFilter.tint(Color.Gray)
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
                            .size(140.dp)
                            .clickable { /* Handle scan click */ },
                        color = PrimaryGreen,
                        shape = CircleShape,
                        shadowElevation = 4.dp
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            // Pulse animation around the button
                            Box(
                                modifier = Modifier
                                    .size(120.dp)
                                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
                            )
                            
                            // Scanner frame image
                            Image(
                                painter = painterResource(id = R.drawable.ic_scanner_frame),
                                contentDescription = "Scan",
                                modifier = Modifier
                                    .size(60.dp)
                                    .padding(4.dp),
                                colorFilter = ColorFilter.tint(Color.White)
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
                
                // Recent Scans Section
                Text(
                    text = stringResource(id = R.string.recent_scans),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                // Recent Scans Cards (horizontal scrollable)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // First Recent Scan
                    Card(
                        modifier = Modifier
                            .width(180.dp)
                            .clickable { /* Handle click */ },
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column {
                            // Product Image
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                    .background(Color(0xFFF5F5F5)) // Light gray background
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.sample_burger),
                                    contentDescription = "Product",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                            
                            // Product Details
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = "Burger King Whopper",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.scanned_time_ago, "2h"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                    
                                    // Health Score
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(PrimaryGreen, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "65",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    // Second Recent Scan
                    Card(
                        modifier = Modifier
                            .width(180.dp)
                            .clickable { /* Handle click */ },
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column {
                            // Product Image
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                    .background(Color(0xFFF5F5F5)) // Light gray background
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.sample_granola),
                                    contentDescription = "Product",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                            
                            // Product Details
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = "Nature Valley Granola",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.scanned_time_ago, "5h"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                    
                                    // Health Score
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(PrimaryGreen, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "85",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                // Feature Cards Grid
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Recipe Finder Card
                    FeatureCard(
                        icon = R.drawable.basket            ,
                        title = stringResource(id = R.string.food_suggestion),
                        onClick = { /* Handle click */ },
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Health Profile Card
                    FeatureCard(
                        icon = R.drawable.ic_health_profile,
                        title = stringResource(id = R.string.health_profile),
                        onClick = { /* Handle click */ },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Saved Items Card
                    FeatureCard(
                        icon = R.drawable.ic_saved,
                        title = stringResource(id = R.string.saved_items),
                        onClick = { /* Handle click */ },
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Chat Assistant Card
                    FeatureCard(
                        icon = R.drawable.ic_chat,
                        title = stringResource(id = R.string.chat_assistant),
                        onClick = { /* Handle click */ },
                        modifier = Modifier.weight(1f)
                    )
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
    Card(
        modifier = modifier
            .height(100.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Using Image instead of Icon for better PNG handling
            Image(
                painter = painterResource(id = icon),
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                colorFilter = ColorFilter.tint(PrimaryGreen)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                color = Color.DarkGray,
                fontWeight = FontWeight.Medium
            )
        }
    }
} 