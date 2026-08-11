package com.example.toxitracker.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Utility for image capture and selection
 */
object ImageCaptureUtil {
    
    private const val TAG = "ImageCaptureUtil"
    
    /**
     * Remember image pickers for camera and gallery
     */
    @Composable
    fun rememberImagePickers(
        context: Context,
        onImageCaptured: (Uri) -> Unit
    ): ImagePickers {
        val localContext = LocalContext.current
        
        // Create a temporary file for the camera photo
        val tempCameraImageUri = remember {
            createTempImageUri(context)
        }
        
        // Log the URI for debugging
        tempCameraImageUri?.let {
            Log.d(TAG, "Created temp camera URI: $it")
        } ?: Log.e(TAG, "Failed to create temp camera URI")
        
        // Camera launcher
        val cameraLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { success ->
            Log.d(TAG, "Camera result: success=$success, uri=$tempCameraImageUri")
            if (success) {
                tempCameraImageUri?.let { uri ->
                    try {
                        // Verify the image exists and has content
                        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        if (bytes != null && bytes.isNotEmpty()) {
                            Log.d(TAG, "Captured image at URI: $uri, size: ${bytes.size} bytes")
                            onImageCaptured(uri)
                        } else {
                            Log.e(TAG, "Image capture failed - file is empty: $uri")
                            Toast.makeText(context, "Failed to capture image", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error reading captured image: $uri", e)
                        Toast.makeText(context, "Error reading captured image", Toast.LENGTH_SHORT).show()
                    }
                } ?: run {
                    Log.e(TAG, "No image URI available after capture")
                    Toast.makeText(context, "Failed to save captured image", Toast.LENGTH_SHORT).show()
                }
            } else {
                Log.w(TAG, "Camera capture was not successful")
            }
        }
        
        // Gallery launcher
        val galleryLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            Log.d(TAG, "Gallery result: uri=$uri")
            uri?.let { 
                try {
                    // Verify the image can be read
                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    if (bytes != null && bytes.isNotEmpty()) {
                        Log.d(TAG, "Selected image from gallery: $uri, size: ${bytes.size} bytes")
                        onImageCaptured(uri)
                    } else {
                        Log.e(TAG, "Gallery selection failed - file is empty: $uri")
                        Toast.makeText(context, "Failed to read selected image", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error reading gallery image: $uri", e)
                    Toast.makeText(context, "Error reading selected image", Toast.LENGTH_SHORT).show()
                }
            } ?: Log.w(TAG, "No image selected from gallery")
        }
        
        return remember(cameraLauncher, galleryLauncher, tempCameraImageUri) {
            ImagePickers(
                cameraLauncher = cameraLauncher,
                galleryLauncher = galleryLauncher,
                tempCameraImageUri = tempCameraImageUri,
                context = localContext
            )
        }
    }
    
    /**
     * Check if camera is available on device
     */
    fun isCameraAvailable(context: Context): Boolean {
        val packageManager = context.packageManager
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        return intent.resolveActivity(packageManager) != null
    }
    
    /**
     * Create a temporary URI for storing a camera image
     */
    private fun createTempImageUri(context: Context): Uri? {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "JPEG_${timeStamp}_${System.nanoTime()}"
        
        try {
            // Try multiple storage locations in order of preference
            val storageLocations = listOf(
                // First try internal cache dir - most reliable
                Pair(context.cacheDir, "files-path"),
                // Then try external cache dir
                Pair(context.externalCacheDir, "external-cache-path"),
                // Then try app's external files dir 
                Pair(context.getExternalFilesDir(null), "external-files-path")
            )
            
            // Try each location until one works
            for ((directory, pathType) in storageLocations) {
                if (directory == null || !directory.exists()) {
                    continue
                }
                
                try {
                    // Create a temp directory inside if needed
                    val imageDir = File(directory, "camera_images")
                    if (!imageDir.exists()) {
                        if (!imageDir.mkdirs()) {
                            Log.w(TAG, "Failed to create directory: ${imageDir.absolutePath}")
                            continue
                        }
                    }
                    
                    // Create the temporary file
                    val imageFile = File(imageDir, "$imageFileName.jpg")
                    if (imageFile.createNewFile()) {
                        Log.d(TAG, "Created temp file in $pathType: ${imageFile.absolutePath}")
                        
                        // Get the authority from the manifest
                        val authority = "${context.packageName}.provider"
                        Log.d(TAG, "Using FileProvider authority: $authority")
                        
                        val uri = FileProvider.getUriForFile(
                            context,
                            authority,
                            imageFile
                        )
                        Log.d(TAG, "Successfully created URI for temp file: $uri")
                        return uri
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to create temp file in $pathType directory", e)
                    // Continue to next storage option
                }
            }
            
            // If all previous attempts failed, try the most basic approach
            val fallbackFile = File.createTempFile(
                imageFileName, ".jpg", context.cacheDir
            )
            Log.d(TAG, "Fallback: Using cache directory: ${fallbackFile.absolutePath}")
            
            return FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                fallbackFile
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create temp image URI after all attempts", e)
            return null
        }
    }
}

/**
 * Holds the image capture and gallery launchers plus temp URI
 */
data class ImagePickers(
    val cameraLauncher: androidx.activity.result.ActivityResultLauncher<Uri>,
    val galleryLauncher: androidx.activity.result.ActivityResultLauncher<String>,
    val tempCameraImageUri: Uri?,
    val context: Context
) {
    fun launchCamera() {
        Log.d("ImageCaptureUtil", "Launching camera with URI: $tempCameraImageUri")
        tempCameraImageUri?.let { uri ->
            try {
                if (ImageCaptureUtil.isCameraAvailable(context)) {
                    cameraLauncher.launch(uri)
                } else {
                    Log.e("ImageCaptureUtil", "Camera is not available on this device")
                    Toast.makeText(context, "Camera is not available on this device", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("ImageCaptureUtil", "Error launching camera", e)
                Toast.makeText(context, "Error launching camera: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } ?: run {
            Log.e("ImageCaptureUtil", "Cannot launch camera - URI is null")
            Toast.makeText(context, "Cannot launch camera - storage error", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun launchGallery() {
        Log.d("ImageCaptureUtil", "Launching gallery picker")
        try {
            galleryLauncher.launch("image/*")
        } catch (e: Exception) {
            Log.e("ImageCaptureUtil", "Error launching gallery", e)
            Toast.makeText(context, "Error launching gallery: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
} 