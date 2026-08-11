package com.example.toxitracker.viewmodel

import android.content.Context
import android.util.Log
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
import java.util.Locale
import java.util.TimeZone
import retrofit2.HttpException
import java.io.IOException

sealed class NewsUiState {
    data object Loading : NewsUiState()
    data class Success(val articles: List<Article>) : NewsUiState()
    data class Error(val message: String) : NewsUiState()
}

class NewsViewModel(private val newsRepository: NewsRepository) : ViewModel() {
    
    // UI state for food safety news
    private val _foodSafetyNewsState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val foodSafetyNewsState: StateFlow<NewsUiState> = _foodSafetyNewsState.asStateFlow()
    
    // UI state for health concerns (formerly trending topics)
    private val _healthConcernsState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val trendingTopicsState: StateFlow<NewsUiState> = _healthConcernsState.asStateFlow()
    
    // UI state for product-specific health news
    private val _productNewsState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val productNewsState: StateFlow<NewsUiState> = _productNewsState.asStateFlow()
    
    // Store all articles in a single source for easier retrieval
    private val _allArticles = mutableListOf<Article>()
    
    // Cache of articles for detail view - use non-null String keys only
    private val articlesCache = mutableMapOf<String, Article>()
    
    // Initialize by loading news
    init {
        loadFoodSafetyNews()
        loadHealthConcerns()
        // Debug log
        Log.d("NewsViewModel", "ViewModel initialized")
    }

    // Get article by ID from cache
    fun getArticleById(id: String?): Article? {
        if (id == null) {
            Log.e("NewsViewModel", "getArticleById called with null ID")
            return null
        }
        
        // Try to get from cache first
        val article = articlesCache[id]
        
        if (article != null) {
            Log.d("NewsViewModel", "Article found in cache - ID: $id, Title: ${article.title}")
            return article
        }
        
        // If not found in cache, search through all articles (in case cache was cleared)
        val foundInList = _allArticles.find { it.id == id }
        
        if (foundInList != null) {
            // Add to cache for future quick retrieval
            articlesCache[id] = foundInList
            Log.d("NewsViewModel", "Article found in list but not in cache - ID: $id, Title: ${foundInList.title}")
            return foundInList
        }
        
        Log.e("NewsViewModel", "Article not found with ID: $id, Cache size: ${articlesCache.size}, All articles size: ${_allArticles.size}")
        
        // If cache is empty but we have articles in states, try to rebuild cache
        if (articlesCache.isEmpty()) {
            Log.d("NewsViewModel", "Cache is empty, attempting to rebuild...")
            
            // Get articles from current states
            when (val state = _foodSafetyNewsState.value) {
                is NewsUiState.Success -> updateArticlesCache(state.articles)
                else -> {}
            }
            
            when (val state = _healthConcernsState.value) {
                is NewsUiState.Success -> updateArticlesCache(state.articles)
                else -> {}
            }
            
            when (val state = _productNewsState.value) {
                is NewsUiState.Success -> updateArticlesCache(state.articles)
                else -> {}
            }
            
            // Try again after rebuilding cache
            return articlesCache[id]
        }
        
        return null
    }
    
    // Update cache with new articles
    private fun updateArticlesCache(articles: List<Article>) {
        Log.d("NewsViewModel", "Updating articles cache with ${articles.size} articles")
        
        // Add to all articles list
        _allArticles.addAll(articles)
        
        // De-duplicate
        val uniqueArticles = _allArticles.distinctBy { it.id }
        _allArticles.clear()
        _allArticles.addAll(uniqueArticles)
        
        // Update cache
        articles.forEach { article ->
            article.id?.let { id ->
                if (id.isNotBlank()) {
                    articlesCache[id] = article
                    Log.d("NewsViewModel", "Cached article - ID: $id, Title: ${article.title}")
                }
            }
        }
        
        Log.d("NewsViewModel", "Cache now contains ${articlesCache.size} articles")
    }
    
    private fun handleError(e: Throwable): String {
        Log.e("NewsViewModel", "Error occurred", e)
        return when (e) {
            is HttpException -> {
                when (e.code()) {
                    401 -> "Invalid API key. Please check your configuration."
                    429 -> "Too many requests. Please try again later."
                    else -> "Network error: ${e.message()}"
                }
            }
            is IOException -> "Network error. Please check your internet connection."
            else -> e.message ?: "An unexpected error occurred"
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
            Log.e("NewsViewModel", "Error formatting date: $dateString", e)
            dateString
        }
    }
    
    private fun handleSuccess(articles: List<Article>, state: MutableStateFlow<NewsUiState>) {
        if (articles.isEmpty()) {
            state.value = NewsUiState.Error("No articles found")
        } else {
            updateArticlesCache(articles)
            state.value = NewsUiState.Success(articles)
        }
    }
    
    // Load food safety news
    fun loadFoodSafetyNews() {
        viewModelScope.launch {
            _foodSafetyNewsState.value = NewsUiState.Loading
            try {
                newsRepository.getFoodSafetyNews()
                    .catch { e ->
                        Log.e("NewsViewModel", "Error loading food safety news", e)
                        _foodSafetyNewsState.value = NewsUiState.Error(handleError(e))
                    }
                    .collectLatest { result ->
                        result.fold(
                            onSuccess = { articles ->
                                handleSuccess(articles, _foodSafetyNewsState)
                            },
                            onFailure = { e ->
                                Log.e("NewsViewModel", "Error in food safety news result", e)
                                _foodSafetyNewsState.value = NewsUiState.Error(handleError(e))
                            }
                        )
                    }
            } catch (e: Exception) {
                Log.e("NewsViewModel", "Unexpected error in loadFoodSafetyNews", e)
                _foodSafetyNewsState.value = NewsUiState.Error(handleError(e))
            }
        }
    }
    
    // Load health concerns (renamed from trending topics)
    fun loadHealthConcerns() {
        viewModelScope.launch {
            _healthConcernsState.value = NewsUiState.Loading
            try {
                newsRepository.getTrendingFoodTopics()
                    .catch { e ->
                        Log.e("NewsViewModel", "Error loading health concerns", e)
                        _healthConcernsState.value = NewsUiState.Error(handleError(e))
                    }
                    .collectLatest { result ->
                        result.fold(
                            onSuccess = { articles ->
                                handleSuccess(articles, _healthConcernsState)
                            },
                            onFailure = { e ->
                                Log.e("NewsViewModel", "Error in health concerns result", e)
                                _healthConcernsState.value = NewsUiState.Error(handleError(e))
                            }
                        )
                    }
            } catch (e: Exception) {
                Log.e("NewsViewModel", "Unexpected error in loadHealthConcerns", e)
                _healthConcernsState.value = NewsUiState.Error(handleError(e))
            }
        }
    }
    
    // Alias for loadHealthConcerns to maintain backward compatibility
    fun loadTrendingTopics() {
        loadHealthConcerns()
    }
    
    // Load news for specific ingredient or product
    fun loadNewsForIngredient(ingredient: String) {
        viewModelScope.launch {
            _productNewsState.value = NewsUiState.Loading
            try {
                newsRepository.getNewsForIngredient(ingredient)
                    .catch { e ->
                        Log.e("NewsViewModel", "Error loading news for ingredient: $ingredient", e)
                        _productNewsState.value = NewsUiState.Error(handleError(e))
                    }
                    .collectLatest { result ->
                        result.fold(
                            onSuccess = { articles ->
                                handleSuccess(articles, _productNewsState)
                            },
                            onFailure = { e ->
                                Log.e("NewsViewModel", "Error in ingredient news result", e)
                                _productNewsState.value = NewsUiState.Error(handleError(e))
                            }
                        )
                    }
            } catch (e: Exception) {
                Log.e("NewsViewModel", "Unexpected error in loadNewsForIngredient", e)
                _productNewsState.value = NewsUiState.Error(handleError(e))
            }
        }
    }
    
    // Explicitly store an article for navigation
    fun storeArticleForNavigation(article: Article) {
        // Make sure the article has a valid ID
        val id = article.id
        if (id.isNullOrEmpty()) {
            Log.e("NewsViewModel", "Attempting to store article with empty ID: ${article.title}")
            return
        }
        
        // Create a safe version of the article with defaults for any null fields
        val safeArticle = article.safeCopy(
            category = article.category ?: "General",
            date = article.date ?: article.publishedAt,
            author = article.author ?: "Unknown author",
            description = article.description ?: "",
            content = article.content ?: "",
            id = id // Ensure ID is passed through
        )
        
        // Store in both collections
        articlesCache[id] = safeArticle
        
        // Check if we already have this article to avoid duplicates
        val existingIndex = _allArticles.indexOfFirst { it.id == id }
        if (existingIndex >= 0) {
            _allArticles[existingIndex] = safeArticle
        } else {
            _allArticles.add(safeArticle)
        }
        
        Log.d("NewsViewModel", "Stored article for navigation - ID: $id, Title: ${safeArticle.title}")
    }
    
    // Get all cached articles
    fun getAllCachedArticles(): List<Article> {
        Log.d("NewsViewModel", "Getting all cached articles: ${_allArticles.size}")
        return _allArticles.toList()
    }
    
    // Clear article cache for troubleshooting
    fun clearCache() {
        Log.d("NewsViewModel", "Clearing article cache - had ${articlesCache.size} articles")
        articlesCache.clear()
        _allArticles.clear()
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