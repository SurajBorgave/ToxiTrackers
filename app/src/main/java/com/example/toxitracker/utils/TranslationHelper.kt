package com.example.toxitracker.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions

/**
 * A helper composable that automatically translates text to the current language
 */
@Composable
fun rememberTranslatedText(
    text: String,
    sourceLanguage: String = LanguageManager.LANGUAGE_ENGLISH
): String {
    val context = LocalContext.current
    val languageManager = remember { LanguageManager(context) }
    var translatedText by remember(text, sourceLanguage) { mutableStateOf(text) }
    val currentLanguage = LanguageManager.getCurrentLanguage()
    val shouldTranslate = currentLanguage != "en" && text.isNotBlank() && sourceLanguage != currentLanguage
    
    LaunchedEffect(text, sourceLanguage, currentLanguage) {
        if (shouldTranslate) {
            // Skip translation if text appears to be a placeholder or non-translatable content
            if (text.startsWith("{") || text.startsWith("[") || text.contains("%")) {
                translatedText = text
                return@LaunchedEffect
            }
            
            withContext(Dispatchers.IO) {
                try {
                    translatedText = languageManager.translateToCurrentLanguage(text, sourceLanguage)
                } catch (e: Exception) {
                    // If translation fails, use the original text
                    translatedText = text
                }
            }
        }
    }
    
    return translatedText
}

/**
 * Extension function to translate text in non-composable contexts
 */
suspend fun String.translate(
    context: android.content.Context,
    sourceLanguage: String = LanguageManager.LANGUAGE_ENGLISH,
    targetLanguage: String? = null
): String {
    val languageManager = LanguageManager(context)
    return if (targetLanguage != null) {
        languageManager.translateText(this, sourceLanguage, targetLanguage)
    } else {
        languageManager.translateToCurrentLanguage(this, sourceLanguage)
    }
}

/**
 * Composable function to translate text based on the current app language.
 * This is used for dynamic texts that need to be translated at runtime.
 * 
 * @param text The text to be translated
 * @return The translated text as a String
 */
@Composable
fun rememberTranslatedText(text: String): String {
    var translatedText by remember { mutableStateOf(text) }
    val currentLanguage = LanguageManager.getCurrentLanguage()
    val shouldTranslate = currentLanguage != "en" && text.isNotBlank()
    
    LaunchedEffect(text, currentLanguage) {
        if (shouldTranslate) {
            // Skip translation if text appears to be a placeholder or non-translatable content
            if (text.startsWith("{") || text.startsWith("[") || text.contains("%")) {
                translatedText = text
                return@LaunchedEffect
            }
            
            val options = when (currentLanguage) {
                "hi" -> TranslatorOptions.Builder()
                    .setSourceLanguage("en")
                    .setTargetLanguage("hi")
                    .build()
                "mr" -> TranslatorOptions.Builder()
                    .setSourceLanguage("en")
                    .setTargetLanguage("mr")
                    .build()
                "kn" -> TranslatorOptions.Builder()
                    .setSourceLanguage("en")
                    .setTargetLanguage("kn")
                    .build()
                else -> null
            }
            
            if (options != null) {
                val translator = Translation.getClient(options)
                
                try {
                    // Download translation model if needed
                    translator.downloadModelIfNeeded()
                        .addOnSuccessListener {
                            // Model downloaded successfully, now translate
                            translator.translate(text)
                                .addOnSuccessListener { result ->
                                    translatedText = result
                                }
                                .addOnFailureListener {
                                    // Translation failed, return original text
                                    translatedText = text
                                }
                        }
                        .addOnFailureListener {
                            // Model download failed, return original text
                            translatedText = text
                        }
                } catch (e: Exception) {
                    // Any exception, return original text
                    translatedText = text
                }
            }
        }
    }
    
    return translatedText
} 