# Setting Up Email Verification in ToxiTracker

This guide will help you set up the email verification system for ToxiTracker using Firebase Cloud Functions.

## Prerequisites

1. Firebase account with Blaze plan (Cloud Functions require the Blaze pay-as-you-go plan)
2. Gmail account for sending verification emails
3. Node.js and npm installed on your computer

## Step 1: Set Up Firebase Project

1. Go to the [Firebase Console](https://console.firebase.google.com/)
2. Create a new project or use your existing ToxiTracker project
3. Enable Firebase Authentication and Firestore in your project

## Step 2: Install Firebase CLI

1. Install the Firebase CLI globally:
   ```
   npm install -g firebase-tools
   ```

2. Log in to Firebase:
   ```
   firebase login
   ```

3. Initialize Firebase in your project:
   ```
   firebase init
   ```
   
   When prompted:
   - Select "Functions" (use spacebar to select)
   - Choose your Firebase project
   - Select JavaScript
   - Say "Yes" to ESLint
   - Say "Yes" to installing dependencies

## Step 3: Configure Firebase Functions

1. Set up email credentials:
   
   a. Create a Gmail account for your app (or use an existing one)
   
   b. Enable 2-step verification for the Gmail account
   
   c. Generate an App Password:
      - Go to your Google Account
      - Select Security
      - Under "Signing in to Google," select App Passwords
      - Generate a new app password for "Mail" and "Other"
   
   d. Open the `functions/index.js` file and update:
      - Replace `toxitracker.app@gmail.com` with your app's email
      - Replace `app-password-here` with the app password you generated

2. Uncomment the email sending code in both functions:
   - Look for `/*` and `*/` around the `await transporter.sendMail(mailOptions)` lines
   - Remove these comment markers to enable actual email sending

## Step 4: Deploy Firebase Functions

1. Navigate to the functions directory:
   ```
   cd functions
   ```

2. Install dependencies:
   ```
   npm install
   ```

3. Deploy the functions:
   ```
   firebase deploy --only functions
   ```

## Step 5: Enable Functions in Android App

1. Make sure the Firebase Functions dependency is in your app's build.gradle:
   ```gradle
   implementation 'com.google.firebase:firebase-functions-ktx'
   ```

2. Rebuild your app to ensure all dependencies are properly included

## Testing the Email Verification

1. Try to register a new user in the app
2. The app should send a verification code to the provided email
3. Enter the code to complete registration

## Troubleshooting

### No Email Received

- Check your spam folder
- Verify the email credentials in the Firebase function
- Check Firebase Function logs in the Firebase Console

### Error Deploying Functions

- Make sure you're on the Blaze (pay-as-you-go) plan
- Check that you have permission to deploy to the Firebase project
- Verify your Firebase CLI login status

### App Crashing on Registration

- Check the Android logcat for errors
- Verify the Firebase dependencies are correctly included
- Ensure the Firebase configuration is properly set up

## Production Considerations

1. Use environment variables for sensitive information instead of hardcoding:
   ```javascript
   const transporter = nodemailer.createTransport({
     service: 'gmail',
     auth: {
       user: process.env.EMAIL_USER,
       pass: process.env.EMAIL_PASSWORD
     }
   });
   ```

2. Set environment variables in Firebase:
   ```
   firebase functions:config:set email.user="your-email@gmail.com" email.password="your-app-password"
   ```

3. Retrieve environment variables in your code:
   ```javascript
   const emailUser = functions.config().email.user;
   const emailPassword = functions.config().email.password;
   ``` 