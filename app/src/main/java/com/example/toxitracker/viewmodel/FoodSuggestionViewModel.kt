package com.example.toxitracker.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.toxitracker.models.FoodRecommendation
import com.example.toxitracker.models.FoodSuggestionResult
import com.example.toxitracker.models.HealthCondition
import com.example.toxitracker.models.UserHealthProfile
import com.example.toxitracker.repository.FoodSuggestionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FoodSuggestionViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = FoodSuggestionRepository(application.applicationContext)
    
    // UI state flows
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _reportUri = MutableStateFlow<Uri?>(null)
    val reportUri: StateFlow<Uri?> = _reportUri.asStateFlow()
    
    private val _analysisResult = MutableStateFlow<FoodSuggestionResult?>(null)
    val analysisResult: StateFlow<FoodSuggestionResult?> = _analysisResult.asStateFlow()
    
    private val _detectedConditions = MutableStateFlow<List<HealthCondition>>(emptyList())
    val detectedConditions: StateFlow<List<HealthCondition>> = _detectedConditions.asStateFlow()
    
    private val _recommendedFoods = MutableStateFlow<List<FoodRecommendation>>(emptyList())
    val recommendedFoods: StateFlow<List<FoodRecommendation>> = _recommendedFoods.asStateFlow()
    
    private val _foodsToAvoid = MutableStateFlow<List<FoodRecommendation>>(emptyList())
    val foodsToAvoid: StateFlow<List<FoodRecommendation>> = _foodsToAvoid.asStateFlow()
    
    private val _suggestionSummary = MutableStateFlow("")
    val suggestionSummary: StateFlow<String> = _suggestionSummary.asStateFlow()
    
    /**
     * Set the selected medical report URI
     */
    fun setReportUri(uri: Uri?) {
        _reportUri.value = uri
        resetAnalysisResults()
    }
    
    /**
     * Reset analysis results
     */
    private fun resetAnalysisResults() {
        _analysisResult.value = null
        _detectedConditions.value = emptyList()
        _recommendedFoods.value = emptyList()
        _foodsToAvoid.value = emptyList()
        _suggestionSummary.value = ""
        _errorMessage.value = null
    }
    
    /**
     * Analyze the medical report
     */
    fun analyzeReport(userHealthProfile: UserHealthProfile? = null) {
        val reportUri = _reportUri.value ?: return
        
        _isLoading.value = true
        _errorMessage.value = null
        
        viewModelScope.launch {
            try {
                val result = repository.analyzeMedicalReport(reportUri, userHealthProfile)
                
                _analysisResult.value = result
                _detectedConditions.value = result.detectedConditions
                _recommendedFoods.value = result.recommendedFoods
                _foodsToAvoid.value = result.foodsToAvoid
                _suggestionSummary.value = result.suggestionSummary
                
            } catch (e: Exception) {
                _errorMessage.value = "Error analyzing report: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Get mock user health profile for demonstration
     * In a real app, this would be retrieved from a repository or data store
     */
    fun getMockUserHealthProfile(): UserHealthProfile {
        return UserHealthProfile(
            age = 35,
            gender = "Male",
            healthConditions = listOf("Diabetes", "Hypertension"),
            allergies = listOf("Nuts", "Shellfish"),
            dietaryPreferences = listOf("Low-carb")
        )
    }
    
    /**
     * Save the food recommendations for future reference
     */
    fun saveRecommendations(): Boolean {
        val result = _analysisResult.value ?: return false
        
        viewModelScope.launch {
            try {
                repository.saveSuggestionResults(result)
            } catch (e: Exception) {
                _errorMessage.value = "Error saving recommendations: ${e.message}"
            }
        }
        
        return true
    }
} 