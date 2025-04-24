package com.example.toxitracker.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Utility class to manage the Gemini API key
 * This class uses DataStore to securely store the API key
 */
class GeminiApiManager(private val context: Context) {
    
    companion object {
        private val Context.dataStore by preferencesDataStore(name = "gemini_settings")
        private val API_KEY = stringPreferencesKey("gemini_api_key")
        
        // Default test API key - replace with your actual API key or leave empty
        // Ideally, you would get this from a secure backend service
        private const val DEFAULT_API_KEY = "AIzaSyAkN7fmeOkdmiFkfwev0sY5n-iBHcwQ1Ok"
    }
    
    // Get the stored API key as a Flow
    val apiKeyFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[API_KEY] ?: DEFAULT_API_KEY
        }
    
    // Save the API key to DataStore
    suspend fun saveApiKey(apiKey: String) {
        context.dataStore.edit { preferences ->
            preferences[API_KEY] = apiKey
        }
    }
    
    // Clear the API key from DataStore
    suspend fun clearApiKey() {
        context.dataStore.edit { preferences ->
            preferences.remove(API_KEY)
        }
    }
} 