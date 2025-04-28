package com.example.toxitracker.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.toxitracker.screens.BarcodeScannerScreen
import com.example.toxitracker.screens.GeminiChatScreen
import com.example.toxitracker.screens.HealthProfileScreen
import com.example.toxitracker.screens.HomeScreen
import com.example.toxitracker.screens.LoginScreen

import com.example.toxitracker.screens.NewsScreen

import com.example.toxitracker.screens.OcrCaptureScreen
import com.example.toxitracker.screens.ProductDetailsScreen

import com.example.toxitracker.screens.SignUpScreen
import com.example.toxitracker.screens.SplashScreen
import com.example.toxitracker.screens.WelcomeScreen

sealed class Screen(val route: String) {
    object Splash : Screen("splash_screen")
    object Welcome : Screen("welcome_screen")
    object Login : Screen("login_screen")
    object SignUp : Screen("signup_screen")
    object HealthProfile : Screen("health_profile_screen")
    object Home : Screen("home_screen")
    object BarcodeScanner : Screen("barcode_scanner_screen")
    object ProductDetails : Screen("product_details_screen/{barcode}") {
        fun createRoute(barcode: String) = "product_details_screen/$barcode"
    }
    object OcrCapture : Screen("ocr_capture/{barcode}") {
        fun createRoute(barcode: String) = "ocr_capture/$barcode"
    }
    object GeminiChat : Screen("gemini_chat_screen")
    object ApiKeySetup : Screen("api_key_setup_screen")
    object News : Screen("news_screen")
}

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
        composable(route = Screen.HealthProfile.route) {
            HealthProfileScreen(navController = navController)
        }
        composable(route = Screen.Home.route) {
            HomeScreen(navController = navController)
        }

        composable(route = Screen.BarcodeScanner.route) {
            BarcodeScannerScreen(navController = navController)
        }
        composable(
            route = Screen.ProductDetails.route,
            arguments = listOf(
                navArgument("barcode") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode")
            ProductDetailsScreen(
                navController = navController,
                barcode = barcode
            )
        }
        composable(
            route = Screen.OcrCapture.route,
            arguments = listOf(
                navArgument("barcode") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode")
            OcrCaptureScreen(
                navController = navController,
                barcode = barcode
            )

            composable(route = Screen.GeminiChat.route) {
                GeminiChatScreen(navController = navController)
            }
            composable(route = Screen.ApiKeySetup.route) {
                LaunchedEffect(Unit) {
                    navController.navigate(Screen.GeminiChat.route) {
                        popUpTo(Screen.ApiKeySetup.route) { inclusive = true }
                    }
                }
            }
        }
        composable(route = Screen.News.route) {
            NewsScreen(navController = navController)
        }
    }
}