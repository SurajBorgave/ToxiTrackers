package com.example.toxitracker.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.toxitracker.screens.AddNewProductBarcodeScanner
import com.example.toxitracker.screens.AddProductScreen
import com.example.toxitracker.screens.BarcodeScannerScreen
import com.example.toxitracker.screens.EmailVerificationScreen
import com.example.toxitracker.screens.GeminiChatScreen
import com.example.toxitracker.screens.HealthProfileScreen
import com.example.toxitracker.screens.HealthProfileViewScreen
import com.example.toxitracker.screens.HomeScreen
import com.example.toxitracker.screens.ImageGalleryScreen
import com.example.toxitracker.screens.LanguageSettingsScreen
import com.example.toxitracker.screens.LoginScreen
import com.example.toxitracker.screens.NewsScreen
import com.example.toxitracker.screens.OcrCaptureScreen
import com.example.toxitracker.screens.ProductAnalysisScreen
import com.example.toxitracker.screens.ProductDetailsScreen
import com.example.toxitracker.screens.ProductImageViewer
import com.example.toxitracker.screens.ProfileScreen
import com.example.toxitracker.screens.SignUpScreen
import com.example.toxitracker.screens.SplashScreen
import com.example.toxitracker.screens.WelcomeScreen
import com.example.toxitracker.screens.ScanHistoryScreen
import com.example.toxitracker.screens.ProductCompareScreen
import com.example.toxitracker.screens.ProductCompareResultsScreen
import com.example.toxitracker.screens.ProductCompareScannerScreen
import com.example.toxitracker.screens.SavedProductsScreen
import com.example.toxitracker.screens.FoodSuggestionScreen
import com.example.toxitracker.screens.FamilyHealthProfileListScreen
import com.example.toxitracker.screens.FamilyMemberAddEditScreen
import com.example.toxitracker.screens.FamilyProductAnalysisScreen

@Composable
fun SetupNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(route = Screen.Splash.route) {
            SplashScreen(navController = navController)
        }
        composable(route = Screen.Welcome.route) {
            WelcomeScreen(navController = navController)
        }
        composable(route = Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        composable(route = Screen.SignUp.route) {
            SignUpScreen(navController = navController)
        }
        composable(
            route = Screen.EmailVerification.route,
            arguments = listOf(
                navArgument("email") { type = NavType.StringType },
                navArgument("tempDocId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            val tempDocId = backStackEntry.arguments?.getString("tempDocId") ?: ""
            EmailVerificationScreen(
                navController = navController,
                email = email,
                tempDocId = tempDocId
            )
        }
        composable(
            route = Screen.HealthProfile.route + "?isUpdate={isUpdate}",
            arguments = listOf(
                navArgument("isUpdate") { 
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->
            val isUpdate = backStackEntry.arguments?.getBoolean("isUpdate") ?: false
            HealthProfileScreen(
                navController = navController,
                isUpdate = isUpdate
            )
        }
        
        composable(route = Screen.HealthProfileView.route) {
            HealthProfileViewScreen(navController = navController)
        }
        
        // Add HealthProfileEdit route
        composable(route = Screen.HealthProfileEdit.route) {
            HealthProfileScreen(
                navController = navController,
                isUpdate = true
            )
        }
        
        composable(route = Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(route = Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }
        composable(route = Screen.BarcodeScanner.route) {
            BarcodeScannerScreen(navController = navController)
        }
        
        // Special route for barcode scanning for product addition
        composable(route = "barcode_scanner_for_product") {
            BarcodeScannerScreen(
                navController = navController, 
                scanDestination = "add_product"
            )
        }
        
        // Special route for barcode scanning for product comparison
        composable(route = "barcode_scanner_for_compare") {
            BarcodeScannerScreen(
                navController = navController, 
                scanDestination = "product_compare"
            )
        }

        composable(
            route = Screen.ProductDetails.route,
            arguments = listOf(navArgument("barcode") { type = NavType.StringType })
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
            ProductDetailsScreen(
                barcode = barcode,
                onNavigateBack = { navController.popBackStack() },
                navController = navController
            )
        }
        
        // Add the ProductAnalysis route
        composable(
            route = Screen.ProductAnalysis.route + "?fromHistory={fromHistory}&scanId={scanId}",
            arguments = listOf(
                navArgument("barcode") { type = NavType.StringType },
                navArgument("fromHistory") { 
                    type = NavType.BoolType
                    defaultValue = false
                },
                navArgument("scanId") { 
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
            val fromHistory = backStackEntry.arguments?.getBoolean("fromHistory") ?: false
            val scanId = backStackEntry.arguments?.getString("scanId")
            
            ProductAnalysisScreen(
                navController = navController,
                barcode = barcode,
                fromScanHistory = fromHistory,
                scanHistoryId = scanId
            )
        }
        
        composable(
            route = "product_details_screen/manual",
        ) {
            ProductDetailsScreen(
                barcode = "manual",
                onNavigateBack = { navController.popBackStack() },
                navController = navController
            )
        }
        composable(
            route = Screen.OcrCapture.route,
            arguments = listOf(navArgument("barcode") { type = NavType.StringType })
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
            OcrCaptureScreen(navController = navController, barcode = barcode)
        }
        composable(route = Screen.GeminiChat.route) {
            GeminiChatScreen(navController = navController)
        }
        composable(route = Screen.News.route) {
            NewsScreen(navController = navController)
        }
        composable(
            route = Screen.AddProduct.route,
            arguments = listOf(navArgument("barcode") { type = NavType.StringType })
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
            Log.d("NavGraph", "AddProduct route: Extracted barcode='$barcode' from arguments")
            AddProductScreen(navController = navController, barcode = barcode)
        }
        
        composable(
            route = Screen.ImageGallery.route,
            arguments = listOf(navArgument("barcode") { type = NavType.StringType })
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
            ImageGalleryScreen(navController = navController, barcode = barcode)
        }
        
        composable(
            route = Screen.ProductImageViewer.route,
            arguments = listOf(
                navArgument("imageUrl") { 
                    type = NavType.StringType
                    nullable = true 
                }
            )
        ) { backStackEntry ->
            val imageUrl = backStackEntry.arguments?.getString("imageUrl")
            ProductImageViewer(navController = navController, imageUrl = imageUrl)
        }
        
        composable(route = Screen.ScanHistory.route) {
            ScanHistoryScreen(navController = navController)
        }
        
        // Saved Products screen
        composable(route = Screen.SavedProducts.route) {
            SavedProductsScreen(navController = navController)
        }
        
        // New routes for product comparison
        composable(route = Screen.ProductCompare.route) {
            ProductCompareScreen(navController = navController)
        }
        
        composable(
            route = Screen.ProductCompareScanner.route,
            arguments = listOf(navArgument("firstBarcode") { type = NavType.StringType })
        ) { backStackEntry ->
            val firstBarcode = backStackEntry.arguments?.getString("firstBarcode") ?: ""
            ProductCompareScannerScreen(navController = navController, firstBarcode = firstBarcode)
        }
        
        composable(
            route = Screen.ProductCompareResults.route,
            arguments = listOf(
                navArgument("barcode1") { type = NavType.StringType },
                navArgument("barcode2") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val barcode1 = backStackEntry.arguments?.getString("barcode1") ?: ""
            val barcode2 = backStackEntry.arguments?.getString("barcode2") ?: ""
            ProductCompareResultsScreen(
                navController = navController, 
                barcode1 = barcode1, 
                barcode2 = barcode2
            )
        }
        
        // Dedicated barcode scanner for adding new products
        composable(route = Screen.AddNewProductBarcodeScanner.route) {
            AddNewProductBarcodeScanner(navController = navController)
        }
        
        // Language settings screen
        composable(route = Screen.LanguageSettings.route) {
            LanguageSettingsScreen(navController = navController)
        }
        
        // Add the FoodSuggestion route
        composable(route = Screen.FoodSuggestion.route) {
            FoodSuggestionScreen(navController = navController)
        }
        
        // Family Health Profile routes
        composable(route = Screen.FamilyHealthProfileList.route) {
            FamilyHealthProfileListScreen(navController = navController)
        }
        
        composable(
            route = Screen.FamilyMemberAddEdit.route + "/{memberId}",
            arguments = listOf(
                navArgument("memberId") { 
                    type = NavType.StringType
                    nullable = true
                    defaultValue = "new"
                }
            )
        ) { backStackEntry ->
            val memberId = backStackEntry.arguments?.getString("memberId")
            if (memberId == "new") {
                FamilyMemberAddEditScreen(navController = navController)
            } else {
                FamilyMemberAddEditScreen(navController = navController, familyMemberId = memberId)
            }
        }
        
        composable(
            route = Screen.FamilyProductAnalysis.route,
            arguments = listOf(navArgument("barcode") { type = NavType.StringType })
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
            FamilyProductAnalysisScreen(navController = navController, barcode = barcode)
        }
    }
} 