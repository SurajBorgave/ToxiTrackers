package com.example.toxitracker.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.toxitracker.models.NewProductSubmission
import com.example.toxitracker.models.ProductImages
import com.example.toxitracker.util.ImageBBUploadUtil
import com.example.toxitracker.util.ImageUploadUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID
import java.util.NoSuchElementException

/**
 * Repository for handling new product submissions
 */
class ProductSubmissionRepository(private val context: Context) {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    private val productSubmissionsCollection = "product_submissions"
    private val productsCollection = "products"
    
    /**
     * Submit a new product to the database
     * @param submission The product submission data
     * @param productImageUri URI for the product image
     * @param ingredientsImageUri URI for the ingredients list image
     * @param nutritionImageUri URI for the nutrition table image
     * @return Result containing success status or exception
     */
    suspend fun submitNewProduct(
        submission: NewProductSubmission,
        productImageUri: Uri?,
        ingredientsImageUri: Uri?,
        nutritionImageUri: Uri?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // Get current user
            val userId = auth.currentUser?.uid ?: "anonymous_user"
            
            // First save the product data to Firestore without image URLs
            val productRef = db.collection(productsCollection).document(submission.barcode)
            
            // Initial product data without images
            val initialProductData = mapOf(
                "barcode" to submission.barcode,
                "name" to submission.name,
                "brand" to submission.brand,
                "category" to submission.category,
                "quantity" to submission.quantity,
                "ingredients" to submission.ingredients,
                "nutritionalInfo" to submission.nutritionalInfo,
                "healthScore" to submission.healthScore,
                "allergens" to submission.allergens,
                "additives" to submission.additives,
                "labels" to submission.labels,
                "dietaryType" to submission.dietaryType.name,
                "notRecommendedFor" to submission.notRecommendedFor,
                "certifications" to submission.certifications,
                "servingInfo" to mapOf(
                    "size" to submission.servingInfo.size,
                    "unit" to submission.servingInfo.unit
                ),
                "userSubmitted" to true,
                "submittedBy" to userId,
                "submissionTime" to System.currentTimeMillis(),
                "hasImages" to (productImageUri != null || ingredientsImageUri != null || nutritionImageUri != null),
                "images" to emptyMap<String, String>(),
                "imageUrls" to emptyList<String>(),
                "lastUpdated" to System.currentTimeMillis()
            )
            
            // Save the initial data
            productRef.set(initialProductData).await()
            Log.d("ProductSubmissionRepo", "Saved initial product data to Firestore")
            
            // Try to upload images if available using ImageBB instead of Firebase Storage
            var productImageUrl: String? = null
            var ingredientsImageUrl: String? = null
            var nutritionImageUrl: String? = null
            
            try {
                // Upload images to ImageBB and get URLs
                productImageUrl = productImageUri?.let { 
                    uploadImageToImageBB(it, "product_${submission.barcode}")
                }
                ingredientsImageUrl = ingredientsImageUri?.let { 
                    uploadImageToImageBB(it, "ingredients_${submission.barcode}")
                }
                nutritionImageUrl = nutritionImageUri?.let { 
                    uploadImageToImageBB(it, "nutrition_${submission.barcode}")
                }
                
                // If any images were uploaded, update the Firestore document with URLs
                if (productImageUrl != null || ingredientsImageUrl != null || nutritionImageUrl != null) {
                    val imageUpdates = mutableMapOf<String, Any>()
                    
                    // Add individual image URLs for backward compatibility
                    productImageUrl?.let { imageUpdates["imageUrl"] = it }
                    ingredientsImageUrl?.let { imageUpdates["ingredientsImageUrl"] = it }
                    nutritionImageUrl?.let { imageUpdates["nutritionImageUrl"] = it }
                    
                    // Create a ProductImages object
                    val productImages = ProductImages(
                        product = productImageUrl,
                        ingredients = ingredientsImageUrl,
                        nutrition = nutritionImageUrl,
                        lastUpdated = System.currentTimeMillis()
                    )
                    
                    // Add the images map to the updates
                    imageUpdates["images"] = productImages.toMap()
                    imageUpdates["imageUrls"] = productImages.getAllImageUrls()
                    imageUpdates["lastUpdated"] = productImages.lastUpdated
                    
                    // Update the product document with image URLs
                    productRef.update(imageUpdates).await()
                    Log.d("ProductSubmissionRepo", "Updated product with image URLs from ImageBB: ${productImages.getAllImageUrls().size} images")
                }
            } catch (e: Exception) {
                // Log the error but continue with the submission
                Log.e("ProductSubmissionRepo", "Error uploading images to ImageBB, continuing without them", e)
            }
            
            // Create submission object with image URLs and user ID for complete record
            val finalSubmission = submission.copy(
                productImageUri = productImageUrl,
                ingredientsImageUri = ingredientsImageUrl,
                nutritionImageUri = nutritionImageUrl,
                userId = userId
            )
            
            // Save to submissions collection as well
            val docRef = db.collection(productSubmissionsCollection).document()
            docRef.set(finalSubmission).await()
            
            Log.d("ProductSubmissionRepo", "Product submitted successfully: ${submission.barcode}")
            Result.success(submission.barcode)
        } catch (e: Exception) {
            Log.e("ProductSubmissionRepo", "Error submitting product", e)
            Result.failure(e)
        }
    }
    
    /**
     * Check if a product already exists in the database
     * @param barcode The product barcode
     * @return Result containing boolean indicating if the product exists
     */
    suspend fun checkProductExists(barcode: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val document = db.collection(productsCollection).document(barcode).get().await()
            Result.success(document.exists())
        } catch (e: Exception) {
            Log.e("ProductSubmissionRepo", "Error checking product existence", e)
            Result.failure(e)
        }
    }
    
    /**
     * Get a product by barcode including all image URLs
     * @param barcode The product barcode
     * @return Result containing a map of product data or failure
     */
    suspend fun getProductWithImages(barcode: String): Result<Map<String, Any>> = withContext(Dispatchers.IO) {
        try {
            val documentSnapshot = db.collection(productsCollection).document(barcode).get().await()
            
            if (!documentSnapshot.exists()) {
                // Return an empty map with exists=false instead of throwing exception
                val emptyResult = mutableMapOf<String, Any>()
                emptyResult["barcode"] = barcode
                emptyResult["exists"] = false
                emptyResult["name"] = "Product Not Found"
                emptyResult["brand"] = "Unknown"
                return@withContext Result.success(emptyResult)
            }
            
            val productData = documentSnapshot.data
                ?: return@withContext Result.failure(NoSuchElementException("Product data is null"))
            
            // Get and convert images data
            val imagesMap = productData["images"] as? Map<*, *>
            val productImages = ProductImages.fromMap(imagesMap)
            
            // Log the available image URLs
            Log.d("ProductSubmissionRepo", "Retrieved product images - " +
                    "Main: ${productImages.product != null}, " +
                    "Ingredients: ${productImages.ingredients != null}, " +
                    "Nutrition: ${productImages.nutrition != null}, " +
                    "Total images: ${productImages.getAllImageUrls().size}")
            
            // Add the parsed images to the product data
            val result = productData.toMutableMap()
            result["parsedImages"] = productImages
            result["exists"] = true  // Add exists flag
            
            return@withContext Result.success(result)
        } catch (e: Exception) {
            Log.e("ProductSubmissionRepo", "Error fetching product with images", e)
            return@withContext Result.failure(e)
        }
    }
    
    /**
     * Get product images by barcode
     * @param barcode The product barcode
     * @return Result containing a ProductImages object or failure
     */
    suspend fun getProductImages(barcode: String): Result<ProductImages> = withContext(Dispatchers.IO) {
        try {
            val documentSnapshot = db.collection(productsCollection).document(barcode).get().await()
            
            if (!documentSnapshot.exists()) {
                return@withContext Result.failure(NoSuchElementException("Product not found with barcode: $barcode"))
            }
            
            // Get the images map and convert to ProductImages
            val imagesMap = documentSnapshot.get("images") as? Map<*, *>
            val productImages = ProductImages.fromMap(imagesMap)
            
            // If no structured images map exists, try the legacy fields
            if (productImages.getAllImageUrls().isEmpty()) {
                val productImageUrl = documentSnapshot.getString("imageUrl")
                val ingredientsImageUrl = documentSnapshot.getString("ingredientsImageUrl")
                val nutritionImageUrl = documentSnapshot.getString("nutritionImageUrl")
                
                // Create a ProductImages object from legacy fields
                if (productImageUrl != null || ingredientsImageUrl != null || nutritionImageUrl != null) {
                    val legacyImages = ProductImages(
                        product = productImageUrl,
                        ingredients = ingredientsImageUrl,
                        nutrition = nutritionImageUrl,
                        lastUpdated = documentSnapshot.getLong("lastUpdated") ?: System.currentTimeMillis()
                    )
                    return@withContext Result.success(legacyImages)
                }
            }
            
            return@withContext Result.success(productImages)
        } catch (e: Exception) {
            Log.e("ProductSubmissionRepo", "Error fetching product images", e)
            return@withContext Result.failure(e)
        }
    }
    
    /**
     * Upload an image to ImageBB
     * @param imageUri URI of the image to upload
     * @param imageName Name for the uploaded image
     * @return URL of the uploaded image or null if failed
     */
    private suspend fun uploadImageToImageBB(imageUri: Uri, imageName: String): String? = 
        withContext(Dispatchers.IO) {
            try {
                // Generate a unique name for the image
                val uniqueId = UUID.randomUUID().toString().take(8)
                val timestamp = System.currentTimeMillis()
                val fullImageName = "${imageName}_${timestamp}_$uniqueId"
                
                Log.d("ProductSubmissionRepo", "Uploading image to ImageBB: $fullImageName")
                
                // Use ImageBB utility to handle the upload
                val imageUrl = ImageBBUploadUtil.uploadImage(context, imageUri, fullImageName)
                
                if (imageUrl != null) {
                    Log.d("ProductSubmissionRepo", "Successfully uploaded image to ImageBB: $imageUrl")
                    return@withContext imageUrl
                } else {
                    Log.e("ProductSubmissionRepo", "Failed to upload image to ImageBB")
                    return@withContext null
                }
            } catch (e: Exception) {
                Log.e("ProductSubmissionRepo", "Error uploading to ImageBB", e)
                return@withContext null
            }
        }
} 