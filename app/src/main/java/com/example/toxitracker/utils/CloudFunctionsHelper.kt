package com.example.toxitracker.utils

import android.content.Context
import android.util.Log
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await

/**
 * Helper class for interacting with Firebase Cloud Functions
 */
object CloudFunctionsHelper {
    private const val TAG = "CloudFunctionsHelper"
    private val functions = FirebaseFunctions.getInstance()
    
    /**
     * Test the email sending functionality using Firebase Cloud Functions
     * @return A string describing the test result
     */
    suspend fun testEmailFunctionality(context: Context): String {
        return try {
            Log.d(TAG, "Testing email functionality with Cloud Functions")
            
            // Call our test function or the sendEmail function with a test flag
            val data = hashMapOf(
                "type" to "test",
                "email" to "test@example.com" // Use a test email or the app's email
            )
            
            val result = functions
                .getHttpsCallable("sendEmail")
                .call(data)
                .await()
            
            // Parse the result
            val resultMap = result.data as? Map<*, *>
            val success = resultMap?.get("success") as? Boolean ?: false
            val message = resultMap?.get("message") as? String ?: "No message returned"
            
            if (success) {
                "Email functionality is working correctly.\n\nFirebase Cloud Functions are properly configured to send emails."
            } else {
                "Email test failed: $message\n\nPlease check your Cloud Functions configuration."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error testing email functionality", e)
            "Failed to test email functionality: ${e.message}\n\n" +
                "This could be due to:\n" +
                "• Network connectivity issues\n" +
                "• Firebase Cloud Functions not properly deployed\n" +
                "• Email service configuration issues"
        }
    }
} 