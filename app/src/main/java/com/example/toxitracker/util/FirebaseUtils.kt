package com.example.toxitracker.util

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Utility functions for Firebase operations
 */
object FirebaseUtils {
    
    private const val TAG = "FirebaseUtils"
    
    /**
     * Check Firebase initialization
     * @param context Application context
     * @return Boolean indicating if Firebase is properly initialized
     */
    fun isFirebaseInitialized(context: Context): Boolean {
        return try {
            FirebaseApp.getInstance()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Firebase not initialized", e)
            false
        }
    }
    
    /**
     * Checks if Firebase Storage is properly initialized and accessible
     * @return Boolean indicating if Storage is working
     */
    suspend fun checkFirebaseStorage(): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val storage = FirebaseStorage.getInstance()
            
            // Get storage bucket info
            val bucketName = storage.reference.bucket
            Log.d(TAG, "Storage bucket name: $bucketName")
            
            // Try three different paths to find one that works
            val testPaths = listOf(
                "test_${UUID.randomUUID()}.txt",
                "test/test_${UUID.randomUUID()}.txt",
                "app_images/test_${UUID.randomUUID()}.txt"
            )
            
            var success = false
            
            for (path in testPaths) {
                try {
                    val testRef = storage.reference.child(path)
                    
                    // Try to upload a small test file
                    val testData = "Firebase Storage Test".toByteArray()
                    testRef.putBytes(testData).await()
                    
                    // Try to get download URL
                    val url = testRef.downloadUrl.await().toString()
                    Log.d(TAG, "Firebase Storage is working with path $path. Test URL: $url")
                    
                    // Clean up the test file
                    testRef.delete().await()
                    success = true
                    break
                } catch (e: Exception) {
                    Log.e(TAG, "Firebase Storage check failed for path $path", e)
                    // Continue to next path
                }
            }
            
            if (!success) {
                Log.e(TAG, "All Firebase Storage paths failed")
            }
            
            success
        } catch (e: Exception) {
            Log.e(TAG, "Firebase Storage check failed completely", e)
            false
        }
    }
    
    /**
     * Checks if Firebase Firestore is properly initialized and accessible
     * @return Boolean indicating if Firestore is working
     */
    suspend fun checkFirebaseFirestore(): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val db = FirebaseFirestore.getInstance()
            val testCollection = db.collection("test_collection")
            val testDoc = testCollection.document("test_${UUID.randomUUID()}")
            
            // Try to write a test document
            testDoc.set(mapOf("timestamp" to System.currentTimeMillis())).await()
            
            // Try to read it back
            val snapshot = testDoc.get().await()
            Log.d(TAG, "Firebase Firestore is working. Test doc exists: ${snapshot.exists()}")
            
            // Clean up
            testDoc.delete().await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Firebase Firestore check failed", e)
            false
        }
    }
    
    /**
     * Creates necessary storage directories to ensure they exist
     * @return Boolean indicating if the operation was successful
     */
    suspend fun ensureStorageDirectoriesExist(): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val storage = FirebaseStorage.getInstance()
            
            // List of directories to verify
            val directoriesToCheck = listOf(
                "products",
                "images",
                "app_images"
            )
            
            var success = false
            
            for (dir in directoriesToCheck) {
                try {
                    // Create a marker file in each directory to ensure it exists
                    val markerRef = storage.reference.child("$dir/.marker")
                    markerRef.putBytes(ByteArray(0)).await()
                    Log.d(TAG, "Ensured directory exists: $dir")
                    success = true
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to create directory: $dir", e)
                    // Continue to next directory
                }
            }
            
            success
        } catch (e: Exception) {
            Log.e(TAG, "Failed to ensure any storage directories exist", e)
            false
        }
    }
    
    /**
     * Gets the Firebase Storage bucket name
     * @return String bucket name or null if unavailable
     */
    fun getStorageBucketName(): String? {
        return try {
            val storage = FirebaseStorage.getInstance()
            val bucket = storage.reference.bucket
            Log.d(TAG, "Storage bucket: $bucket")
            bucket
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get storage bucket name", e)
            null
        }
    }
    
    /**
     * Checks if a URI can be uploaded to Firebase Storage
     * @param context Android context
     * @param uri URI to test
     * @return Boolean indicating if the upload is possible
     */
    suspend fun canUploadUri(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            // Check if URI is accessible
            val contentResolver = context.contentResolver
            contentResolver.openInputStream(uri)?.use {
                // Stream opened successfully, URI is accessible
            } ?: return@withContext false
            
            // Try Firebase upload
            val storage = FirebaseStorage.getInstance()
            val testRef = storage.reference.child("test_uploads/test_${UUID.randomUUID()}")
            
            // Upload a tiny part of the file
            val buffer = ByteArray(1024) // Just read first KB to test
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val bytesRead = stream.read(buffer)
                if (bytesRead > 0) {
                    val testData = buffer.copyOf(bytesRead.coerceAtMost(1024))
                    testRef.putBytes(testData).await()
                    testRef.delete().await()
                    return@withContext true
                }
            }
            
            false
        } catch (e: Exception) {
            Log.e(TAG, "URI upload test failed", e)
            false
        }
    }
} 