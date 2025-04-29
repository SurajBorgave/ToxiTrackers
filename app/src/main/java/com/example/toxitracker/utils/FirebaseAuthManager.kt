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

class FirebaseAuthManager(private val context: Context) {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val googleSignInClient: GoogleSignInClient
    
    init {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.web_client_id))
            .requestEmail()
            .build()
        
        googleSignInClient = GoogleSignIn.getClient(context, gso)
    }
    
    // Get current user
    fun getCurrentUser(): FirebaseUser? = auth.currentUser
    
    // Check if user is logged in
    fun isUserLoggedIn(): Boolean = auth.currentUser != null
    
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
        return googleSignInClient.signInIntent
    }
    
    // Handle Google sign-in result
    suspend fun handleGoogleSignInResult(task: Task<GoogleSignInAccount>): Result<Pair<FirebaseUser, Boolean>> {
        return try {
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
        } catch (e: Exception) {
            Log.e("FirebaseAuthManager", "Google sign in failed", e)
            Result.failure(e)
        }
    }
    
    // Sign out
    fun signOut() {
        auth.signOut()
        googleSignInClient.signOut()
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
} 