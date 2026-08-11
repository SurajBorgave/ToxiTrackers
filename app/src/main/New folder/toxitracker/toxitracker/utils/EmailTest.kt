package com.example.toxitracker.utils

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

/**
 * Simple utility to test email sending
 */
object EmailTest {
    private const val TAG = "EmailTest"
    
    // Use credentials from EmailCredentials
    private val EMAIL_USER = EmailCredentials.GMAIL_ADDRESS
    private val EMAIL_PASSWORD = EmailCredentials.GMAIL_APP_PASSWORD
    private val TEST_RECIPIENT = EmailCredentials.GMAIL_ADDRESS // Send to self for testing
    
    /**
     * Send a test email and log detailed diagnostics
     */
    suspend fun sendTestEmail(context: Context): String {
        return try {
            Log.d(TAG, "Starting email test...")
            Log.d(TAG, "Using sender: $EMAIL_USER")
            
            val props = Properties()
            props["mail.debug"] = "true" // Enable debug
            props["mail.smtp.host"] = "smtp.gmail.com"
            props["mail.smtp.port"] = "587"
            props["mail.smtp.auth"] = "true"
            props["mail.smtp.starttls.enable"] = "true"
            props["mail.smtp.starttls.required"] = "true"
            props["mail.smtp.ssl.protocols"] = "TLSv1.2"
            
            val session = Session.getInstance(props, object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication {
                    return PasswordAuthentication(EMAIL_USER, EMAIL_PASSWORD)
                }
            })
            
            session.debug = true // Enable session debugging
            
            withContext(Dispatchers.IO) {
                val message = MimeMessage(session)
                message.setFrom(InternetAddress(EMAIL_USER))
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(TEST_RECIPIENT))
                message.subject = "ToxiTracker Email Test"
                message.setText("This is a test email from ToxiTracker app. If you're seeing this, email sending is working!")
                
                Log.d(TAG, "Connecting to SMTP server...")
                Transport.send(message)
                Log.d(TAG, "Email sent successfully!")
            }
            
            "Email test successful! Check logs for details."
        } catch (e: Exception) {
            val errorMsg = "Email test failed: ${e.message}"
            Log.e(TAG, errorMsg, e)
            
            // Get more details about the exception
            var cause = e.cause
            while (cause != null) {
                Log.e(TAG, "Caused by: ${cause.message}", cause)
                cause = cause.cause
            }
            
            // Stack trace for debugging
            Log.e(TAG, "Stack trace: ${e.stackTraceToString()}")
            
            errorMsg
        }
    }
} 