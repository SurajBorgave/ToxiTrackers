package com.example.toxitracker.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat

class PermissionUtil {
    companion object {
        private const val TAG = "PermissionUtil"

        fun hasCameraPermission(context: Context): Boolean {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        }

        fun hasStoragePermission(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_MEDIA_IMAGES
                ) == PackageManager.PERMISSION_GRANTED
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // For API 29 (Android 10) and 30 (Android 11)
                true // System manages access to shared files
            } else {
                // For API 28 (Android 9) and below
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
    }
}

@Composable
fun RequestCameraPermission(
    context: Context,
    onPermissionGranted: () -> Unit,
    onPermissionDenied: () -> Unit
) {
    var permissionRequested by remember { mutableStateOf(false) }
    
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            Log.d("PermissionUtil", "Camera permission result: $isGranted")
            if (isGranted) {
                onPermissionGranted()
            } else {
                onPermissionDenied()
            }
        }
    )
    
    LaunchedEffect(key1 = true) {
        if (PermissionUtil.hasCameraPermission(context)) {
            Log.d("PermissionUtil", "Camera permission already granted")
            onPermissionGranted()
        } else if (!permissionRequested) {
            Log.d("PermissionUtil", "Requesting camera permission")
            permissionRequested = true
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
}

@Composable
fun RequestCameraAndStoragePermissions(
    context: Context,
    onAllPermissionsGranted: () -> Unit,
    onPermissionsDenied: () -> Unit
) {
    var cameraPermissionRequested by remember { mutableStateOf(false) }
    var storagePermissionRequested by remember { mutableStateOf(false) }
    var permissionsChecked by remember { mutableStateOf(false) }
    
    // For multiple permissions
    val multiplePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            Log.d("PermissionUtil", "Permissions result: $permissions")
            val allGranted = permissions.all { it.value }
            if (allGranted) {
                onAllPermissionsGranted()
            } else {
                onPermissionsDenied()
            }
        }
    )
    
    // For single permission (used for API 29+ storage)
    val singlePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            Log.d("PermissionUtil", "Single permission result: $isGranted")
            if (isGranted && PermissionUtil.hasCameraPermission(context)) {
                onAllPermissionsGranted()
            } else {
                onPermissionsDenied()
            }
        }
    )
    
    LaunchedEffect(key1 = true) {
        if (!permissionsChecked) {
            permissionsChecked = true
            val hasCameraPermission = PermissionUtil.hasCameraPermission(context)
            val hasStoragePermission = PermissionUtil.hasStoragePermission(context)
            
            Log.d("PermissionUtil", "LaunchedEffect - Camera permission: $hasCameraPermission, Storage permission: $hasStoragePermission")
            
            if (hasCameraPermission && hasStoragePermission) {
                // All permissions already granted
                Log.d("PermissionUtil", "All permissions already granted")
                onAllPermissionsGranted()
            } else if (!cameraPermissionRequested && !storagePermissionRequested) {
                cameraPermissionRequested = true
                storagePermissionRequested = true
                
                // Request appropriate permissions based on API level
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    // For API 33+, request READ_MEDIA_IMAGES
                    Log.d("PermissionUtil", "Requesting permissions for API 33+")
                    multiplePermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.CAMERA,
                            Manifest.permission.READ_MEDIA_IMAGES
                        )
                    )
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    // For API 29 and 30, just need camera permission
                    Log.d("PermissionUtil", "Requesting camera permission for API 29-32")
                    singlePermissionLauncher.launch(Manifest.permission.CAMERA)
                } else {
                    // For API 28 and below, need all storage permissions
                    Log.d("PermissionUtil", "Requesting all permissions for API 28-")
                    multiplePermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.CAMERA,
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                        )
                    )
                }
            }
        }
    }
    
    // Re-check permissions if we need to
    DisposableEffect(Unit) {
        onDispose {
            // Cleanup if necessary
        }
    }
} 