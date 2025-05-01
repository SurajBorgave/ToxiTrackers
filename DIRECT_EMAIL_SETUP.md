# ToxiTracker Direct Email Verification Setup

This guide explains how to set up email verification directly from the app without Firebase Functions.

## Step 1: Add Gmail Credentials

1. Open `app/src/main/java/com/example/toxitracker/utils/EmailSender.kt`
2. Find these lines:
   ```kotlin
   companion object {
       // REPLACE THESE WITH YOUR ACTUAL GMAIL CREDENTIALS
       private const val EMAIL_USER = "your.email@gmail.com"
       private const val EMAIL_PASSWORD = "your-app-password"
       private const val APP_NAME = "ToxiTracker"
   }
   ```
3. Replace with your actual Gmail credentials:
   - `EMAIL_USER`: Your Gmail address
   - `EMAIL_PASSWORD`: Your Gmail app password (see Step 2)

## Step 2: Create a Gmail App Password

1. Go to your Google Account settings: https://myaccount.google.com
2. Select "Security" from the left menu
3. Enable "2-Step Verification" if not already enabled
4. After enabling 2-Step Verification, find "App passwords" under "Signing in to Google"
5. Select "Mail" as the app and "Other" as the device
6. Name it "ToxiTracker" and click "Generate"
7. Copy the generated 16-character password (no spaces)

## Step 3: Enable Actual Email Sending

1. In the `EmailSender.kt` file, locate these blocks:
   ```kotlin
   // For testing purposes, we'll consider this a success without actually sending
   // COMMENT OUT THIS RETURN STATEMENT WHEN YOU'RE READY TO SEND ACTUAL EMAILS
   return Result.success(true)
   ```
2. Comment out or remove these `return` statements to allow actual email sending

## Step 4: Configure Network Security

Since Android restricts cleartext network traffic, add a network security configuration:

1. Create a file at `app/src/main/res/xml/network_security_config.xml` with:
   ```xml
   <?xml version="1.0" encoding="utf-8"?>
   <network-security-config>
       <domain-config cleartextTrafficPermitted="true">
           <domain includeSubdomains="true">smtp.gmail.com</domain>
       </domain-config>
   </network-security-config>
   ```

2. Reference it in your `AndroidManifest.xml`:
   ```xml
   <application
       ...
       android:networkSecurityConfig="@xml/network_security_config"
       ...>
   ```

3. Add the INTERNET permission if not already present:
   ```xml
   <uses-permission android:name="android.permission.INTERNET" />
   ```

## Step 5: Add ProGuard Rules

If you're using ProGuard, add these rules to your ProGuard configuration:

```
-keep class javax.** { *; }
-keep class com.sun.** { *; }
-keep class myjava.** { *; }
-keepclassmembers class myjava.** { *; }
-keep class org.apache.harmony.** { *; }
-keepattributes *Annotation*
```

## Troubleshooting

### Emails Not Sending

Check Android Logcat for specific error messages. Common issues include:

1. **Incorrect Email Credentials**
   - Double-check your Gmail address and app password
   - Regenerate your app password if necessary

2. **Network Issues**
   - Ensure the device has internet access
   - Try on a different network (some networks block SMTP ports)

3. **Threading Issues**
   - Email sending is done on a background thread using `withContext(Dispatchers.IO)`
   - Make sure you're calling the email functions from a coroutine

4. **Security Errors**
   - Gmail may block sign-in attempts from unknown apps/locations
   - Check your Gmail inbox for security alerts

Remember: During development, the app currently logs OTPs to the console without actually sending emails. This allows you to test verification without setting up Gmail. 