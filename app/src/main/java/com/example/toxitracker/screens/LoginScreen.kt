package com.example.toxitracker.screens

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.utils.FirebaseAuthManager
import com.example.toxitracker.utils.GoogleServicesHelper
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavHostController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val authManager = remember { FirebaseAuthManager(context) }
    
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // Release loading state immediately
        isLoading = false
        
        // First check if the result is OK
        if (result.resultCode != Activity.RESULT_OK) {
            // Just log cancellations (code 0) but don't show error toast
            if (result.resultCode == Activity.RESULT_CANCELED) {
                Log.d("LoginScreen", "Google sign-in was cancelled by user")
                return@rememberLauncherForActivityResult
            } else {
                Log.e("LoginScreen", "Google sign-in failed with result code: ${result.resultCode}")
                Toast.makeText(context, "Google sign-in failed", Toast.LENGTH_SHORT).show()
                return@rememberLauncherForActivityResult
            }
        }
        
        // Check if there's data in the result
        if (result.data == null) {
            Log.e("LoginScreen", "Google sign-in returned null data")
            Toast.makeText(context, "Google sign-in failed", Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }
        
        // Process the sign-in data
        coroutineScope.launch {
            isLoading = true
            try {
                Log.d("LoginScreen", "Handling Google sign-in result")
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                val account = try {
                    task.getResult(ApiException::class.java)
                } catch (e: ApiException) {
                    Log.e("LoginScreen", "Google sign-in failed with code: ${e.statusCode}", e)
                    
                    // Check if this is a security exception due to SHA mismatch
                    if (GoogleServicesHelper.isSecurityExceptionDueToSHA(e)) {
                        val advice = GoogleServicesHelper.getSecurityExceptionAdvice()
                        Log.e("LoginScreen", advice)
                        Toast.makeText(context, advice, Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(
                            context,
                            "Google sign-in failed: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    
                    isLoading = false
                    return@launch
                }
                
                Log.d("LoginScreen", "Google sign-in successful, authenticating with Firebase")
                val authResult = authManager.handleGoogleSignInResult(task, false)
                
                if (authResult.isSuccess) {
                    Log.d("LoginScreen", "Firebase authentication successful, navigating to home screen")
                    val (user, _) = authResult.getOrNull()!!
                    val username = user.displayName ?: authManager.getUsernameForUser(user.uid)
                    Toast.makeText(context, "Welcome back, $username!", Toast.LENGTH_SHORT).show()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                } else {
                    val exception = authResult.exceptionOrNull()
                    Log.e("LoginScreen", "Firebase authentication failed", exception)
                    errorMessage = "Authentication failed: ${exception?.message ?: "Unknown error"}"
                    
                    // Check if this is a deleted account error and provide a clearer message
                    if (exception?.message?.contains("was previously deleted") == true || 
                        exception?.message?.contains("Please sign up first") == true) {
                        // Offer navigation to signup
                        Toast.makeText(
                            context,
                            "Account not found or was deleted. Please sign up to create a new account.",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        Toast.makeText(
                            context,
                            errorMessage,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("LoginScreen", "Error during Google sign-in", e)
                errorMessage = "Error: ${e.message ?: "Unknown error"}"
                Toast.makeText(
                    context,
                    errorMessage,
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                isLoading = false
            }
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .padding(vertical = 16.dp)
        ) {// Back button
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_back),
                contentDescription = "Back",
                modifier = Modifier.size(24.dp)
            )
        }
        
        // Welcome back text
        Text(
            text = stringResource(id = R.string.welcome_back),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )}
        
        // Email field
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(id = R.string.email)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            isError = errorMessage != null
        )
        
        // Password field
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(id = R.string.password)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            isError = errorMessage != null
        )
        
        // Error message
        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
            )
        }
        
        // Forgot password
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            TextButton(
                onClick = {
                    if (email.isNotEmpty()) {
                        coroutineScope.launch {
                            try {
                                val result = authManager.resetPassword(email)
                                if (result.isSuccess) {
                                    Toast.makeText(
                                        context,
                                        "Password reset email sent to $email",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Failed to send reset email: ${result.exceptionOrNull()?.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "Error: ${e.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    } else {
                        Toast.makeText(
                            context,
                            "Please enter your email address first",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            ) {
                Text(
                    text = stringResource(id = R.string.forgot_password),
                    color = Color(0xFF4CAF50), // Green color for the link
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        
        // Login button
        ElevatedButton(
            onClick = { 
                coroutineScope.launch {
                    isLoading = true
                    errorMessage = null
                    
                    if (email.isBlank() || password.isBlank()) {
                        errorMessage = "Please fill in all fields"
                        isLoading = false
                        return@launch
                    }
                    
                    try {
                        val result = authManager.signInWithEmail(email, password)
                        if (result.isSuccess) {
                            // Get the username for the welcome message
                            val user = result.getOrNull()!!
                            val username = authManager.getUsernameForUser(user.uid)
                            
                            // Navigate to HomeScreen after successful login
                            Toast.makeText(context, "Welcome back, $username!", Toast.LENGTH_SHORT).show()
                            navController.navigate(Screen.Home.route) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        } else {
                            val exception = result.exceptionOrNull()
                            Log.e("LoginScreen", "Login failed", exception)
                            errorMessage = "Login failed: ${exception?.message ?: "Invalid credentials"}"
                            
                            // Check if this is a deleted account or non-existent account error
                            if (exception?.message?.contains("was previously deleted") == true || 
                                exception?.message?.contains("Account not found") == true) {
                                // Suggest signup instead
                                errorMessage = "Account not found or was deleted. Please sign up to create a new account."
                                
                                // Show a more helpful toast
                                Toast.makeText(
                                    context,
                                    "This account doesn't exist or was deleted. Would you like to sign up instead?",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("LoginScreen", "Exception during login", e)
                        errorMessage = "Error: ${e.message}"
                        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.elevatedButtonColors(
                containerColor = Color(0xFF4CAF50) // Green color
            ),
            shape = RoundedCornerShape(8.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = stringResource(id = R.string.login),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        
        // Divider with "or" text
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Divider(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
            )
            Text(
                text = stringResource(id = R.string.or),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Divider(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
            )
        }
        
        // Social login options
        OutlinedButton(
            onClick = {
                errorMessage = null
                Log.d("LoginScreen", "Starting Google sign-in flow")
                
                coroutineScope.launch {
                    try {
                        isLoading = true
                        val signInIntent = authManager.getGoogleSignInIntent()
                        
                        // Check if there's an error in the intent
                        if (signInIntent.hasExtra("error")) {
                            val error = signInIntent.getStringExtra("error") ?: "Unknown error"
                            Log.e("LoginScreen", "Error in Google sign-in intent: $error")
                            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                            isLoading = false
                            return@launch
                        }
                        
                        // Launch the Google sign-in
                        googleSignInLauncher.launch(signInIntent)
                    } catch (e: Exception) {
                        Log.e("LoginScreen", "Error launching Google sign-in", e)
                        Toast.makeText(
                            context,
                            "Error starting Google sign-in: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                        isLoading = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            enabled = !isLoading,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_google),
                    contentDescription = "Google Logo",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(id = R.string.continue_with_google),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        
        // Sign up link
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.dont_have_account),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = { 
                    navController.navigate(Screen.SignUp.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            ) {
                Text(
                    text = stringResource(id = R.string.sign_up),
                    color = Color(0xFF4CAF50), // Green color for the link
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
} 