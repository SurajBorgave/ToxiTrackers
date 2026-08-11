package com.example.toxitracker

import android.app.Application
import android.util.Log
import com.example.toxitracker.utils.GoogleServicesHelper
import com.example.toxitracker.utils.LanguageManager
import com.google.android.gms.security.ProviderInstaller
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import android.os.Handler
import android.os.Looper
import com.google.android.gms.auth.api.Auth
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.GoogleApiClient
import kotlinx.coroutines.runBlocking
import java.util.Locale
import android.content.Context
import android.content.res.Configuration

/**
 * Main application class for ToxiTrackers
 */
class ToxiTrackerApplication : Application() {
    
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val mainHandler = Handler(Looper.getMainLooper())
    
    // Language manager instance
    lateinit var languageManager: LanguageManager
        private set
    
    override fun attachBaseContext(base: Context) {
        // Create a temporary LanguageManager just for getting the language
        val tempLanguageManager = LanguageManager(base)
        val language = tempLanguageManager.getSelectedLanguageSync()
        
        // Set the static language variable early
        LanguageManager.setCurrentLanguage(language)
        
        // Set locale before attaching base context
        val locale = when (language) {
            LanguageManager.LANGUAGE_HINDI -> Locale(LanguageManager.LANGUAGE_HINDI)
            LanguageManager.LANGUAGE_MARATHI -> Locale(LanguageManager.LANGUAGE_MARATHI) 
            LanguageManager.LANGUAGE_KANNADA -> Locale(LanguageManager.LANGUAGE_KANNADA)
            else -> Locale(LanguageManager.LANGUAGE_ENGLISH)
        }
        
        Locale.setDefault(locale)
        
        // Create context with the correct locale
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        val context = base.createConfigurationContext(config)
        
        // Now attach with the configured context
        super.attachBaseContext(context)
    }
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize language manager and settings synchronously before anything else
        initializeLanguageSynchronously()
        
        // Initialize security provider early (before any network calls)
        initializeSecurityProvider()
        
        // Initialize Firebase
        initializeFirebase()
        
        // Run diagnostics in the background
        applicationScope.launch(Dispatchers.IO) {
            runFirebaseDiagnostics()
        }
        
        // Initialize early API connection with a slight delay to avoid ANR
        mainHandler.postDelayed({
            initializeEarlyGoogleApiClient()
        }, 1000)
    }
    
    /**
     * Initialize language settings synchronously to ensure correct language is set
     * before any UI components are created
     */
    private fun initializeLanguageSynchronously() {
        try {
            // Initialize language manager
            languageManager = LanguageManager(this)
            
            // Get language synchronously first (this is fast, using SharedPreferences)
            val quickLanguage = languageManager.getSelectedLanguageSync()
            LanguageManager.setCurrentLanguage(quickLanguage)
            
            // Configure application-wide locale based on quick language
            val locale = when (quickLanguage) {
                LanguageManager.LANGUAGE_HINDI -> Locale(LanguageManager.LANGUAGE_HINDI)
                LanguageManager.LANGUAGE_MARATHI -> Locale(LanguageManager.LANGUAGE_MARATHI)
                LanguageManager.LANGUAGE_KANNADA -> Locale(LanguageManager.LANGUAGE_KANNADA)
                else -> Locale(LanguageManager.LANGUAGE_ENGLISH)
            }
            
            Locale.setDefault(locale)
            
            // Update application's resources configuration
            val config = resources.configuration
            config.setLocale(locale)
            resources.updateConfiguration(config, resources.displayMetrics)
            
            Log.d(TAG, "Application language initialized quickly to: $quickLanguage")
            
            // Then also check DataStore in background for the definitive language setting
            applicationScope.launch {
                try {
                    val savedLanguage = languageManager.getSelectedLanguage()
                    if (savedLanguage != quickLanguage) {
                        // If different from quick language, update everything
                        LanguageManager.setCurrentLanguage(savedLanguage)
                        languageManager.updateConfiguration(savedLanguage)
                        Log.d(TAG, "Application language updated from DataStore to: $savedLanguage")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error checking DataStore language", e)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize language synchronously", e)
            // Fallback to English if there's an error
            LanguageManager.setCurrentLanguage(LanguageManager.LANGUAGE_ENGLISH)
        }
    }
    
    /**
     * Initialize an early Google API client to ensure proper package verification
     * This should help prevent the "Unknown calling package name" error
     */
    private fun initializeEarlyGoogleApiClient() {
        try {
            Log.d(TAG, "Initializing early Google API client")
            
            // Create a reference outside the callbacks
            var apiClient: GoogleApiClient? = null
            
            // Create a basic GoogleApiClient to force package verification to happen
            apiClient = GoogleApiClient.Builder(this)
                .addApi(Auth.GOOGLE_SIGN_IN_API)
                .addOnConnectionFailedListener { result ->
                    Log.w(TAG, "Early API client connection failed: ${result.errorMessage}")
                }
                .addConnectionCallbacks(object : GoogleApiClient.ConnectionCallbacks {
                    override fun onConnected(bundle: android.os.Bundle?) {
                        Log.d(TAG, "Early API client connected successfully")
                        
                        // Also initialize Google Sign-In to ensure proper setup
                        try {
                            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                                .requestEmail()
                                .build()
                            GoogleSignIn.getClient(applicationContext, gso)
                            Log.d(TAG, "Early Google Sign-In client initialized")
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to initialize early Google Sign-In client", e)
                        }
                        
                        // Disconnect after successful connection
                        apiClient?.disconnect()
                    }
                    
                    override fun onConnectionSuspended(cause: Int) {
                        Log.w(TAG, "Early API client connection suspended: $cause")
                    }
                })
                .build()
            
            // Connect the client
            apiClient.connect()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize early Google API client", e)
        }
    }
    
    /**
     * Initialize security provider early to prevent SSL/authentication errors
     */
    private fun initializeSecurityProvider() {
        try {
            // Update security provider synchronously to avoid issues in later operations
            ProviderInstaller.installIfNeeded(this)
            Log.d(TAG, "Security provider updated successfully")
            
            // Initialize Google Services helper
            GoogleServicesHelper.initializeGoogleServices(this)
            
            // Log SHA certificate for Firebase console registration
            applicationScope.launch(Dispatchers.IO) {
                GoogleServicesHelper.logPackageInfo(this@ToxiTrackerApplication)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to update security provider synchronously: ${e.message}")
            
            // Try async installation as fallback
            try {
                ProviderInstaller.installIfNeededAsync(this, object : ProviderInstaller.ProviderInstallListener {
                    override fun onProviderInstallFailed(errorCode: Int, intent: android.content.Intent?) {
                        Log.e(TAG, "Async security provider installation failed with code: $errorCode")
                    }
                    
                    override fun onProviderInstalled() {
                        Log.d(TAG, "Async security provider installed successfully")
                        
                        // Initialize Google Services helper after security provider is installed
                        GoogleServicesHelper.initializeGoogleServices(this@ToxiTrackerApplication)
                        
                        // Log SHA certificate for Firebase console registration
                        applicationScope.launch(Dispatchers.IO) {
                            GoogleServicesHelper.logPackageInfo(this@ToxiTrackerApplication)
                        }
                    }
                })
            } catch (fallbackException: Exception) {
                Log.e(TAG, "Both sync and async security provider installation failed", fallbackException)
            }
        }
    }
    
    /**
     * Initialize Firebase with fallback options if needed
     */
    private fun initializeFirebase() {
        try {
            // Check if Firebase is already initialized
            try {
                FirebaseApp.getInstance()
                Log.d(TAG, "Firebase already initialized")
            } catch (e: Exception) {
                // If not initialized with google-services.json, try manual initialization
                Log.w(TAG, "Firebase not initialized automatically, trying manual initialization")
                
                // This will only be used if google-services.json is missing
                val options = FirebaseOptions.Builder()
                    .setApplicationId("1:309141643017:android:f35baca909fe2e2b9e7dd8")
                    .setApiKey("AIzaSyBJqGo1PJoSGlNJv6ArUS9apWH-j6qWUB0")
                    .setProjectId("toxitrackers")
                    .setStorageBucket("toxitrackers.firebasestorage.app")
                    .build()
                
                try {
                    FirebaseApp.initializeApp(this, options)
                    Log.d(TAG, "Firebase manually initialized")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to initialize Firebase manually", e)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during Firebase initialization", e)
        }
    }
    
    /**
     * Run diagnostics for Firebase services
     */
    private fun runFirebaseDiagnostics() {
        try {
            // Log the Google Play Services version and SHA fingerprints
            GoogleServicesHelper.logPackageInfo(this)
            
            // Check if Google Sign-In is properly configured
            val webClientId = getString(R.string.web_client_id)
            if (webClientId.isEmpty() || webClientId.contains("placeholder")) {
                Log.e(TAG, "web_client_id is not properly configured")
            } else {
                Log.d(TAG, "web_client_id is configured: $webClientId")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error running diagnostics", e)
        }
    }
    
    companion object {
        private const val TAG = "ToxiTrackerApp"
    }
} 