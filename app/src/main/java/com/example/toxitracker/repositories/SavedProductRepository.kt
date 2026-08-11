package com.example.toxitracker.repositories

import android.util.Log
import com.example.toxitracker.models.SavedProduct
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import java.util.Date

/**
 * Repository for managing saved products
 */
class SavedProductRepository {
    private val db = Firebase.firestore
    private val TAG = "SavedProductRepository"
    
    // Update to use a subcollection under users instead of a separate collection
    private val usersCollection = "users"
    private val savedProductsSubcollection = "savedProducts"
    
    /**
     * Save a product for a user
     * @param userId The ID of the user
     * @param product The product to save
     * @return Result containing the saved product ID if successful, or an exception if failed
     */
    suspend fun saveProduct(userId: String, product: SavedProduct): Result<String> {
        return try {
            // Check if a product with this barcode and source type already exists for this user
            val query = db.collection(usersCollection)
                .document(userId)
                .collection(savedProductsSubcollection)
                .whereEqualTo("barcode", product.barcode)
                .whereEqualTo("sourceType", product.sourceType)
            
            // For comparison products, also check the compared barcode
            if (product.sourceType == "comparison" && !product.comparedWithBarcode.isNullOrEmpty()) {
                query.whereEqualTo("comparedWithBarcode", product.comparedWithBarcode)
            }
            
            val existingDocs = query.get().await()
            
            if (!existingDocs.isEmpty) {
                // Update existing document
                val docId = existingDocs.documents[0].id
                val productMap = product.copy(
                    id = docId,
                    userId = userId,
                    savedAt = Date() // Update saved date
                ).toMap()
                
                db.collection(usersCollection)
                    .document(userId)
                    .collection(savedProductsSubcollection)
                    .document(docId)
                    .update(productMap)
                    .await()
                
                Log.d(TAG, "Updated existing saved product with ID: $docId")
                return Result.success(docId)
            } else {
                // Create new document
                val productMap = product.copy(userId = userId).toMap()
                val docRef = db.collection(usersCollection)
                    .document(userId)
                    .collection(savedProductsSubcollection)
                    .add(productMap)
                    .await()
                
                Log.d(TAG, "Added new saved product with ID: ${docRef.id}")
                return Result.success(docRef.id)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error saving product: ${e.message}", e)
            return Result.failure(e)
        }
    }

    /**
     * Get a user's saved products
     * @param userId The ID of the user
     * @return Result containing a list of the user's saved products, or an exception if failed
     */
    suspend fun getUserSavedProducts(userId: String): Result<List<SavedProduct>> {
        return try {
            Log.d(TAG, "Fetching saved products for user $userId")
            // Use the subcollection path instead
            val querySnapshot = db.collection(usersCollection)
                .document(userId)
                .collection(savedProductsSubcollection)
                // We can now safely use orderBy since we're in a user-specific subcollection
                .orderBy("savedAt", Query.Direction.DESCENDING)
                .get()
                .await()
                
            Log.d(TAG, "Query returned ${querySnapshot.documents.size} documents")
            
            val products = querySnapshot.documents.map { doc ->
                try {
                    Log.d(TAG, "Processing document ${doc.id} with data: ${doc.data}")
                    SavedProduct.fromMap(doc.data as Map<String, Any>, doc.id)
                } catch (e: Exception) {
                    Log.e(TAG, "Error converting document ${doc.id} to SavedProduct: ${e.message}", e)
                    null
                }
            }.filterNotNull()
            
            Log.d(TAG, "Retrieved ${products.size} saved products for user $userId")
            Result.success(products)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting saved products: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    /**
     * Check if a product is saved by the user
     * @param userId The ID of the user
     * @param barcode The barcode of the product
     * @param comparedWithBarcode Optional - the barcode of the compared product if checking a comparison
     * @param sourceType The source type - "analysis" or "comparison"
     * @return Result containing a boolean indicating if the product is saved, or an exception if failed
     */
    suspend fun isProductSaved(
        userId: String, 
        barcode: String,
        comparedWithBarcode: String? = null,
        sourceType: String = "analysis"
    ): Result<Boolean> {
        return try {
            // Update to use subcollection path
            val query = db.collection(usersCollection)
                .document(userId)
                .collection(savedProductsSubcollection)
                .whereEqualTo("barcode", barcode)
                .whereEqualTo("sourceType", sourceType)
            
            // If checking a comparison, also match the compared barcode
            if (sourceType == "comparison" && !comparedWithBarcode.isNullOrEmpty()) {
                query.whereEqualTo("comparedWithBarcode", comparedWithBarcode)
            }
            
            val querySnapshot = query.get().await()
            Result.success(!querySnapshot.isEmpty)
        } catch (e: Exception) {
            Log.e(TAG, "Error checking if product is saved: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    /**
     * Remove a saved product for a user
     * @param userId The ID of the user
     * @param savedProductId The ID of the saved product to remove
     * @return Result indicating success or failure
     */
    suspend fun removeSavedProduct(userId: String, savedProductId: String): Result<Unit> {
        return try {
            // Update to use subcollection path - no need to verify ownership since it's in the user's subcollection
            db.collection(usersCollection)
                .document(userId)
                .collection(savedProductsSubcollection)
                .document(savedProductId)
                .delete()
                .await()
                
            Log.d(TAG, "Removed saved product with ID: $savedProductId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error removing saved product: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    /**
     * Toggle favorite status for a saved product
     * @param userId The ID of the user
     * @param savedProductId The ID of the saved product
     * @param isFavorite The new favorite status
     * @return Result indicating success or failure
     */
    suspend fun toggleFavorite(userId: String, savedProductId: String, isFavorite: Boolean): Result<Unit> {
        return try {
            // Update to use subcollection path
            db.collection(usersCollection)
                .document(userId)
                .collection(savedProductsSubcollection)
                .document(savedProductId)
                .update("isFavorite", isFavorite)
                .await()
                
            Log.d(TAG, "Updated favorite status for product $savedProductId to $isFavorite")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating favorite status: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    /**
     * Clear all saved products for a user
     * @param userId The ID of the user
     * @return Result indicating success or failure
     */
    suspend fun clearAllSavedProducts(userId: String): Result<Unit> {
        return try {
            // Update to use subcollection path
            val querySnapshot = db.collection(usersCollection)
                .document(userId)
                .collection(savedProductsSubcollection)
                .get()
                .await()
                
            // Delete each document in a batch
            val batch = db.batch()
            for (doc in querySnapshot.documents) {
                batch.delete(doc.reference)
            }
            
            batch.commit().await()
            Log.d(TAG, "Cleared all saved products for user $userId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing saved products: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    /**
     * Migrate existing saved products from top-level collection to user subcollections
     * This is a one-time operation that should be called when the app upgrades
     * @return Result indicating success or failure
     */
    suspend fun migrateDataToSubcollections(): Result<Unit> {
        return try {
            Log.d(TAG, "Starting migration of saved products to user subcollections")
            
            // Get all saved products from the old top-level collection
            val querySnapshot = db.collection("savedProducts").get().await()
            
            if (querySnapshot.isEmpty) {
                Log.d(TAG, "No saved products found to migrate")
                return Result.success(Unit)
            }
            
            Log.d(TAG, "Found ${querySnapshot.documents.size} saved products to migrate")
            
            // Group products by user ID
            val productsByUser = querySnapshot.documents.groupBy { doc -> 
                doc.getString("userId") ?: ""
            }
            
            // For each user, move their products to their subcollection
            for ((userId, docs) in productsByUser) {
                if (userId.isEmpty()) {
                    Log.w(TAG, "Skipping ${docs.size} products with empty userId")
                    continue
                }
                
                Log.d(TAG, "Migrating ${docs.size} products for user $userId")
                
                // Create a batch for each user (limit of 500 operations per batch)
                val batch = db.batch()
                var operationCount = 0
                
                for (doc in docs) {
                    val productData = doc.data ?: mapOf<String, Any>()
                    val productId = doc.id
                    
                    // Create a reference to the new document in the user's subcollection
                    val newDocRef = db.collection(usersCollection)
                        .document(userId)
                        .collection(savedProductsSubcollection)
                        .document(productId)
                    
                    // Add to batch
                    batch.set(newDocRef, productData)
                    
                    // Delete the old document
                    val oldDocRef = db.collection("savedProducts").document(productId)
                    batch.delete(oldDocRef)
                    
                    operationCount += 2 // One for set, one for delete
                    
                    if (operationCount >= 498) { // Leave room for error
                        // Commit batch and create a new one for remaining operations
                        batch.commit().await()
                        Log.d(TAG, "Committed batch with $operationCount operations")
                        operationCount = 0
                    }
                }
                
                // Commit any remaining operations
                if (operationCount > 0) {
                    batch.commit().await()
                    Log.d(TAG, "Committed final batch with $operationCount operations")
                }
            }
            
            Log.d(TAG, "Migration of saved products completed successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error during migration: ${e.message}", e)
            Result.failure(e)
        }
    }
} 