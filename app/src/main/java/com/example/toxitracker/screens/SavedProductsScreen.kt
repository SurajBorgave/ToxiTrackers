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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.toxitracker.models.SavedProduct
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.navigation.Screen.Companion.createRoute
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.utils.FirebaseAuthManager
import com.example.toxitracker.viewmodel.SavedProductsViewModel
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.toxitracker.R
import kotlinx.coroutines.launch
import java.util.Date
import com.example.toxitracker.utils.rememberTranslatedText
import androidx.compose.foundation.BorderStroke

// Modern UI color scheme
private val SavedBlue = Color(0xFF64B5F6)
private val SavedBluePale = Color(0xFFE3F2FD)
private val SavedGreen = Color(0xFF81C784)
private val SavedGreenPale = Color(0xFFE8F5E9)
private val SavedPink = Color(0xFFF48FB1)
private val SavedPinkPale = Color(0xFFFCE4EC)
private val SavedYellow = Color(0xFFFFD54F)
private val SavedYellowPale = Color(0xFFFFFDE7)
private val SavedRed = Color(0xFFE57373)
private val SavedRedPale = Color(0xFFFFEBEE)
private val SavedTextDark = Color(0xFF37474F)
private val SavedTextMedium = Color(0xFF546E7A)
private val SavedTextLight = Color(0xFF78909C)
private val SavedDivider = Color(0xFFE0E0E0)
private val SavedBackground = Color(0xFFF5F7FA)
private val SavedCardBg = Color.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedProductsScreen(
    navController: NavHostController
) {
    val context = LocalContext.current
    val authManager = remember { FirebaseAuthManager(context) }
    val viewModel: SavedProductsViewModel = viewModel()
    val coroutineScope = rememberCoroutineScope()
    
    val savedProducts by viewModel.savedProducts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    var showClearDialog by remember { mutableStateOf(false) }
    var selectedProductId by remember { mutableStateOf<String?>(null) }
    var navigatingToDetails by remember { mutableStateOf(false) }
    
    // Load user's saved products
    LaunchedEffect(Unit) {
        val currentUser = authManager.getCurrentUser()
        if (currentUser != null) {
            viewModel.loadSavedProducts(currentUser.uid)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        rememberTranslatedText(stringResource(id = R.string.saved_products)),
                        color = SavedTextDark,
                        fontWeight = FontWeight.SemiBold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = stringResource(id = R.string.back),
                            tint = SavedBlue
                        )
                    }
                },
                actions = {
                    if (savedProducts.isNotEmpty()) {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(
                                Icons.Filled.Delete, 
                                contentDescription = rememberTranslatedText("Clear All"),
                                tint = SavedRed
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SavedCardBg,
                    titleContentColor = SavedTextDark
                )
            )
        },
        containerColor = SavedBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(SavedBackground)
        ) {
            when {
                isLoading || navigatingToDetails -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = SavedGreen,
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
                            .background(SavedCardBg)
                            .padding(24.dp)
                            .shadow(4.dp, RoundedCornerShape(16.dp)),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = SavedRed,
                            modifier = Modifier.size(48.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = rememberTranslatedText(error ?: stringResource(id = R.string.unknown_error)),
                            modifier = Modifier.padding(bottom = 16.dp),
                            color = SavedTextDark,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium
                        )
                        
                        Button(
                            onClick = {
                                val currentUser = authManager.getCurrentUser()
                                if (currentUser != null) {
                                    viewModel.loadSavedProducts(currentUser.uid)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SavedBlue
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
                savedProducts.isEmpty() -> {
                    EmptySavedProductsMessage(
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
                        items(savedProducts, key = { it.id }) { product ->
                            SavedProductItem(
                                product = product,
                                formatTimeElapsed = { viewModel.formatTimeElapsed(it) },
                                onProductClick = { productId ->
                                    selectedProductId = productId
                                    navigatingToDetails = true
                                    
                                    // Handle navigation based on source type
                                    if (product.sourceType == "comparison" && !product.comparedWithBarcode.isNullOrEmpty()) {
                                        // For comparison products, navigate to the comparison results
                                        navController.navigate(
                                            Screen.ProductCompareResults.createRoute(
                                                barcode1 = product.barcode,
                                                barcode2 = product.comparedWithBarcode
                                            )
                                        )
                                    } else {
                                        // For analysis products, navigate to product analysis
                                        navController.navigate(
                                            Screen.ProductAnalysis.createRoute(barcode = product.barcode)
                                        )
                                    }
                                    navigatingToDetails = false
                                },
                                onFavoriteToggle = { productToToggle ->
                                    val currentUser = authManager.getCurrentUser()
                                    if (currentUser != null) {
                                        viewModel.toggleFavorite(currentUser.uid, productToToggle)
                                        coroutineScope.launch {
                                            Toast.makeText(
                                                context,
                                                if (productToToggle.isFavorite) "Removed from favorites" else "Added to favorites",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                },
                                onRemove = { productId ->
                                    val currentUser = authManager.getCurrentUser()
                                    if (currentUser != null) {
                                        viewModel.removeSavedProduct(currentUser.uid, productId)
                                        coroutineScope.launch {
                                            Toast.makeText(
                                                context,
                                                "Product removed from saved items",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
            
            // Show confirmation dialog for clearing all saved products
            if (showClearDialog) {
                AlertDialog(
                    onDismissRequest = { showClearDialog = false },
                    title = { 
                        Text(
                            rememberTranslatedText("Clear Saved Products"),
                            fontWeight = FontWeight.Bold,
                            color = SavedTextDark
                        ) 
                    },
                    text = { 
                        Text(
                            rememberTranslatedText("Are you sure you want to remove all saved products? This action cannot be undone."),
                            color = SavedTextMedium
                        ) 
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val currentUser = authManager.getCurrentUser()
                                if (currentUser != null) {
                                    viewModel.clearAllSavedProducts(currentUser.uid)
                                    coroutineScope.launch {
                                        Toast.makeText(
                                            context,
                                            "All saved products cleared",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                                showClearDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SavedRed),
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
                            border = BorderStroke(1.dp, SavedDivider)
                        ) {
                            Text(
                                stringResource(id = R.string.cancel),
                                color = SavedTextMedium
                            )
                        }
                    },
                    containerColor = SavedCardBg,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }
    }
}

@Composable
fun SavedProductItem(
    product: SavedProduct,
    formatTimeElapsed: (Date) -> String,
    onProductClick: (String) -> Unit,
    onFavoriteToggle: (SavedProduct) -> Unit,
    onRemove: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    // Determine color based on product source type
    val cardAccentColor = when (product.sourceType) {
        "analysis" -> SavedGreen
        "comparison" -> SavedBlue
        else -> SavedYellow
    }
    
    val cardAccentPaleColor = when (product.sourceType) {
        "analysis" -> SavedGreenPale
        "comparison" -> SavedBluePale
        else -> SavedYellowPale
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProductClick(product.id) }
            .animateContentSize(animationSpec = tween(durationMillis = 300))
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = SavedCardBg
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header with product info and actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Product image with improved styling
                if (!product.imageUrl.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .shadow(4.dp, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(product.imageUrl)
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
                                    colors = listOf(cardAccentPaleColor, SavedCardBg)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = cardAccentColor,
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
                        text = product.productName.ifEmpty { 
                            rememberTranslatedText(stringResource(id = R.string.unknown_product)) 
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = SavedTextDark
                    )
                    
                    if (product.brand.isNotEmpty()) {
                        Text(
                            text = product.brand,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SavedTextMedium,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    // Source type badge and time info with improved styling
                    Column(
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        // Time info
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(cardAccentPaleColor.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(cardAccentColor, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            
                            Text(
                                text = rememberTranslatedText("${formatTimeElapsed(product.savedAt)}"),
                                style = MaterialTheme.typography.bodySmall,
                                color = cardAccentColor,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        // Type info on new line
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(cardAccentPaleColor.copy(alpha = 0.3f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(cardAccentColor, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            
                            Text(
                                text = when(product.sourceType) {
                                    "analysis" -> rememberTranslatedText("Analysis")
                                    "comparison" -> rememberTranslatedText("Comparison")
                                    else -> rememberTranslatedText("Saved")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = cardAccentColor,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                // Action buttons row at the end
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Favorite button with improved styling
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (product.isFavorite) SavedPinkPale 
                                else SavedBackground
                            )
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = { onFavoriteToggle(product) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (product.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = rememberTranslatedText(if (product.isFavorite) "Remove from favorites" else "Add to favorites"),
                                tint = if (product.isFavorite) SavedPink else SavedTextMedium,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    
                    // Expand/collapse button with enhanced styling
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (expanded) cardAccentPaleColor else SavedBackground)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = { expanded = !expanded },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (expanded) rememberTranslatedText("Show less") else rememberTranslatedText("Show more"),
                                tint = cardAccentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
            
            // Expanded content
            if (expanded) {
                Divider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    color = SavedDivider,
                    thickness = 1.dp
                )
                
                // Info cards with themed colors
                
                // Barcode with enhanced styling
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SavedYellowPale.copy(alpha = 0.5f))
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = rememberTranslatedText("${stringResource(id = R.string.barcode)}:"),
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SavedTextDark
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = product.barcode,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SavedTextMedium
                        )
                    }
                }
                
                // Category if available
                if (!product.category.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SavedGreenPale.copy(alpha = 0.5f))
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rememberTranslatedText("Category:"),
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SavedTextDark
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = product.category ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SavedTextMedium
                            )
                        }
                    }
                }
                
                // Comparison product info (if applicable)
                if (product.sourceType == "comparison" && !product.comparedWithBarcode.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SavedBluePale.copy(alpha = 0.5f))
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rememberTranslatedText("Compared with:"),
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SavedTextDark
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = product.comparedWithBarcode ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SavedTextMedium
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Action buttons with modern styling
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // View details button
                    Button(
                        onClick = { onProductClick(product.id) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = cardAccentColor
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
                            rememberTranslatedText("View Details"),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    // Remove button with improved styling
                    Button(
                        onClick = { onRemove(product.id) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SavedRed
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
                            rememberTranslatedText("Remove"),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptySavedProductsMessage(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(24.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SavedCardBg)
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
                        colors = listOf(SavedYellowPale, SavedBluePale)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = SavedBlue
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = rememberTranslatedText(stringResource(id = R.string.no_saved_products)),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            color = SavedTextDark
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = rememberTranslatedText("Save products to view them here"),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = SavedTextMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
} 