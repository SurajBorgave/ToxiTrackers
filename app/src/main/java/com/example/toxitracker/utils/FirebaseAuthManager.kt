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
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await
import com.example.toxitracker.R
import kotlin.random.Random
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.GoogleApiAvailabilityLight
import android.content.pm.PackageManager
import com.google.android.gms.security.ProviderInstaller

class FirebaseAuthManager(private val context: Context) {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val functions = FirebaseFunctions.getInstance()
    private lateinit var googleSignInClient: GoogleSignInClient
    
    // Map to store email-OTP pairs
    private val otpMap = mutableMapOf<String, String>()
    
    init {
        try {
            // Install security provider first - this should happen before any Google API calls
            try {
                ProviderInstaller.installIfNeeded(context)
                Log.d(TAG, "Security provider updated successfully")
            } catch (e: Exception) {
                Log.w(TAG, "Security provider update failed: ${e.message}")
                // Continue anyway, we'll try async installation as a backup
                try {
                    ProviderInstaller.installIfNeededAsync(context, object : ProviderInstaller.ProviderInstallListener {
                        override fun onProviderInstallFailed(errorCode: Int, intent: android.content.Intent?) {
                            Log.e(TAG, "Async security provider installation failed with code: $errorCode")
                        }
                        
                        override fun onProviderInstalled() {
                            Log.d(TAG, "Async security provider installed successfully")
                        }
                    })
                } catch (fallbackException: Exception) {
                    Log.e(TAG, "Both sync and async security provider installation failed", fallbackException)
                }
            }
            
            // Next, check Google Play Services availability
            val googleApiAvailability = GoogleApiAvailability.getInstance()
            val resultCode = googleApiAvailability.isGooglePlayServicesAvailable(context)
            
            if (resultCode != com.google.android.gms.common.ConnectionResult.SUCCESS) {
                if (googleApiAvailability.isUserResolvableError(resultCode)) {
                    Log.w(TAG, "Google Play Services has issues that can be resolved by the user")
                } else {
                    Log.e(TAG, "Google Play Services unavailable with code: $resultCode")
                }
            }
            
            // Initialize the client with web client ID - set up basic options first
            val gsoBuilder = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
            
            // Add ID token request only if we can safely do so
            try {
                val clientId = context.getString(R.string.web_client_id)
                if (clientId.isNotEmpty() && !clientId.contains("placeholder")) {
                    gsoBuilder.requestIdToken(clientId)
                    Log.d(TAG, "Configured GSO with ID token request")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to add ID token to GSO: ${e.message}")
            }
            
            // Build the final GSO and initialize client
            val gso = gsoBuilder.build()
            googleSignInClient = GoogleSignIn.getClient(context, gso)
            
            // Verify existing Google account to ensure services are working
            try {
                val account = GoogleSignIn.getLastSignedInAccount(context)
                if (account != null) {
                    Log.d(TAG, "Found existing Google Sign In account: ${account.email}")
                } else {
                    Log.d(TAG, "No existing Google Sign In account found")
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error checking last signed in account: ${e.message}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Google Sign-In: ${e.message}", e)
            
            // Fall back to basic initialization without token request
            try {
                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestEmail()
                    .build()
                googleSignInClient = GoogleSignIn.getClient(context, gso)
            } catch (fallbackEx: Exception) {
                Log.e(TAG, "Failed even basic Google Sign-In initialization: ${fallbackEx.message}", fallbackEx)
            }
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
            
            // Hash the password
            val storedPassword = PasswordHasher.hashPassword(password)
            
            // Store temporary user data in Firestore with "unverified" status
            val tempUserData = hashMapOf<String, Any>(
                "email" to email,
                "username" to username,
                "salt" to storedPassword.salt,
                "hashedPassword" to storedPassword.hashedPassword,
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
            // Get stored user data from Firestore first
            val tempUserDoc = firestore.collection("temp_users").document(tempDocId).get().await()
            if (!tempUserDoc.exists()) {
                return Result.failure(Exception("Registration expired or invalid"))
            }
            
            val userData = tempUserDoc.data ?: return Result.failure(Exception("Invalid user data"))
            
            // Check if OTP matches either in-memory or stored in Firestore
            val inMemoryOTP = otpMap[email]
            val firestoreOTP = userData["otp"] as? String
            
            Log.d("FirebaseAuthManager", "Verifying OTP - Entered: $enteredOTP, In-memory: $inMemoryOTP, Firestore: $firestoreOTP")
            
            // Check both sources for OTP
            if ((inMemoryOTP == null || inMemoryOTP != enteredOTP) && 
                (firestoreOTP == null || firestoreOTP != enteredOTP)) {
                return Result.failure(Exception("Invalid OTP"))
            }
            
            val username = userData["username"] as? String ?: "User"
            val hashedPassword = userData["hashedPassword"] as? String
            val salt = userData["salt"] as? String
            
            // We need the original password for Firebase auth
            // Try to get it from userData or reconstruct it
            val password = userData["password"] as? String
            
            if (password == null) {
                // If we don't have the original password, we need to create a new one
                // This is a workaround since we can't retrieve the original password
                val tempPassword = "Temp" + System.currentTimeMillis() + "!"
                
                // Create the actual user account with email and temporary password
                val authResult = auth.createUserWithEmailAndPassword(email, tempPassword).await()
                val user = authResult.user
                
                if (user != null) {
                    // Create user document in Firestore
                    val finalUserData = hashMapOf<String, Any>(
                        "email" to email,
                        "username" to username,
                        "createdAt" to System.currentTimeMillis(),
                        "verified" to true
                    )
                    
                    // If we have hashed password and salt, store them
                    if (hashedPassword != null && salt != null) {
                        finalUserData["hashedPassword"] = hashedPassword
                        finalUserData["salt"] = salt
                    }
                    
                    // Save user data
                    firestore.collection("users").document(user.uid).set(finalUserData).await()
                    
                    // Clean up
                    otpMap.remove(email)
                    firestore.collection("temp_users").document(tempDocId).delete().await()
                    
                    // Send welcome email (non-blocking, don't wait for result)
                    try {
                        EmailSender.sendWelcomeEmail(email, username)
                    } catch (e: Exception) {
                        Log.e("FirebaseAuthManager", "Failed to send welcome email", e)
                    }
                    
                    Result.success(user)
                } else {
                    Result.failure(Exception("User creation failed"))
                }
            } else {
                // We have the original password, use it
                val authResult = auth.createUserWithEmailAndPassword(email, password).await()
                val user = authResult.user
                
                if (user != null) {
                    // Create user document in Firestore
                    val finalUserData = hashMapOf<String, Any>(
                        "email" to email,
                        "username" to username,
                        "createdAt" to System.currentTimeMillis(),
                        "verified" to true
                    )
                    
                    // If we have hashed password and salt, store them
                    if (hashedPassword != null && salt != null) {
                        finalUserData["hashedPassword"] = hashedPassword
                        finalUserData["salt"] = salt
                    }
                    
                    // Save user data
                    firestore.collection("users").document(user.uid).set(finalUserData).await()
                    
                    // Clean up
                    otpMap.remove(email)
                    firestore.collection("temp_users").document(tempDocId).delete().await()
                    
                    // Send welcome email (non-blocking, don't wait for result)
                    try {
                        EmailSender.sendWelcomeEmail(email, username)
                    } catch (e: Exception) {
                        Log.e("FirebaseAuthManager", "Failed to send welcome email", e)
                    }
                    
                    Result.success(user)
                } else {
                    Result.failure(Exception("User creation failed"))
                }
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
    
    // Helper method to send verification email (using Firebase Cloud Functions)
    private suspend fun sendVerificationEmail(email: String, otp: String, username: String): Boolean {
        return try {
            // Always log the OTP during development for testing purposes
            Log.d("FirebaseAuthManager", "Verification OTP for $email: $otp")
            
            // Use our custom EmailSender instead of Firebase Cloud Functions
            val result = EmailSender.sendVerificationEmail(email, otp, username)
            
            if (result.isSuccess) {
                Log.d("FirebaseAuthManager", "Email sent successfully via EmailSender")
                true
            } else {
                Log.w("FirebaseAuthManager", "EmailSender returned failure: ${result.exceptionOrNull()?.message}")
                false
            }
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Failed to send email via EmailSender", e)
            false
        }
    }
    
    // Sign up with email and password
    suspend fun signUpWithEmail(email: String, password: String, username: String): Result<Pair<FirebaseUser, Boolean>> {
        return try {
            Log.d(TAG, "Starting sign up process for email: $email")
            
            // First check if email already exists by fetching sign-in methods
            val signInMethods = try {
                auth.fetchSignInMethodsForEmail(email).await().signInMethods ?: emptyList()
            } catch (e: Exception) {
                Log.e(TAG, "Error checking sign-in methods: ${e.message}", e)
                emptyList<String>()
            }
            
            // If sign-in methods exist, the email is already registered
            if (signInMethods.isNotEmpty()) {
                Log.d(TAG, "User with email $email already exists with methods: $signInMethods")
                
                // Try to sign in with provided credentials
                try {
                    val signInResult = auth.signInWithEmailAndPassword(email, password).await()
                    val user = signInResult.user ?: return Result.failure(Exception("Sign in failed for existing user"))
                    
                    // Check for Firestore document to handle previously deleted accounts
                    val userDoc = firestore.collection("users").document(user.uid).get().await()
                    
                    // If the Firestore document exists, this is an active account - reject the signup
                    if (userDoc.exists()) {
                        Log.d(TAG, "This is an existing active account: ${user.uid}")
                        // Sign out since we're in the signup flow but account already exists
                        auth.signOut()
                        return Result.failure(Exception("An account with this email already exists. Please log in instead."))
                    }
                    
                    Log.d(TAG, "This is a previously deleted account being recreated: ${user.uid}")
                    
                    // Create a new Firestore document for the recreated account
                    // Store the hashed password instead of plain password
                    val hashedPasswordData = PasswordHasher.hashPassword(password)
                    
                    val userData = hashMapOf<String, Any>(
                        "email" to email,
                        "username" to username,
                        "createdAt" to System.currentTimeMillis(), 
                        "lastSignInAt" to System.currentTimeMillis(),
                        "accountRecreated" to 1, // Mark as recreated
                        "salt" to hashedPasswordData.salt,
                        "hashedPassword" to hashedPasswordData.hashedPassword
                    )
                    
                    try {
                        firestore.collection("users").document(user.uid).set(userData).await()
                        Log.d(TAG, "Recreated Firestore document for previously deleted user: ${user.uid}")
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to update user data in Firestore: ${e.message}", e)
                        // Continue since auth succeeded
                    }
                    
                    // Return with flag indicating this was a recreated account
                    return Result.success(Pair(user, false))
                } catch (e: Exception) {
                    Log.e(TAG, "Sign in failed for existing user", e)
                    return Result.failure(Exception("Account exists but credentials don't match: ${e.message}"))
                }
            }
            
            // Create new user - email doesn't exist in Auth
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user
            
            if (user != null) {
                Log.d(TAG, "User created successfully with UID: ${user.uid}")
                
                // Create user document in Firestore with hashed password
                val hashedPasswordData = PasswordHasher.hashPassword(password)
                
                val userData = hashMapOf<String, Any>(
                    "email" to email,
                    "username" to username,
                    "createdAt" to System.currentTimeMillis(),
                    "lastSignInAt" to System.currentTimeMillis(),
                    "salt" to hashedPasswordData.salt,
                    "hashedPassword" to hashedPasswordData.hashedPassword
                )
                
                try {
                    Log.d(TAG, "Saving user data to Firestore")
                    firestore.collection("users").document(user.uid).set(userData).await()
                    Log.d(TAG, "User data saved to Firestore successfully")
                    Result.success(Pair(user, false)) // false indicates new user
                } catch (firestoreException: Exception) {
                    Log.e(TAG, "Failed to save user data to Firestore", firestoreException)
                    // Delete the auth account if we can't create the Firestore profile
                    try {
                        user.delete().await()
                        Log.d(TAG, "Deleted auth account because Firestore creation failed")
                        Result.failure(Exception("Failed to create account: ${firestoreException.message}"))
                    } catch (deleteException: Exception) {
                        Log.e(TAG, "Failed to rollback auth account creation", deleteException)
                        Result.failure(Exception("Account partially created but data not saved: ${firestoreException.message}"))
                    }
                }
            } else {
                Log.e(TAG, "User creation failed - user is null")
                Result.failure(Exception("User creation failed"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Sign up failed with exception", e)
            Result.failure(e)
        }
    }
    
    // Sign in with email and password
    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            // First check if this is a deleted account
            val signInMethods = try {
                auth.fetchSignInMethodsForEmail(email).await().signInMethods ?: emptyList()
            } catch (e: Exception) {
                Log.e(TAG, "Error checking sign-in methods: ${e.message}", e)
                emptyList<String>()
            }
            
            // If there are no sign-in methods, the account doesn't exist or was truly deleted
            if (signInMethods.isEmpty()) {
                Log.d(TAG, "No sign-in methods found for email $email, account doesn't exist")
                return Result.failure(Exception("Account not found. Please sign up."))
            }
            
            // First, try to sign in with Firebase Auth (which is the source of truth)
            try {
                val authResult = auth.signInWithEmailAndPassword(email, password).await()
                val user = authResult.user ?: return Result.failure(Exception("Sign in failed"))
                
                // Now check if the Firestore document exists for this user
                val userDoc = firestore.collection("users").document(user.uid).get().await()
                if (!userDoc.exists()) {
                    // This is a previously deleted account (Auth exists but Firestore document doesn't)
                    Log.d(TAG, "User with UID ${user.uid} has Auth account but no Firestore document (deleted account)")
                    
                    // Sign the user out - they need to sign up again
                    auth.signOut()
                    
                    return Result.failure(Exception("Account was previously deleted. Please sign up again to recreate your account."))
                }
                
                // Account exists in both Auth and Firestore - proceed with login
                
                // Update the hashed password in Firestore if it doesn't exist
                // This is for users who created accounts before password hashing was implemented
                val hasHashedPassword = userDoc.contains("hashedPassword") && userDoc.contains("salt")
                if (!hasHashedPassword) {
                    Log.d(TAG, "Updating user with hashed password")
                    val hashedPasswordData = PasswordHasher.hashPassword(password)
                    
                    try {
                        firestore.collection("users").document(user.uid)
                            .update(
                                mapOf(
                                    "salt" to hashedPasswordData.salt,
                                    "hashedPassword" to hashedPasswordData.hashedPassword,
                                    "lastSignInAt" to System.currentTimeMillis()
                                )
                            )
                            .await()
                        Log.d(TAG, "Updated user document with hashed password")
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to update hashed password: ${e.message}")
                        // Continue anyway since login is successful
                    }
                } else {
                    // Just update last sign-in timestamp
                    try {
                        firestore.collection("users").document(user.uid)
                            .update("lastSignInAt", System.currentTimeMillis())
                            .await()
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to update last sign-in time: ${e.message}")
                        // Continue anyway since login is successful
                    }
                }
                
                Log.d(TAG, "User signed in successfully with email: ${user.email}")
                return Result.success(user)
            } catch (e: Exception) {
                Log.e(TAG, "Firebase authentication failed: ${e.message}")
                
                // If Firebase auth fails, check our custom hashed storage as a fallback
                // This might happen if Firebase auth is somehow out of sync with our custom implementation
                // Get user by email from Firestore
                try {
                    val querySnapshot = firestore.collection("users")
                        .whereEqualTo("email", email)
                        .get()
                        .await()
                    
                    if (querySnapshot.isEmpty) {
                        return Result.failure(Exception("Authentication failed: Invalid credentials"))
                    }
                    
                    val userDoc = querySnapshot.documents.first()
                    val hashedPassword = userDoc.getString("hashedPassword")
                    val salt = userDoc.getString("salt")
                    
                    if (hashedPassword != null && salt != null) {
                        val storedPassword = PasswordHasher.StoredPassword(salt, hashedPassword)
                        
                        if (PasswordHasher.verifyPassword(password, storedPassword)) {
                            // Password matches but Firebase auth failed - exceptional case
                            Log.d(TAG, "Custom hash verification succeeded but Firebase auth failed")
                            return Result.failure(Exception("Authentication system error. Please contact support."))
                        }
                    }
                    
                    // If we reach here, both Firebase and our custom verification failed
                    return Result.failure(Exception("Authentication failed: Invalid credentials"))
                } catch (e: Exception) {
                    Log.e(TAG, "Error verifying custom hash: ${e.message}")
                    return Result.failure(Exception("Authentication failed: ${e.message}"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Sign in failed", e)
            Result.failure(e)
        }
    }
    
    // Get Google sign-in intent
    suspend fun getGoogleSignInIntent(): Intent {
        try {
            Log.d(TAG, "Getting Google Sign-In intent")
            
            // Check if Google Play Services are available
            val googleApiAvailability = GoogleApiAvailability.getInstance()
            val resultCode = googleApiAvailability.isGooglePlayServicesAvailable(context)
            
            if (resultCode != com.google.android.gms.common.ConnectionResult.SUCCESS) {
                val errorString = googleApiAvailability.getErrorString(resultCode)
                Log.w(TAG, "Google Play Services not available with code: $resultCode, error: $errorString")
                if (googleApiAvailability.isUserResolvableError(resultCode)) {
                    Log.d(TAG, "Google Play Services issue is user-resolvable")
                    // Try to resolve the issue
                    try {
                        val intent = googleApiAvailability.getErrorResolutionIntent(resultCode)
                        if (intent != null) {
                            return intent
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to get error resolution intent", e)
                    }
                }
                
                // Return an empty intent that will be handled by the app
                return Intent().apply {
                    putExtra("error", "Google Play Services not available (code: $resultCode, error: $errorString)")
                }
            }
            
            // Get the client ID from resources
            val clientId = context.getString(R.string.web_client_id)
            Log.d(TAG, "Using client ID: $clientId")
            
            // Additional logging to debug client ID issues
            if (clientId.isEmpty() || clientId.contains("placeholder")) {
                Log.e(TAG, "Invalid client ID: $clientId")
                return Intent().apply {
                    putExtra("error", "Invalid client ID configuration")
                }
            }
            
            // Build the Google Sign-In options with improved configuration
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestProfile()
                .requestIdToken(clientId)
                .build()
            
            Log.d(TAG, "GSO configured with email, profile, and ID token")
            
            // Initialize GoogleSignInClient with fresh configuration
            googleSignInClient = GoogleSignIn.getClient(context, gso)
            
            // DO NOT force sign-out first - this was causing issues with the flow
            // Instead, check if there's an existing account
            val lastSignedInAccount = GoogleSignIn.getLastSignedInAccount(context)
            if (lastSignedInAccount != null) {
                Log.d(TAG, "Found existing Google Sign-In account: ${lastSignedInAccount.email}")
            }
            
            // Log the SHA fingerprints for debugging - these should be added to Firebase console
            GoogleServicesHelper.logPackageInfo(context)
            
            // Get the intent - use default flags only
            val signInIntent = googleSignInClient.signInIntent
            
            // Set chooser flag explicitly - avoid using additional flags that might cause issues
            signInIntent.putExtra("prompt", "select_account")
            
            Log.d(TAG, "Google sign-in intent created successfully")
            return signInIntent
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get Google sign-in intent: ${e.message}", e)
            e.printStackTrace()
            // Return an empty intent as a fallback
            return Intent().apply {
                putExtra("error", "Google sign-in unavailable: ${e.message}")
            }
        }
    }
    
    // Handle Google sign-in result
    suspend fun handleGoogleSignInResult(task: Task<GoogleSignInAccount>, isSignUp: Boolean = false): Result<Pair<FirebaseUser, Boolean>> {
        return try {
            Log.d(TAG, "Handling Google sign-in result")
            
            // Get account data from the task
            val account = try {
                task.getResult(ApiException::class.java)
            } catch (e: ApiException) {
                // Log detailed error information
                Log.e(TAG, "Google Sign-In failed with status code: ${e.statusCode}")
                Log.e(TAG, "Error message: ${e.message}")
                Log.e(TAG, "Error status: ${e.status}")
                
                // Check if this is a security exception related to SHA certificate
                if (GoogleServicesHelper.isSecurityExceptionDueToSHA(e)) {
                    Log.e(TAG, "Google Sign-In failed due to SHA certificate mismatch", e)
                    GoogleServicesHelper.logPackageInfo(context)
                    val errorMessage = GoogleServicesHelper.getSecurityExceptionAdvice()
                    return Result.failure(Exception(errorMessage))
                }
                
                // Network errors - provide more specific guidance
                if (e.statusCode == 7 || e.statusCode == 17) {
                    Log.e(TAG, "Google sign-in network error: ${e.statusCode}", e)
                    return Result.failure(Exception("Network error during Google sign-in. Please check your internet connection and try again."))
                }
                
                // Handle specific error codes
                val errorMessage = when (e.statusCode) {
                    0 -> "Sign-in was cancelled by the user"
                    8 -> "Internal error occurred during sign-in"
                    10 -> "Developer error - check your configuration"
                    12 -> "Sign-in is currently in progress"
                    13 -> "Sign-in failed due to network issues"
                    16 -> "Sign-in failed - please try again"
                    else -> "Google sign-in failed: ${e.message} (code: ${e.statusCode})"
                }
                
                Log.e(TAG, "Google sign in API exception: $errorMessage")
                return Result.failure(Exception(errorMessage))
            }
            
            // Check if ID token is present
            val idToken = account.idToken
            if (idToken == null) {
                Log.e(TAG, "Google Sign-In successful but ID token is null")
                return Result.failure(Exception("Google Sign-In authentication token is missing"))
            }
            
            Log.d(TAG, "Successfully obtained Google Sign-In token: ${idToken.take(10)}...")
            
            // Exchange Google token for Firebase credentials
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            Log.d(TAG, "Created Firebase credential from Google token")
            
            try {
                // First check if user exists in Firestore
                val email = account.email ?: ""
                val existingUserDoc = if (email.isNotEmpty()) {
                    try {
                        firestore.collection("users")
                            .whereEqualTo("email", email)
                            .get()
                            .await()
                    } catch (e: Exception) {
                        Log.w(TAG, "Error checking existing user: ${e.message}")
                        null
                    }
                } else null
                
                val existingUser = existingUserDoc?.documents?.firstOrNull()
                
                // Attempt Firebase authentication
                val authResult = auth.signInWithCredential(credential).await()
                val user = authResult.user
                
                if (user == null) {
                    Log.e(TAG, "Firebase auth successful but user is null")
                    return Result.failure(Exception("Failed to get user from Firebase"))
                }
                
                Log.d(TAG, "Successfully authenticated with Firebase using Google credential")
                
                // Check if this is a new user according to Firebase
                val isNewUser = authResult.additionalUserInfo?.isNewUser ?: false
                
                // Create or update user document in Firestore
                val userEmail = user.email ?: account.email ?: ""
                val userData = hashMapOf<String, Any>(
                    "uid" to user.uid,
                    "email" to userEmail,
                    "username" to (user.displayName ?: account.displayName ?: "User"),
                    "photoUrl" to (user.photoUrl?.toString() ?: account.photoUrl?.toString() ?: ""),
                    "lastSignInAt" to com.google.firebase.Timestamp.now(),
                    "signInMethod" to "google"
                )
                
                if (isNewUser) {
                    userData["createdAt"] = com.google.firebase.Timestamp.now()
                }
                
                // Update Firestore document
                try {
                    if (existingUser != null) {
                        // Update existing user document
                        firestore.collection("users").document(existingUser.id)
                            .set(userData, com.google.firebase.firestore.SetOptions.merge())
                            .await()
                        Log.d(TAG, "Updated existing user document in Firestore")
                    } else {
                        // Create new user document
                        firestore.collection("users").document(user.uid)
                            .set(userData)
                            .await()
                        Log.d(TAG, "Created new user document in Firestore")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to update Firestore, but continuing with auth", e)
                    // Continue with authentication even if Firestore update fails
                }
                
                Result.success(Pair(user, existingUser != null))
            } catch (e: Exception) {
                Log.e(TAG, "Firebase authentication with Google credential failed", e)
                return Result.failure(Exception("Firebase authentication failed: ${e.message}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error handling Google sign-in result", e)
            Result.failure(e)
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
            Log.e(TAG, "Error signing out of Google: ${e.message}", e)
            // Continue even if Google sign-out fails
        }
    }
    
    // Delete current user account and all associated data
    suspend fun deleteUserAccount(): Result<Unit> {
        val currentUser = auth.currentUser ?: return Result.failure(Exception("No user is currently signed in"))
        
        return try {
            val userId = currentUser.uid
            val email = currentUser.email
            val providerId = currentUser.providerData.firstOrNull()?.providerId
            
            Log.d(TAG, "Starting account deletion for user $userId with provider $providerId")
            
            // Store auth token for re-authentication if needed
            var authToken: String? = null
            if (providerId == "google.com") {
                try {
                    val account = GoogleSignIn.getLastSignedInAccount(context)
                    authToken = account?.idToken
                    Log.d(TAG, "Stored auth token for potential re-authentication")
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to get auth token: ${e.message}")
                }
            }
            
            // 1. Delete user data from Firestore - do this FIRST
            try {
                // Delete main user document
                firestore.collection("users").document(userId).delete().await()
                Log.d(TAG, "Deleted user document for $userId")
                
                // Delete user's saved products
                try {
                    val savedProducts = firestore.collection("users").document(userId)
                        .collection("saved_products").get().await()
                    
                    for (doc in savedProducts.documents) {
                        doc.reference.delete().await()
                    }
                    Log.d(TAG, "Deleted ${savedProducts.size()} saved products for user $userId")
                } catch (e: Exception) {
                    Log.w(TAG, "Error deleting saved products: ${e.message}")
                }
                
                // Delete user's health profile
                try {
                    val healthProfileRef = firestore.collection("users").document(userId)
                        .collection("healthProfile").document("profile")
                    healthProfileRef.delete().await()
                    Log.d(TAG, "Deleted health profile for user $userId")
                } catch (e: Exception) {
                    Log.w(TAG, "Error deleting health profile: ${e.message}")
                }
                
                // Delete user's scan history
                try {
                    val scanHistory = firestore.collection("users").document(userId)
                        .collection("scan_history").get().await()
                    
                    for (doc in scanHistory.documents) {
                        doc.reference.delete().await()
                    }
                    Log.d(TAG, "Deleted ${scanHistory.size()} scan history records for user $userId")
                } catch (e: Exception) {
                    Log.w(TAG, "Error deleting scan history: ${e.message}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting user data from Firestore: ${e.message}", e)
                return Result.failure(Exception("Failed to delete user data. Please try again."))
            }
            
            // 2. Handle Google account revocation if needed
            if (providerId == "google.com") {
                try {
                    // Initialize Google Sign In client with full options
                    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestIdToken(context.getString(R.string.web_client_id))
                        .requestEmail()
                        .build()
                    val googleSignInClient = GoogleSignIn.getClient(context, gso)
                    
                    // Revoke access and wait for it to complete
                    googleSignInClient.revokeAccess().await()
                    
                    // Also sign out to clear local state
                    googleSignInClient.signOut().await()
                    
                    Log.d(TAG, "Successfully revoked Google access")
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to revoke Google access: ${e.message}")
                    // Continue anyway
                }
            }
            
            // 3. Delete Firebase Auth account with re-authentication if needed
            try {
                // Try to delete the user account
                currentUser.delete().await()
                Log.d(TAG, "Successfully deleted user account from Firebase Authentication")
            } catch (e: Exception) {
                // If this fails due to authentication issues, try to re-authenticate first
                if (e.message?.contains("requires recent authentication") == true) {
                    Log.w(TAG, "Authentication required for deletion, attempting to re-authenticate")
                    
                    try {
                        // Re-authenticate based on provider
                        if (providerId == "google.com" && authToken != null) {
                            val credential = GoogleAuthProvider.getCredential(authToken, null)
                            currentUser.reauthenticate(credential).await()
                            Log.d(TAG, "Re-authenticated with Google")
                            
                            // Try deletion again
                            currentUser.delete().await()
                            Log.d(TAG, "Successfully deleted user account after re-authentication")
                        } else {
                            // For other providers, we can't automatically re-authenticate
                            return Result.failure(Exception("Recent authentication required to delete account. Please log out and log in again before deleting your account."))
                        }
                    } catch (reAuthEx: Exception) {
                        Log.e(TAG, "Re-authentication failed: ${reAuthEx.message}", reAuthEx)
                        return Result.failure(Exception("Failed to authenticate for account deletion: ${reAuthEx.message}"))
                    }
                } else {
                    Log.e(TAG, "Failed to delete user account: ${e.message}", e)
                    return Result.failure(e)
                }
            }
            
            // 4. Final sign out to clear any cached credentials
            try {
                auth.signOut()
                if (::googleSignInClient.isInitialized) {
                    googleSignInClient.signOut()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error during final sign out: ${e.message}")
                // Continue anyway, the auth account has been deleted
            }
            
            // 5. Verify deletion was successful
            if (auth.currentUser != null) {
                Log.e(TAG, "User still exists after deletion attempt!")
                return Result.failure(Exception("Failed to delete account completely"))
            }
            
            Log.d(TAG, "Account deletion completed successfully")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete user account: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    // Check if an email is already registered
    suspend fun isEmailRegistered(email: String): Boolean {
        return try {
            val signInMethods = auth.fetchSignInMethodsForEmail(email).await().signInMethods
            !signInMethods.isNullOrEmpty()
        } catch (e: Exception) {
            Log.e(TAG, "Error checking if email is registered: ${e.message}", e)
            false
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
            Log.e(TAG, "Error getting username: ${e.message}")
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
    
    // Helper method to send welcome email (using Firebase Cloud Functions)
    private suspend fun sendWelcomeEmail(email: String, username: String): Boolean {
        return try {
            val result = EmailSender.sendWelcomeEmail(email, username)
            result.isSuccess
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Failed to send welcome email", e)
            false
        }
    }

    companion object {
        private const val TAG = "FirebaseAuthManager"
    }
} 