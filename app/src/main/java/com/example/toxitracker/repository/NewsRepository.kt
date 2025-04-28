package com.example.toxitracker.repository

import android.content.Context
import com.example.toxitracker.api.Article
import com.example.toxitracker.api.NewsApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class NewsRepository(private val context: Context) {
    
    private val apiKey = "YOUR_NEWS_API_KEY" // Replace with your actual API key
    
    private val newsApiService: NewsApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://newsapi.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NewsApiService::class.java)
    }
    
    // Get food safety news
    fun getFoodSafetyNews(): Flow<Result<List<Article>>> = flow {
        try {
            val query = "food safety OR food contamination OR food recall OR food ban"
            val response = newsApiService.getNews(query = query, apiKey = apiKey)
            emit(Result.success(response.articles))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    // Get news related to specific ingredients or products
    fun getNewsForIngredient(ingredient: String): Flow<Result<List<Article>>> = flow {
        try {
            val query = "$ingredient food safety OR $ingredient health"
            val response = newsApiService.getNews(query = query, apiKey = apiKey)
            emit(Result.success(response.articles))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    // Get trending food topics
    fun getTrendingFoodTopics(): Flow<Result<List<Article>>> = flow {
        try {
            val query = "trending food OR food innovation OR food technology"
            val response = newsApiService.getNews(query = query, apiKey = apiKey)
            emit(Result.success(response.articles))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
} 