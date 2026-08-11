package com.example.toxitracker.repository

import android.content.Context
import com.example.toxitracker.api.Article
import com.example.toxitracker.api.NewsApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import android.util.Log

class NewsRepository(private val context: Context) {
    
    private val apiKey = "fa8903151a704ba2a48245fc7622b52c" // Updated API key
    
    private val newsApiService: NewsApiService by lazy {
        // Add logging interceptor for debugging
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
        
        Retrofit.Builder()
            .baseUrl("https://newsapi.org/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NewsApiService::class.java)
    }
    
    // Safely process articles to ensure id is never null and category is set
    private fun processArticles(articles: List<Article>, category: String): List<Article> {
        return articles.map { article ->
            // Generate ID if it's null or empty
            val safeId = if (article.id?.isBlank() != false) {
                Article.generateUniqueId(article.title, article.url)
            } else {
                article.id
            }
            
            // Create a safe copy with the category and ID
            article.safeCopy(
                category = category,
                id = safeId
            )
        }
    }
    
    // Get food safety news
    fun getFoodSafetyNews(): Flow<Result<List<Article>>> = flow {
        try {
            val query = "food safety OR food contamination OR food recall OR food poisoning OR food ban"
            Log.d("NewsRepository", "Fetching food safety news with query: $query")
            val response = newsApiService.getNews(query = query, apiKey = apiKey)
            Log.d("NewsRepository", "Received ${response.articles.size} articles")
            
            // Process articles to ensure IDs are not null and set category
            val processedArticles = processArticles(response.articles, "Food Safety")
            emit(Result.success(processedArticles))
        } catch (e: Exception) {
            Log.e("NewsRepository", "Error fetching food safety news", e)
            emit(Result.failure(e))
        }
    }
    
    // Get news related to specific ingredients or products
    fun getNewsForIngredient(ingredient: String): Flow<Result<List<Article>>> = flow {
        try {
            val query = "$ingredient health risks OR $ingredient food safety OR $ingredient toxicity"
            Log.d("NewsRepository", "Fetching health news for ingredient: $ingredient")
            val response = newsApiService.getNews(query = query, apiKey = apiKey)
            Log.d("NewsRepository", "Received ${response.articles.size} articles")
            
            // Process articles to ensure IDs are not null and set category
            val processedArticles = processArticles(response.articles, "Ingredient Health")
            emit(Result.success(processedArticles))
        } catch (e: Exception) {
            Log.e("NewsRepository", "Error fetching ingredient news", e)
            emit(Result.failure(e))
        }
    }
    
    // Get trending health topics (renamed from trending food topics)
    fun getTrendingFoodTopics(): Flow<Result<List<Article>>> = flow {
        try {
            val query = "nutrition concerns OR dietary health risks OR food additives health OR food allergies"
            Log.d("NewsRepository", "Fetching health concern news")
            val response = newsApiService.getNews(query = query, apiKey = apiKey)
            Log.d("NewsRepository", "Received ${response.articles.size} articles")
            
            // Process articles to ensure IDs are not null and set category
            val processedArticles = processArticles(response.articles, "Health Concerns")
            emit(Result.success(processedArticles))
        } catch (e: Exception) {
            Log.e("NewsRepository", "Error fetching health topics", e)
            emit(Result.failure(e))
        }
    }
} 