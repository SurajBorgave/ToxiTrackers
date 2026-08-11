package com.example.toxitracker.util

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.toxitracker.models.ProductImages

/**
 * Utility functions for displaying product images
 */
object ImageDisplayUtil {
    
    private const val TAG = "ImageDisplayUtil"
    
    /**
     * Display an image from a URL or URI with error handling
     * @param imageUrl The URL or URI of the image to display
     * @param contentDescription Content description for accessibility
     * @param modifier Modifier for customizing the image
     * @param contentScale Content scaling strategy
     */
    @Composable
    fun ProductImage(
        imageUrl: Any?,
        contentDescription: String?,
        modifier: Modifier = Modifier,
        contentScale: ContentScale = ContentScale.Crop
    ) {
        if (imageUrl == null) {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                Text("No image available")
            }
            return
        }
        
        val context = LocalContext.current
        val imageRequest = buildImageRequest(context, imageUrl, contentDescription)
        
        SubcomposeAsyncImage(
            model = imageRequest,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        ) {
            when (painter.state) {
                is AsyncImagePainter.State.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is AsyncImagePainter.State.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Error loading image")
                    }
                }
                else -> SubcomposeAsyncImageContent()
            }
        }
    }
    
    /**
     * Build an image request with appropriate caching
     */
    private fun buildImageRequest(context: Context, imageUrl: Any, contentDescription: String?): ImageRequest {
        // Log the image URL for debugging
        Log.d(TAG, "Building image request for: $imageUrl")
        
        // If the imageUrl is a String, perform some validation and fixes
        val processedImageUrl = when (imageUrl) {
            is String -> {
                when {
                    // Handle common URL format issues
                    imageUrl.startsWith("//") -> {
                        val fixedUrl = "https:$imageUrl"
                        Log.d(TAG, "Fixed URL missing protocol: $fixedUrl")
                        fixedUrl
                    }
                    imageUrl.startsWith("www.") -> {
                        val fixedUrl = "https://$imageUrl"
                        Log.d(TAG, "Fixed URL missing protocol: $fixedUrl")
                        fixedUrl
                    }
                    !imageUrl.startsWith("http") && !imageUrl.startsWith("content://") && !imageUrl.startsWith("file://") -> {
                        Log.e(TAG, "URL does not have a valid protocol: $imageUrl")
                        imageUrl // Keep original but it will likely fail
                    }
                    else -> imageUrl
                }
            }
            else -> imageUrl
        }
        
        return ImageRequest.Builder(context)
            .data(processedImageUrl)
            .crossfade(true)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_report_image)
            .listener(
                onError = { _, result ->
                    Log.e(TAG, "Error loading image: $processedImageUrl - ${result.throwable.message}")
                    result.throwable.printStackTrace()
                },
                onSuccess = { _, _ ->
                    Log.d(TAG, "Successfully loaded image: $contentDescription from $processedImageUrl")
                }
            )
            .build()
    }
    
    /**
     * Get the appropriate image URL from ProductImages based on type
     * @param images ProductImages object
     * @param type Type of image to retrieve (product, ingredients, nutrition)
     * @return Image URL or null if not available
     */
    fun getImageUrlByType(images: ProductImages?, type: String): String? {
        if (images == null) return null
        
        return when (type.lowercase()) {
            "product" -> images.product
            "ingredients" -> images.ingredients
            "nutrition" -> images.nutrition
            else -> images.additional[type]
        }
    }
    
    /**
     * Convert a string URL to a Uri
     * @param url URL string
     * @return Uri object or null if invalid
     */
    fun urlToUri(url: String?): Uri? {
        if (url == null) return null
        return try {
            Uri.parse(url)
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing URL to URI: $url", e)
            null
        }
    }
} 