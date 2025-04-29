package com.example.toxitracker.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.toxitracker.api.Article
import com.example.toxitracker.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

sealed class NewsUiState {
    data object Loading : NewsUiState()
    data class Success(val articles: List<Article>) : NewsUiState()
    data class Error(val message: String) : NewsUiState()
}

class NewsViewModel(private val newsRepository: NewsRepository) : ViewModel() {
    
    // UI state for food safety news
    private val _foodSafetyNewsState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val foodSafetyNewsState: StateFlow<NewsUiState> = _foodSafetyNewsState.asStateFlow()
    
    // UI state for trending topics
    private val _trendingTopicsState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val trendingTopicsState: StateFlow<NewsUiState> = _trendingTopicsState.asStateFlow()
    
    // UI state for product-specific news
    private val _productNewsState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val productNewsState: StateFlow<NewsUiState> = _productNewsState.asStateFlow()
    
    // Initialize by loading news
    init {
        loadFoodSafetyNews()
        loadTrendingTopics()
    }
    
    // Load food safety news
    fun loadFoodSafetyNews() {
        viewModelScope.launch {
            _foodSafetyNewsState.value = NewsUiState.Loading
            newsRepository.getFoodSafetyNews()
                .catch { e ->
                    _foodSafetyNewsState.value = NewsUiState.Error(e.message ?: "Unknown error")
                }
                .collectLatest { result ->
                    result.fold(
                        onSuccess = { articles ->
                            _foodSafetyNewsState.value = NewsUiState.Success(articles)
                        },
                        onFailure = { e ->
                            _foodSafetyNewsState.value = NewsUiState.Error(e.message ?: "Unknown error")
                        }
                    )
                }
        }
    }
    
    // Load trending topics
    fun loadTrendingTopics() {
        viewModelScope.launch {
            _trendingTopicsState.value = NewsUiState.Loading
            newsRepository.getTrendingFoodTopics()
                .catch { e ->
                    _trendingTopicsState.value = NewsUiState.Error(e.message ?: "Unknown error")
                }
                .collectLatest { result ->
                    result.fold(
                        onSuccess = { articles ->
                            _trendingTopicsState.value = NewsUiState.Success(articles)
                        },
                        onFailure = { e ->
                            _trendingTopicsState.value = NewsUiState.Error(e.message ?: "Unknown error")
                        }
                    )
                }
        }
    }
    
    // Load news for specific ingredient or product
    fun loadNewsForIngredient(ingredient: String) {
        viewModelScope.launch {
            _productNewsState.value = NewsUiState.Loading
            newsRepository.getNewsForIngredient(ingredient)
                .catch { e ->
                    _productNewsState.value = NewsUiState.Error(e.message ?: "Unknown error")
                }
                .collectLatest { result ->
                    result.fold(
                        onSuccess = { articles ->
                            _productNewsState.value = NewsUiState.Success(articles)
                        },
                        onFailure = { e ->
                            _productNewsState.value = NewsUiState.Error(e.message ?: "Unknown error")
                        }
                    )
                }
        }
    }
    
    // Format the published date to a readable format
    fun formatPublishedDate(dateString: String): String {
        return try {
            // Parse ISO 8601 date string
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            parser.timeZone = TimeZone.getTimeZone("UTC")
            val date = parser.parse(dateString) ?: return dateString
            
            // Format to readable date
            val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
            formatter.format(date)
        } catch (e: Exception) {
            dateString
        }
    }
    
    // Factory for creating the ViewModel with dependencies
    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(NewsViewModel::class.java)) {
                val repository = NewsRepository(context)
                return NewsViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
} 