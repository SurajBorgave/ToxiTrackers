package com.example.toxitracker.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Utility for uploading images to ImageBB
 */
object ImageBBUploadUtil {

    private const val TAG = "ImageBBUploadUtil"
    private const val API_KEY = "41e1555b25352df695fa6ccf4b2ebeb4"
    private const val UPLOAD_URL = "https://api.imgbb.com/1/upload"
    
    /**
     * Uploads an image to ImageBB
     * @param context Android context
     * @param imageUri URI of the image to upload
     * @param imageName Name for the uploaded image
     * @return URL of the uploaded image or null if failed
     */
    suspend fun uploadImage(context: Context, imageUri: Uri, imageName: String): String? = 
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Starting upload to ImageBB: $imageName")
                
                // Convert image to Base64
                val base64Image = convertImageToBase64(context, imageUri) ?: return@withContext null
                
                // Create connection
                val url = URL(UPLOAD_URL)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                
                // Build request body
                val postData = StringBuilder()
                    .append("key=").append(API_KEY)
                    .append("&image=").append(URLEncoder.encode(base64Image, "UTF-8"))
                    .append("&name=").append(URLEncoder.encode(imageName, "UTF-8"))
                    .toString()
                
                // Send request
                connection.outputStream.use { it.write(postData.toByteArray()) }
                
                // Get response
                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    
                    // Parse JSON response
                    val jsonResponse = JSONObject(response)
                    if (jsonResponse.getBoolean("success")) {
                        val data = jsonResponse.getJSONObject("data")
                        val imageUrl = data.getString("url")
                        val displayUrl = data.getString("display_url")
                        val deleteUrl = data.getString("delete_url")
                        
                        Log.d(TAG, "Upload successful. URL: $displayUrl, Delete URL: $deleteUrl")
                        return@withContext displayUrl // Return the display URL
                    } else {
                        Log.e(TAG, "Upload failed: ${jsonResponse.optString("error", "Unknown error")}")
                    }
                } else {
                    Log.e(TAG, "HTTP Error: $responseCode")
                }
                
                return@withContext null // Upload failed
            } catch (e: Exception) {
                Log.e(TAG, "Exception during upload", e)
                return@withContext null // Upload failed
            }
        }
    
    /**
     * Converts an image to Base64
     * @param context Android context
     * @param imageUri URI of the image
     * @return Base64 encoded string or null if failed
     */
    private suspend fun convertImageToBase64(context: Context, imageUri: Uri): String? = 
        withContext(Dispatchers.IO) {
            var inputStream: InputStream? = null
            val byteArrayOutputStream = ByteArrayOutputStream()
            
            try {
                // Open input stream from the content resolver
                inputStream = context.contentResolver.openInputStream(imageUri)
                if (inputStream == null) {
                    Log.e(TAG, "Failed to open input stream for image: $imageUri")
                    return@withContext null
                }
                
                // Load bitmap directly without checking bounds first since we can't reset the stream
                val bitmap = BitmapFactory.decodeStream(inputStream)
                
                // If bitmap is too large, scale it down
                val scaledBitmap = if (bitmap.width > 1024 || bitmap.height > 1024) {
                    val scale = Math.min(1024f / bitmap.width, 1024f / bitmap.height)
                    Bitmap.createScaledBitmap(
                        bitmap, 
                        (bitmap.width * scale).toInt(), 
                        (bitmap.height * scale).toInt(), 
                        true
                    )
                } else {
                    bitmap
                }
                
                // Compress bitmap to JPEG with moderate quality
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 85, byteArrayOutputStream)
                
                // Clean up bitmaps
                if (scaledBitmap != bitmap) {
                    scaledBitmap.recycle()
                }
                bitmap.recycle()
                
                // Convert to Base64
                val bytes = byteArrayOutputStream.toByteArray()
                val base64Image = Base64.encodeToString(bytes, Base64.DEFAULT)
                
                Log.d(TAG, "Successfully converted image to Base64 (${bytes.size} bytes)")
                return@withContext base64Image
            } catch (e: Exception) {
                Log.e(TAG, "Error converting image to Base64", e)
                return@withContext null
            } finally {
                // Clean up resources
                inputStream?.close()
                byteArrayOutputStream.close()
            }
        }
} 