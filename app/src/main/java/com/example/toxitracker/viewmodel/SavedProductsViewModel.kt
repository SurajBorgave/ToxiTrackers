package com.example.toxitracker.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toxitracker.models.SavedProduct
import com.example.toxitracker.repositories.SavedProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class SavedProductsViewModel : ViewModel() {
    private val repository = SavedProductRepository()
    private val _savedProducts = MutableStateFlow<List<SavedProduct>>(emptyList())
    val savedProducts: StateFlow<List<SavedProduct>> = _savedProducts
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    
    /**
     * Load saved products for a user
     */
    fun loadSavedProducts(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            Log.d("SavedProductsViewModel", "Loading saved products for user: $userId")
            
            try {
                val result = repository.getUserSavedProducts(userId)
                result.fold(
                    onSuccess = { products ->
                        Log.d("SavedProductsViewModel", "Successfully loaded ${products.size} saved products")
                        if (products.isEmpty()) {
                            Log.d("SavedProductsViewModel", "No saved products found for user")
                        } else {
                            products.forEachIndexed { index, product -> 
                                Log.d("SavedProductsViewModel", "Product $index: ${product.productName}, ID: ${product.id}")
                            }
                        }
                        _savedProducts.value = products
                        _isLoading.value = false
                    },
                    onFailure = { e ->
                        Log.e("SavedProductsViewModel", "Failed to load saved products: ${e.message}", e)
                        _error.value = "Failed to load saved products: ${e.message}"
                        _isLoading.value = false
                    }
                )
            } catch (e: Exception) {
                Log.e("SavedProductsViewModel", "Error loading saved products", e)
                _error.value = "An unexpected error occurred: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Remove a saved product
     */
    fun removeSavedProduct(userId: String, productId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            
            try {
                val result = repository.removeSavedProduct(userId, productId)
                result.fold(
                    onSuccess = {
                        // Remove the item from the list without reloading
                        _savedProducts.value = _savedProducts.value.filter { it.id != productId }
                        _isLoading.value = false
                    },
                    onFailure = { e ->
                        _error.value = "Failed to remove product: ${e.message}"
                        _isLoading.value = false
                    }
                )
            } catch (e: Exception) {
                Log.e("SavedProductsViewModel", "Error removing saved product", e)
                _error.value = "An unexpected error occurred: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Clear all saved products for a user
     */
    fun clearAllSavedProducts(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            
            try {
                val result = repository.clearAllSavedProducts(userId)
                result.fold(
                    onSuccess = {
                        _savedProducts.value = emptyList()
                        _isLoading.value = false
                    },
                    onFailure = { e ->
                        _error.value = "Failed to clear saved products: ${e.message}"
                        _isLoading.value = false
                    }
                )
            } catch (e: Exception) {
                Log.e("SavedProductsViewModel", "Error clearing saved products", e)
                _error.value = "An unexpected error occurred: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Toggle favorite status for a saved product
     */
    fun toggleFavorite(userId: String, product: SavedProduct) {
        viewModelScope.launch {
            try {
                val newFavoriteStatus = !product.isFavorite
                val result = repository.toggleFavorite(userId, product.id, newFavoriteStatus)
                
                result.fold(
                    onSuccess = {
                        // Update the list without reloading
                        _savedProducts.value = _savedProducts.value.map { 
                            if (it.id == product.id) it.copy(isFavorite = newFavoriteStatus) else it 
                        }
                    },
                    onFailure = { e ->
                        Log.e("SavedProductsViewModel", "Error toggling favorite", e)
                    }
                )
            } catch (e: Exception) {
                Log.e("SavedProductsViewModel", "Error toggling favorite", e)
            }
        }
    }
    
    /**
     * Format time elapsed since a product was saved
     */
    fun formatTimeElapsed(date: Date): String {
        val now = Date()
        val diffInMillis = now.time - date.time
        
        return when {
            diffInMillis < TimeUnit.MINUTES.toMillis(1) -> "Just now"
            diffInMillis < TimeUnit.HOURS.toMillis(1) -> {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(diffInMillis)
                "$minutes ${if (minutes == 1L) "minute" else "minutes"} ago"
            }
            diffInMillis < TimeUnit.DAYS.toMillis(1) -> {
                val hours = TimeUnit.MILLISECONDS.toHours(diffInMillis)
                "$hours ${if (hours == 1L) "hour" else "hours"} ago"
            }
            diffInMillis < TimeUnit.DAYS.toMillis(7) -> {
                val days = TimeUnit.MILLISECONDS.toDays(diffInMillis)
                "$days ${if (days == 1L) "day" else "days"} ago"
            }
            else -> {
                val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                formatter.format(date)
            }
        }
    }
} 