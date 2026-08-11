package com.example.toxitracker.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.toxitracker.screens.*
import com.example.toxitracker.navigation.Screen.Companion.createRoute
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import com.example.toxitracker.screens.ScanHistoryScreen

@Composable
fun AppNavigation(navController: NavHostController, startDestination: String) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }
        
        composable(Screen.Welcome.route) {
            WelcomeScreen(navController)
        }
        
        composable(Screen.Login.route) {
            LoginScreen(navController)
        }
        
        composable(Screen.SignUp.route) {
            SignUpScreen(navController)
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
            EmailVerificationScreen(navController, email, tempDocId)
        }
        
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }
        
        composable(Screen.Profile.route) {
            ProfileScreen(navController)
        }
        
        composable(Screen.BarcodeScanner.route) {
            BarcodeScannerScreen(navController)
        }
        
        composable(Screen.AddNewProductBarcodeScanner.route) {
            AddNewProductBarcodeScanner(navController)
        }
        
        composable(
            route = Screen.ProductDetails.route,
            arguments = listOf(
                navArgument("barcode") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
            ProductDetailsScreen(
                barcode = barcode,
                onNavigateBack = { navController.navigateUp() },
                navController = navController
            )
        }
        
        composable(
            route = Screen.ProductAnalysis.route,
            arguments = listOf(
                navArgument("barcode") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
            ProductAnalysisScreen(navController, barcode)
        }
        
        composable(
            route = Screen.AddProduct.route,
            arguments = listOf(
                navArgument("barcode") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
            AddProductScreen(navController, barcode)
        }
        
        composable(
            route = Screen.Scan.route,
            arguments = listOf(
                navArgument("destination") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val destination = backStackEntry.arguments?.getString("destination") ?: "product_details"
            BarcodeScannerScreen(navController, destination)
        }
        
        composable(
            route = Screen.OcrCapture.route,
            arguments = listOf(
                navArgument("barcode") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
            OcrCaptureScreen(navController, barcode)
        }
        
        composable(Screen.HealthProfile.route) {
            HealthProfileScreen(navController)
        }
        
        composable(Screen.HealthProfileView.route) {
            HealthProfileViewScreen(navController)
        }
        
        composable(
            route = Screen.ImageGallery.route,
            arguments = listOf(
                navArgument("barcode") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
            ImageGalleryScreen(navController, barcode)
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
            val encodedUrl = backStackEntry.arguments?.getString("imageUrl")
            val imageUrl = if (encodedUrl != null && encodedUrl != "null") {
                URLDecoder.decode(encodedUrl, StandardCharsets.UTF_8.toString())
            } else {
                null
            }
            ProductImageViewer(navController, imageUrl)
        }
        
        composable(Screen.GeminiChat.route) {
            GeminiChatScreen(navController)
        }
        
        composable(Screen.News.route) {
            NewsScreen(navController)
        }
        
        composable(Screen.ScanHistory.route) {
            ScanHistoryScreen(navController)
        }
        
        // Language Settings Screen
        composable(Screen.LanguageSettings.route) {
            LanguageSettingsScreen(navController)
        }
    }
} 