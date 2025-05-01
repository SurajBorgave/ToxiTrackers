package com.example.toxitracker.utils

/**
 * Email credentials for sending verification emails
 * 
 * IMPORTANT SECURITY NOTE:
 * In a production app, these should never be hardcoded like this!
 * Use encrypted shared preferences, environment variables, secure backend services, 
 * or a secure API to manage credentials.
 * 
 * This is for demonstration purposes only.
 */
object EmailCredentials {
    // Replace these with real values for testing
    // To create an app password:
    // 1. Go to your Google Account settings (https://myaccount.google.com/)
    // 2. Select "Security" on the left and ensure 2-Step Verification is enabled
    // 3. Under "App passwords" create a new one for this app
    // 4. Use the 16-character password without spaces
    const val GMAIL_ADDRESS = "toxitracker.app@gmail.com"
    
    // For debugging, you can find the actual OTP in the Android logs
    // Use the Logcat in Android Studio and filter by "EmailSender" or "FirebaseAuthManager"
    // You should see a log line like: 
    // "Verification OTP for your.email@example.com: 123456"
    
    // IMPORTANT: Replace this with a valid Gmail app password (16 characters, no spaces)
    // Your current password is not being accepted by Gmail
    // If you haven't set up an app password yet, follow steps above
    const val GMAIL_APP_PASSWORD = "your16digitapppass"
    
    // If you're having trouble with Gmail app passwords, you can use the "Show Last OTP (Debug)" 
    // button in the verification screen as a workaround
} 