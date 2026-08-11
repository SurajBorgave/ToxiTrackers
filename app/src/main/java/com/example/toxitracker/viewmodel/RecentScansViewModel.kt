package com.example.toxitracker.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toxitracker.models.ScanHistory
import com.example.toxitracker.repositories.ScanHistoryRepository
import com.example.toxitracker.utils.FirebaseAuthManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class RecentScansViewModel : ViewModel() {
    private val TAG = "RecentScansViewModel"
    private val scanHistoryRepository = ScanHistoryRepository()
    
    // UI state - initialize loading to false to avoid showing loader for new users
    val isLoading = mutableStateOf(false)
    val recentScans = mutableStateOf<List<ScanHistory>>(emptyList())
    val error = mutableStateOf<String?>(null)
    
    fun loadRecentScans(userId: String) {
        viewModelScope.launch {
            // Only set loading to true if we're actually fetching data
            isLoading.value = true
            error.value = null
            
            Log.d(TAG, "Loading recent scans for user: $userId")
            
            try {
                val result = scanHistoryRepository.getUserHistory(userId)
                result.fold(
                    onSuccess = { scanList ->
                        // Process scans and log image URLs for debugging
                        val processedScans = scanList.take(5)
                        
                        // Log image URLs for debugging
                        processedScans.forEach { scan ->
                            Log.d(TAG, "Scan ID: ${scan.id}, Product: ${scan.productName}")
                            Log.d(TAG, "  Image URL: ${scan.imageUrl}")
                            Log.d(TAG, "  Has analysis JSON: ${!scan.analysisJson.isNullOrEmpty()}")
                            
                            // Try to extract image URL from analysisJson if direct imageUrl is missing
                            if (scan.imageUrl.isNullOrEmpty() && !scan.analysisJson.isNullOrEmpty()) {
                                try {
                                    val jsonObject = org.json.JSONObject(scan.analysisJson)
                                    
                                    val extractedUrl = when {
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
                                    
                                    Log.d(TAG, "  Extracted image URL from JSON: $extractedUrl")
                                } catch (e: Exception) {
                                    Log.e(TAG, "  Error parsing JSON for scan ${scan.id}: ${e.message}")
                                }
                            }
                        }
                        
                        recentScans.value = processedScans
                        Log.d(TAG, "Successfully loaded ${recentScans.value.size} recent scans")
                        isLoading.value = false
                    },
                    onFailure = { exception ->
                        Log.e(TAG, "Error loading recent scans: ${exception.message}", exception)
                        error.value = exception.message
                        isLoading.value = false
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Exception loading recent scans: ${e.message}", e)
                error.value = e.message
                isLoading.value = false
            }
        }
    }
    
    /**
     * Format time elapsed since scan in a human-readable format
     */
    fun formatTimeElapsed(scanDate: Date): String {
        val now = Date()
        val diffInMillis = now.time - scanDate.time
        
        return when {
            diffInMillis < TimeUnit.MINUTES.toMillis(1) -> "Just now"
            diffInMillis < TimeUnit.HOURS.toMillis(1) -> {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(diffInMillis)
                "${minutes}m ago"
            }
            diffInMillis < TimeUnit.DAYS.toMillis(1) -> {
                val hours = TimeUnit.MILLISECONDS.toHours(diffInMillis)
                "${hours}h ago"
            }
            diffInMillis < TimeUnit.DAYS.toMillis(7) -> {
                val days = TimeUnit.MILLISECONDS.toDays(diffInMillis)
                "${days}d ago"
            }
            else -> {
                val sdf = SimpleDateFormat("MMM dd", Locale.getDefault())
                sdf.format(scanDate)
            }
        }
    }
} 