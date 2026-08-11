# Firebase Cloud Functions Setup for ToxiTracker

This folder contains Firebase Cloud Functions for ToxiTracker, particularly for secure email sending.

## Prerequisites

1. Install Firebase CLI tools: `npm install -g firebase-tools`
2. Login to Firebase: `firebase login`
3. Initialize functions in your project (if not already done): `firebase init functions`

## Email Configuration

The functions use Gmail SMTP for sending emails. To set this up securely:

1. Create a Gmail account for your app or use an existing one
2. Enable 2-Step Verification for this account
3. Generate an App Password:
   - Go to your Google Account settings (https://myaccount.google.com/)
   - Select "Security" > "2-Step Verification"
   - Scroll down to "App passwords" and create a new one for your app

## Setting Environment Variables

Store your email credentials securely using Firebase environment variables:

```bash
firebase functions:config:set email.user="your-app-email@gmail.com" email.password="your-app-password"
```

To verify the configuration:

```bash
firebase functions:config:get
```

## Deploying Functions

Deploy the functions to Firebase:

```bash
firebase deploy --only functions
```

## Testing

You can test the functions locally:

1. Save the functions config to a local file:
   ```bash
   firebase functions:config:get > .runtimeconfig.json
   ```

2. Run the emulator:
   ```bash
   firebase emulators:start --only functions
   ```

## Required NPM Packages

The functions require the following packages:

- nodemailer: `npm install nodemailer --save`

Add these to your functions folder before deploying.

## Security Considerations

- Email credentials are stored in Firebase environment variables, not in the codebase
- The functions validate all inputs before processing
- Error handling captures and logs errors without exposing sensitive information
- The implementation uses HTTPS callable functions which offer better security than HTTP triggers 