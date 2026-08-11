package com.example.toxitracker.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Factory for creating ProductSubmissionViewModel with application context
 */
class ProductSubmissionViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductSubmissionViewModel::class.java)) {
            return ProductSubmissionViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
} 