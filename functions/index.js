/**
 * Firebase Cloud Functions for ToxiTracker app
 * 
 * This file contains the cloud functions used by the ToxiTracker app,
 * including email sending functionality.
 */

const functions = require('firebase-functions');
const admin = require('firebase-admin');
const nodemailer = require('nodemailer');

// Initialize Firebase Admin SDK
admin.initializeApp();

// Create a secure email transporter with explicit credentials
// IMPORTANT: Replace these values with your actual Gmail credentials
// For Gmail, use an App Password generated in your Google account
const EMAIL_USER = 'toxitracker.app@gmail.com'; 
const EMAIL_PASSWORD = 'abcdefghijklmnop'; // Remove spaces from app password

const transporter = nodemailer.createTransport({
  service: 'gmail',
  auth: {
    user: EMAIL_USER,
    pass: EMAIL_PASSWORD
  }
});

// Log for debugging - make sure this only shows in the function logs, not emails
console.log('Email service initialized with account:', EMAIL_USER);

/**
 * Cloud function to send emails
 * Supports verification and welcome emails
 */
exports.sendEmail = functions.https.onCall(async (data, context) => {
  try {
    const { type, email, username } = data;
    
    if (!email) {
      return { success: false, error: 'Email address is required' };
    }
    
    let mailOptions = {
      from: 'ToxiTracker <toxitracker.app@gmail.com>',
      to: email
    };
    
    if (type === 'verification') {
      const { otp } = data;
      
      if (!otp) {
        return { success: false, error: 'OTP is required' };
      }
      
      mailOptions.subject = 'Verify Your ToxiTracker Account';
      mailOptions.html = `
        <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
          <h2 style="color: #4CAF50;">Verify Your ToxiTracker Account</h2>
          <p>Hi ${username || 'there'},</p>
          <p>Thank you for signing up for ToxiTracker! To complete your registration, please use the verification code below:</p>
          <div style="background-color: #f5f5f5; padding: 15px; text-align: center; font-size: 24px; letter-spacing: 5px; margin: 20px 0;">
            <strong>${otp}</strong>
          </div>
          <p>This code will expire in 10 minutes.</p>
          <p>If you didn't request this code, you can safely ignore this email.</p>
          <p>Best regards,<br>The ToxiTracker Team</p>
        </div>
      `;
    } else if (type === 'welcome') {
      mailOptions.subject = 'Welcome to ToxiTracker!';
      mailOptions.html = `
        <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
          <h2 style="color: #4CAF50;">Welcome to ToxiTracker!</h2>
          <p>Hi ${username || 'there'},</p>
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
      `;
    } else {
      return { success: false, error: 'Invalid email type' };
    }
    
    // Actually send the email
    await transporter.sendMail(mailOptions);
    
    console.log(`Email sent to ${email} with subject: ${mailOptions.subject}`);
    
    return { success: true };
  } catch (error) {
    console.error('Error sending email:', error);
    return { success: false, error: error.message };
  }
});

/**
 * Triggered when a user completes verification
 * Sends a welcome email to the user
 */
exports.sendWelcomeEmail = functions.firestore
  .document('users/{userId}')
  .onCreate(async (snapshot, context) => {
    try {
      const userData = snapshot.data();
      
      if (!userData.email) {
        console.error('User document missing email address');
        return null;
      }
      
      // Call the sendEmail function directly
      const mailOptions = {
        from: 'ToxiTracker <toxitracker.app@gmail.com>',
        to: userData.email,
        subject: 'Welcome to ToxiTracker!',
        html: `
          <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
            <h2 style="color: #4CAF50;">Welcome to ToxiTracker!</h2>
            <p>Hi ${userData.username || 'there'},</p>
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
        `
      };
      
      // Actually send the welcome email
      await transporter.sendMail(mailOptions);
      
      console.log(`Welcome email sent to ${userData.email}`);
      
      return null;
    } catch (error) {
      console.error('Error sending welcome email:', error);
      return null;
    }
  }); 