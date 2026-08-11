package com.example.toxitracker.api

import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Headers
import android.util.Log

data class NewsResponse(
    val status: String,
    val totalResults: Int,
    val articles: List<Article>,
    val code: String? = null,
    val message: String? = null
)

data class Article(
    val source: Source,
    val author: String?,
    val title: String,
    val description: String?,
    val url: String,
    val urlToImage: String?,
    val publishedAt: String,
    val content: String?,
    val category: String? = "Food Safety",
    val imageUrl: String? = urlToImage,
    val date: String? = publishedAt,
    var id: String = ""
) {
    init {
        // Generate ID if it's empty
        if (id.isEmpty()) {
            id = generateUniqueId(title, url)
        }
        Log.d("Article", "Created article with ID: $id, Title: $title")
    }
    
    fun getBestAvailableImageUrl(): String? {
        return urlToImage ?: imageUrl
    }
    
    companion object {
        // Generate a unique ID based on the article's title and URL
        fun generateUniqueId(title: String, url: String): String {
            // Create a deterministic ID that will be stable across app launches
            val idBase = "$title$url"
            val idHash = idBase.hashCode().toString()
            Log.d("Article", "Generated ID: $idHash for $title")
            return idHash
        }
    }
}

data class Source(
    val id: String?,
    val name: String
)

interface NewsApiService {
    @Headers(
        "Accept: application/json",
        "X-User-Agent: ToxiTracker Android App"
    )
    @GET("v2/everything")
    suspend fun getNews(
        @Query("q") query: String,
        @Query("apiKey") apiKey: String,
        @Query("sortBy") sortBy: String = "publishedAt",
        @Query("language") language: String = "en",
        @Query("pageSize") pageSize: Int = 20
    ): NewsResponse
} 