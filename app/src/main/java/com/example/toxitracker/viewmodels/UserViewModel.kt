package com.example.toxitracker.viewmodels

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.toxitracker.utils.FirebaseAuthManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class UserViewModel(private val context: Context) : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val authManager = FirebaseAuthManager(context)
    
    // User state
    private val _currentUser = MutableStateFlow<FirebaseUser?>(null)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()
    
    // Profile photo URL
    private val _profilePhotoUrl = MutableStateFlow<String?>(null)
    val profilePhotoUrl: StateFlow<String?> = _profilePhotoUrl.asStateFlow()
    
    // Username
    private val _username = MutableStateFlow<String?>(null)
    val username: StateFlow<String?> = _username.asStateFlow()
    
    init {
        // Initialize the current user and profile photo
        viewModelScope.launch {
            updateCurrentUser()
        }
    }
    
    fun updateCurrentUser() {
        viewModelScope.launch {
            val user = auth.currentUser
            _currentUser.value = user
            
            if (user != null) {
                try {
                    // First try to get profile photo from Auth
                    val photoUrl = user.photoUrl?.toString()
                    if (!photoUrl.isNullOrEmpty()) {
                        _profilePhotoUrl.value = photoUrl
                    }
                    
                    // Then try to get data from Firestore for completeness
                    val userDoc = firestore.collection("users").document(user.uid).get().await()
                    if (userDoc.exists()) {
                        // Update username
                        val firestoreUsername = userDoc.getString("username")
                        if (!firestoreUsername.isNullOrEmpty()) {
                            _username.value = firestoreUsername
                        } else {
                            _username.value = user.displayName ?: "User"
                        }
                        
                        // Update photo URL if not set from Auth
                        if (_profilePhotoUrl.value.isNullOrEmpty()) {
                            val firestorePhotoUrl = userDoc.getString("photoUrl")
                            if (!firestorePhotoUrl.isNullOrEmpty()) {
                                _profilePhotoUrl.value = firestorePhotoUrl
                            }
                        }
                    } else {
                        // Set default values if no Firestore data
                        _username.value = user.displayName ?: "User"
                        
                        // Create a new document for this user
                        try {
                            val userData = hashMapOf<String, Any>(
                                "email" to (user.email ?: ""),
                                "username" to (user.displayName ?: "User"),
                                "photoUrl" to (user.photoUrl?.toString() ?: ""),
                                "createdAt" to System.currentTimeMillis(),
                                "lastSignInAt" to System.currentTimeMillis(),
                                "providerId" to (user.providerData.firstOrNull()?.providerId ?: ""),
                                "accountRecreated" to 1 // Mark as recreated account
                            )
                            firestore.collection("users").document(user.uid).set(userData).await()
                            Log.d(TAG, "Created new user document for existing Auth user")
                        } catch (e: Exception) {
                            Log.e(TAG, "Error creating user document: ${e.message}")
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error loading user data: ${e.message}")
                    
                    // Fallback to basic user info
                    _username.value = user.displayName ?: "User"
                }
            } else {
                // Clear data when user is null
                _profilePhotoUrl.value = null
                _username.value = null
            }
        }
    }
    
    companion object {
        private const val TAG = "UserViewModel"
    }
}

class UserViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
} 