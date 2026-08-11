package com.example.toxitracker.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.toxitracker.models.CommonNutritionalValues
import com.example.toxitracker.models.DietaryType
import com.example.toxitracker.models.NewProductSubmission
import com.example.toxitracker.models.NutritionalValue
import com.example.toxitracker.models.ProductSubmissionStep
import com.example.toxitracker.models.ServingInfo
import com.example.toxitracker.repository.ProductSubmissionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers

/**
 * ViewModel for managing the product submission process
 */
class ProductSubmissionViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = ProductSubmissionRepository(application.applicationContext)
    
    // Current state of the submission form
    var productSubmission by mutableStateOf(NewProductSubmission())
        private set
    
    // Current step in the submission process
    var currentStep by mutableStateOf<ProductSubmissionStep>(ProductSubmissionStep.BARCODE_ENTRY)
        private set
    
    // Track whether product already exists
    var productExists by mutableStateOf(false)
        private set
    
    // Loading state
    var isLoading by mutableStateOf(false)
        private set
    
    // Image URIs for product, ingredients, and nutrition photos
    var productImageUri by mutableStateOf<Uri?>(null)
        private set
    
    var ingredientsImageUri by mutableStateOf<Uri?>(null)
        private set
    
    var nutritionImageUri by mutableStateOf<Uri?>(null)
        private set
    
    // Nutritional values being edited
    var nutritionalValues by mutableStateOf<List<NutritionalValue>>(CommonNutritionalValues.values)
        private set
    
    // Serving size information
    var servingSize by mutableStateOf("")
        private set
    
    var servingUnit by mutableStateOf("g")
        private set
    
    var isPer100g by mutableStateOf(true)
        private set
    
    // Selected tags for allergens, additives, and labels
    var selectedAllergens by mutableStateOf<List<String>>(emptyList())
        private set
    
    var selectedAdditives by mutableStateOf<List<String>>(emptyList())
        private set
    
    var selectedLabels by mutableStateOf<List<String>>(emptyList())
        private set
    
    // Health score
    private var _healthScore by mutableStateOf(0)
    val healthScore: Int get() = _healthScore
    
    // Submission status
    private val _submissionStatus = MutableStateFlow<SubmissionStatus>(SubmissionStatus.Idle)
    val submissionStatus: StateFlow<SubmissionStatus> = _submissionStatus.asStateFlow()
    
    // Dietary type
    var dietaryType by mutableStateOf(DietaryType.NOT_SPECIFIED)
        private set
    
    // Not recommended for groups
    var selectedNotRecommendedGroups by mutableStateOf<List<String>>(emptyList())
        private set
    
    // Certifications
    var selectedCertifications by mutableStateOf<List<String>>(emptyList())
        private set
    
    /**
     * Sets the product barcode and checks if it already exists
     */
    fun setBarcode(barcode: String) {
        Log.d("ProductSubmissionVM", "setBarcode called with: $barcode (Previous value: ${productSubmission.barcode})")
        productSubmission = productSubmission.copy(barcode = barcode)
        Log.d("ProductSubmissionVM", "After update, productSubmission.barcode = ${productSubmission.barcode}")
        
        // Skip database check if barcode is "manual"
        if (barcode == "manual") {
            productExists = false
            return
        }
        
        // Set loading state to true before checking
        isLoading = true
        
        viewModelScope.launch {
            try {
                val result = repository.checkProductExists(barcode)
                if (result.isSuccess) {
                    productExists = result.getOrNull() ?: false
                    if (productExists) {
                        Log.d("ProductSubmissionVM", "Product with barcode $barcode already exists")
                    }
                }
            } catch (e: Exception) {
                Log.e("ProductSubmissionVM", "Error checking if product exists", e)
            } finally {
                // Set loading state back to false when check is complete
                isLoading = false
            }
        }
    }
    
    /**
     * Sets the basic product information
     */
    fun setBasicInfo(name: String, brand: String, category: String, quantity: String) {
        productSubmission = productSubmission.copy(
            name = name,
            brand = brand,
            category = category,
            quantity = quantity
        )
    }
    
    /**
     * Sets the ingredients list
     */
    fun setIngredients(ingredients: String) {
        productSubmission = productSubmission.copy(ingredients = ingredients)
    }
    
    /**
     * Sets a product image URI
     */
    fun setProductImage(uri: Uri?) {
        productImageUri = uri
    }
    
    /**
     * Sets an ingredients image URI
     */
    fun setIngredientsImage(uri: Uri?) {
        ingredientsImageUri = uri
    }
    
    /**
     * Sets a nutrition image URI
     */
    fun setNutritionImage(uri: Uri?) {
        nutritionImageUri = uri
    }
    
    /**
     * Updates a nutritional value
     */
    fun updateNutritionalValue(index: Int, value: String) {
        val updatedList = nutritionalValues.toMutableList()
        updatedList[index] = updatedList[index].copy(value = value)
        nutritionalValues = updatedList
    }
    
    /**
     * Updates the per100g flag for all nutritional values
     */
    fun updatePer100g(per100g: Boolean) {
        isPer100g = per100g
        nutritionalValues = nutritionalValues.map { it.copy(per100g = per100g) }
    }
    
    /**
     * Updates the serving size
     */
    fun updateServingSize(size: String) {
        servingSize = size
    }
    
    /**
     * Updates the serving unit
     */
    fun updateServingUnit(unit: String) {
        servingUnit = unit
    }
    
    /**
     * Collects nutritional values into a map
     */
    fun collectNutritionalInfo(): Map<String, String> {
        return nutritionalValues
            .filter { it.value.isNotEmpty() }
            .associate { 
                val prefix = if (it.per100g) "per 100${if (servingUnit == "ml") "ml" else "g"}" else "per serving"
                "${it.name} (${it.unit}, $prefix)" to it.value 
            }
    }
    
    /**
     * Updates the dietary type
     * This was causing a platform declaration clash with the auto-generated setter
     * from the dietaryType property, so it's now commented out.
     */
    // fun setDietaryType(type: DietaryType) {
    //     dietaryType = type
    // }
    
    /**
     * Internal method for dietary type updates
     */
    fun updateDietaryType(type: DietaryType) {
        dietaryType = type
    }
    
    /**
     * Toggles a not recommended group
     */
    fun toggleNotRecommendedGroup(group: String) {
        selectedNotRecommendedGroups = if (selectedNotRecommendedGroups.contains(group)) {
            selectedNotRecommendedGroups - group
        } else {
            selectedNotRecommendedGroups + group
        }
    }
    
    /**
     * Toggles a certification
     */
    fun toggleCertification(certification: String) {
        selectedCertifications = if (selectedCertifications.contains(certification)) {
            selectedCertifications - certification
        } else {
            selectedCertifications + certification
        }
    }
    
    /**
     * Prepares the complete product submission
     */
    fun prepareSubmission(): NewProductSubmission {
        return productSubmission.copy(
            nutritionalInfo = collectNutritionalInfo(),
            healthScore = healthScore,
            allergens = selectedAllergens,
            additives = selectedAdditives,
            labels = selectedLabels,
            dietaryType = dietaryType,
            notRecommendedFor = selectedNotRecommendedGroups,
            certifications = selectedCertifications,
            servingInfo = ServingInfo(servingSize, servingUnit)
        )
    }
    
    /**
     * Toggles an allergen selection
     */
    fun toggleAllergen(allergen: String) {
        selectedAllergens = if (selectedAllergens.contains(allergen)) {
            selectedAllergens - allergen
        } else {
            selectedAllergens + allergen
        }
    }
    
    /**
     * Toggles an additive selection
     */
    fun toggleAdditive(additive: String) {
        selectedAdditives = if (selectedAdditives.contains(additive)) {
            selectedAdditives - additive
        } else {
            selectedAdditives + additive
        }
    }
    
    /**
     * Toggles a label selection
     */
    fun toggleLabel(label: String) {
        selectedLabels = if (selectedLabels.contains(label)) {
            selectedLabels - label
        } else {
            selectedLabels + label
        }
    }
    
    /**
     * Sets the health score
     */
    fun setHealthScore(score: Int) {
        _healthScore = score
    }
    
    /**
     * Move to the next step in the submission process
     */
    fun nextStep() {
        currentStep = when (currentStep) {
            ProductSubmissionStep.BARCODE_ENTRY -> ProductSubmissionStep.BASIC_INFO
            ProductSubmissionStep.BASIC_INFO -> ProductSubmissionStep.PHOTOS
            ProductSubmissionStep.PHOTOS -> ProductSubmissionStep.INGREDIENTS
            ProductSubmissionStep.INGREDIENTS -> ProductSubmissionStep.NUTRITIONAL_INFO
            ProductSubmissionStep.NUTRITIONAL_INFO -> ProductSubmissionStep.ADDITIONAL_INFO
            ProductSubmissionStep.ADDITIONAL_INFO -> ProductSubmissionStep.REVIEW
            ProductSubmissionStep.REVIEW -> ProductSubmissionStep.REVIEW // Stay on review
        }
    }
    
    /**
     * Move to the previous step in the submission process
     */
    fun previousStep() {
        currentStep = when (currentStep) {
            ProductSubmissionStep.BARCODE_ENTRY -> ProductSubmissionStep.BARCODE_ENTRY // Stay on first step
            ProductSubmissionStep.BASIC_INFO -> ProductSubmissionStep.BARCODE_ENTRY
            ProductSubmissionStep.PHOTOS -> ProductSubmissionStep.BASIC_INFO
            ProductSubmissionStep.INGREDIENTS -> ProductSubmissionStep.PHOTOS
            ProductSubmissionStep.NUTRITIONAL_INFO -> ProductSubmissionStep.INGREDIENTS
            ProductSubmissionStep.ADDITIONAL_INFO -> ProductSubmissionStep.NUTRITIONAL_INFO
            ProductSubmissionStep.REVIEW -> ProductSubmissionStep.ADDITIONAL_INFO
        }
    }
    
    /**
     * Submits the product
     */
    fun submitProduct() {
        viewModelScope.launch {
            try {
                _submissionStatus.value = SubmissionStatus.Submitting
                isLoading = true
                
                // Check Firebase connectivity but continue even if it fails
                val firebaseCheck = checkFirebaseSilently()
                
                // Prepare final submission with current data
                val finalSubmission = prepareSubmission()
                
                // Call repository to submit the product
                val result = repository.submitNewProduct(
                    finalSubmission,
                    productImageUri,
                    ingredientsImageUri,
                    nutritionImageUri
                )
                
                // Handle the result
                result.fold(
                    onSuccess = { productId ->
                        _submissionStatus.value = SubmissionStatus.Success(productId)
                    },
                    onFailure = { error ->
                        val errorMessage = when {
                            error.message?.contains("storage") == true -> 
                                "Product information saved but images could not be uploaded. Try adding images later."
                            !firebaseCheck -> 
                                "Limited connectivity detected. Product saved but images might not be available."
                            else -> 
                                error.message ?: "Unknown error"
                        }
                        _submissionStatus.value = SubmissionStatus.Error(errorMessage)
                    }
                )
            } catch (e: Exception) {
                Log.e("ProductSubmissionViewModel", "Error submitting product", e)
                _submissionStatus.value = SubmissionStatus.Error(e.message ?: "Unknown error")
            } finally {
                isLoading = false
            }
        }
    }
    
    /**
     * Checks Firebase connectivity silently without showing errors
     */
    private suspend fun checkFirebaseSilently(): Boolean {
        try {
            // Check if Firebase is initialized
            val isInitialized = com.example.toxitracker.util.FirebaseUtils.isFirebaseInitialized(getApplication())
            if (!isInitialized) {
                Log.e("ProductSubmissionViewModel", "Firebase is not properly initialized")
                return false
            }
            
            // First check if Firestore is accessible - this is essential for basic functionality
            val firestoreCheck = com.example.toxitracker.util.FirebaseUtils.checkFirebaseFirestore()
            if (!firestoreCheck) {
                Log.e("ProductSubmissionViewModel", "Firebase Firestore is not accessible")
                return false
            }
            
            // Check ImageBB connectivity if there are images to upload
            if (productImageUri != null || ingredientsImageUri != null || nutritionImageUri != null) {
                val canUpload = checkImageBBConnectivity()
                if (!canUpload) {
                    Log.e("ProductSubmissionViewModel", "Cannot connect to ImageBB service")
                    return false
                }
            }
            
            // If we've made it here, Firebase and ImageBB are working as needed
            return true
        } catch (e: Exception) {
            Log.e("ProductSubmissionViewModel", "Error checking Firebase silently", e)
            return false
        }
    }
    
    /**
     * Checks if ImageBB API is accessible
     * @return Boolean indicating if ImageBB is available
     */
    private suspend fun checkImageBBConnectivity(): Boolean = withContext(Dispatchers.IO) {
        try {
            val connection = URL("https://api.imgbb.com/").openConnection() as HttpURLConnection
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.requestMethod = "GET"
            
            val responseCode = connection.responseCode
            Log.d("ProductSubmissionViewModel", "ImageBB connectivity check - response code: $responseCode")
            
            // Any response from the server is good enough to know it's reachable
            return@withContext responseCode in 200..599
        } catch (e: Exception) {
            Log.e("ProductSubmissionViewModel", "ImageBB connectivity check failed", e)
            return@withContext false
        }
    }
    
    /**
     * Reset the submission process
     */
    fun resetSubmission() {
        productSubmission = NewProductSubmission()
        currentStep = ProductSubmissionStep.BARCODE_ENTRY
        productExists = false
        productImageUri = null
        ingredientsImageUri = null
        nutritionImageUri = null
        nutritionalValues = CommonNutritionalValues.values
        selectedAllergens = emptyList()
        selectedAdditives = emptyList()
        selectedLabels = emptyList()
        dietaryType = DietaryType.NOT_SPECIFIED
        selectedNotRecommendedGroups = emptyList()
        selectedCertifications = emptyList()
        _healthScore = 0
        _submissionStatus.value = SubmissionStatus.Idle
    }
    
    /**
     * Adds a custom nutritional value
     */
    fun addCustomNutrient(name: String, unit: String, per100g: Boolean) {
        val newNutrient = NutritionalValue(
            name = name,
            unit = unit,
            per100g = per100g
        )
        nutritionalValues = nutritionalValues + newNutrient
    }
    
    /**
     * Adds a custom nutritional value with a value in a single operation
     * This avoids index out of bounds errors when trying to update the value after adding
     */
    fun addCustomNutrientWithValue(name: String, value: String, unit: String, per100g: Boolean) {
        val newNutrient = NutritionalValue(
            name = name,
            value = value,
            unit = unit,
            per100g = per100g
        )
        nutritionalValues = nutritionalValues + newNutrient
        Log.d("ProductSubmissionVM", "Added custom nutrient: $name with value: $value $unit")
    }
    
    // Function to handle barcode scanning
    fun scanBarcode() {
        // This functionality will be handled by the UI by navigating to the AddNewProductBarcodeScanner screen
        // No implementation needed here as navigation is handled in the UI layer
    }
}

/**
 * Represents the status of a product submission
 */
sealed class SubmissionStatus {
    object Idle : SubmissionStatus()
    object Submitting : SubmissionStatus()
    data class Success(val productId: String) : SubmissionStatus()
    data class Error(val message: String) : SubmissionStatus()
} 