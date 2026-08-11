package com.example.toxitracker

import android.Manifest
import android.content.DialogInterface
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.example.toxitracker.navigation.SetupNavGraph
import com.example.toxitracker.ui.theme.ToxiTrackerTheme
import com.example.toxitracker.utils.GoogleServicesHelper
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.android.gms.security.ProviderInstaller
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.GoogleApiAvailability
import java.io.File
import androidx.lifecycle.lifecycleScope
import com.example.toxitracker.repositories.SavedProductRepository
import kotlinx.coroutines.launch
import com.example.toxitracker.utils.LanguageManager
import kotlinx.coroutines.runBlocking
import java.util.*
import android.content.Context
import android.content.res.Configuration

class MainActivity : ComponentActivity(), ProviderInstaller.ProviderInstallListener {
    companion object {
        private const val TAG = "MainActivity"
        private const val ERROR_DIALOG_REQUEST_CODE = 1
    }
    
    private var retryProviderInstall = false
    
    // Permission launcher for camera
    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.d(TAG, "Camera permission granted!")
            // Create camera directories early
            createCameraDirectories()
        } else {
            Log.w(TAG, "Camera permission denied!")
            Toast.makeText(
                this,
                "Camera permission is needed to scan barcodes and take product photos",
                Toast.LENGTH_LONG
            ).show()
        }
    }
    
    // Permission launcher for multiple permissions
    private val multiplePermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            Log.d(TAG, "All requested permissions granted!")
            // Create camera directories early
            createCameraDirectories()
        } else {
            Log.w(TAG, "Some permissions were denied: $permissions")
            Toast.makeText(
                this,
                "Some permissions were denied. This may limit app functionality.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
    
    override fun attachBaseContext(newBase: Context) {
        try {
            // Create a temp LanguageManager just for getting the language
            val tempLanguageManager = LanguageManager(newBase)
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
            
            // Create a properly configured context
            val config = Configuration(newBase.resources.configuration)
            config.setLocale(locale)
            val context = newBase.createConfigurationContext(config)
            
            // Attach with the properly configured context
            super.attachBaseContext(context)
            
            Log.d(TAG, "Activity attachBaseContext with language: $language")
        } catch (e: Exception) {
            Log.e(TAG, "Error in attachBaseContext", e)
            super.attachBaseContext(newBase)
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Set up language before anything else (including super.onCreate)
        initializeLanguage()
        
        super.onCreate(savedInstanceState)
        
        // Request permissions early
        requestRequiredPermissions()
        
        // Create necessary directories for camera
        createCameraDirectories()
        
        // Migrate saved products data structure if needed
        migrateSavedProductsIfNeeded()
        
        // Initialize security provider
        initializeSecurityProvider()
        
        // Initialize Google Services to handle potential errors
        GoogleServicesHelper.initializeGoogleServices(this)
        
        // Check Google Play Services availability and show dialog if needed
        val googleApiAvailability = GoogleApiAvailability.getInstance()
        val resultCode = googleApiAvailability.isGooglePlayServicesAvailable(this)
        
        if (resultCode != com.google.android.gms.common.ConnectionResult.SUCCESS) {
            if (googleApiAvailability.isUserResolvableError(resultCode)) {
                // Show dialog to let user resolve the issue
                googleApiAvailability.getErrorDialog(this, resultCode, ERROR_DIALOG_REQUEST_CODE)?.show()
            } else {
                Log.e(TAG, "Google Play Services is not available and the error is not resolvable")
                Toast.makeText(
                    this,
                    "Google Play Services is not available on this device. Some features may not work properly.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
        
        // Initialize Google Sign-In options
        try {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestIdToken(getString(R.string.web_client_id))
                .build()
            GoogleSignIn.getClient(this, gso)
            
            // Log SHA certificate information for debugging
            GoogleServicesHelper.logPackageInfo(this)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Google Sign-In: ${e.message}", e)
        }
        
        // Set up UI
        enableEdgeToEdge()
        
        setContent {
            ToxiTrackerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    SetupNavGraph(navController = navController)
                }
            }
        }
    }
    
    private fun requestRequiredPermissions() {
        // Check and request camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "Requesting camera permission")
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        } else {
            Log.d(TAG, "Camera permission already granted")
        }
        
        // Request appropriate storage permissions based on Android version
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // For Android 13+ (API 33+)
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Requesting READ_MEDIA_IMAGES permission for Android 13+")
                multiplePermissionsLauncher.launch(arrayOf(Manifest.permission.READ_MEDIA_IMAGES))
            } else {
                Log.d(TAG, "READ_MEDIA_IMAGES permission already granted")
            }
        } else if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            // For older Android versions (API 28 and below)
            val storagePermissions = arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
            
            val allGranted = storagePermissions.all {
                ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
            }
            
            if (!allGranted) {
                Log.d(TAG, "Requesting storage permissions for older Android versions")
                multiplePermissionsLauncher.launch(storagePermissions)
            } else {
                Log.d(TAG, "Storage permissions already granted")
            }
        }
        // For Android 10-12 (API 29-32), no special permissions needed for app-specific storage
    }
    
    private fun createCameraDirectories() {
        try {
            // Create all possible camera directories to ensure they exist
            val directories = listOf(
                // App cache directory
                File(cacheDir, "camera_images"),
                
                // App files directory
                File(filesDir, "camera_images"),
                
                // External cache
                File(externalCacheDir, "camera_images"),
                
                // External files
                File(getExternalFilesDir(null), "camera_images"),
                
                // Legacy TempImages directory
                getExternalFilesDir("TempImages")
            )
            
            // Create all directories
            for (dir in directories) {
                if (dir != null && !dir.exists()) {
                    val success = dir.mkdirs()
                    Log.d(TAG, "Created directory ${dir.absolutePath}: $success")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error creating camera directories", e)
        }
    }
    
    private fun initializeSecurityProvider() {
        ProviderInstaller.installIfNeededAsync(this, this)
    }
    
    override fun onProviderInstallFailed(errorCode: Int, recoveryIntent: android.content.Intent?) {
        if (GoogleApiAvailability.getInstance().isUserResolvableError(errorCode)) {
            // The error is recoverable, show a dialog to update Google Play Services
            val cancelListener = DialogInterface.OnCancelListener {
                // User declined to install the updates
                Log.w(TAG, "User declined to install Google Play Services updates")
                retryProviderInstall = false
            }
            
            GoogleApiAvailability.getInstance().showErrorDialogFragment(
                this,
                errorCode,
                ERROR_DIALOG_REQUEST_CODE,
                cancelListener
            )
        } else {
            // The error is not recoverable, notify the user
            Log.e(TAG, "Security provider installation failed with code: $errorCode")
            Toast.makeText(
                this,
                "Security provider installation failed. Some features may not work properly.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
    
    override fun onProviderInstalled() {
        Log.d(TAG, "Security provider installed successfully")
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        // Handle the result of a Google Play Services resolution
        if (requestCode == ERROR_DIALOG_REQUEST_CODE) {
            // If the user chose to resolve the issue
            if (resultCode == RESULT_OK) {
                // Try again
                if (retryProviderInstall) {
                    initializeSecurityProvider()
                }
            } else {
                // User didn't resolve the issue
                Log.w(TAG, "Google Play Services resolution was not successful")
            }
        }
    }
    
    /**
     * Migrates saved products from top-level collection to user subcollections
     * This is needed due to a data structure change for better performance and organization
     */
    private fun migrateSavedProductsIfNeeded() {
        // Check if migration was already performed
        val prefs = getPreferences(MODE_PRIVATE)
        val wasMigrated = prefs.getBoolean("SAVED_PRODUCTS_MIGRATED", false)
        
        if (!wasMigrated) {
            Log.d(TAG, "Initiating saved products migration...")
            
            lifecycleScope.launch {
                try {
                    val repository = SavedProductRepository()
                    val result = repository.migrateDataToSubcollections()
                    
                    result.fold(
                        onSuccess = {
                            Log.d(TAG, "Saved products migration completed successfully")
                            // Mark migration as completed
                            prefs.edit().putBoolean("SAVED_PRODUCTS_MIGRATED", true).apply()
                        },
                        onFailure = { e ->
                            Log.e(TAG, "Failed to migrate saved products: ${e.message}", e)
                        }
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Error during saved products migration: ${e.message}", e)
                }
            }
        } else {
            Log.d(TAG, "Saved products migration already performed")
        }
    }
    
    // Update the initializeLanguage method
    private fun initializeLanguage() {
        try {
            Log.d(TAG, "Initializing language before UI creation")
            val application = application as ToxiTrackerApplication
            
            // Get language quickly using synchronous method
            val language = application.languageManager.getSelectedLanguageSync()
            LanguageManager.setCurrentLanguage(language)
            
            // Configure the activity's resources with the correct locale
            val locale = when (language) {
                LanguageManager.LANGUAGE_HINDI -> Locale(LanguageManager.LANGUAGE_HINDI)
                LanguageManager.LANGUAGE_MARATHI -> Locale(LanguageManager.LANGUAGE_MARATHI)
                LanguageManager.LANGUAGE_KANNADA -> Locale(LanguageManager.LANGUAGE_KANNADA)
                else -> Locale(LanguageManager.LANGUAGE_ENGLISH)
            }
            
            // Update resources configuration for this activity
            val config = resources.configuration
            config.setLocale(locale)
            resources.updateConfiguration(config, resources.displayMetrics)
            
            Log.d(TAG, "Activity language set to: $language")
            
            // Also verify with DataStore in background if time permits
            lifecycleScope.launch {
                try {
                    val savedLanguage = application.languageManager.getSelectedLanguage()
                    if (savedLanguage != language) {
                        Log.d(TAG, "Language differs between sync and async: updating to $savedLanguage")
                        LanguageManager.setCurrentLanguage(savedLanguage)
                        
                        // We won't recreate the activity here, but next launch will have correct language
                        application.languageManager.updateConfiguration(savedLanguage)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error verifying language from DataStore", e)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during language initialization", e)
        }
    }
}