package com.example.toxitracker.repositories

import com.example.toxitracker.models.ScanHistory
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.util.*

/**
 * Repository for managing scan history data in Firestore
 */
class ScanHistoryRepository {
    private val db = FirebaseFirestore.getInstance()
    
    /**
     * Get the scan history collection for a specific user
     */
    private fun getUserScanHistoryCollection(userId: String) = 
        db.collection("users").document(userId).collection("scanHistory")
    
    /**
     * Save a scan to history
     */
    suspend fun saveScan(
        userId: String,
        barcode: String,
        productName: String,
        productBrand: String,
        overallScore: Int,
        verdict: String,
        imageUrl: String?,
        analysisJson: String?
    ): Result<ScanHistory> {
        return try {
            val userScanCollection = getUserScanHistoryCollection(userId)
            val id = userScanCollection.document().id
            val scanHistory = ScanHistory(
                id = id,
                userId = userId,
                barcode = barcode,
                productName = productName,
                productBrand = productBrand,
                scanDate = Date(),
                overallScore = overallScore,
                verdict = verdict,
                imageUrl = imageUrl,
                analysisJson = analysisJson
            )
            
            userScanCollection.document(id).set(scanHistory.toMap()).await()
            Result.success(scanHistory)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get all scan history for a user
     */
    suspend fun getUserHistory(userId: String): Result<List<ScanHistory>> {
        return try {
            val userScanCollection = getUserScanHistoryCollection(userId)
            val querySnapshot = userScanCollection
                .orderBy("scanDate", Query.Direction.DESCENDING)
                .get()
                .await()
                
            val history = querySnapshot.documents.mapNotNull { doc ->
                doc.data?.let { ScanHistory.fromMap(it) }
            }
            
            Result.success(history)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get a specific scan history item by ID for a user
     */
    suspend fun getScanById(userId: String, scanId: String): Result<ScanHistory?> {
        return try {
            val userScanCollection = getUserScanHistoryCollection(userId)
            val documentSnapshot = userScanCollection.document(scanId).get().await()
            
            if (documentSnapshot.exists()) {
                val data = documentSnapshot.data
                if (data != null) {
                    Result.success(ScanHistory.fromMap(data))
                } else {
                    Result.success(null)
                }
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Delete a scan history item for a user
     */
    suspend fun deleteScan(userId: String, scanId: String): Result<Boolean> {
        return try {
            val userScanCollection = getUserScanHistoryCollection(userId)
            userScanCollection.document(scanId).delete().await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Delete a scan history item by ID only (backwards compatibility)
     */
    suspend fun deleteScan(scanId: String): Result<Boolean> {
        return try {
            // First, try to find which user this scan belongs to
            val querySnapshot = db.collectionGroup("scanHistory")
                .whereEqualTo("id", scanId)
                .get()
                .await()
                
            if (querySnapshot.documents.isNotEmpty()) {
                val doc = querySnapshot.documents.first()
                doc.reference.delete().await()
                Result.success(true)
            } else {
                // Fallback to old structure for backward compatibility
                db.collection("scan_history").document(scanId).delete().await()
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Clear all scan history for a user
     */
    suspend fun clearUserHistory(userId: String): Result<Boolean> {
        return try {
            val userScanCollection = getUserScanHistoryCollection(userId)
            val querySnapshot = userScanCollection
                .get()
                .await()
                
            // Batch delete all documents
            val batch = db.batch()
            querySnapshot.documents.forEach { doc ->
                batch.delete(doc.reference)
            }
            
            batch.commit().await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Migrate scan history data from old collection to new user-based structure
     */
    suspend fun migrateUserHistory(userId: String): Result<Int> {
        return try {
            val oldQuerySnapshot = db.collection("scan_history")
                .whereEqualTo("userId", userId)
                .get()
                .await()
                
            if (oldQuerySnapshot.documents.isEmpty()) {
                return Result.success(0) // No documents to migrate
            }
            
            val userScanCollection = getUserScanHistoryCollection(userId)
            val batch = db.batch()
            var count = 0
            
            oldQuerySnapshot.documents.forEach { doc ->
                val data = doc.data
                if (data != null) {
                    val scanHistory = ScanHistory.fromMap(data)
                    val newDocRef = userScanCollection.document(scanHistory.id)
                    batch.set(newDocRef, data)
                    batch.delete(doc.reference)
                    count++
                }
            }
            
            batch.commit().await()
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update an existing scan with analysis results, preserving the image URL
     */
    suspend fun updateScanWithAnalysis(
        userId: String,
        scanId: String,
        overallScore: Int,
        verdict: String,
        analysisJson: String
    ): Result<Boolean> {
        return try {
            // First get the existing scan to preserve any fields that should not change
            val existingScanResult = getScanById(userId, scanId)
            
            val existingScan = existingScanResult.getOrNull()
            if (existingScan == null) {
                return Result.failure(Exception("Scan record not found"))
            }
            
            // Create an updated scan history object that keeps the same imageUrl
            val updatedScan = existingScan.copy(
                overallScore = overallScore,
                verdict = verdict,
                analysisJson = analysisJson
                // imageUrl field is preserved from the existing scan
            )
            
            // Update the document in Firestore
            val userScanCollection = getUserScanHistoryCollection(userId)
            userScanCollection.document(scanId).set(updatedScan.toMap()).await()
            
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
} 