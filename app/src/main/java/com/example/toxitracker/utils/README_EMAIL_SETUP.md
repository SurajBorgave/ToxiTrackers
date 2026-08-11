# Email Sending Setup Instructions

This app uses JavaMail to send verification emails directly from the app without relying on Firebase Cloud Functions. Follow these instructions to set up email sending:

## Step 1: Generate an App Password for Gmail

Since Gmail requires 2-factor authentication for app access, you need to generate an App Password:

1. Go to your Google Account settings: [https://myaccount.google.com/](https://myaccount.google.com/)
2. Select "Security" from the left sidebar
3. Under "Signing in to Google," select "2-Step Verification" (enable it if not already enabled)
4. Scroll down and select "App passwords"
5. Select "Mail" as the app and "Android" as the device
6. Click "Generate" and copy the 16-character password that appears

## Step 2: Update the EmailSender class

1. Open `app/src/main/java/com/example/toxitracker/utils/EmailSender.kt`
2. Replace the placeholder password with your generated App Password:

```kotlin
private const val EMAIL_PASSWORD = "your_app_password_here" // Replace with your generated App password
```

## Step 3: Test the Email Functionality

1. Run the app and try to sign up with a valid email address
2. The app will send a verification code to that email
3. Check your email for the verification code
4. Enter the code in the app to complete registration

## Troubleshooting

If emails are not being sent:

1. Check the Android Logcat for error messages
2. Ensure you've entered the correct App Password
3. Make sure your Gmail account doesn't have additional security restrictions
4. Try using a different Gmail account if necessary

## Note on OTP Verification

The app now checks both the in-memory OTP and the OTP stored in Firestore. If either matches the entered OTP, verification will succeed.

For debugging purposes, the OTP is also logged to the Android Logcat with the tag "EmailSender" or "FirebaseAuthManager". 