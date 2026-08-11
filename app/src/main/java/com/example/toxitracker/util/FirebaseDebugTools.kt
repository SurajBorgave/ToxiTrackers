package com.example.toxitracker.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Debug tools for Firebase connectivity issues
 */
object FirebaseDebugTools {
    
    private const val TAG = "FirebaseDebugTools"
    
    /**
     * Run a complete Firebase diagnostic and return a detailed report
     * @param context Android Context
     * @return Diagnostic report as a string
     */
    suspend fun runDiagnostic(context: Context): String = withContext(Dispatchers.IO) {
        val report = StringBuilder()
        
        report.appendLine("=== Diagnostic Report ===")
        report.appendLine("Timestamp: ${System.currentTimeMillis()}")
        
        // Network connectivity check
        report.appendLine("\n== Network Connectivity ==")
        val networkStatus = checkNetworkConnectivity(context)
        report.appendLine("Network Available: $networkStatus")
        
        // Internet connectivity check
        report.appendLine("\n== Internet Connectivity ==")
        val internetStatus = checkInternetConnectivity()
        report.appendLine("Internet Reachable: $internetStatus")
        
        // ImageBB connectivity check
        report.appendLine("\n== ImageBB Service ==")
        val imageBBStatus = checkImageBBConnectivity()
        report.appendLine("ImageBB Service Reachable: $imageBBStatus")
        
        // Test ImageBB API
        if (imageBBStatus) {
            try {
                val connection = URL("https://api.imgbb.com/1/upload?key=41e1555b25352df695fa6ccf4b2ebeb4").openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                val responseCode = connection.responseCode
                report.appendLine("ImageBB API Test Response: $responseCode")
            } catch (e: Exception) {
                report.appendLine("ImageBB API Test Error: ${e.message}")
            }
        }
        
        // Firebase initialization check
        report.appendLine("\n== Firebase Initialization ==")
        try {
            val firebaseApp = FirebaseApp.getInstance()
            report.appendLine("Firebase Initialized: true")
            report.appendLine("Firebase App Name: ${firebaseApp.name}")
            report.appendLine("Firebase Options Set: ${firebaseApp.options != null}")
        } catch (e: Exception) {
            report.appendLine("Firebase Initialized: false")
            report.appendLine("Error: ${e.message}")
        }
        
        // Firebase Firestore check
        report.appendLine("\n== Firebase Firestore ==")
        try {
            val firestoreCheck = FirebaseUtils.checkFirebaseFirestore()
            report.appendLine("Firestore Access: $firestoreCheck")
        } catch (e: Exception) {
            report.appendLine("Firestore Check Error: ${e.message}")
        }
        
        // Firebase Configuration
        report.appendLine("\n== Google Services Configuration ==")
        try {
            val resources = context.resources
            val appId = resources.getIdentifier("google_app_id", "string", context.packageName)
            val apiKey = resources.getIdentifier("google_api_key", "string", context.packageName)
            
            report.appendLine("google_app_id exists: ${appId != 0}")
            report.appendLine("google_api_key exists: ${apiKey != 0}")
        } catch (e: Exception) {
            report.appendLine("Error checking config: ${e.message}")
        }
        
        report.appendLine("\n=== End of Diagnostic Report ===")
        
        // Log the entire report
        val reportString = report.toString()
        Log.d(TAG, reportString)
        
        return@withContext reportString
    }
    
    /**
     * Check if network is available
     * @param context Android Context
     * @return Boolean indicating if network is available
     */
    private fun checkNetworkConnectivity(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            networkInfo?.isConnected == true
        }
    }
    
    /**
     * Check if internet is reachable
     * @return Boolean indicating if internet is reachable
     */
    private suspend fun checkInternetConnectivity(): Boolean = withContext(Dispatchers.IO) {
        try {
            val connection = URL("https://firebase.google.com").openConnection() as HttpURLConnection
            connection.connectTimeout = 5000
            connection.connect()
            val responseCode = connection.responseCode
            responseCode == 200
        } catch (e: Exception) {
            Log.e(TAG, "Internet connectivity check failed", e)
            false
        }
    }
    
    /**
     * Check if ImageBB API is accessible
     * @return Boolean indicating if ImageBB is available
     */
    suspend fun checkImageBBConnectivity(): Boolean = withContext(Dispatchers.IO) {
        try {
            val connection = URL("https://api.imgbb.com/").openConnection() as HttpURLConnection
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.requestMethod = "GET"
            
            val responseCode = connection.responseCode
            Log.d(TAG, "ImageBB connectivity check - response code: $responseCode")
            
            // Any response from the server is good enough to know it's reachable
            return@withContext responseCode in 200..599
        } catch (e: Exception) {
            Log.e(TAG, "ImageBB connectivity check failed", e)
            return@withContext false
        }
    }
    
    /**
     * Gets Firebase project ID from configuration
     * @param context Android Context
     * @return Project ID or null if not found
     */
    fun getFirebaseProjectId(context: Context): String? {
        try {
            val resources = context.resources
            val projectId = resources.getIdentifier("project_id", "string", context.packageName)
            if (projectId != 0) {
                return resources.getString(projectId)
            }
            
            // Try to extract from firebase app
            val app = FirebaseApp.getInstance()
            val options = app.options
            if (options != null) {
                val json = JSONObject(options.toString())
                return json.optString("projectId")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting project ID", e)
        }
        return null
    }
} 