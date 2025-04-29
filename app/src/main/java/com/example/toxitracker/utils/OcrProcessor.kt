package com.example.toxitracker.utils

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.FileProvider
import androidx.core.net.toFile
import androidx.core.net.toUri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import com.google.android.gms.tasks.Task

/**
 * Extension function to handle Tasks as a suspending function
 */
suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { result ->
        continuation.resume(result)
    }
    addOnFailureListener { exception ->
        continuation.resumeWithException(exception)
    }
}

/**
 * Utility class to handle OCR processing using ML Kit's text recognition
 */
class OcrProcessor(private val context: Context) {
    
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    
    /**
     * Process an image from a URI and extract text using ML Kit
     */
    suspend fun processImage(imageUri: Uri): Text? {
        return try {
            val image = InputImage.fromFilePath(context, imageUri)
            val result = recognizer.process(image)
                .await()
            
            if (result != null) {
                Log.d("OcrProcessor", "Text recognition successful")
                result
            } else {
                Log.e("OcrProcessor", "Text recognition failed - result is null")
                null
            }
        } catch (e: Exception) {
            Log.e("OcrProcessor", "Error processing image", e)
            null
        }
    }
    
    /**
     * Create a URI for storing a temporary image from the camera
     */
    fun createImageUri(): Uri {
        // For Android 10 and above - using MediaStore
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "toxitracker_${System.currentTimeMillis()}")
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/ToxiTracker")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)!!
        } else {
            // For older Android versions - using FileProvider
            val imagesFolder = File(context.cacheDir, "images")
            if (!imagesFolder.exists()) {
                imagesFolder.mkdirs()
            }
            val file = File(imagesFolder, "toxitracker_${System.currentTimeMillis()}.jpg")
            
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        }
    }
    
    /**
     * Clean up temporary files
     */
    fun cleanUp(uri: Uri?) {
        uri?.let {
            try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    val contentValues = ContentValues().apply {
                        put(MediaStore.Images.Media.IS_PENDING, 0)
                    }
                    context.contentResolver.update(it, contentValues, null, null)
                } else {
                    // Delete temporary file
                    if (it.scheme == "file") {
                        it.toFile().delete()
                    } else {
                        Log.d("OcrProcessor", "Not a file URI, skipping deletion")
                    }
                }
            } catch (e: Exception) {
                Log.e("OcrProcessor", "Error cleaning up: ${e.message}")
            }
        }
    }
} 