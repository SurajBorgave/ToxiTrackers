package com.example.toxitracker.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.toxitracker.models.ScanHistory
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.navigation.Screen.Companion.createRoute
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.utils.FirebaseAuthManager
import com.example.toxitracker.viewmodel.MigrationStatus
import com.example.toxitracker.viewmodel.ScanHistoryViewModel
import org.json.JSONObject
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Sync
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.example.toxitracker.R
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.ui.res.stringResource
import com.example.toxitracker.utils.rememberTranslatedText

// Modern UI color scheme
private val ScanBlue = Color(0xFF64B5F6)
private val ScanBluePale = Color(0xFFE3F2FD)
private val ScanGreen = Color(0xFF81C784)
private val ScanGreenPale = Color(0xFFE8F5E9)
private val ScanPink = Color(0xFFF48FB1)
private val ScanPinkPale = Color(0xFFFCE4EC)
private val ScanYellow = Color(0xFFFFD54F)
private val ScanYellowPale = Color(0xFFFFFDE7)
private val ScanRed = Color(0xFFE57373)
private val ScanRedPale = Color(0xFFFFEBEE)
private val ScanTextDark = Color(0xFF37474F)
private val ScanTextMedium = Color(0xFF546E7A)
private val ScanTextLight = Color(0xFF78909C)
private val ScanDivider = Color(0xFFE0E0E0)
private val ScanBackground = Color(0xFFF5F7FA)
private val ScanCardBg = Color.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanHistoryScreen(
    navController: NavHostController
) {
    val context = LocalContext.current
    val authManager = remember { FirebaseAuthManager(context) }
    val viewModel: ScanHistoryViewModel = viewModel()
    val coroutineScope = rememberCoroutineScope()
    
    val historyItems by viewModel.historyItems.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val migrationStatus by viewModel.migrationStatus.collectAsState()
    
    var showClearDialog by remember { mutableStateOf(false) }
    var navigatingToDetails by remember { mutableStateOf(false) }
    var selectedItemId by remember { mutableStateOf<String?>(null) }
    var currentUserId by remember { mutableStateOf<String?>(null) }
    
    // Load user history
    LaunchedEffect(Unit) {
        val currentUser = authManager.getCurrentUser()
        if (currentUser != null) {
            currentUserId = currentUser.uid
            viewModel.loadUserHistory(currentUser.uid)
        }
    }
    
    // Show migration toast when completed
    LaunchedEffect(migrationStatus) {
        migrationStatus?.let { status ->
            when (status) {
                is MigrationStatus.COMPLETED -> {
                    Toast.makeText(
                        context, 
                        "Migrated ${status.count} history items to new structure",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                is MigrationStatus.FAILED -> {
                    Toast.makeText(
                        context, 
                        "Failed to migrate history: ${status.error}",
                        Toast.LENGTH_LONG
                    ).show()
                }
                else -> { /* No action needed */ }
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        rememberTranslatedText(stringResource(id = R.string.scan_history)),
                        color = ScanTextDark,
                        fontWeight = FontWeight.SemiBold 
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = stringResource(id = R.string.back),
                            tint = ScanBlue
                        )
                    }
                },
                actions = {
                    if (historyItems.isNotEmpty()) {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(
                                Icons.Filled.Delete, 
                                contentDescription = rememberTranslatedText("Clear History"),
                                tint = ScanRed
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ScanCardBg,
                    titleContentColor = ScanTextDark
                )
            )
        },
        containerColor = ScanBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ScanBackground)
        ) {
            when {
                migrationStatus is MigrationStatus.IN_PROGRESS -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(ScanCardBg)
                                .padding(24.dp)
                                .shadow(4.dp, RoundedCornerShape(16.dp))
                        ) {
                            CircularProgressIndicator(color = ScanGreen)
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text(
                                text = rememberTranslatedText("Migrating scan history to new structure..."),
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center,
                                color = ScanTextDark
                            )
                        }
                    }
                }
                isLoading || navigatingToDetails -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = ScanGreen,
                            modifier = Modifier.size(48.dp),
                            strokeWidth = 4.dp
                        )
                    }
                }
                error != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .clip(RoundedCornerShape(16.dp))
                            .background(ScanCardBg)
                            .padding(24.dp)
                            .shadow(4.dp, RoundedCornerShape(16.dp)),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = ScanRed,
                            modifier = Modifier.size(48.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = rememberTranslatedText(error ?: stringResource(id = R.string.unknown_error)),
                            modifier = Modifier.padding(bottom = 16.dp),
                            color = ScanTextDark,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium
                        )
                        
                        Button(
                            onClick = {
                                val currentUser = authManager.getCurrentUser()
                                if (currentUser != null) {
                                    viewModel.loadUserHistory(currentUser.uid)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ScanBlue
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = stringResource(id = R.string.retry),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                stringResource(id = R.string.retry),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                historyItems.isEmpty() -> {
                    EmptyHistoryMessage(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(historyItems, key = { it.id }) { scanItem ->
                            HistoryItemCard(
                                scanItem = scanItem,
                                viewModel = viewModel,
                                onClick = {
                                    selectedItemId = scanItem.id
                                    navigatingToDetails = true
                                    
                                    // Navigate to product details screen
                                    navController.navigate(Screen.ProductDetails.createRoute(scanItem.barcode))
                                    
                                    // Reset navigation state after a delay
                                    coroutineScope.launch {
                                        delay(1000)
                                        navigatingToDetails = false
                                        selectedItemId = null
                                    }
                                },
                                onDelete = { scanId ->
                                    viewModel.deleteScanItem(scanId)
                                },
                                onViewAnalysis = { analysisJson ->
                                    try {
                                        if (!analysisJson.isNullOrEmpty()) {
                                            // Navigate to analysis screen with barcode and history parameters
                                            navController.navigate(
                                                Screen.ProductAnalysis.createRoute(
                                                    barcode = scanItem.barcode,
                                                    fromHistory = true,
                                                    scanId = scanItem.id
                                                )
                                            )
                                        } else {
                                            Toast.makeText(context, "No analysis data available", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Error viewing analysis", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                isSelected = selectedItemId == scanItem.id
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Clear history confirmation dialog
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { 
                Text(
                    rememberTranslatedText("Clear Scan History"),
                    fontWeight = FontWeight.Bold,
                    color = ScanTextDark
                ) 
            },
            text = { 
                Text(
                    rememberTranslatedText("Are you sure you want to clear your scan history? This action cannot be undone."),
                    color = ScanTextMedium
                ) 
            },
            confirmButton = {
                Button(
                    onClick = {
                        currentUserId?.let { userId ->
                            viewModel.clearAllHistory(userId)
                            showClearDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ScanRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        rememberTranslatedText("Clear All"),
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showClearDialog = false },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ScanDivider)
                ) {
                    Text(
                        stringResource(id = R.string.cancel),
                        color = ScanTextMedium
                    )
                }
            },
            containerColor = ScanCardBg,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryItemCard(
    scanItem: ScanHistory,
    viewModel: ScanHistoryViewModel,
    onClick: () -> Unit,
    onDelete: (String) -> Unit,
    onViewAnalysis: (String?) -> Unit,
    isSelected: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = tween(durationMillis = 300)
            )
            .shadow(elevation = if (isSelected) 8.dp else 4.dp, shape = RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                ScanBluePale 
            else ScanCardBg
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header section with product info
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Product image with improved styling
                if (!scanItem.imageUrl.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .shadow(4.dp, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(scanItem.imageUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = rememberTranslatedText("Product image"),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                } else {
                    // Placeholder with gradient background
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .shadow(2.dp, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(ScanBluePale, ScanGreenPale)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = ScanBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Product info with improved typography
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = scanItem.productName.ifEmpty { rememberTranslatedText(stringResource(id = R.string.unknown_product)) },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = ScanTextDark
                    )
                    
                    if (scanItem.productBrand.isNotEmpty()) {
                        Text(
                            text = scanItem.productBrand,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ScanTextMedium,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    // Scan date with accent color and enhanced styling
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ScanBluePale.copy(alpha = 0.5f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(ScanBlue, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = rememberTranslatedText("Scanned: ${viewModel.formatTimeAgo(scanItem.scanDate)}"),
                            style = MaterialTheme.typography.bodySmall,
                            color = ScanBlue,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                // Expand/collapse button with enhanced styling
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (expanded) ScanBluePale else ScanBackground)
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = if (expanded) rememberTranslatedText("Collapse") else rememberTranslatedText("Expand"),
                            tint = ScanBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            
            // Expanded content
            if (expanded) {
                Divider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    color = ScanDivider,
                    thickness = 1.dp
                )
                
                // Barcode with enhanced styling
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ScanYellowPale.copy(alpha = 0.5f))
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = rememberTranslatedText("${stringResource(id = R.string.barcode)}:"),
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ScanTextDark
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = scanItem.barcode,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ScanTextMedium,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
                
                // Action buttons with modern styling and colors
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // View details button
                    Button(
                        onClick = onClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScanBlue
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            rememberTranslatedText("Details"),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    // View analysis button (if available)
                    if (!scanItem.analysisJson.isNullOrEmpty()) {
                        Button(
                            onClick = { onViewAnalysis(scanItem.analysisJson) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ScanGreen
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                rememberTranslatedText("Analysis"),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    
                    // Delete button
                    Button(
                        onClick = { onDelete(scanItem.id) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScanRed
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            rememberTranslatedText("Delete"),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyHistoryMessage(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .padding(24.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ScanCardBg)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Decorative icon with enhanced styling
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(ScanBluePale, ScanGreenPale)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = ScanBlue
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = rememberTranslatedText(stringResource(id = R.string.no_recent_scans)),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            color = ScanTextDark
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = rememberTranslatedText("Scan products to see your history here"),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = ScanTextMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
} 