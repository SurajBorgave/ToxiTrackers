# Firebase Functions Deployment Instructions

Follow these steps to deploy the Firebase Functions for email verification:

## Prerequisites

1. Make sure you have Node.js installed (version 16 is recommended for Firebase Functions)
2. Install Firebase CLI globally:
   ```
   npm install -g firebase-tools
   ```

## Update Credentials

1. Open `functions/index.js`
2. Replace the placeholder credentials with your actual Gmail credentials:
   ```javascript
   const EMAIL_USER = 'your.actual.email@gmail.com'; // REPLACE THIS
   const EMAIL_PASSWORD = 'your-16-digit-app-password'; // REPLACE THIS
   ```
   (See DETAILED_EMAIL_SETUP.md for instructions on creating an app password)

## Deploy the Functions

1. Log in to Firebase:
   ```
   firebase login
   ```
   This will open a browser window where you need to log in with your Google account associated with your Firebase project.

2. Navigate to the functions directory:
   ```
   cd functions
   ```

3. Install dependencies:
   ```
   npm install
   ```

4. Deploy the functions:
   ```
   firebase deploy --only functions
   ```

5. After successful deployment, you should see output similar to:
   ```
   ✔ Functions deployed successfully!
   ```

## Testing the Functions

After deployment, your functions will be available at:
- `https://us-central1-[YOUR-PROJECT-ID].cloudfunctions.net/sendEmail`
- `https://us-central1-[YOUR-PROJECT-ID].cloudfunctions.net/sendWelcomeEmail`

The Android app will automatically call these functions when needed.

## Troubleshooting

If you encounter issues:

1. **Authentication Errors**: Make sure you're using a valid app password for your Gmail account, not your regular password.

2. **Deployment Errors**: Check if your Firebase project is on the Blaze plan (pay-as-you-go), as functions that connect to external services require this plan.

3. **Email Sending Failures**: Check the Firebase Functions logs in the Firebase Console for detailed error messages. 