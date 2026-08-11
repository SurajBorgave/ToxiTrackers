package com.example.toxitracker.utils

import android.content.Context
import android.content.pm.PackageManager
import android.util.Base64
import android.util.Log
import com.example.toxitracker.R
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.security.ProviderInstaller
import com.google.android.gms.auth.api.Auth
import com.google.android.gms.common.api.GoogleApiClient
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Helper class to handle Google Play Services issues
 */
object GoogleServicesHelper {
    private const val TAG = "GoogleServicesHelper"
    
    /**
     * Check if Google Play Services are available and properly configured
     * @return true if available, false otherwise
     */
    fun checkGooglePlayServicesAvailable(context: Context): Boolean {
        val googleApiAvailability = GoogleApiAvailability.getInstance()
        val resultCode = googleApiAvailability.isGooglePlayServicesAvailable(context)
        
        if (resultCode != ConnectionResult.SUCCESS) {
            Log.e(TAG, "Google Play Services not available: ${googleApiAvailability.getErrorString(resultCode)}")
            
            // Log the available package info and certificate hash to help debug
            logPackageInfo(context)
            
            // Try to resolve if possible
            if (googleApiAvailability.isUserResolvableError(resultCode)) {
                Log.d(TAG, "Google Play Services error is user resolvable")
            }
            
            return false
        }
        
        return true
    }
    
    /**
     * Log package information to help debug SHA certificate issues
     * This outputs the SHA-1 and SHA-256 fingerprints for registration in Firebase console
     */
    fun logPackageInfo(context: Context) {
        try {
            val packageInfo = context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNATURES
            )
            
            Log.d(TAG, "Package name: ${context.packageName}")
            Log.d(TAG, "Firebase Registration Fingerprints (add these to Firebase console):")
            
            for (signature in packageInfo.signatures) {
                // SHA-1 fingerprint
                try {
                    val md = MessageDigest.getInstance("SHA-1")
                    md.update(signature.toByteArray())
                    val sha1Bytes = md.digest()
                    val sha1Hex = bytesToHex(sha1Bytes)
                    val sha1Formatted = sha1Hex.chunked(2).joinToString(":")
                    Log.d(TAG, "SHA1 (formatted for Firebase): $sha1Formatted")
                } catch (e: NoSuchAlgorithmException) {
                    Log.e(TAG, "SHA-1 algorithm not available", e)
                }
                
                // SHA-256 fingerprint
                try {
                    val md256 = MessageDigest.getInstance("SHA-256")
                    md256.update(signature.toByteArray())
                    val sha256Bytes = md256.digest()
                    val sha256Hex = bytesToHex(sha256Bytes)
                    val sha256Formatted = sha256Hex.chunked(2).joinToString(":")
                    Log.d(TAG, "SHA256 (formatted for Firebase): $sha256Formatted")
                } catch (e: NoSuchAlgorithmException) {
                    Log.e(TAG, "SHA-256 algorithm not available", e)
                }
            }
            
            // Also log Google Play Services package info if possible
            try {
                val gmsPackageInfo = context.packageManager.getPackageInfo(
                    "com.google.android.gms",
                    0
                )
                Log.d(TAG, "Google Play Services version: ${gmsPackageInfo.versionName} (${gmsPackageInfo.versionCode})")
            } catch (e: Exception) {
                Log.w(TAG, "Could not get Google Play Services package info: ${e.message}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting package info", e)
        }
    }
    
    private fun bytesToHex(bytes: ByteArray): String {
        val hexChars = "0123456789abcdef".toCharArray()
        val result = StringBuilder(bytes.size * 2)
        
        for (byte in bytes) {
            val i = byte.toInt() and 0xff
            result.append(hexChars[i shr 4])
            result.append(hexChars[i and 0x0f])
        }
        
        return result.toString()
    }
    
    /**
     * Handle potential Google Play Services errors gracefully
     * This should be called early in the app initialization
     */
    fun initializeGoogleServices(context: Context) {
        Log.d(TAG, "Initializing Google Services")
        
        // Check if Google Play Services are available
        val available = checkGooglePlayServicesAvailable(context)
        
        if (!available) {
            Log.w(TAG, "Google Play Services unavailable, some features may not work correctly")
            try {
                // Try to resolve Google Play Services issues
                val googleApiAvailability = GoogleApiAvailability.getInstance()
                val resultCode = googleApiAvailability.isGooglePlayServicesAvailable(context)
                
                if (googleApiAvailability.isUserResolvableError(resultCode)) {
                    Log.d(TAG, "Google Play Services issue is user-resolvable")
                    // We don't try to resolve it here, but the app should handle this when needed
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error checking Google Play Services: ${e.message}")
            }
        }
        
        // Update security provider synchronously
        try {
            ProviderInstaller.installIfNeeded(context)
            Log.d(TAG, "Security provider updated successfully")
        } catch (e: Exception) {
            Log.w(TAG, "Failed to update security provider: ${e.message}")
            
            // Try async installation as fallback
            try {
                ProviderInstaller.installIfNeededAsync(context, object : ProviderInstaller.ProviderInstallListener {
                    override fun onProviderInstallFailed(errorCode: Int, intent: android.content.Intent?) {
                        Log.e(TAG, "Async security provider installation failed with code: $errorCode")
                        if (intent != null) {
                            Log.d(TAG, "Resolution intent available for error code: $errorCode")
                        }
                    }
                    
                    override fun onProviderInstalled() {
                        Log.d(TAG, "Async security provider installed successfully")
                    }
                })
            } catch (fallbackException: Exception) {
                Log.e(TAG, "Both sync and async security provider installation failed", fallbackException)
            }
        }
        
        // Always log the SHA fingerprints to make them easy to find in logcat
        logPackageInfo(context)
        
        // Initialize a dummy Google API client to force proper package verification
        try {
            initializeApiClientEarly(context)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize early API client: ${e.message}")
        }
        
        // Verify web client ID configuration
        try {
            val clientId = context.getString(R.string.web_client_id)
            if (clientId.isEmpty() || clientId.contains("placeholder")) {
                Log.e(TAG, "Invalid web_client_id configuration in strings.xml")
            } else {
                Log.d(TAG, "Web client ID configuration verified: ${clientId.take(10)}...")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error verifying web client ID: ${e.message}")
        }
    }
    
    /**
     * Initialize a Google API client early to establish package verification
     * This helps prevent the "Unknown calling package name" error
     */
    private fun initializeApiClientEarly(context: Context) {
        try {
            val latch = CountDownLatch(1)
            var apiClient: GoogleApiClient? = null
            
            // Build and connect to a basic GoogleApiClient without any special permissions
            // This forces the package verification to happen early
            apiClient = GoogleApiClient.Builder(context)
                .addApi(Auth.GOOGLE_SIGN_IN_API)
                .addOnConnectionFailedListener { result ->
                    Log.w(TAG, "Early API client connection failed: ${result.errorMessage}")
                    latch.countDown()
                }
                .addConnectionCallbacks(object : GoogleApiClient.ConnectionCallbacks {
                    override fun onConnected(bundle: android.os.Bundle?) {
                        Log.d(TAG, "Early API client connected successfully")
                        latch.countDown()
                    }
                    
                    override fun onConnectionSuspended(cause: Int) {
                        Log.w(TAG, "Early API client connection suspended: $cause")
                        latch.countDown()
                    }
                })
                .build()
            
            // Connect in a background thread
            Thread {
                try {
                    apiClient.connect()
                    // Wait for up to 5 seconds for the connection
                    latch.await(5, TimeUnit.SECONDS)
                    
                    // Disconnect after we're done - we just needed to establish the connection once
                    if (apiClient.isConnected) {
                        Log.d(TAG, "Disconnecting early API client after successful connection")
                        apiClient.disconnect()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error with early API client connection", e)
                }
            }.start()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize early API client", e)
        }
    }
    
    /**
     * Checks if the security exception is related to SHA certificate mismatch or other common Google Sign-In issues
     */
    fun isSecurityExceptionDueToSHA(exception: Exception): Boolean {
        val message = exception.message ?: ""
        
        // Get status code for ApiException to provide more specific info
        val statusCode = if (exception is ApiException) {
            exception.statusCode
        } else {
            -1
        }
        
        // Log the exception details for debugging
        Log.e(TAG, "Analyzing Google Sign-In exception (code=$statusCode): $message")
        
        // Connection issues (ERR_CONNECTION_CLOSED often indicates a network issue)
        if (message.contains("ERR_CONNECTION_CLOSED", ignoreCase = true) ||
            message.contains("NETWORK_ERROR", ignoreCase = true) ||
            statusCode == 7 || // NETWORK_ERROR
            statusCode == 17) { // API_NOT_CONNECTED
            Log.e(TAG, "Network connectivity issue detected with Google Sign-In")
            return false // These are network issues, not SHA issues
        }
        
        return (exception is SecurityException || 
                exception is ApiException) && 
               (message.contains("Unknown calling package", ignoreCase = true) || 
                message.contains("calling package name", ignoreCase = true) ||
                message.contains("not have oauth2:", ignoreCase = true) ||
                message.contains("DEVELOPER_ERROR", ignoreCase = true) ||
                message.contains("requires developer authentication", ignoreCase = true) ||
                statusCode == 10 || // DEVELOPER_ERROR
                statusCode == 16)   // SIGN_IN_FAILED
    }
    
    /**
     * Provides error message with instructions when a security exception occurs
     */
    fun getSecurityExceptionAdvice(): String {
        return "Authentication failed: SHA certificate mismatch or incorrect OAuth configuration. " +
               "Please make sure you've added the correct SHA-1 and SHA-256 fingerprints " +
               "to your Firebase console project settings for this specific build variant. " +
               "Also verify that the web_client_id is correct in strings.xml. " +
               "Check the logs for the required fingerprints."
    }
    
    /**
     * Get the project's package name
     */
    fun getPackageName(context: Context): String {
        return context.packageName
    }
} 