package com.example.toxitracker.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String = "",
    val selectedIcon: ImageVector? = null,
    val unselectedIcon: ImageVector? = null,
    val hasBottomBar: Boolean = false
) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Welcome : Screen("welcome")
    object EmailVerification : Screen("email_verification/{email}/{tempDocId}")
    object Home : Screen(
        route = "home", 
        title = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        hasBottomBar = true
    )
    object Product : Screen(
        route = "product", 
        title = "Product", 
        selectedIcon = Icons.Filled.ShoppingCart,
        unselectedIcon = Icons.Outlined.ShoppingCart,
        hasBottomBar = true
    )
    object Profile : Screen(
        route = "profile", 
        title = "Profile", 
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        hasBottomBar = true
    )
    object Search : Screen(
        route = "search", 
        title = "Search", 
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
        hasBottomBar = true
    )
    object Settings : Screen(
        route = "settings", 
        title = "Settings", 
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        hasBottomBar = true
    )
    
    // Routes with parameters
    object BarcodeScanner : Screen("barcode_scanner")
    object ProductDetails : Screen("product_details/{barcode}")
    object ProductAnalysis : Screen("product_analysis/{barcode}")
    object AddProduct : Screen("add_product/{barcode}")
    object Scan : Screen("scan/{destination}")
    object OcrCapture : Screen("ocr_capture/{barcode}")
    object HealthProfile : Screen("health_profile")
    object HealthProfileView : Screen("health_profile_view")
    object HealthProfileEdit : Screen("health_profile_edit")
    object ImageGallery : Screen("image_gallery/{barcode}")
    object ProductImageViewer : Screen("product_image_viewer/{imageUrl}")
    object GeminiChat : Screen("gemini_chat")
    object News : Screen("news")
    object ScanHistory : Screen("scan_history")
    
    // New route for saved products
    object SavedProducts : Screen("saved_products")
    
    // New routes for product comparison feature
    object ProductCompare : Screen("product_compare")
    object ProductCompareResults : Screen("product_compare_results/{barcode1}/{barcode2}")
    object ProductCompareScanner : Screen("product_compare_scanner/{firstBarcode}")
    
    // New dedicated barcode scanner for adding products
    object AddNewProductBarcodeScanner : Screen("add_new_product_barcode_scanner")
    
    // Language settings screen
    object LanguageSettings : Screen("language_settings")
    
    // New food suggestion screen
    object FoodSuggestion : Screen("food_suggestion")
    
    // Family Health Profile screens
    object FamilyHealthProfileList : Screen("family_health_profile_list")
    object FamilyMemberAddEdit : Screen("family_member_add_edit/{memberId}")
    object FamilyProductAnalysis : Screen("family_product_analysis/{barcode}")
    
    // Helper methods for routes with parameters
    companion object {
        fun ProductDetails.createRoute(barcode: String) = "product_details/$barcode"
        
        fun ProductAnalysis.createRoute(barcode: String, fromHistory: Boolean = false, scanId: String? = null): String {
            val base = "product_analysis/$barcode"
            if (!fromHistory) return base
            return if (scanId != null) {
                "$base?fromHistory=true&scanId=$scanId"
            } else {
                "$base?fromHistory=true"
            }
        }
        
        fun AddProduct.createRoute(barcode: String) = "add_product/$barcode"
        fun Scan.createRoute(destination: String) = "scan/$destination"
        fun OcrCapture.createRoute(barcode: String) = "ocr_capture/$barcode"
        fun EmailVerification.createRoute(email: String, tempDocId: String) = "email_verification/$email/$tempDocId"
        fun ImageGallery.createRoute(barcode: String) = "image_gallery/$barcode"
        fun ProductImageViewer.createRoute(imageUrl: String) = "product_image_viewer/$imageUrl"
        
        // New helper methods for product comparison routes
        fun ProductCompareScanner.createRoute(firstBarcode: String) = "product_compare_scanner/$firstBarcode"
        fun ProductCompareResults.createRoute(barcode1: String, barcode2: String) = "product_compare_results/$barcode1/$barcode2"
        
        // Helper methods for family health profile routes
        fun FamilyMemberAddEdit.createRoute(memberId: String? = null) = 
            if (memberId != null) "family_member_add_edit/$memberId" else "family_member_add_edit/new"
        
        fun FamilyProductAnalysis.createRoute(barcode: String) = "family_product_analysis/$barcode"
    }
} 