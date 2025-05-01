# ToxiTracker Email Verification Setup Guide

This guide will help you set up the email verification system for ToxiTracker step by step, focusing on the most likely issues you're encountering.

## Step 1: Create a Gmail Account for Your App

1. Create a new Gmail account specifically for your app or use an existing one
2. Sign in to the Gmail account you want to use for sending verification emails

## Step 2: Set Up App Password for Gmail

Gmail requires extra security for apps to send emails. Here's how to set it up:

1. Go to your Google Account Settings at [myaccount.google.com](https://myaccount.google.com)
2. Select "Security" from the left menu
3. Turn on "2-Step Verification" if it's not already enabled (follow the prompts)
4. Once 2-Step Verification is enabled, go back to the Security page
5. Scroll down to find "App passwords" (under "Signing in to Google")
6. Select "Mail" as the app and "Other" as the device type
   - Name it "ToxiTracker"
7. Click "Generate"
8. Google will display a 16-character password - **COPY THIS PASSWORD**
   - It will look something like: `abcd efgh ijkl mnop`
   - This is your app password - keep it safe and don't share it

## Step 3: Update the Firebase Function

1. Open the Firebase function file at `functions/index.js`
2. Find these lines in the file:
   ```javascript
   const EMAIL_USER = 'your.actual.email@gmail.com'; // REPLACE THIS
   const EMAIL_PASSWORD = 'your-16-digit-app-password'; // REPLACE THIS
   ```
3. Replace them with your actual Gmail address and the app password:
   ```javascript
   const EMAIL_USER = 'yourtoxitracker@gmail.com'; // Your Gmail address
   const EMAIL_PASSWORD = 'abcd efgh ijkl mnop'; // Your app password without spaces
   ```
   - Remove any spaces from the app password

## Step 4: Deploy the Firebase Functions

1. Make sure you have Firebase CLI installed:
   ```
   npm install -g firebase-tools
   ```

2. Login to Firebase from the command line:
   ```
   firebase login
   ```

3. Go to the functions directory:
   ```
   cd functions
   ```

4. Install dependencies:
   ```
   npm install
   ```

5. Deploy the functions:
   ```
   firebase deploy --only functions
   ```

## Step 5: Check Firebase Console for Errors

1. Go to the [Firebase Console](https://console.firebase.google.com/)
2. Select your project
3. Click on "Functions" in the left menu
4. Check the logs tab for any errors related to email sending

## Troubleshooting

### Emails Not Being Sent

1. **Check if Firebase Functions are deployed correctly**
   - In Firebase Console, go to Functions and check if the functions are deployed and active

2. **Verify your Gmail settings**
   - Make sure 2-Step Verification is enabled
   - Confirm you're using an app password, not your regular Gmail password
   - Make sure your Gmail account doesn't have extra security settings blocking sign-ins

3. **Check for CORS issues**
   - In Firebase Console, go to Authentication → Sign-in Method → Authorized domains
   - Make sure your app's domain is listed

4. **Check Firebase Logs**
   - Go to Firebase Console → Functions → Logs
   - Look for any error messages related to email sending

5. **Test with Firebase Shell**
   - Run this in your terminal:
     ```
     firebase functions:shell
     ```
   - Test the email function:
     ```
     sendEmail({type: 'verification', email: 'your-test-email@example.com', username: 'Test User', otp: '123456'})
     ```

### Common Errors

1. **"Invalid login" or "Username and Password not accepted"**
   - Double-check your EMAIL_USER and EMAIL_PASSWORD in index.js
   - Make sure you're using an app password, not your regular password
   - Regenerate a new app password and try again

2. **"Less secure app access"**
   - This setting is no longer used with 2-Step Verification and app passwords

3. **"SMTP Connection Error"**
   - Check if your WiFi/network blocks outgoing SMTP connections
   - Try using a different network

4. **Emails going to Spam folder**
   - Check your spam/junk folder
   - Add the sender to your contacts list to prevent future emails from going to spam

## Additional Testing

To verify if your email setup works without deploying, you can test it locally:

1. Go to the functions directory
   ```
   cd functions
   ```

2. Start the Firebase emulator
   ```
   firebase emulators:start
   ```

3. Test your function with a sample email

Remember: The Firebase Function logs will show whether emails are being sent successfully. If you see "Email sent to..." in the logs but don't receive the email, check your spam folder. 