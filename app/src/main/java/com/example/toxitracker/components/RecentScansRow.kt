package com.example.toxitracker.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.CachePolicy
import com.example.toxitracker.R
import com.example.toxitracker.models.ScanHistory
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.navigation.Screen.Companion.createRoute
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.util.ImageDisplayUtil
import com.example.toxitracker.viewmodel.RecentScansViewModel
import org.json.JSONObject
import android.util.Log

@Composable
fun RecentScansRow(
    scans: List<ScanHistory>,
    formatTimeElapsed: (java.util.Date) -> String,
    onViewAllClick: () -> Unit,
    onScanClick: (ScanHistory) -> Unit,
    isLoading: Boolean,
    error: String? = null
) {
    // For first-time users, don't show anything, even when loading
    // Only show content if we have scans or an error to display
    if ((isLoading && scans.isEmpty()) || (scans.isEmpty() && error == null)) {
        return
    }
    
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // Title with "View All" button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.recent_scans),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            // Only show "View All" if we have scans
            if (scans.isNotEmpty()) {
                Text(
                    text = stringResource(id = R.string.view_all),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrimaryGreen,
                    modifier = Modifier.clickable { onViewAllClick() }
                )
            }
        }
        
        if (isLoading && scans.isNotEmpty()) {
            // Only show loading if we already have some scans
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (error != null) {
            // Error state
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_error),
                        contentDescription = "Error",
                        tint = Color.Red,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(id = R.string.error_loading_scans),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                }
            }
        } else if (scans.isNotEmpty()) {
            // Horizontal scrollable row of scan cards - only shown when there are actually scans
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
                    .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            ) {
                scans.forEach { scan ->
                    ScanHistoryCard(
                        scan = scan,
                        formatTimeElapsed = formatTimeElapsed,
                        onClick = { onScanClick(scan) },
                        modifier = Modifier
                            .width(160.dp)
                            .padding(end = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ScanHistoryCard(
    scan: ScanHistory,
    formatTimeElapsed: (java.util.Date) -> String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Debug log the scan object to diagnose image issues
    Log.d("RecentScansRow", "Processing scan: id=${scan.id}, barcode=${scan.barcode}, " +
          "imageUrl=${scan.imageUrl}, hasAnalysisJson=${!scan.analysisJson.isNullOrEmpty()}")
    
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column {
            // Product Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                // Try to get image URL from different sources
                var imageUrl: String? = null
                
                // First try direct imageUrl
                if (!scan.imageUrl.isNullOrEmpty()) {
                    imageUrl = scan.imageUrl
                    Log.d("RecentScansRow", "Using direct imageUrl: $imageUrl")
                } 
                // Then try to parse from analysisJson
                else if (!scan.analysisJson.isNullOrEmpty()) {
                    try {
                        val jsonObject = JSONObject(scan.analysisJson)
                        
                        imageUrl = when {
                            // Direct imageUrl in json
                            jsonObject.has("imageUrl") -> 
                                jsonObject.getString("imageUrl")
                            
                            // Try product.imageUrl
                            jsonObject.has("product") && jsonObject.getJSONObject("product").has("imageUrl") -> 
                                jsonObject.getJSONObject("product").getString("imageUrl")
                            
                            // Try images.product field
                            jsonObject.has("images") && jsonObject.getJSONObject("images").has("product") ->
                                jsonObject.getJSONObject("images").getString("product")
                            
                            // Try parsedImages.product field
                            jsonObject.has("parsedImages") && jsonObject.getJSONObject("parsedImages").has("product") ->
                                jsonObject.getJSONObject("parsedImages").getString("product")
                            
                            else -> null
                        }
                        
                        if (imageUrl != null) {
                            Log.d("RecentScansRow", "Extracted imageUrl from JSON: $imageUrl")
                        }
                    } catch (e: Exception) {
                        Log.e("RecentScansRow", "Error parsing JSON: ${e.message}", e)
                    }
                }
                
                Log.d("RecentScansRow", "Final imageUrl for scan ${scan.id}: $imageUrl")
                
                if (!imageUrl.isNullOrEmpty()) {
                    // Verify URL format
                    if (!imageUrl.startsWith("http")) {
                        Log.e("RecentScansRow", "Invalid URL format: $imageUrl")
                        // Try to fix the URL if possible
                        if (imageUrl.startsWith("www.")) {
                            imageUrl = "https://$imageUrl"
                            Log.d("RecentScansRow", "Fixed URL to: $imageUrl")
                        }
                    }
                    
                    // Log the attempt to load the image
                    Log.d("RecentScansRow", "Attempting to load image from: $imageUrl")
                    
                    // Use ImageDisplayUtil.ProductImage directly
                    ImageDisplayUtil.ProductImage(
                        imageUrl = imageUrl,
                        contentDescription = scan.productName,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // No image URL available, show placeholder with product initial
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = scan.productName.firstOrNull()?.toString() ?: "?",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                
                // Score bubble
                if (scan.overallScore > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(28.dp)
                            .background(
                                getScoreColor(scan.overallScore),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = scan.overallScore.toString(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
            
            // Product Details
            Column(
                modifier = Modifier.padding(8.dp)
            ) {
                Text(
                    text = scan.productName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = formatTimeElapsed(scan.scanDate),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
private fun getScoreColor(score: Int): Color {
    return when {
        score >= 75 -> PrimaryGreen
        score >= 50 -> Color(0xFFFFB74D) // Orange
        else -> Color(0xFFEF5350) // Red
    }
} 