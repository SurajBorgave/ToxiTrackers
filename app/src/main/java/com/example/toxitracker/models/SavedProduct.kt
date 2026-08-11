package com.example.toxitracker.models

import java.util.Date
import com.google.firebase.Timestamp

/**
 * Model representing a product saved by the user
 */
data class SavedProduct(
    val id: String = "",
    val userId: String = "",
    val barcode: String = "",
    val productName: String = "",
    val brand: String = "",
    val category: String = "",
    val imageUrl: String? = null,
    val healthScore: Int = 0,
    val ingredientsText: String? = null,
    val nutritionalInfo: Map<String, String> = mapOf(),
    val analysisJson: String? = null, // Stores the full analysis as JSON string
    val comparisonJson: String? = null, // Stores comparison data if from comparison
    val comparedWithBarcode: String? = null, // Stores the barcode of compared product if applicable
    val savedAt: Date = Date(),
    val isFavorite: Boolean = false,
    val sourceType: String = "analysis" // Can be "analysis" or "comparison"
) {
    companion object {
        fun fromMap(map: Map<String, Any>, id: String): SavedProduct {
            return SavedProduct(
                id = id,
                userId = map["userId"] as? String ?: "",
                barcode = map["barcode"] as? String ?: "",
                productName = map["productName"] as? String ?: "",
                brand = map["brand"] as? String ?: "",
                category = map["category"] as? String ?: "",
                imageUrl = map["imageUrl"] as? String,
                healthScore = (map["healthScore"] as? Number)?.toInt() ?: 0,
                ingredientsText = map["ingredientsText"] as? String,
                nutritionalInfo = convertToStringMap(map["nutritionalInfo"]),
                analysisJson = map["analysisJson"] as? String,
                comparisonJson = map["comparisonJson"] as? String,
                comparedWithBarcode = map["comparedWithBarcode"] as? String,
                savedAt = convertToDate(map["savedAt"]) ?: Date(),
                isFavorite = map["isFavorite"] as? Boolean ?: false,
                sourceType = map["sourceType"] as? String ?: "analysis"
            )
        }
        
        // Handle different types of date fields from Firestore
        private fun convertToDate(dateValue: Any?): Date? {
            return when (dateValue) {
                is Date -> dateValue
                is com.google.firebase.Timestamp -> dateValue.toDate()
                is java.util.HashMap<*, *> -> {
                    // Handle map representation of date
                    try {
                        val seconds = (dateValue["seconds"] as? Number)?.toLong() ?: 0
                        val nanoseconds = (dateValue["nanoseconds"] as? Number)?.toInt() ?: 0
                        val timestamp = com.google.firebase.Timestamp(seconds, nanoseconds)
                        timestamp.toDate()
                    } catch (e: Exception) {
                        null
                    }
                }
                else -> null
            }
        }

        // Convert various map types to Map<String, String>
        private fun convertToStringMap(value: Any?): Map<String, String> {
            return when (value) {
                is Map<*, *> -> {
                    value.entries.associate { entry ->
                        val key = entry.key.toString()
                        val stringValue = entry.value?.toString() ?: ""
                        key to stringValue
                    }
                }
                else -> mapOf()
            }
        }
    }

    /**
     * Convert the SavedProduct to a Map for Firestore storage
     */
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "userId" to userId,
            "barcode" to barcode,
            "productName" to productName,
            "brand" to brand,
            "category" to category,
            "imageUrl" to imageUrl,
            "healthScore" to healthScore,
            "ingredientsText" to ingredientsText,
            "nutritionalInfo" to nutritionalInfo,
            "analysisJson" to analysisJson,
            "comparisonJson" to comparisonJson,
            "comparedWithBarcode" to comparedWithBarcode,
            "savedAt" to Timestamp(savedAt),
            "isFavorite" to isFavorite,
            "sourceType" to sourceType
        )
    }
} 