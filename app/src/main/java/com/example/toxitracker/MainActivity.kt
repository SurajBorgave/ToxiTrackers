package com.example.toxitracker

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.toxitracker.navigation.SetupNavGraph
import com.example.toxitracker.ui.theme.ToxiTrackerTheme
import com.example.toxitracker.utils.GoogleServicesHelper
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class MainActivity : ComponentActivity() {
    companion object {
        private const val TAG = "MainActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Google Services to handle potential errors
        try {
            GoogleServicesHelper.initializeGoogleServices(this)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Google Services", e)
            // Continue anyway - the app should work without Google Services
        }
        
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
}