package com.example.toxitracker.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash_screen")
    object Welcome : Screen("welcome_screen")
    object Login : Screen("login_screen")
    object SignUp : Screen("signup_screen")
    object EmailVerification : Screen("email_verification_screen/{email}/{tempDocId}") {
        fun createRoute(email: String, tempDocId: String) = "email_verification_screen/$email/$tempDocId"
    }
    object HealthProfile : Screen("health_profile_screen")
    object Home : Screen("home_screen")
    object BarcodeScanner : Screen("barcode_scanner_screen")
    object FoodSuggestion : Screen("food_suggestion_screen")
    object ProductDetails : Screen("product_details_screen/{barcode}") {
        fun createRoute(barcode: String) = "product_details_screen/$barcode"
    }
    object OcrCapture : Screen("ocr_capture/{barcode}") {
        fun createRoute(barcode: String) = "ocr_capture/$barcode"
    }
    object GeminiChat : Screen("gemini_chat_screen")
    object News : Screen("news_screen")
    object NewsDetail : Screen("news_detail_screen/{newsId}") {
        fun createRoute(newsId: String) = "news_detail_screen/$newsId"
    }
    object Profile : Screen("profile_screen")
} 