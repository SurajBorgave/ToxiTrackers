package com.example.toxitracker.models

import java.util.Date

/**
 * Data model representing a single scan history item
 */
data class ScanHistory(
    val id: String = "",
    val userId: String = "",
    val barcode: String = "",
    val productName: String = "",
    val productBrand: String = "",
    val scanDate: Date = Date(),
    val overallScore: Int = 0,
    val verdict: String = "",
    val imageUrl: String? = null,
    val analysisJson: String? = null
) {
    // Convert to Map for Firestore storage
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "userId" to userId,
            "barcode" to barcode,
            "productName" to productName,
            "productBrand" to productBrand,
            "scanDate" to scanDate,
            "overallScore" to overallScore,
            "verdict" to verdict,
            "imageUrl" to imageUrl,
            "analysisJson" to analysisJson
        )
    }

    companion object {
        // Create from Firestore document
        fun fromMap(data: Map<String, Any>): ScanHistory {
            return ScanHistory(
                id = data["id"] as? String ?: "",
                userId = data["userId"] as? String ?: "",
                barcode = data["barcode"] as? String ?: "",
                productName = data["productName"] as? String ?: "",
                productBrand = data["productBrand"] as? String ?: "",
                scanDate = data["scanDate"] as? Date ?: Date(),
                overallScore = (data["overallScore"] as? Number)?.toInt() ?: 0,
                verdict = data["verdict"] as? String ?: "",
                imageUrl = data["imageUrl"] as? String,
                analysisJson = data["analysisJson"] as? String
            )
        }
    }
} 