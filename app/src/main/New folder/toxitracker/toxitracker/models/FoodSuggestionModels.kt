package com.example.toxitracker.models

import android.net.Uri

// Represents a medical report uploaded by the user
data class MedicalReport(
    val id: String = "",
    val uri: Uri? = null,
    val filePath: String = "",
    val fileType: String = "",
    val uploadDate: Long = System.currentTimeMillis(),
    val analysisDone: Boolean = false
)

// Represents health metrics extracted from a medical report
data class HealthMetrics(
    val hemoglobin: Float? = null,
    val bloodSugar: Float? = null,
    val cholesterol: Float? = null,
    val triglycerides: Float? = null,
    val vitaminD: Float? = null,
    val vitaminB12: Float? = null,
    val iron: Float? = null,
    val calcium: Float? = null,
    val protein: Float? = null,
    val thyroidTSH: Float? = null,
    val uricAcid: Float? = null,
    val creatinine: Float? = null
)

// Represents a health condition or deficiency detected in the report
data class HealthCondition(
    val name: String,
    val description: String,
    val severity: Severity = Severity.NORMAL,
    val relatedMetrics: List<String> = emptyList()
)

// Severity levels for health conditions
enum class Severity {
    NORMAL, MILD, MODERATE, SEVERE
}

// Represents a food recommendation with nutritional benefits and details
data class FoodRecommendation(
    val foodName: String,
    val benefits: String,
    val imageUrl: String? = null,
    val nutrients: List<String> = emptyList(),
    val recommendationType: RecommendationType = RecommendationType.RECOMMENDED,
    val servingSuggestion: String? = null
)

// Types of food recommendations
enum class RecommendationType {
    RECOMMENDED, AVOID, LIMIT
}

// Represents the complete food suggestion analysis result
data class FoodSuggestionResult(
    val reportId: String,
    val detectedConditions: List<HealthCondition> = emptyList(),
    val recommendedFoods: List<FoodRecommendation> = emptyList(),
    val foodsToAvoid: List<FoodRecommendation> = emptyList(),
    val suggestionSummary: String = "",
    val generatedDate: Long = System.currentTimeMillis()
)

// Request to send to Hugging Face API for analysis
data class HuggingFaceAnalysisRequest(
    val text: String,
    val healthProfile: UserHealthProfile? = null
)

// Response from Hugging Face API
data class HuggingFaceAnalysisResponse(
    val healthConditions: List<HealthCondition> = emptyList(),
    val foodRecommendations: List<FoodRecommendation> = emptyList(),
    val summary: String = ""
)

// User health profile
data class UserHealthProfile(
    val age: Int = 0,
    val gender: String = "",
    val healthConditions: List<String> = emptyList(),
    val allergies: List<String> = emptyList(),
    val dietaryPreferences: List<String> = emptyList()
) 