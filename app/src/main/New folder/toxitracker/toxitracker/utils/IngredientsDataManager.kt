package com.example.toxitracker.utils

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.Date

/**
 * Utility class to manage ingredient data storage in Firebase
 */
class IngredientsDataManager {
    private val firestore = FirebaseFirestore.getInstance()
    private val ingredientsCollection = firestore.collection("ingredients")
    
    /**
     * Save ingredients data for a product
     * @param barcode The product barcode
     * @param ingredients The ingredients text
     * @param productName Optional product name
     * @param userId Optional user ID of the person who scanned
     * @return True if saved successfully, false otherwise
     */
    suspend fun saveIngredientsData(
        barcode: String,
        ingredients: String,
        productName: String? = null,
        userId: String? = null
    ): Boolean {
        return try {
            val data = hashMapOf(
                "barcode" to barcode,
                "ingredients" to ingredients,
                "dateAdded" to Date(),
                "userId" to (userId ?: "anonymous")
            )
            
            // Add product name if available
            productName?.let {
                if (it.isNotBlank()) {
                    data["productName"] = it
                }
            }
            
            // Save to Firestore
            ingredientsCollection.document(barcode).set(data).await()
            Log.d("IngredientsDataManager", "Saved ingredients for barcode: $barcode")
            true
        } catch (e: Exception) {
            Log.e("IngredientsDataManager", "Error saving ingredients data", e)
            false
        }
    }
    
    /**
     * Get ingredients data for a product
     * @param barcode The product barcode
     * @return The ingredients text or null if not found
     */
    suspend fun getIngredientsData(barcode: String): String? {
        return try {
            val document = ingredientsCollection.document(barcode).get().await()
            if (document.exists()) {
                document.getString("ingredients")
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("IngredientsDataManager", "Error getting ingredients data", e)
            null
        }
    }
} 