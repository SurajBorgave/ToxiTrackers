package com.example.toxitracker.screens

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.navigation.Screen.Companion.createRoute
import com.example.toxitracker.utils.FirebaseAuthManager
import com.example.toxitracker.utils.GoogleServicesHelper
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch

@Composable
fun SignUpScreen(navController: NavHostController) {
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var acceptTerms by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    
    val context = LocalContext.current
    val authManager = remember { FirebaseAuthManager(context) }
    val coroutineScope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage: String? by remember { mutableStateOf<String?>(null) }
    
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // Release loading state immediately
        isLoading = false
        
        // First check if the result is OK
        if (result.resultCode != Activity.RESULT_OK) {
            // Just log cancellations (code 0) but don't show error toast
            if (result.resultCode == Activity.RESULT_CANCELED) {
                Log.d("SignUpScreen", "Google sign-in was cancelled by user")
                return@rememberLauncherForActivityResult
            } else {
                Log.e("SignUpScreen", "Google sign-in failed with result code: ${result.resultCode}")
                Toast.makeText(context, "Google sign-in failed", Toast.LENGTH_SHORT).show()
                return@rememberLauncherForActivityResult
            }
        }
        
        // Check if there's data in the result
        if (result.data == null) {
            Log.e("SignUpScreen", "Google sign-in returned null data")
            Toast.makeText(context, "Google sign-in failed", Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }
        
        // Process the sign-in data
        coroutineScope.launch {
            isLoading = true
            try {
                Log.d("SignUpScreen", "Handling Google sign-in result")
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                val account = try {
                    task.getResult(ApiException::class.java)
                } catch (e: ApiException) {
                    Log.e("SignUpScreen", "Google sign-in failed with code: ${e.statusCode}", e)
                    
                    // Check if this is a security exception due to SHA mismatch
                    if (GoogleServicesHelper.isSecurityExceptionDueToSHA(e)) {
                        val advice = GoogleServicesHelper.getSecurityExceptionAdvice()
                        Log.e("SignUpScreen", advice)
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
                
                Log.d("SignUpScreen", "Google sign-in successful, authenticating with Firebase")
                val authResult = authManager.handleGoogleSignInResult(task, true)
                
                if (authResult.isSuccess) {
                    val (user, isExistingUser) = authResult.getOrNull()!!
                    
                    if (isExistingUser) {
                        // User already exists, get their username
                        val username = user.displayName ?: authManager.getUsernameForUser(user.uid)
                        Log.d("SignUpScreen", "Google user already exists, signing in")
                        Toast.makeText(
                            context,
                            "Welcome back, $username!",
                            Toast.LENGTH_SHORT
                        ).show()
                        // Navigate directly to Home for existing users
                        navController.navigate(Screen.Home.route) {
                            // Clear the entire back stack
                            popUpTo(0) { inclusive = true }
                            // Setting this flag prevents going back
                            launchSingleTop = true
                        }
                    } else {
                        Log.d("SignUpScreen", "Firebase authentication successful, navigating to health profile")
                        Toast.makeText(context, "Sign up successful!", Toast.LENGTH_SHORT).show()
                        // For new users, navigate to health profile
                        navController.navigate(Screen.HealthProfile.route) {
                            // Clear the entire back stack
                            popUpTo(0) { inclusive = true }

                            // Setting this flag prevents going back
                            launchSingleTop = true
                        }
                    }
                } else {
                    val exception = authResult.exceptionOrNull()
                    Log.e("SignUpScreen", "Firebase authentication failed", exception)
                    Toast.makeText(
                        context,
                        "Authentication failed: ${exception?.message ?: "Unknown error"}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Log.e("SignUpScreen", "Error during Google sign-in", e)
                Toast.makeText(
                    context,
                    "Error: ${e.message ?: "Unknown error"}",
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
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(40.dp) // adjust size as needed
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = "Back",
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = stringResource(id = R.string.create_account),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        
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
            )
        )
        
        // Username field
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text(stringResource(id = R.string.username)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            )
        )
        
        // Password field
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(id = R.string.password)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            )
        )
        
        // Confirm Password field
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text(stringResource(id = R.string.confirm_password)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            )
        )
        
        // Terms & Conditions checkbox
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = acceptTerms,
                onCheckedChange = { acceptTerms = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFF4CAF50)
                )
            )
            Text(
                text = stringResource(id = R.string.terms_conditions),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        
        // Sign Up button
        ElevatedButton(
            onClick = { 
                coroutineScope.launch {
                    isLoading = true
                    try {
                        // Validate password match first
                        if (password != confirmPassword) {
                            Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                            isLoading = false
                            return@launch
                        }
                        
                        // Validate input fields
                        if (email.isBlank() || password.isBlank() || username.isBlank()) {
                            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                            isLoading = false
                            return@launch
                        }
                        
                        if (password.length < 6) {
                            Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                            isLoading = false
                            return@launch
                        }
                        
                        Log.d("SignUpScreen", "Attempting to sign up with email: $email")
                        
                        // Create account but don't sign in yet - we need email verification first
                        val result = authManager.createAccountWithEmail(email, password, username)
                        
                        if (result.isSuccess) {
                            val tempDocId = result.getOrNull()!!
                            Log.d("SignUpScreen", "Account creation successful, navigating to verification")
                            Toast.makeText(context, "Verification code sent to your email", Toast.LENGTH_SHORT).show()
                            
                            // Navigate to email verification screen
                            navController.navigate(
                                Screen.EmailVerification.createRoute(
                                    email = email,
                                    tempDocId = tempDocId
                                )
                            )
                        } else {
                            val exception = result.exceptionOrNull()
                            Log.e("SignUpScreen", "Sign up initiation failed", exception)
                            
                            // Check if this is an "email in use" error, give a better message
                            if (exception?.message?.contains("Email already in use") == true) {
                                Toast.makeText(
                                    context,
                                    "This email is already registered. Please log in instead.",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                Toast.makeText(
                                    context,
                                    "Sign up failed: ${exception?.message ?: "Unknown error"}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("SignUpScreen", "Exception during sign up", e)
                        Toast.makeText(
                            context,
                            "Error: ${e.message ?: "Unknown error"}",
                            Toast.LENGTH_LONG
                        ).show()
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
            enabled = email.isNotEmpty() && username.isNotEmpty() && 
                     password.isNotEmpty() && confirmPassword.isNotEmpty() && 
                     password == confirmPassword && acceptTerms && !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = stringResource(id = R.string.sign_up),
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
        
        // Social signup options
        OutlinedButton(
            onClick = {
                errorMessage = null
                Log.d("SignUpScreen", "Starting Google sign-in flow")
                
                coroutineScope.launch {
                    try {
                        isLoading = true
                        val signInIntent = authManager.getGoogleSignInIntent()
                        
                        // Check if there's an error in the intent
                        if (signInIntent.hasExtra("error")) {
                            val error = signInIntent.getStringExtra("error") ?: "Unknown error"
                            Log.e("SignUpScreen", "Error in Google sign-in intent: $error")
                            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                            isLoading = false
                            return@launch
                        }
                        
                        // Launch the Google sign-in
                        googleSignInLauncher.launch(signInIntent)
                    } catch (e: Exception) {
                        Log.e("SignUpScreen", "Error launching Google sign-in", e)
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
        
        // Login link
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.already_have_account),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = { 
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                }
            ) {
                Text(
                    text = stringResource(id = R.string.login),
                    color = Color(0xFF4CAF50), // Green color for the link
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        // Bottom padding
        Spacer(modifier = Modifier.height(16.dp))
    }
} 