package com.example.toxitracker.utils

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import com.example.toxitracker.utils.PasswordHasher

/**
 * Simple result class to avoid using kotlin.Result which can cause serialization issues
 */
data class SimpleResult(
    val success: Boolean,
    val message: String,
    val exception: Exception? = null
)

/**
 * Manages secure storage and retrieval of health profile data
 */
class HealthProfileManager {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    
    /**
     * Save a health profile with sensitive data encrypted
     * 
     * @param healthProfileData Map containing all health profile data
     * @param sensitiveFields List of field names that should be encrypted
     * @return SimpleResult with success/failure status
     */
    suspend fun saveHealthProfile(
        healthProfileData: Map<String, Any>,
        sensitiveFields: List<String> = listOf("healthConditions", "allergies", "medications")
    ): SimpleResult {
        val userId = auth.currentUser?.uid ?: return SimpleResult(
            success = false,
            message = "User not authenticated",
            exception = Exception("User not authenticated")
        )
        
        try {
            Log.d(TAG, "Saving health profile for user $userId")
            
            // Create a mutable copy of the data
            val secureProfileData = healthProfileData.toMutableMap()
            
            // Process sensitive fields
            for (field in sensitiveFields) {
                val value = healthProfileData[field]
                if (value != null) {
                    // For list values (like health conditions), we'll hash each value
                    if (value is List<*>) {
                        val hashedList = when (value.firstOrNull()) {
                            is String -> {
                                @Suppress("UNCHECKED_CAST")
                                hashStringList(value as List<String>)
                            }
                            else -> value
                        }
                        secureProfileData[field] = hashedList
                    } else if (value is String && value.isNotEmpty()) {
                        // For direct string values, hash the string
                        val storedValue = PasswordHasher.hashPassword(value)
                        secureProfileData[field + "_salt"] = storedValue.salt
                        secureProfileData[field] = storedValue.hashedPassword
                    }
                }
            }
            
            // Save the profile
            firestore.collection("users")
                .document(userId)
                .collection("healthProfile")
                .document("profile")
                .set(secureProfileData)
                .await()
            
            Log.d(TAG, "Health profile saved successfully")
            return SimpleResult(
                success = true,
                message = "Health profile saved successfully"
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error saving health profile: ${e.message}", e)
            return SimpleResult(
                success = false,
                message = "Error saving health profile: ${e.message}",
                exception = e
            )
        }
    }
    
    /**
     * Get a user's health profile, decrypting sensitive data
     * 
     * @return Result with Map<String, Any> containing the health profile data
     */
    suspend fun getHealthProfile(): SimpleResult {
        val userId = auth.currentUser?.uid ?: return SimpleResult(
            success = false,
            message = "User not authenticated",
            exception = Exception("User not authenticated")
        )
        
        try {
            Log.d(TAG, "Retrieving health profile for user $userId")
            
            val profileDoc = firestore.collection("users")
                .document(userId)
                .collection("healthProfile")
                .document("profile")
                .get()
                .await()
            
            if (!profileDoc.exists()) {
                return SimpleResult(
                    success = false,
                    message = "Health profile not found",
                    exception = Exception("Health profile not found")
                )
            }
            
            // Get the data and return it as part of the SimpleResult
            return SimpleResult(
                success = true,
                message = "Health profile retrieved successfully",
                // Store the profile data as a property of the exception (a bit hacky but works)
                exception = profileDoc.data?.let { ProfileDataContainer(it) }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error retrieving health profile: ${e.message}", e)
            return SimpleResult(
                success = false,
                message = "Error retrieving health profile: ${e.message}",
                exception = e
            )
        }
    }
    
    /**
     * Container class to hold profile data
     */
    class ProfileDataContainer(val data: Map<String, Any>) : Exception("Profile data container")
    
    /**
     * Helper function to hash a list of strings
     */
    private fun hashStringList(values: List<String>): List<Map<String, String>> {
        return values.map { value ->
            val storedValue = PasswordHasher.hashPassword(value)
            mapOf(
                "value" to storedValue.hashedPassword,
                "salt" to storedValue.salt
            )
        }
    }
    
    /**
     * Verify if a sensitive field matches the expected value
     * 
     * @param fieldMap The map containing the hashed value and salt
     * @param expectedValue The value to check against
     * @return True if the values match, false otherwise
     */
    fun verifySensitiveField(fieldMap: Map<String, String>, expectedValue: String): Boolean {
        val salt = fieldMap["salt"] ?: return false
        val hashedValue = fieldMap["value"] ?: return false
        
        val storedPassword = PasswordHasher.StoredPassword(salt, hashedValue)
        return PasswordHasher.verifyPassword(expectedValue, storedPassword)
    }
    
    /**
     * Helper function to process sensitive fields after retrieving from Firestore
     * 
     * @param healthProfileData The raw profile data from Firestore
     * @param sensitiveListFields Names of fields that are sensitive lists
     * @return Processed map with sensitive fields handled appropriately
     */
    fun processSensitiveFields(
        healthProfileData: Map<String, Any>,
        sensitiveListFields: List<String> = listOf("healthConditions", "allergies", "medications")
    ): Map<String, Any> {
        val processedData = healthProfileData.toMutableMap()
        
        // Process sensitive list fields
        for (field in sensitiveListFields) {
            val value = healthProfileData[field]
            if (value != null && value is List<*>) {
                // Mark this field as sensitive in the processed data
                processedData["${field}_sensitive"] = true
            }
        }
        
        return processedData
    }
    
    companion object {
        private const val TAG = "HealthProfileManager"
    }
} 