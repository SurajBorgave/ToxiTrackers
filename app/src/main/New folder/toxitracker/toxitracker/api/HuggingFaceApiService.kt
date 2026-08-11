package com.example.toxitracker.api

import com.example.toxitracker.models.HuggingFaceAnalysisRequest
import com.example.toxitracker.models.HuggingFaceAnalysisResponse
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Url

/**
 * Retrofit interface for Hugging Face API services
 */
interface HuggingFaceApiService {
    @POST
    fun analyzeReport(
        @Url url: String,
        @Header("Authorization") authHeader: String,
        @Body request: HuggingFaceAnalysisRequest
    ): Call<HuggingFaceAnalysisResponse>
    
    @POST
    fun analyzeImage(
        @Url url: String,
        @Header("Authorization") authHeader: String,
        @Body imageBytes: okhttp3.RequestBody
    ): Call<ResponseBody>
} 