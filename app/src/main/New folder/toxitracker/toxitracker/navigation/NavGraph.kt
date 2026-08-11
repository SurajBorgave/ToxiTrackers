package com.example.toxitracker.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.screens.BarcodeScannerScreen
import com.example.toxitracker.screens.EmailVerificationScreen
import com.example.toxitracker.screens.FoodSuggestionScreen
import com.example.toxitracker.screens.GeminiChatScreen
import com.example.toxitracker.screens.HealthProfileScreen
import com.example.toxitracker.screens.HomeScreen
import com.example.toxitracker.screens.LoginScreen
import com.example.toxitracker.screens.NewsScreen
import com.example.toxitracker.screens.OcrCaptureScreen
import com.example.toxitracker.screens.ProductDetailsScreen
import com.example.toxitracker.screens.ProfileScreen
import com.example.toxitracker.screens.SignUpScreen
import com.example.toxitracker.screens.SplashScreen
import com.example.toxitracker.screens.WelcomeScreen
import com.example.toxitracker.screens.NewsDetailScreen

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
        composable(route = Screen.HealthProfile.route) {
            HealthProfileScreen(navController = navController)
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
        composable(route = Screen.FoodSuggestion.route) {
            FoodSuggestionScreen(navController = navController)
        }
        composable(
            route = Screen.ProductDetails.route,
            arguments = listOf(navArgument("barcode") { type = NavType.StringType })
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
            ProductDetailsScreen(navController = navController, barcode = barcode)
        }
        composable(
            route = "product_details_screen/manual",
        ) {
            ProductDetailsScreen(navController = navController, barcode = "manual")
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
        composable(route = "api_key_setup_screen") {
            LaunchedEffect(Unit) {
                navController.navigate(Screen.GeminiChat.route) {
                    popUpTo("api_key_setup_screen") { inclusive = true }
                }
            }
        }
        composable(route = Screen.News.route) {
            NewsScreen(navController = navController)
        }
        composable(
            route = Screen.NewsDetail.route,
            arguments = listOf(
                navArgument("newsId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val newsId = backStackEntry.arguments?.getString("newsId")
            NewsDetailScreen(
                navController = navController,
                newsId = newsId
            )
        }
    }
} 