package com.example.toxitracker.utils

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
 * Utility class for sending emails directly from the app using JavaMail
 */
class EmailSender {
    companion object {
        private const val TAG = "EmailSender"
        
        // Email account credentials - replace with your own email
        private const val EMAIL_ADDRESS = "inceptrix591@gmail.com"
        private const val EMAIL_PASSWORD = "fcfe oamk doof xhlr" // Use an app password for Gmail
        
        /**
         * Send verification email with OTP
         * 
         * @param email Recipient email address
         * @param otp One-time password to include in the email
         * @param username Username to personalize the email
         * @return Result with success/failure status
         */
        suspend fun sendVerificationEmail(email: String, otp: String, username: String): Result<Boolean> {
            return withContext(Dispatchers.IO) {
                try {
                    // Always log the OTP during development for testing purposes
                    Log.d(TAG, "Verification OTP for $email: $otp")
                    
                    // Configure email properties
                    val props = Properties()
                    props["mail.smtp.host"] = "smtp.gmail.com"
                    props["mail.smtp.socketFactory.port"] = "465"
                    props["mail.smtp.socketFactory.class"] = "javax.net.ssl.SSLSocketFactory"
                    props["mail.smtp.auth"] = "true"
                    props["mail.smtp.port"] = "465"
                    
                    // Create session with authentication
                    val session = Session.getInstance(props, object : Authenticator() {
                        override fun getPasswordAuthentication(): PasswordAuthentication {
                            return PasswordAuthentication(EMAIL_ADDRESS, EMAIL_PASSWORD)
                        }
                    })
                    
                    // Create and send the message
                    val message = createVerificationMessage(session, email, otp, username)
                    Transport.send(message)
                    
                    Log.d(TAG, "Email sent successfully to $email")
                    Result.success(true)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to send email: ${e.message}", e)
                    Result.failure(e)
                }
            }
        }
        
        /**
         * Send welcome email after successful registration
         * 
         * @param email Recipient email address
         * @param username Username to personalize the email
         * @return Result with success/failure status
         */
        suspend fun sendWelcomeEmail(email: String, username: String): Result<Boolean> {
            return withContext(Dispatchers.IO) {
                try {
                    // Configure email properties
                    val props = Properties()
                    props["mail.smtp.host"] = "smtp.gmail.com"
                    props["mail.smtp.socketFactory.port"] = "465"
                    props["mail.smtp.socketFactory.class"] = "javax.net.ssl.SSLSocketFactory"
                    props["mail.smtp.auth"] = "true"
                    props["mail.smtp.port"] = "465"
                    
                    // Create session with authentication
                    val session = Session.getInstance(props, object : Authenticator() {
                        override fun getPasswordAuthentication(): PasswordAuthentication {
                            return PasswordAuthentication(EMAIL_ADDRESS, EMAIL_PASSWORD)
                        }
                    })
                    
                    // Create and send the message
                    val message = createWelcomeMessage(session, email, username)
                    Transport.send(message)
                    
                    Log.d(TAG, "Welcome email sent successfully to $email")
                    Result.success(true)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to send welcome email: ${e.message}", e)
                    Result.failure(e)
                }
            }
        }
        
        /**
         * Create a verification email message
         */
        private fun createVerificationMessage(session: Session, email: String, otp: String, username: String): Message {
            val message = MimeMessage(session)
            message.setFrom(InternetAddress(EMAIL_ADDRESS, "ToxiTracker App"))
            message.addRecipient(Message.RecipientType.TO, InternetAddress(email))
            message.subject = "Verify Your ToxiTracker Account"
            
            // HTML content for the email
            message.setContent(
                """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                  <h2 style="color: #4CAF50;">Verify Your ToxiTracker Account</h2>
                  <p>Hi ${username},</p>
                  <p>Thank you for signing up for ToxiTracker! To complete your registration, please use the verification code below:</p>
                  <div style="background-color: #f5f5f5; padding: 15px; text-align: center; font-size: 24px; letter-spacing: 5px; margin: 20px 0;">
                    <strong>${otp}</strong>
                  </div>
                  <p>This code will expire in 10 minutes.</p>
                  <p>If you didn't request this code, you can safely ignore this email.</p>
                  <p>Best regards,<br>The ToxiTracker Team</p>
                </div>
                """.trimIndent(),
                "text/html; charset=utf-8"
            )
            
            return message
        }
        
        /**
         * Create a welcome email message
         */
        private fun createWelcomeMessage(session: Session, email: String, username: String): Message {
            val message = MimeMessage(session)
            message.setFrom(InternetAddress(EMAIL_ADDRESS, "ToxiTracker App"))
            message.addRecipient(Message.RecipientType.TO, InternetAddress(email))
            message.subject = "Welcome to ToxiTracker!"
            
            // HTML content for the email
            message.setContent(
                """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                  <h2 style="color: #4CAF50;">Welcome to ToxiTracker!</h2>
                  <p>Hi ${username},</p>
                  <p>Thank you for joining ToxiTracker! We're excited to have you on board.</p>
                  <p>With ToxiTracker, you can:</p>
                  <ul>
                    <li>Scan product barcodes to learn about ingredients</li>
                    <li>Identify potentially harmful ingredients in products</li>
                    <li>Make informed choices about what you consume</li>
                  </ul>
                  <p>If you have any questions or feedback, please don't hesitate to contact us.</p>
                  <p>Best regards,<br>The ToxiTracker Team</p>
                </div>
                """.trimIndent(),
                "text/html; charset=utf-8"
            )
            
            return message
        }
    }
} 