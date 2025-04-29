package com.example.toxitracker.navigation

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
    object News : Screen("news_screen")
    object Profile : Screen("profile_screen")
} 