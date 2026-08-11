package com.example.toxitracker.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.toxitracker.repository.ProductSubmissionRepository

/**
 * Factory for creating ViewModels with dependencies
 */
class ViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(ProductSubmissionViewModel::class.java) -> {
                ProductSubmissionViewModel(application) as T
            }
            modelClass.isAssignableFrom(ProductDetailsViewModel::class.java) -> {
                ProductDetailsViewModel(application) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

/**
 * ViewModel for displaying product details
 */
class ProductDetailsViewModel(application: Application) : androidx.lifecycle.AndroidViewModel(application) {
    
    private val repository = ProductSubmissionRepository(application.applicationContext)
    
    /**
     * Get product details including images
     * @param barcode Product barcode
     * @return Result with product data or error
     */
    suspend fun getProductDetails(barcode: String) = repository.getProductWithImages(barcode)
    
    /**
     * Get just the product images
     * @param barcode Product barcode
     * @return Result with ProductImages or error
     */
    suspend fun getProductImages(barcode: String) = repository.getProductImages(barcode)
} 