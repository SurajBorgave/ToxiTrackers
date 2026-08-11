package com.example.toxitracker.utils

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import com.example.toxitracker.R
import kotlin.random.Random

class FirebaseAuthManager(private val context: Context) {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private lateinit var googleSignInClient: GoogleSignInClient
    private val emailSender = EmailSender(context)
    
    // Map to store email-OTP pairs
    private val otpMap = mutableMapOf<String, String>()
    
    init {
        try {
            // Check if Google Play Services are available
            val available = GoogleServicesHelper.checkGooglePlayServicesAvailable(context)
            
            if (available) {
                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestIdToken(context.getString(R.string.web_client_id))
                    .requestEmail()
                    .build()
                
                googleSignInClient = GoogleSignIn.getClient(context, gso)
                Log.d("FirebaseAuthManager", "Google Sign In initialized successfully")
            } else {
                Log.w("FirebaseAuthManager", "Google Play Services unavailable - Google Sign In disabled")
                // Create a dummy client that will be handled in getGoogleSignInIntent
                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestEmail()
                    .build()
                googleSignInClient = GoogleSignIn.getClient(context, gso)
            }
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Failed to initialize Google Sign-In: ${e.message}", e)
            // We still need to initialize the lateinit var - we'll handle the exception in getGoogleSignInIntent
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build()
            googleSignInClient = GoogleSignIn.getClient(context, gso)
        }
    }
    
    // Get current user
    fun getCurrentUser(): FirebaseUser? = auth.currentUser
    
    // Check if user is logged in
    fun isUserLoggedIn(): Boolean = auth.currentUser != null
    
    // Create account with email but don't sign in yet (for OTP verification)
    suspend fun createAccountWithEmail(email: String, password: String, username: String): Result<String> {
        return try {
            Log.d("FirebaseAuthManager", "Creating account for email: $email")
            
            // First check if email already exists
            try {
                val signInMethods = auth.fetchSignInMethodsForEmail(email).await()
                if (signInMethods.signInMethods?.isNotEmpty() == true) {
                    Log.d("FirebaseAuthManager", "Email already in use")
                    return Result.failure(Exception("Email already in use"))
                }
            } catch (e: Exception) {
                Log.e("FirebaseAuthManager", "Error checking if email exists", e)
                // Continue even if we couldn't check - we'll catch duplicate emails when creating user
            }
            
            // Generate and store OTP - always do this regardless of whether email sends
            val otp = generateOTP()
            otpMap[email] = otp
            
            // Always log OTP for debugging
            Log.d("FirebaseAuthManager", "IMPORTANT - Verification OTP for $email: $otp")
            
            // Store temporary user data in Firestore with "unverified" status
            val tempUserData = hashMapOf(
                "email" to email,
                "username" to username,
                "password" to password, // Note: In production, you'd never store plain passwords
                "createdAt" to System.currentTimeMillis(),
                "verified" to false,
                "otp" to otp // Store OTP in Firestore for backup access
            )
            
            val docId = firestore.collection("temp_users").add(tempUserData).await().id
            
            // Try to send OTP via email, but continue even if it fails
            try {
                val emailSent = sendVerificationEmail(email, otp, username)
                if (!emailSent) {
                    Log.w("FirebaseAuthManager", "Failed to send verification email, but continuing anyway")
                }
            } catch (e: Exception) {
                Log.e("FirebaseAuthManager", "Email sending failed with exception: ${e.message}", e)
                // Continue anyway - user can use the "Show Last OTP" button
            }
            
            Result.success(docId)
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Account creation failed", e)
            Result.failure(e)
        }
    }
    
    // Verify OTP and complete signup
    suspend fun verifyOTPAndCompleteSignup(email: String, enteredOTP: String, tempDocId: String): Result<FirebaseUser> {
        return try {
            // Check if OTP matches
            val correctOTP = otpMap[email]
            if (correctOTP == null || correctOTP != enteredOTP) {
                return Result.failure(Exception("Invalid OTP"))
            }
            
            // Get stored user data
            val tempUserDoc = firestore.collection("temp_users").document(tempDocId).get().await()
            if (!tempUserDoc.exists()) {
                return Result.failure(Exception("Registration expired or invalid"))
            }
            
            val userData = tempUserDoc.data
            val password = userData?.get("password") as? String ?: return Result.failure(Exception("Invalid user data"))
            val username = userData["username"] as? String ?: "User"
            
            // Create the actual user account
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user
            
            if (user != null) {
                // Create user document in Firestore
                val finalUserData = hashMapOf(
                    "email" to email,
                    "username" to username,
                    "createdAt" to System.currentTimeMillis(),
                    "verified" to true
                )
                
                // Save user data
                firestore.collection("users").document(user.uid).set(finalUserData).await()
                
                // Clean up
                otpMap.remove(email)
                firestore.collection("temp_users").document(tempDocId).delete().await()
                
                Result.success(user)
            } else {
                Result.failure(Exception("User creation failed"))
            }
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "OTP verification failed", e)
            Result.failure(e)
        }
    }
    
    // Resend OTP for verification
    suspend fun resendOTP(email: String, tempDocId: String): Result<String> {
        return try {
            // Check if temporary user exists
            val tempUserDoc = firestore.collection("temp_users").document(tempDocId).get().await()
            if (!tempUserDoc.exists()) {
                return Result.failure(Exception("Registration expired or invalid"))
            }
            
            val username = tempUserDoc.getString("username") ?: "User"
            
            // Generate new OTP
            val newOTP = generateOTP()
            otpMap[email] = newOTP
            
            // Log the OTP for debugging
            Log.d("FirebaseAuthManager", "IMPORTANT - Verification OTP for $email: $newOTP")
            
            // Update OTP in Firestore
            try {
                firestore.collection("temp_users").document(tempDocId)
                    .update("otp", newOTP)
                    .await()
            } catch (e: Exception) {
                Log.e("FirebaseAuthManager", "Failed to update OTP in Firestore", e)
                // Continue anyway
            }
            
            // Send new OTP via email
            try {
                val emailSent = sendVerificationEmail(email, newOTP, username)
                if (!emailSent) {
                    Log.w("FirebaseAuthManager", "Failed to resend verification email, but continuing anyway")
                }
            } catch (e: Exception) {
                Log.e("FirebaseAuthManager", "Email sending failed with exception: ${e.message}", e)
                // Continue anyway - user can use the debug option
            }
            
            Result.success("OTP sent successfully")
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Failed to resend OTP", e)
            Result.failure(e)
        }
    }
    
    // Helper method to generate 6-digit OTP
    private fun generateOTP(): String {
        return String.format("%06d", Random.nextInt(1000000))
    }
    
    // Helper method to send verification email (using EmailSender)
    private suspend fun sendVerificationEmail(email: String, otp: String, username: String): Boolean {
        // Always log the OTP during development for testing purposes
        Log.d("FirebaseAuthManager", "Verification OTP for $email: $otp")
        
        // Use EmailSender to send the actual email
        val result = emailSender.sendVerificationEmail(email, otp, username)
        return result.isSuccess
    }
    
    // Sign up with email and password
    suspend fun signUpWithEmail(email: String, password: String, username: String): Result<Pair<FirebaseUser, Boolean>> {
        return try {
            Log.d("FirebaseAuthManager", "Starting sign up process for email: $email")
            
            // First check if email already exists by trying to sign in
            val signInResult = try {
                auth.signInWithEmailAndPassword(email, password).await()
            } catch (e: Exception) {
                // If the exception is about wrong password, it means user exists
                if (e.message?.contains("password is invalid") == true) {
                    Log.d("FirebaseAuthManager", "User exists but password is incorrect")
                    return Result.failure(e)
                }
                // Otherwise, proceed with account creation
                null
            }
            
            // If signIn was successful, user already exists
            if (signInResult != null && signInResult.user != null) {
                Log.d("FirebaseAuthManager", "User already exists, signed in instead of creating new account")
                return Result.success(Pair(signInResult.user!!, true)) // true indicates existing user
            }
            
            // Create new user if sign in failed (user doesn't exist)
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user
            
            if (user != null) {
                Log.d("FirebaseAuthManager", "User created successfully with UID: ${user.uid}")
                
                // Create user document in Firestore
                val userData = hashMapOf(
                    "email" to email,
                    "username" to username,
                    "createdAt" to System.currentTimeMillis()
                )
                
                try {
                    Log.d("FirebaseAuthManager", "Saving user data to Firestore")
                    firestore.collection("users").document(user.uid).set(userData).await()
                    Log.d("FirebaseAuthManager", "User data saved to Firestore successfully")
                    Result.success(Pair(user, false)) // false indicates new user
                } catch (firestoreException: Exception) {
                    Log.e("FirebaseAuthManager", "Failed to save user data to Firestore", firestoreException)
                    // User account was created, but Firestore data wasn't saved
                    // We'll still return success since the authentication part worked
                    Result.success(Pair(user, false))
                }
            } else {
                Log.e("FirebaseAuthManager", "User creation failed - user is null")
                Result.failure(Exception("User creation failed"))
            }
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Sign up failed with exception", e)
            Result.failure(e)
        }
    }
    
    // Sign in with email and password
    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val user = authResult.user
            
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Sign in failed"))
            }
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Sign in failed", e)
            Result.failure(e)
        }
    }
    
    // Get Google sign-in intent
    fun getGoogleSignInIntent(): Intent {
        try {
            // First check if Google Play Services are available
            val available = GoogleServicesHelper.checkGooglePlayServicesAvailable(context)
            if (!available) {
                Log.w("FirebaseAuthManager", "Google Play Services not available for sign-in")
                // Return an empty intent that will be handled by the app
                return Intent().apply {
                    putExtra("error", "Google Play Services not available")
                }
            }
            
            if (!::googleSignInClient.isInitialized) {
                // Initialize it if not already initialized
                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestIdToken(context.getString(R.string.web_client_id))
                    .requestEmail()
                    .build()
                googleSignInClient = GoogleSignIn.getClient(context, gso)
            }
            return googleSignInClient.signInIntent
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Failed to get Google sign-in intent: ${e.message}", e)
            // Return an empty intent as a fallback
            return Intent().apply {
                putExtra("error", "Google sign-in unavailable: ${e.message}")
            }
        }
    }
    
    // Handle Google sign-in result
    suspend fun handleGoogleSignInResult(task: Task<GoogleSignInAccount>): Result<Pair<FirebaseUser, Boolean>> {
        return try {
            // First check if the intent had an error
            if (task.isCanceled) {
                return Result.failure(Exception("Google Sign In was canceled"))
            }
            
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken
            
            if (idToken != null) {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = auth.signInWithCredential(credential).await()
                val user = authResult.user
                
                if (user != null) {
                    // Check if user document exists in Firestore to determine if this is an existing user
                    val userDoc = firestore.collection("users").document(user.uid).get().await()
                    val isExistingUser = userDoc.exists()
                    
                    if (!isExistingUser) {
                        // Create user document if it doesn't exist
                        val userData = hashMapOf(
                            "email" to user.email,
                            "username" to (user.displayName ?: "User"),
                            "createdAt" to System.currentTimeMillis()
                        )
                        
                        firestore.collection("users").document(user.uid).set(userData).await()
                    }
                    
                    Result.success(Pair(user, isExistingUser))
                } else {
                    Result.failure(Exception("Google sign in failed"))
                }
            } else {
                Result.failure(Exception("Google ID token was null"))
            }
        } catch (e: ApiException) {
            Log.e("FirebaseAuthManager", "Google sign in API exception: status code ${e.statusCode}", e)
            Result.failure(Exception("Google sign in failed: ${e.message} (code: ${e.statusCode})"))
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Google sign in failed", e)
            Result.failure(Exception("Google sign in failed: ${e.message}"))
        }
    }
    
    // Sign out
    fun signOut() {
        auth.signOut()
        try {
            if (::googleSignInClient.isInitialized) {
                googleSignInClient.signOut()
            }
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Error signing out of Google: ${e.message}", e)
            // Continue even if Google sign-out fails
        }
    }
    
    // Reset password
    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Password reset failed", e)
            Result.failure(e)
        }
    }
    
    // Get username for a user
    suspend fun getUsernameForUser(userId: String): String {
        return try {
            val userDoc = firestore.collection("users").document(userId).get().await()
            userDoc.getString("username") ?: "User"
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Failed to get username", e)
            "User"
        }
    }
    
    // Get the last generated OTP for debugging purposes
    fun getLastGeneratedOTP(): String {
        // First try to get from memory cache
        val memoryOtp = otpMap.values.lastOrNull()
        if (memoryOtp != null && memoryOtp.isNotEmpty()) {
            Log.d("FirebaseAuthManager", "Retrieved OTP from memory: $memoryOtp")
            return memoryOtp
        }
        
        // If we can't get it from memory, just return a fixed message
        // The user should try pressing the "Resend Code" button which will 
        // generate a new OTP and store it in memory
        Log.d("FirebaseAuthManager", "No OTP in memory, suggest user to resend code")
        return ""
    }
    
    // Get OTP for specific email
    fun getOtpForEmail(email: String): String {
        return otpMap[email] ?: ""
    }
} 