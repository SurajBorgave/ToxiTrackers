package com.example.toxitracker.utils

import android.content.Context
import android.content.pm.PackageManager
import android.util.Base64
import android.util.Log
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import java.security.MessageDigest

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
            return false
        }
        
        return true
    }
    
    /**
     * Log package information to help debug SHA certificate issues
     */
    private fun logPackageInfo(context: Context) {
        try {
            val packageInfo = context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNATURES
            )
            
            Log.d(TAG, "Package name: ${context.packageName}")
            
            for (signature in packageInfo.signatures) {
                val md = MessageDigest.getInstance("SHA-1")
                md.update(signature.toByteArray())
                val sha1 = Base64.encodeToString(md.digest(), Base64.NO_WRAP)
                Log.d(TAG, "SHA1: $sha1")
                
                val md256 = MessageDigest.getInstance("SHA-256")
                md256.update(signature.toByteArray())
                val sha256 = Base64.encodeToString(md256.digest(), Base64.NO_WRAP)
                Log.d(TAG, "SHA256: $sha256")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting package info", e)
        }
    }
    
    /**
     * Handle potential Google Play Services errors gracefully
     * This should be called early in the app initialization
     */
    fun initializeGoogleServices(context: Context) {
        // Check if Google Play Services are available
        val available = checkGooglePlayServicesAvailable(context)
        
        if (!available) {
            Log.w(TAG, "Google Play Services unavailable, some features may not work correctly")
        }
        
        // This helps update the security provider to prevent SSL issues
        try {
            // Try to update security provider
            val providerInstaller = Class.forName("com.google.android.gms.security.ProviderInstaller")
            val installIfNeededMethod = providerInstaller.getMethod("installIfNeeded", Context::class.java)
            installIfNeededMethod.invoke(null, context)
            Log.d(TAG, "Security provider updated successfully")
        } catch (e: Exception) {
            Log.w(TAG, "Failed to update security provider: ${e.message}")
        }
    }
} 