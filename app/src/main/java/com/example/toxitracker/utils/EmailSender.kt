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
 * Utility class for sending emails directly from the app
 * Using JavaMail API
 */
class EmailSender(private val context: Context) {
    
    companion object {
        // Get credentials from EmailCredentials class
        private val EMAIL_USER = EmailCredentials.GMAIL_ADDRESS
        private val EMAIL_PASSWORD = EmailCredentials.GMAIL_APP_PASSWORD
        private const val APP_NAME = "ToxiTracker"
    }
    
    /**
     * Send verification email with OTP
     * @param email Recipient email address
     * @param otp One-time password to include in the email
     * @param username Username of the user
     * @return Result indicating success or failure
     */
    suspend fun sendVerificationEmail(email: String, otp: String, username: String): Result<Boolean> {
        return try {
            // Always log the OTP during development for testing purposes
            Log.d("EmailSender", "Verification OTP for $email: $otp")
            
            // Send the actual email
            withContext(Dispatchers.IO) {
                try {
                    val session = createEmailSession()
                    val message = createVerificationMessage(session, email, otp, username)
                    Transport.send(message)
                    Log.d("EmailSender", "Email sent successfully to $email")
                } catch (e: Exception) {
                    // Get detailed error information
                    Log.e("EmailSender", "Email sending exception: ${e.message}")
                    Log.e("EmailSender", "Stack trace: ${e.stackTraceToString()}")
                    
                    var cause = e.cause
                    while (cause != null) {
                        Log.e("EmailSender", "Caused by: ${cause.message}")
                        cause = cause.cause
                    }
                    
                    throw e
                }
            }
            
            Result.success(true)
        } catch (e: Exception) {
            Log.e("EmailSender", "Exception sending email", e)
            // Return the actual error instead of success
            Result.failure(e)
        }
    }
    
    /**
     * Send welcome email to new users
     * @param email Recipient email address
     * @param username Username of the user
     * @return Result indicating success or failure
     */
    suspend fun sendWelcomeEmail(email: String, username: String): Result<Boolean> {
        return try {
            // Send the actual email
            withContext(Dispatchers.IO) {
                val session = createEmailSession()
                val message = createWelcomeMessage(session, email, username)
                Transport.send(message)
            }
            
            Log.d("EmailSender", "Welcome email sent successfully to $email")
            Result.success(true)
        } catch (e: Exception) {
            Log.e("EmailSender", "Exception sending welcome email", e)
            // Return the actual error instead of success
            Result.failure(e)
        }
    }
    
    /**
     * Create an email session with Gmail SMTP settings
     */
    private fun createEmailSession(): Session {
        val props = Properties()
        props["mail.smtp.host"] = "smtp.gmail.com"
        props["mail.smtp.port"] = "587"
        props["mail.smtp.auth"] = "true"
        props["mail.smtp.starttls.enable"] = "true"
        props["mail.smtp.starttls.required"] = "true"
        props["mail.smtp.ssl.protocols"] = "TLSv1.2"
        
        return Session.getInstance(props, object : Authenticator() {
            override fun getPasswordAuthentication(): PasswordAuthentication {
                return PasswordAuthentication(EMAIL_USER, EMAIL_PASSWORD)
            }
        })
    }
    
    /**
     * Create a verification email message
     */
    private fun createVerificationMessage(session: Session, email: String, otp: String, username: String): Message {
        val message = MimeMessage(session)
        message.setFrom(InternetAddress(EMAIL_USER))
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(email))
        message.subject = "Verify Your $APP_NAME Account"
        
        val htmlContent = """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
              <h2 style="color: #4CAF50;">Verify Your $APP_NAME Account</h2>
              <p>Hi ${username},</p>
              <p>Thank you for signing up for $APP_NAME! To complete your registration, please use the verification code below:</p>
              <div style="background-color: #f5f5f5; padding: 15px; text-align: center; font-size: 24px; letter-spacing: 5px; margin: 20px 0;">
                <strong>${otp}</strong>
              </div>
              <p>This code will expire in 10 minutes.</p>
              <p>If you didn't request this code, you can safely ignore this email.</p>
              <p>Best regards,<br>The $APP_NAME Team</p>
            </div>
        """.trimIndent()
        
        message.setContent(htmlContent, "text/html; charset=utf-8")
        return message
    }
    
    /**
     * Create a welcome email message
     */
    private fun createWelcomeMessage(session: Session, email: String, username: String): Message {
        val message = MimeMessage(session)
        message.setFrom(InternetAddress(EMAIL_USER))
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(email))
        message.subject = "Welcome to $APP_NAME!"
        
        val htmlContent = """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
              <h2 style="color: #4CAF50;">Welcome to $APP_NAME!</h2>
              <p>Hi ${username},</p>
              <p>Thank you for joining $APP_NAME! We're excited to have you on board.</p>
              <p>With $APP_NAME, you can:</p>
              <ul>
                <li>Scan product barcodes to learn about ingredients</li>
                <li>Identify potentially harmful ingredients in products</li>
                <li>Make informed choices about what you consume</li>
              </ul>
              <p>If you have any questions or feedback, please don't hesitate to contact us.</p>
              <p>Best regards,<br>The $APP_NAME Team</p>
            </div>
        """.trimIndent()
        
        message.setContent(htmlContent, "text/html; charset=utf-8")
        return message
    }
} 