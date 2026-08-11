package com.example.toxitracker.repository

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import com.example.toxitracker.R
import com.example.toxitracker.models.FoodRecommendation
import com.example.toxitracker.models.FoodSuggestionResult
import com.example.toxitracker.models.HealthCondition
import com.example.toxitracker.models.RecommendationType
import com.example.toxitracker.models.Severity
import com.example.toxitracker.models.UserHealthProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.UUID

class FoodSuggestionRepository(private val context: Context) {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    /**
     * Analyze the uploaded medical report to generate food suggestions
     * This is a mock implementation that returns hardcoded data
     * In a real app, this would be done through an AI service or API
     */
    suspend fun analyzeMedicalReport(
        reportUri: Uri,
        userHealthProfile: UserHealthProfile?
    ): FoodSuggestionResult = withContext(Dispatchers.IO) {
        // Simulate network delay
        delay(2000)
        
        // In a real implementation, you would:
        // 1. Upload the report to a server
        // 2. Extract text using OCR (for image reports)
        // 3. Call an AI service to analyze the report
        // 4. Process the results
        
        // For demo purposes, we'll return mock data
        val reportId = UUID.randomUUID().toString()
        
        return@withContext FoodSuggestionResult(
            reportId = reportId,
            detectedConditions = getMockHealthConditions(),
            recommendedFoods = getMockRecommendedFoods(),
            foodsToAvoid = getMockFoodsToAvoid(),
            suggestionSummary = getMockSummary(userHealthProfile)
        )
    }
    
    /**
     * Save food suggestion results to Firestore
     */
    suspend fun saveSuggestionResults(result: FoodSuggestionResult): Boolean = withContext(Dispatchers.IO) {
        try {
            val userId = auth.currentUser?.uid ?: return@withContext false
            
            Tasks.await(firestore.collection("users")
                .document(userId)
                .collection("foodSuggestions")
                .document(result.reportId)
                .set(result))
            
            return@withContext true
        } catch (e: Exception) {
            return@withContext false
        }
    }
    
    /**
     * Get food suggestion history for the current user
     */
    suspend fun getSuggestionHistory(): List<FoodSuggestionResult> = withContext(Dispatchers.IO) {
        try {
            val userId = auth.currentUser?.uid ?: return@withContext emptyList()
            
            val snapshot = Tasks.await(firestore.collection("users")
                .document(userId)
                .collection("foodSuggestions")
                .get())
                
            return@withContext snapshot.documents.mapNotNull { doc ->
                doc.toObject(FoodSuggestionResult::class.java)
            }
        } catch (e: Exception) {
            return@withContext emptyList()
        }
    }
    
    // Mock data generation methods for demonstration
    private fun getMockHealthConditions(): List<HealthCondition> {
        return listOf(
            HealthCondition(
                name = "Vitamin D Deficiency",
                description = "Your vitamin D levels are lower than recommended. This can affect bone health and immune function.",
                severity = Severity.MODERATE,
                relatedMetrics = listOf("Vitamin D")
            ),
            HealthCondition(
                name = "Elevated Blood Sugar",
                description = "Your blood sugar levels are slightly elevated, which may increase risk for diabetes if not managed.",
                severity = Severity.MILD,
                relatedMetrics = listOf("Blood Sugar", "HbA1c")
            ),
            HealthCondition(
                name = "Optimal Iron Levels",
                description = "Your iron levels are within normal range, which is good for oxygen transport and energy.",
                severity = Severity.NORMAL,
                relatedMetrics = listOf("Iron", "Hemoglobin")
            )
        )
    }
    
    private fun getMockRecommendedFoods(): List<FoodRecommendation> {
        return listOf(
            FoodRecommendation(
                foodName = "Fatty Fish (Salmon, Mackerel)",
                benefits = "Excellent source of vitamin D and omega-3 fatty acids that help regulate blood sugar.",
                imageUrl = "https://example.com/salmon.jpg",
                nutrients = listOf("Vitamin D", "Omega-3 Fatty Acids", "Protein"),
                recommendationType = RecommendationType.RECOMMENDED,
                servingSuggestion = "2-3 servings per week, 3-4 oz per serving"
            ),
            FoodRecommendation(
                foodName = "Leafy Greens (Spinach, Kale)",
                benefits = "Rich in iron, fiber, and antioxidants that help manage blood sugar and promote overall health.",
                imageUrl = "https://example.com/spinach.jpg",
                nutrients = listOf("Iron", "Fiber", "Vitamin K", "Folate"),
                recommendationType = RecommendationType.RECOMMENDED,
                servingSuggestion = "Daily, 1-2 cups raw or 1/2 cup cooked"
            ),
            FoodRecommendation(
                foodName = "Eggs",
                benefits = "Good source of vitamin D and protein, with minimal impact on blood sugar levels.",
                imageUrl = "https://example.com/eggs.jpg",
                nutrients = listOf("Vitamin D", "Protein", "Choline"),
                recommendationType = RecommendationType.RECOMMENDED,
                servingSuggestion = "4-5 eggs per week"
            )
        )
    }
    
    private fun getMockFoodsToAvoid(): List<FoodRecommendation> {
        return listOf(
            FoodRecommendation(
                foodName = "Refined Sugars",
                benefits = "Can cause rapid spikes in blood sugar levels, exacerbating existing elevated blood sugar.",
                imageUrl = "https://example.com/sugar.jpg",
                nutrients = listOf("Carbohydrates"),
                recommendationType = RecommendationType.AVOID
            ),
            FoodRecommendation(
                foodName = "Processed Foods",
                benefits = "Often low in nutritional value and high in sodium, which may affect overall health.",
                imageUrl = "https://example.com/processed.jpg",
                nutrients = listOf("Sodium", "Trans Fats"),
                recommendationType = RecommendationType.AVOID
            )
        )
    }
    
    private fun getMockSummary(userHealthProfile: UserHealthProfile?): String {
        val baseRecommendation = "Based on your test results, you should focus on foods rich in vitamin D " +
                "and those that help regulate blood sugar. Include fatty fish, eggs, and leafy greens in your diet. " +
                "Limit refined sugars and processed foods to help maintain optimal health."
                
        // Add personalized recommendations based on user health profile if available
        val personalizedPart = userHealthProfile?.let {
            val allergies = if (it.allergies.isNotEmpty()) {
                "\n\nGiven your allergies to ${it.allergies.joinToString(", ")}, ensure to avoid " +
                "these allergens in your diet and look for suitable alternatives."
            } else ""
            
            val healthConditions = if (it.healthConditions.contains("Diabetes")) {
                "\n\nWith your diabetes, it's especially important to monitor carbohydrate intake " +
                "and focus on foods with a low glycemic index."
            } else if (it.healthConditions.contains("Hypertension")) {
                "\n\nWith your hypertension, consider reducing sodium intake and focus on " +
                "potassium-rich foods like bananas, sweet potatoes, and beans."
            } else ""
            
            val dietaryPreferences = if (it.dietaryPreferences.contains("Low-carb")) {
                "\n\nYour low-carb dietary preference aligns well with the need to manage blood sugar levels. " +
                "Focus on protein and healthy fats from sources like avocados, nuts, and olive oil."
            } else ""
            
            allergies + healthConditions + dietaryPreferences
        } ?: ""
        
        return baseRecommendation + personalizedPart
    }
} 