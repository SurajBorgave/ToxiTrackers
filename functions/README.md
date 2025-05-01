# ToxiTracker Firebase Cloud Functions

This directory contains the Firebase Cloud Functions used by the ToxiTracker app, primarily for sending emails like OTP verification and welcome emails.

## Setup Instructions

1. Install the Firebase CLI globally:
   ```
   npm install -g firebase-tools
   ```

2. Log in to Firebase:
   ```
   firebase login
   ```

3. Initialize Firebase in your project (if not already done):
   ```
   firebase init
   ```
   Select "Functions" when prompted for which Firebase features you want to set up.

4. Update the email credentials in `index.js`:
   - Replace `toxitracker.app@gmail.com` with your app's email address
   - Replace `app-password-here` with an app password (generated from your email provider)
   
   Note: For Gmail, you need to enable 2-factor authentication and generate an app password.

5. Uncomment the email sending code in both functions when ready for production.

## Deploying the Functions

To deploy the functions to Firebase:

```
cd functions
npm install
firebase deploy --only functions
```

## Testing

You can test the functions locally before deploying:

```
firebase emulators:start --only functions
```

## Important Notes

- The current implementation logs emails to the console instead of actually sending them for development purposes.
- To enable actual email sending, uncomment the `await transporter.sendMail(mailOptions)` lines in each function.
- Make sure to use environment variables or Firebase Config for storing sensitive information like email passwords in production. 