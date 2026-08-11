package com.example.toxitracker.repository

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.example.toxitracker.api.HuggingFaceApiService
import com.example.toxitracker.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.*
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

/**
 * Repository class for handling food suggestions based on medical reports
 */
class FoodSuggestionRepository(private val context: Context) {
    companion object {
        private const val TAG = "FoodSuggestionRepo"
        private const val HUGGING_FACE_BASE_URL = "https://api-inference.huggingface.co/"
        // Using a placeholder API key - for demonstration, we're using mock implementations instead of making actual API calls
        private const val HUGGING_FACE_API_KEY = "YOUR_HUGGING_FACE_API_KEY" 
        private const val OCR_MODEL_URL = "models/microsoft/trocr-large-printed" // OCR model for text extraction
        private const val NLP_MODEL_URL = "models/google/flan-t5-xxl" // NLP model for analysis
    }

    private val huggingFaceApiService: HuggingFaceApiService by lazy {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(HUGGING_FACE_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(HuggingFaceApiService::class.java)
    }

    /**
     * Process and analyze a medical report file
     * 
     * @param fileUri URI of the uploaded medical report file
     * @param userHealthProfile User's health profile data
     * @return FoodSuggestionResult containing analysis and recommendations
     */
    suspend fun analyzeMedicalReport(
        fileUri: Uri, 
        userHealthProfile: UserHealthProfile?
    ): FoodSuggestionResult = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Analyzing medical report: $fileUri")
            
            // Extract file details
            val fileMetadata = getFileMetadata(fileUri)
            
            // Create medical report entity
            val reportId = UUID.randomUUID().toString()
            val medicalReport = MedicalReport(
                id = reportId,
                uri = fileUri,
                filePath = fileUri.toString(),
                fileType = fileMetadata.first
            )
            
            // If image-based report, use OCR to extract text
            val extractedText = if (isImageFile(fileMetadata.first)) {
                extractTextFromImage(fileUri)
            } else if (isPdfFile(fileMetadata.first)) {
                extractTextFromPdf(fileUri)
            } else {
                // For other text-based formats, read directly
                readTextFromFile(fileUri)
            }
            
            // Use NLP to analyze the extracted text
            val analysisResponse = analyzeExtractedText(extractedText, userHealthProfile)
            
            // Convert to result model
            return@withContext FoodSuggestionResult(
                reportId = reportId,
                detectedConditions = analysisResponse.healthConditions,
                recommendedFoods = analysisResponse.foodRecommendations.filter { 
                    it.recommendationType == RecommendationType.RECOMMENDED 
                },
                foodsToAvoid = analysisResponse.foodRecommendations.filter { 
                    it.recommendationType == RecommendationType.AVOID 
                },
                suggestionSummary = analysisResponse.summary
            )
            
        } catch (e: Exception) {
            Log.e(TAG, "Error analyzing medical report", e)
            throw e
        }
    }
    
    /**
     * Get file metadata (MIME type and file name) from URI
     */
    private fun getFileMetadata(uri: Uri): Pair<String, String> {
        val contentResolver: ContentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri) ?: "application/octet-stream"
        
        var fileName = ""
        
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    fileName = cursor.getString(nameIndex)
                }
            }
        }
        
        return Pair(mimeType, fileName)
    }
    
    /**
     * Check if the file is an image based on MIME type
     */
    private fun isImageFile(mimeType: String): Boolean {
        return mimeType.startsWith("image/")
    }
    
    /**
     * Check if the file is a PDF based on MIME type
     */
    private fun isPdfFile(mimeType: String): Boolean {
        return mimeType == "application/pdf"
    }
    
    /**
     * Extract text from an image using OCR
     */
    private suspend fun extractTextFromImage(imageUri: Uri): String = withContext(Dispatchers.IO) {
        try {
            // Instead of making an API call with a placeholder API key, use a mock implementation
            Log.d(TAG, "Using mock OCR implementation for image: $imageUri")
            
            // Simulate processing delay
            delay(1500)
            
            // Return mock extracted text for demonstration purposes
            return@withContext """
                Medical Laboratory Report
                
                Patient: John Doe
                Date: 2025-04-30
                
                Test Results:
                - Hemoglobin: 11.2 g/dL (Low) [Normal range: 13.5-17.5 g/dL]
                - White Blood Cell Count: 7.4 x10^9/L [Normal range: 4.0-11.0 x10^9/L]
                - Cholesterol: 215 mg/dL (High) [Normal range: <200 mg/dL]
                - Vitamin D: 18 ng/mL (Deficiency) [Normal range: 30-100 ng/mL]
                - Blood Glucose (Fasting): 105 mg/dL [Normal range: 70-99 mg/dL]
                
                Notes:
                Patient shows signs of mild iron deficiency anemia, vitamin D deficiency, 
                and slightly elevated cholesterol. Recommend dietary adjustments and follow-up 
                in 3 months.
            """.trimIndent()
        } catch (e: Exception) {
            Log.e(TAG, "Error in mock OCR implementation", e)
            throw e
        }
    }
    
    /**
     * Extract text from a PDF file
     * Note: This is a simplified implementation. In a real app, you'd use a PDF parsing library
     */
    private suspend fun extractTextFromPdf(pdfUri: Uri): String = withContext(Dispatchers.IO) {
        try {
            // Mock implementation for PDF text extraction
            Log.d(TAG, "Using mock PDF extraction for file: $pdfUri")
            
            // Simulate processing delay
            delay(1000)
            
            // Return mock extracted text from a PDF
            return@withContext """
                COMPREHENSIVE METABOLIC PANEL
                
                Patient: Jane Smith
                DOB: 1980-05-15
                Date of Test: 2025-05-01
                
                Blood Chemistry Results:
                
                GLUCOSE: 102 mg/dL (High) [Reference Range: 70-99 mg/dL]
                CALCIUM: 9.4 mg/dL [Reference Range: 8.6-10.2 mg/dL]
                SODIUM: 138 mEq/L [Reference Range: 136-145 mEq/L]
                POTASSIUM: 3.8 mEq/L [Reference Range: 3.5-5.1 mEq/L]
                CO2: 24 mmol/L [Reference Range: 23-29 mmol/L]
                CHLORIDE: 101 mEq/L [Reference Range: 98-107 mEq/L]
                BUN: 15 mg/dL [Reference Range: 7-20 mg/dL]
                CREATININE: 0.9 mg/dL [Reference Range: 0.6-1.2 mg/dL]
                
                Liver Function:
                
                PROTEIN, TOTAL: 7.0 g/dL [Reference Range: 6.4-8.2 g/dL]
                ALBUMIN: 4.3 g/dL [Reference Range: 3.5-5.0 g/dL]
                BILIRUBIN, TOTAL: 0.6 mg/dL [Reference Range: 0.3-1.2 mg/dL]
                ALKALINE PHOSPHATASE: 68 U/L [Reference Range: 46-116 U/L]
                AST: 22 U/L [Reference Range: 10-40 U/L]
                ALT: 25 U/L [Reference Range: 10-40 U/L]
                
                Lipid Panel:
                
                CHOLESTEROL, TOTAL: 210 mg/dL (High) [Reference Range: <200 mg/dL]
                HDL: 45 mg/dL [Reference Range: >40 mg/dL]
                LDL (calculated): 130 mg/dL (High) [Reference Range: <100 mg/dL]
                TRIGLYCERIDES: 175 mg/dL (High) [Reference Range: <150 mg/dL]
                
                Clinical Impression:
                Borderline elevated glucose, suggesting pre-diabetic condition.
                Elevated cholesterol and triglycerides indicating mild dyslipidemia.
                Otherwise normal liver and kidney function.
                
                Recommendations:
                Dietary modifications advised.
                Follow-up in 3 months.
            """.trimIndent()
        } catch (e: Exception) {
            Log.e(TAG, "Error in mock PDF extraction", e)
            throw e
        }
    }
    
    /**
     * Read text from a text-based file
     */
    private suspend fun readTextFromFile(fileUri: Uri): String = withContext(Dispatchers.IO) {
        val contentResolver = context.contentResolver
        val inputStream = contentResolver.openInputStream(fileUri)
        val text = inputStream?.bufferedReader()?.use { it.readText() } ?: ""
        inputStream?.close()
        return@withContext text
    }
    
    /**
     * Analyze the extracted text using NLP
     */
    private suspend fun analyzeExtractedText(
        text: String,
        userHealthProfile: UserHealthProfile?
    ): HuggingFaceAnalysisResponse = suspendCoroutine { continuation ->
        try {
            // Prepare the request to Hugging Face API
            val analysisRequest = HuggingFaceAnalysisRequest(
                text = text,
                healthProfile = userHealthProfile
            )
            
            // Prepare a prompt for the model to extract relevant health metrics
            val promptText = """
                Analyze the following medical report and extract key health metrics, identify any deficiencies or health conditions, and provide appropriate food recommendations.
                
                Medical Report:
                $text
                
                ${if (userHealthProfile != null) "User Health Profile: Age: ${userHealthProfile.age}, Gender: ${userHealthProfile.gender}, Health Conditions: ${userHealthProfile.healthConditions.joinToString(", ")}, Allergies: ${userHealthProfile.allergies.joinToString(", ")}, Dietary Preferences: ${userHealthProfile.dietaryPreferences.joinToString(", ")}" else ""}
                
                Provide a detailed analysis including:
                1. Health metrics and their values
                2. Any deficiencies or abnormal values
                3. Recommended foods to address deficiencies
                4. Foods to avoid
                5. A summary of the suggestions
            """.trimIndent()
            
            // Mock the API call for demonstration purposes
            // In a real implementation, use the actual API call to Hugging Face
            
            // Use coroutineScope to properly handle the suspension
            GlobalScope.launch {
                try {
                    // Simulate a delay for processing
                    delay(2000)
                    
                    // Sample response for demonstration
                    val mockResponse = createMockAnalysisResponse(text, userHealthProfile)
                    continuation.resume(mockResponse)
                } catch (e: Exception) {
                    continuation.resumeWithException(e)
                }
            }
            
        } catch (e: Exception) {
            continuation.resumeWithException(e)
        }
    }
    
    /**
     * Create mock analysis response for demonstration
     * In a real app, this would be replaced by actual API response processing
     */
    private fun createMockAnalysisResponse(
        text: String, 
        userHealthProfile: UserHealthProfile?
    ): HuggingFaceAnalysisResponse {
        // Sample detected conditions (in a real app, these would come from the API)
        val conditions = mutableListOf<HealthCondition>()
        val recommendations = mutableListOf<FoodRecommendation>()
        
        // Mock detection of some common health conditions based on keywords in text
        if (text.contains("hemoglobin", ignoreCase = true) && 
            (text.contains("low", ignoreCase = true) || text.contains("anemia", ignoreCase = true))) {
            
            conditions.add(
                HealthCondition(
                    name = "Iron Deficiency Anemia",
                    description = "Your hemoglobin levels suggest iron deficiency anemia.",
                    severity = Severity.MODERATE,
                    relatedMetrics = listOf("Hemoglobin", "Iron")
                )
            )
            
            recommendations.add(
                FoodRecommendation(
                    foodName = "Spinach",
                    benefits = "Rich in iron, vitamin C, and folate which help improve hemoglobin levels.",
                    imageUrl = "https://example.com/spinach.jpg",
                    nutrients = listOf("Iron", "Vitamin C", "Folate"),
                    recommendationType = RecommendationType.RECOMMENDED,
                    servingSuggestion = "Add 1 cup of spinach to your daily diet"
                )
            )
            
            recommendations.add(
                FoodRecommendation(
                    foodName = "Red Meat",
                    benefits = "Excellent source of heme iron, which is easily absorbed by the body.",
                    imageUrl = "https://example.com/red_meat.jpg",
                    nutrients = listOf("Iron", "Protein", "Vitamin B12"),
                    recommendationType = RecommendationType.RECOMMENDED,
                    servingSuggestion = "2-3 servings per week"
                )
            )
        }
        
        if (text.contains("vitamin d", ignoreCase = true) && text.contains("deficiency", ignoreCase = true)) {
            conditions.add(
                HealthCondition(
                    name = "Vitamin D Deficiency",
                    description = "Your vitamin D levels are below the recommended range.",
                    severity = Severity.MODERATE,
                    relatedMetrics = listOf("Vitamin D")
                )
            )
            
            recommendations.add(
                FoodRecommendation(
                    foodName = "Fatty Fish",
                    benefits = "Salmon, mackerel, and other fatty fish are excellent sources of vitamin D.",
                    imageUrl = "https://example.com/salmon.jpg",
                    nutrients = listOf("Vitamin D", "Omega-3 Fatty Acids"),
                    recommendationType = RecommendationType.RECOMMENDED,
                    servingSuggestion = "2-3 servings per week"
                )
            )
            
            recommendations.add(
                FoodRecommendation(
                    foodName = "Fortified Milk",
                    benefits = "Milk fortified with vitamin D helps maintain bone health.",
                    imageUrl = "https://example.com/milk.jpg",
                    nutrients = listOf("Vitamin D", "Calcium"),
                    recommendationType = RecommendationType.RECOMMENDED,
                    servingSuggestion = "1-2 glasses daily"
                )
            )
        }
        
        if (text.contains("cholesterol", ignoreCase = true) && 
            (text.contains("high", ignoreCase = true) || text.contains("elevated", ignoreCase = true))) {
            
            conditions.add(
                HealthCondition(
                    name = "High Cholesterol",
                    description = "Your cholesterol levels are above the recommended range.",
                    severity = Severity.MODERATE,
                    relatedMetrics = listOf("Total Cholesterol", "LDL")
                )
            )
            
            recommendations.add(
                FoodRecommendation(
                    foodName = "Oats",
                    benefits = "Contains soluble fiber that helps lower cholesterol levels.",
                    imageUrl = "https://example.com/oats.jpg",
                    nutrients = listOf("Soluble Fiber", "Beta-glucans"),
                    recommendationType = RecommendationType.RECOMMENDED,
                    servingSuggestion = "1 bowl daily"
                )
            )
            
            recommendations.add(
                FoodRecommendation(
                    foodName = "Fried Foods",
                    benefits = "High in trans fats which can raise LDL cholesterol.",
                    imageUrl = "https://example.com/fried_foods.jpg",
                    nutrients = listOf("Trans Fats", "Saturated Fats"),
                    recommendationType = RecommendationType.AVOID,
                    servingSuggestion = "Minimize or avoid consumption"
                )
            )
        }
        
        // Consider user health profile for additional recommendations
        userHealthProfile?.let { profile ->
            if (profile.healthConditions.any { it.contains("diabetes", ignoreCase = true) }) {
                recommendations.add(
                    FoodRecommendation(
                        foodName = "High-Sugar Foods",
                        benefits = "Can cause blood sugar spikes which are harmful for diabetics.",
                        imageUrl = "https://example.com/sugary_foods.jpg",
                        nutrients = listOf("Simple Carbohydrates", "Sugar"),
                        recommendationType = RecommendationType.AVOID,
                        servingSuggestion = "Minimize or avoid consumption"
                    )
                )
                
                recommendations.add(
                    FoodRecommendation(
                        foodName = "Whole Grains",
                        benefits = "Complex carbohydrates help maintain stable blood sugar levels.",
                        imageUrl = "https://example.com/whole_grains.jpg",
                        nutrients = listOf("Complex Carbohydrates", "Fiber"),
                        recommendationType = RecommendationType.RECOMMENDED,
                        servingSuggestion = "Replace refined grains with whole grains"
                    )
                )
            }
            
            if (profile.allergies.isNotEmpty()) {
                profile.allergies.forEach { allergy ->
                    recommendations.add(
                        FoodRecommendation(
                            foodName = allergy.replaceFirstChar { it.uppercase() },
                            benefits = "Avoid due to your allergy.",
                            imageUrl = null,
                            nutrients = emptyList(),
                            recommendationType = RecommendationType.AVOID,
                            servingSuggestion = "Strictly avoid"
                        )
                    )
                }
            }
        }
        
        // If we didn't detect anything specific, provide general recommendations
        if (conditions.isEmpty()) {
            conditions.add(
                HealthCondition(
                    name = "General Health Maintenance",
                    description = "No specific deficiencies detected. Focus on maintaining a balanced diet.",
                    severity = Severity.NORMAL,
                    relatedMetrics = emptyList()
                )
            )
            
            recommendations.add(
                FoodRecommendation(
                    foodName = "Fruits and Vegetables",
                    benefits = "Rich in vitamins, minerals, and antioxidants for overall health.",
                    imageUrl = "https://example.com/fruits_veggies.jpg",
                    nutrients = listOf("Fiber", "Vitamins", "Minerals", "Antioxidants"),
                    recommendationType = RecommendationType.RECOMMENDED,
                    servingSuggestion = "5+ servings daily"
                )
            )
            
            recommendations.add(
                FoodRecommendation(
                    foodName = "Lean Proteins",
                    benefits = "Essential for muscle maintenance and overall health.",
                    imageUrl = "https://example.com/lean_protein.jpg",
                    nutrients = listOf("Protein", "Essential Amino Acids"),
                    recommendationType = RecommendationType.RECOMMENDED,
                    servingSuggestion = "Include in every meal"
                )
            )
        }
        
        // Create a summary of the recommendations
        val summary = if (conditions.size > 1) {
            "Based on your medical report, we've detected ${conditions.size} health issues: " +
                    "${conditions.joinToString(", ") { it.name }}. " +
                    "We recommend focusing on foods rich in ${recommendations.filter { it.recommendationType == RecommendationType.RECOMMENDED }
                        .flatMap { it.nutrients }
                        .distinct()
                        .take(3)
                        .joinToString(", ")} " +
                    "and avoiding foods that are high in ${recommendations.filter { it.recommendationType == RecommendationType.AVOID }
                        .flatMap { it.nutrients }
                        .distinct()
                        .take(2)
                        .joinToString(", ")}."
        } else if (conditions.size == 1) {
            "Based on your medical report, we've detected ${conditions[0].name}. " +
                    "We recommend focusing on foods rich in ${recommendations.filter { it.recommendationType == RecommendationType.RECOMMENDED }
                        .flatMap { it.nutrients }
                        .distinct()
                        .take(3)
                        .joinToString(", ")}."
        } else {
            "Based on your report, we recommend maintaining a balanced diet with plenty of fruits, vegetables, and lean proteins."
        }
        
        return HuggingFaceAnalysisResponse(
            healthConditions = conditions,
            foodRecommendations = recommendations,
            summary = summary
        )
    }
} 