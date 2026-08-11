package com.example.toxitracker.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Manager class to handle user health profile data
 * Uses DataStore for persistence
 */
class UserProfileManager(private val context: Context) {
    
    companion object {
        private val Context.dataStore by preferencesDataStore(name = "user_profile")
        
        // Keys for health profile data
        private val AGE = intPreferencesKey("age")
        private val GENDER = stringPreferencesKey("gender")
        private val HEALTH_CONDITIONS = stringSetPreferencesKey("health_conditions")
        private val ALLERGIES = stringSetPreferencesKey("allergies")
        private val DIETARY_PREFERENCES = stringSetPreferencesKey("dietary_preferences")
    }
    
    // Get user age
    val ageFlow: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[AGE] ?: 25 // Default age
        }
    
    // Get user gender
    val genderFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[GENDER] ?: ""
        }
    
    // Get user health conditions
    val healthConditionsFlow: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[HEALTH_CONDITIONS] ?: emptySet()
        }
    
    // Get user allergies
    val allergiesFlow: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[ALLERGIES] ?: emptySet()
        }
    
    // Get user dietary preferences
    val dietaryPreferencesFlow: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[DIETARY_PREFERENCES] ?: emptySet()
        }
    
    // Save user age
    suspend fun saveAge(age: Int) {
        context.dataStore.edit { preferences ->
            preferences[AGE] = age
        }
    }
    
    // Save user gender
    suspend fun saveGender(gender: String) {
        context.dataStore.edit { preferences ->
            preferences[GENDER] = gender
        }
    }
    
    // Save user health conditions
    suspend fun saveHealthConditions(conditions: Set<String>) {
        context.dataStore.edit { preferences ->
            preferences[HEALTH_CONDITIONS] = conditions
        }
    }
    
    // Save user allergies
    suspend fun saveAllergies(allergies: Set<String>) {
        context.dataStore.edit { preferences ->
            preferences[ALLERGIES] = allergies
        }
    }
    
    // Save user dietary preferences
    suspend fun saveDietaryPreferences(preferences: Set<String>) {
        context.dataStore.edit { mutablePreferences ->
            mutablePreferences[DIETARY_PREFERENCES] = preferences
        }
    }
    
    // Get formatted profile string for Gemini API
    suspend fun getFormattedProfileForGemini(): Flow<String> {
        return context.dataStore.data.map { preferences ->
            val age = preferences[AGE] ?: 25
            val gender = preferences[GENDER] ?: ""
            val healthConditions = preferences[HEALTH_CONDITIONS] ?: emptySet()
            val allergies = preferences[ALLERGIES] ?: emptySet()
            val dietPrefs = preferences[DIETARY_PREFERENCES] ?: emptySet()
            
            buildString {
                append("Age: $age")
                if (gender.isNotEmpty()) {
                    append(", Gender: $gender")
                }
                
                if (healthConditions.isNotEmpty()) {
                    append(", Health Conditions: ${healthConditions.joinToString(", ")}")
                }
                
                if (allergies.isNotEmpty()) {
                    append(", Allergies: ${allergies.joinToString(", ")}")
                }
                
                if (dietPrefs.isNotEmpty()) {
                    append(", Dietary Preferences: ${dietPrefs.joinToString(", ")}")
                }
            }
        }
    }
} 