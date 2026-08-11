package com.example.toxitracker.screens

import android.util.Log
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.utils.FirebaseAuthManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.widget.Toast
import com.example.toxitracker.utils.CloudFunctionsHelper

@Composable
fun EmailVerificationScreen(
    navController: NavHostController,
    email: String,
    tempDocId: String
) {
    var otp by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var remainingTime by remember { mutableStateOf(120) } // 2 minutes countdown
    var emailSent by remember { mutableStateOf(true) } // Start with assumption email is sent
    val context = LocalContext.current
    val authManager = remember { FirebaseAuthManager(context) }
    val coroutineScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        // Start countdown
        for (i in remainingTime downTo 0) {
            remainingTime = i
            delay(1000)
        }
        
        // Focus on OTP field
        focusRequester.requestFocus()
    }
    
    // Format remaining time as MM:SS
    val formattedTime = remember(remainingTime) {
        val minutes = remainingTime / 60
        val seconds = remainingTime % 60
        String.format("%02d:%02d", minutes, seconds)
    }
    
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start
        ) {
            // Back button
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier.size(24.dp)
                )
            }
            
            // Title
            Text(
                text = "Verify Your Email",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // Email sent confirmation
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E9) // Light green background
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.size(16.dp))
                    Column {
                        Text(
                            text = "Verification code sent to:",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            // Instructions
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF5F5F5)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFF2196F3),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.size(16.dp))
                    Column {
                        Text(
                            text = "Please check your email",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "• Enter the 6-digit code sent to your email\n• The code expires in 10 minutes\n• Check your spam folder if you don't see it",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            
            // OTP input field
            OutlinedTextField(
                value = otp,
                onValueChange = { 
                    // Only allow numbers and limit to 6 digits
                    if (it.length <= 6 && it.all { char -> char.isDigit() }) {
                        otp = it
                        errorMessage = null
                    }
                },
                label = { Text("Verification Code") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .focusRequester(focusRequester),
                shape = RoundedCornerShape(8.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                isError = errorMessage != null
            )
            
            // Error message
            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
            
            // Remaining time
            Text(
                text = "Resend code in $formattedTime",
                style = MaterialTheme.typography.bodyMedium,
                color = if (remainingTime > 0) Color.Gray else Color.Transparent,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // Resend button
            TextButton(
                onClick = {
                    coroutineScope.launch {
                        isLoading = true
                        try {
                            val result = authManager.resendOTP(email, tempDocId)
                            if (result.isSuccess) {
                                Toast.makeText(context, "Verification code resent! Please check your email", Toast.LENGTH_SHORT).show()
                                emailSent = true
                                // Reset timer
                                remainingTime = 120
                            } else {
                                emailSent = false
                                errorMessage = result.exceptionOrNull()?.message ?: "Failed to resend verification code"
                            }
                        } catch (e: Exception) {
                            emailSent = false
                            errorMessage = e.message
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = remainingTime == 0 && !isLoading,
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                Text("Resend Code")
            }
            
            // Verify button
            Button(
                onClick = {
                    if (otp.length != 6) {
                        errorMessage = "Please enter a valid 6-digit code"
                        return@Button
                    }
                    
                    coroutineScope.launch {
                        isLoading = true
                        try {
                            val result = authManager.verifyOTPAndCompleteSignup(email, otp, tempDocId)
                            if (result.isSuccess) {
                                Toast.makeText(context, "Email verified successfully!", Toast.LENGTH_SHORT).show()
                                // Navigate to health profile screen
                                navController.navigate(Screen.HealthProfile.route) {
                                    popUpTo(Screen.SignUp.route) { inclusive = true }
                                }
                            } else {
                                errorMessage = result.exceptionOrNull()?.message ?: "Verification failed"
                            }
                        } catch (e: Exception) {
                            Log.e("EmailVerificationScreen", "Verification failed", e)
                            errorMessage = e.message ?: "Verification failed"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50) // Green color
                ),
                shape = RoundedCornerShape(8.dp),
                enabled = otp.length == 6 && !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Verify",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            // Did not receive email help text
            if (!emailSent) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Didn't receive the email?",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "• Check your spam or junk folder\n• Verify that $email is correct\n• Wait a few minutes for the email to arrive",
                    style = MaterialTheme.typography.bodySmall
                )
                
                // Add debug card with instructions
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E0) // Light orange background
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Alternative Verification Options:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "• Use the 'Show OTP Code' button below\n• Check the logcat in Android Studio\n• Filter logs by 'FirebaseAuthManager'\n• Look for 'IMPORTANT - Verification OTP'",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            
            // Email test button and dialog
            var showTestDialog by remember { mutableStateOf(false) }
            var testResult by remember { mutableStateOf("") }
            var isTestLoading by remember { mutableStateOf(false) }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Debug: Show last OTP
            val debugEnabled = true // Set to true to enable this feature
            if (debugEnabled) {
                OutlinedButton(
                    onClick = {
                        // Get OTP either from memory or for the current email
                        val lastOtp = authManager.getOtpForEmail(email) 
                            ?: authManager.getLastGeneratedOTP()
                        
                        if (lastOtp.isNotEmpty()) {
                            Toast.makeText(context, "Last OTP: $lastOtp (copied to field)", Toast.LENGTH_LONG).show()
                            otp = lastOtp
                        } else {
                            // Provide helpful guidance if OTP not found
                            Toast.makeText(
                                context, 
                                "No OTP found. Press 'Resend Code' to generate a new one.", 
                                Toast.LENGTH_LONG
                            ).show()
                            
                            // Automatically trigger resend if timer is at 0
                            if (remainingTime == 0) {
                                coroutineScope.launch {
                                    isLoading = true
                                    try {
                                        val result = authManager.resendOTP(email, tempDocId)
                                        if (result.isSuccess) {
                                            val newOtp = authManager.getOtpForEmail(email)
                                            if (newOtp.isNotEmpty()) {
                                                Toast.makeText(
                                                    context, 
                                                    "New OTP: $newOtp (copied to field)",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                                otp = newOtp
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    "New code sent! Check logs for OTP",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                            emailSent = true
                                            remainingTime = 120
                                        } else {
                                            emailSent = false
                                            errorMessage = result.exceptionOrNull()?.message 
                                                ?: "Failed to resend verification code"
                                        }
                                    } catch (e: Exception) {
                                        emailSent = false
                                        errorMessage = e.message
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Text("Show OTP Code (Debug)")
                }
            }
            
            OutlinedButton(
                onClick = {
                    coroutineScope.launch {
                        isTestLoading = true
                        testResult = CloudFunctionsHelper.testEmailFunctionality(context)
                        isTestLoading = false
                        showTestDialog = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isTestLoading
            ) {
                if (isTestLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Diagnose Email Issues")
                }
            }
            
            if (showTestDialog) {
                AlertDialog(
                    onDismissRequest = { showTestDialog = false },
                    title = { Text("Email Diagnostics") },
                    text = { Text(testResult) },
                    confirmButton = {
                        TextButton(onClick = { showTestDialog = false }) {
                            Text("OK")
                        }
                    }
                )
            }
        }
    }
} 