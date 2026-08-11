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
    
    // Get food safety news
    fun getFoodSafetyNews(): Flow<Result<List<Article>>> = flow {
        try {
            val query = "food safety OR food contamination OR food recall OR food ban"
            Log.d("NewsRepository", "Fetching food safety news with query: $query")
            val response = newsApiService.getNews(query = query, apiKey = apiKey)
            Log.d("NewsRepository", "Received ${response.articles.size} articles")
            emit(Result.success(response.articles))
        } catch (e: Exception) {
            Log.e("NewsRepository", "Error fetching food safety news", e)
            emit(Result.failure(e))
        }
    }
    
    // Get news related to specific ingredients or products
    fun getNewsForIngredient(ingredient: String): Flow<Result<List<Article>>> = flow {
        try {
            val query = "$ingredient food safety OR $ingredient health"
            Log.d("NewsRepository", "Fetching news for ingredient: $ingredient")
            val response = newsApiService.getNews(query = query, apiKey = apiKey)
            Log.d("NewsRepository", "Received ${response.articles.size} articles")
            emit(Result.success(response.articles))
        } catch (e: Exception) {
            Log.e("NewsRepository", "Error fetching ingredient news", e)
            emit(Result.failure(e))
        }
    }
    
    // Get trending food topics
    fun getTrendingFoodTopics(): Flow<Result<List<Article>>> = flow {
        try {
            val query = "trending food OR food innovation OR food technology"
            Log.d("NewsRepository", "Fetching trending food topics")
            val response = newsApiService.getNews(query = query, apiKey = apiKey)
            Log.d("NewsRepository", "Received ${response.articles.size} articles")
            emit(Result.success(response.articles))
        } catch (e: Exception) {
            Log.e("NewsRepository", "Error fetching trending topics", e)
            emit(Result.failure(e))
        }
    }
} 