package com.example.toxitracker.utils

import android.content.Context
import android.content.res.Configuration
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

// DataStore extension for the Context
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "language_settings")

/**
 * LanguageManager - Utility class to manage the language settings and translations
 */
class LanguageManager(private val context: Context) {
    
    companion object {
        private const val TAG = "LanguageManager"
        private val LANGUAGE_KEY = stringPreferencesKey("selected_language")
        
        // SharedPreferences backup
        private const val PREFS_NAME = "language_settings_backup"
        private const val PREF_LANGUAGE_KEY = "selected_language"
        
        // Default language code (English)
        const val LANGUAGE_ENGLISH = "en"
        const val LANGUAGE_HINDI = "hi"
        const val LANGUAGE_MARATHI = "mr"
        const val LANGUAGE_KANNADA = "kn"
        
        // Map of supported languages
        val SUPPORTED_LANGUAGES = mapOf(
            LANGUAGE_ENGLISH to "English",
            LANGUAGE_HINDI to "Hindi",
            LANGUAGE_MARATHI to "Marathi",
            LANGUAGE_KANNADA to "Kannada"
        )
        
        // Static variable to store current language
        private var currentLanguage: String = LANGUAGE_ENGLISH
        
        // Get the current language code
        fun getCurrentLanguage(): String {
            return currentLanguage
        }
        
        // Set the current language code
        fun setCurrentLanguage(languageCode: String) {
            currentLanguage = languageCode
        }
    }
    
    // Language translators cache
    private val translators = mutableMapOf<String, Translator>()
    
    // Get the currently selected language code
    suspend fun getSelectedLanguage(): String {
        try {
            // Try to get from DataStore
            val language = context.dataStore.data.map { preferences ->
                preferences[LANGUAGE_KEY] ?: getLanguageFromSharedPrefs()
            }.first()
            
            // Save to SharedPreferences as backup
            saveLanguageToSharedPrefs(language)
            
            return language
        } catch (e: Exception) {
            Log.e(TAG, "Error reading from DataStore: ${e.message}")
            // Fallback to SharedPreferences
            return getLanguageFromSharedPrefs()
        }
    }
    
    // Get language synchronously for critical initialization
    fun getSelectedLanguageSync(): String {
        return try {
            // Try to get from SharedPreferences first (faster than DataStore)
            val sharedPrefsLanguage = getLanguageFromSharedPrefs()
            if (sharedPrefsLanguage != LANGUAGE_ENGLISH) {
                return sharedPrefsLanguage
            }
            
            // If no language in SharedPreferences, use the current static value
            // This will typically be LANGUAGE_ENGLISH if not yet initialized
            currentLanguage
        } catch (e: Exception) {
            Log.e(TAG, "Error getting language synchronously: ${e.message}")
            LANGUAGE_ENGLISH
        }
    }
    
    // Set the language code
    suspend fun setLanguage(languageCode: String) {
        if (languageCode in SUPPORTED_LANGUAGES.keys) {
            // Save to DataStore
            context.dataStore.edit { preferences ->
                preferences[LANGUAGE_KEY] = languageCode
            }
            
            // Save to SharedPreferences as backup
            saveLanguageToSharedPrefs(languageCode)
            
            // Update configuration
            updateConfiguration(languageCode)
            
            // Update static current language
            setCurrentLanguage(languageCode)
            
            Log.d(TAG, "Language set to: $languageCode")
        } else {
            Log.e(TAG, "Unsupported language code: $languageCode")
        }
    }
    
    // Get the language preferences flow
    fun getLanguageFlow(): Flow<String> {
        return context.dataStore.data.map { preferences ->
            preferences[LANGUAGE_KEY] ?: LANGUAGE_ENGLISH
        }
    }
    
    // Apply the language configuration to the context
    fun updateConfiguration(languageCode: String) {
        val locale = when (languageCode) {
            LANGUAGE_HINDI -> Locale(LANGUAGE_HINDI)
            LANGUAGE_MARATHI -> Locale(LANGUAGE_MARATHI)
            LANGUAGE_KANNADA -> Locale(LANGUAGE_KANNADA)
            else -> Locale(LANGUAGE_ENGLISH)
        }
        
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        context.resources.updateConfiguration(config, context.resources.displayMetrics)
    }
    
    // Apply the initial language configuration from saved preferences
    suspend fun applyLanguageFromPreferences() {
        val language = getSelectedLanguage()
        updateConfiguration(language)
        // Update static current language
        setCurrentLanguage(language)
        Log.d(TAG, "Applied language from preferences: $language")
    }
    
    // Get a translator for the specified language
    private fun getTranslator(sourceLanguage: String, targetLanguage: String): Translator {
        val key = "${sourceLanguage}_$targetLanguage"
        
        return translators.getOrPut(key) {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(getMLKitLanguageCode(sourceLanguage))
                .setTargetLanguage(getMLKitLanguageCode(targetLanguage))
                .build()
            
            Translation.getClient(options)
        }
    }
    
    // Convert language code to ML Kit language code
    private fun getMLKitLanguageCode(languageCode: String): String {
        return when (languageCode) {
            LANGUAGE_ENGLISH -> TranslateLanguage.ENGLISH
            LANGUAGE_HINDI -> TranslateLanguage.HINDI
            LANGUAGE_MARATHI -> TranslateLanguage.MARATHI
            LANGUAGE_KANNADA -> TranslateLanguage.KANNADA
            else -> TranslateLanguage.ENGLISH
        }
    }
    
    // Translate text using ML Kit
    suspend fun translateText(text: String, sourceLanguage: String, targetLanguage: String): String {
        // If languages are the same, return original text
        if (sourceLanguage == targetLanguage) return text
        
        return suspendCoroutine { continuation ->
            val translator = getTranslator(sourceLanguage, targetLanguage)
            
            // First ensure the translation model is downloaded
            translator.downloadModelIfNeeded()
                .addOnSuccessListener {
                    // Now translate the text
                    translator.translate(text)
                        .addOnSuccessListener { translatedText ->
                            continuation.resume(translatedText)
                        }
                        .addOnFailureListener { exception ->
                            Log.e(TAG, "Translation failed: ${exception.message}")
                            continuation.resume(text) // Return original text on failure
                        }
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Model download failed: ${exception.message}")
                    continuation.resume(text) // Return original text on failure
                }
        }
    }
    
    // Translate text to the currently selected language
    suspend fun translateToCurrentLanguage(text: String, sourceLanguage: String = LANGUAGE_ENGLISH): String {
        val targetLanguage = getSelectedLanguage()
        return translateText(text, sourceLanguage, targetLanguage)
    }
    
    // Clean up resources
    fun close() {
        translators.values.forEach { translator ->
            translator.close()
        }
        translators.clear()
    }
    
    // Add backup SharedPreferences methods
    private fun getLanguageFromSharedPrefs(): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(PREF_LANGUAGE_KEY, LANGUAGE_ENGLISH) ?: LANGUAGE_ENGLISH
    }
    
    private fun saveLanguageToSharedPrefs(language: String) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(PREF_LANGUAGE_KEY, language).apply()
        } catch (e: Exception) {
            Log.e(TAG, "Error saving to SharedPreferences: ${e.message}")
        }
    }
} 