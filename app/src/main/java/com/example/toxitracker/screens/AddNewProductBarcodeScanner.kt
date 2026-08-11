package com.example.toxitracker.screens

import android.Manifest
import android.content.Context
import android.os.Handler
import android.util.Log
import android.view.ViewGroup
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.util.BarcodeScanAnalyzer
import com.google.mlkit.vision.barcode.common.Barcode
import java.util.concurrent.Executors
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.pm.PackageManager
import com.example.toxitracker.navigation.Screen.Companion.createRoute
import com.example.toxitracker.utils.rememberTranslatedText

@Composable
fun AddNewProductBarcodeScanner(
    navController: NavHostController
) {
    val context = LocalContext.current
    var hasCameraPermission by remember { mutableStateOf(false) }
    var isFlashEnabled by remember { mutableStateOf(false) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    
    // For barcode detection
    var detectedBarcodes by remember { mutableStateOf<List<Barcode>?>(null) }
    var isNavigating by remember { mutableStateOf(false) }
    var barcodeDetected by remember { mutableStateOf(false) }
    var processingBarcode by remember { mutableStateOf(false) }
    
    // Animation values
    val scannerAlpha by animateFloatAsState(
        targetValue = if (barcodeDetected) 0.8f else 0f,
        animationSpec = tween(
            durationMillis = 300,
            easing = FastOutSlowInEasing
        ), label = "scannerAlpha"
    )
    
    // Request camera permission
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCameraPermission = granted
            if (!granted) {
                Log.w("AddNewProductBarcodeScanner", "Camera permission was denied by the user")
            } else {
                Log.d("AddNewProductBarcodeScanner", "Camera permission granted successfully")
            }
        }
    )

    // Check and request permission on launch
    LaunchedEffect(Unit) {
        val permissionCheckResult = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (permissionCheckResult == PackageManager.PERMISSION_GRANTED) {
            Log.d("AddNewProductBarcodeScanner", "Camera permission was already granted")
            hasCameraPermission = true
        } else {
            Log.d("AddNewProductBarcodeScanner", "Requesting camera permission")
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            // Barcode scanning camera preview
            AddProductCameraPreview(
                context = context,
                onBarcodeDetected = { barcodes ->
                    if (!isNavigating && !processingBarcode && barcodes.isNotEmpty()) {
                        Log.d("AddNewProductBarcodeScanner", "Detected ${barcodes.size} barcodes")
                        detectedBarcodes = barcodes
                        // Get the first valid barcode
                        val barcode = barcodes.firstOrNull { !it.rawValue.isNullOrEmpty() }
                        
                        if (barcode == null) {
                            Log.w("AddNewProductBarcodeScanner", "No valid barcode with non-empty value found")
                        }
                        
                        barcode?.let { validBarcode ->
                            val barcodeValue = validBarcode.rawValue
                            
                            if (barcodeValue != null) {
                                Log.d("AddNewProductBarcodeScanner", "Barcode detected: $barcodeValue (Format: ${validBarcode.format})")
                                
                                // Set processing flag to prevent duplicate processing
                                processingBarcode = true
                                
                                // Normalize barcode format if needed (some APIs prefer certain formats)
                                val normalizedBarcode = when (validBarcode.format) {
                                    Barcode.FORMAT_UPC_A, 
                                    Barcode.FORMAT_UPC_E,
                                    Barcode.FORMAT_EAN_8,
                                    Barcode.FORMAT_EAN_13 -> {
                                        // These are product barcodes, use as is
                                        barcodeValue
                                    }
                                    else -> {
                                        // Other formats, try to use as is but log a warning
                                        Log.w("AddNewProductBarcodeScanner", "Non-standard product barcode format: ${validBarcode.format}")
                                        barcodeValue
                                    }
                                }
                                
                                barcodeDetected = true
                                
                                // Small delay to show animation before navigating
                                Handler(android.os.Looper.getMainLooper()).postDelayed({
                                    isNavigating = true
                                    
                                    try {
                                        // Navigate to add product screen with the scanned barcode
                                        val route = Screen.AddProduct.createRoute(normalizedBarcode)
                                        Log.d("AddNewProductBarcodeScanner", "Navigating to route: '$route' with barcode: '$normalizedBarcode'")
                                        
                                        // Additional debug checks
                                        val expectedRoute = "add_product/$normalizedBarcode"
                                        if (route != expectedRoute) {
                                            Log.e("AddNewProductBarcodeScanner", "Route mismatch! Got: '$route', Expected: '$expectedRoute'")
                                        }
                                        
                                        navController.navigate(route) {
                                            // Clear barcode scanner from back stack
                                            popUpTo(Screen.AddNewProductBarcodeScanner.route) { inclusive = true }
                                        }
                                        Log.d("AddNewProductBarcodeScanner", "Successfully navigated to AddProduct screen with barcode: '$normalizedBarcode'")
                                    } catch (e: Exception) {
                                        Log.e("AddNewProductBarcodeScanner", "Navigation failed", e)
                                        // Reset the flag to allow another scan attempt if navigation fails
                                        isNavigating = false
                                    } finally {
                                        // Reset processing flag after navigation attempt
                                        processingBarcode = false
                                    }
                                }, 800) // Delay for 800ms to show the animation
                            }
                        }
                    }
                },
                onCameraInitialized = { cameraInstance ->
                    camera = cameraInstance
                }
            )
            
            // Safe area for UI controls that ensures visibility on all devices
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                // Success animation overlay when barcode detected
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Green.copy(alpha = scannerAlpha)),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedVisibility(
                        visible = barcodeDetected,
                        enter = fadeIn(animationSpec = tween(300)),
                        exit = fadeOut(animationSpec = tween(300))
                    ) {
                        Icon(
                            painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = rememberTranslatedText("Success"),
                            tint = Color.White,
                            modifier = Modifier.size(100.dp)
                        )
                    }
                }
                
                // Barcode detection frame overlay
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp)
                    ) {
                        val frameWidth = size.width * 0.8f
                        val frameHeight = size.height * 0.3f
                        val strokeWidth = 8f
                        
                        val dashPathEffect = PathEffect.dashPathEffect(floatArrayOf(40f, 20f), 0f)
                        
                        // Transparent center rectangle
                        drawRoundRect(
                            color = Color.Transparent,
                            topLeft = Offset(
                                (size.width - frameWidth) / 2,
                                (size.height - frameHeight) / 2
                            ),
                            size = Size(frameWidth, frameHeight),
                            cornerRadius = CornerRadius(24f, 24f),
                        )
                        
                        // Dashed border
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(
                                (size.width - frameWidth) / 2,
                                (size.height - frameHeight) / 2
                            ),
                            size = Size(frameWidth, frameHeight),
                            cornerRadius = CornerRadius(24f, 24f),
                            style = Stroke(
                                width = strokeWidth,
                                pathEffect = dashPathEffect
                            )
                        )
                        
                        // Corner accents
                        val cornerSize = 32f
                        
                        // Top-left corner
                        drawLine(
                            color = PrimaryGreen,
                            start = Offset((size.width - frameWidth) / 2, (size.height - frameHeight) / 2),
                            end = Offset((size.width - frameWidth) / 2 + cornerSize, (size.height - frameHeight) / 2),
                            strokeWidth = strokeWidth
                        )
                        drawLine(
                            color = PrimaryGreen,
                            start = Offset((size.width - frameWidth) / 2, (size.height - frameHeight) / 2),
                            end = Offset((size.width - frameWidth) / 2, (size.height - frameHeight) / 2 + cornerSize),
                            strokeWidth = strokeWidth
                        )
                        
                        // Top-right corner
                        drawLine(
                            color = PrimaryGreen,
                            start = Offset((size.width + frameWidth) / 2, (size.height - frameHeight) / 2),
                            end = Offset((size.width + frameWidth) / 2 - cornerSize, (size.height - frameHeight) / 2),
                            strokeWidth = strokeWidth
                        )
                        drawLine(
                            color = PrimaryGreen,
                            start = Offset((size.width + frameWidth) / 2, (size.height - frameHeight) / 2),
                            end = Offset((size.width + frameWidth) / 2, (size.height - frameHeight) / 2 + cornerSize),
                            strokeWidth = strokeWidth
                        )
                        
                        // Bottom-left corner
                        drawLine(
                            color = PrimaryGreen,
                            start = Offset((size.width - frameWidth) / 2, (size.height + frameHeight) / 2),
                            end = Offset((size.width - frameWidth) / 2 + cornerSize, (size.height + frameHeight) / 2),
                            strokeWidth = strokeWidth
                        )
                        drawLine(
                            color = PrimaryGreen,
                            start = Offset((size.width - frameWidth) / 2, (size.height + frameHeight) / 2),
                            end = Offset((size.width - frameWidth) / 2, (size.height + frameHeight) / 2 - cornerSize),
                            strokeWidth = strokeWidth
                        )
                        
                        // Bottom-right corner
                        drawLine(
                            color = PrimaryGreen,
                            start = Offset((size.width + frameWidth) / 2, (size.height + frameHeight) / 2),
                            end = Offset((size.width + frameWidth) / 2 - cornerSize, (size.height + frameHeight) / 2),
                            strokeWidth = strokeWidth
                        )
                        drawLine(
                            color = PrimaryGreen,
                            start = Offset((size.width + frameWidth) / 2, (size.height + frameHeight) / 2),
                            end = Offset((size.width + frameWidth) / 2, (size.height + frameHeight) / 2 - cornerSize),
                            strokeWidth = strokeWidth
                        )
                    }
                }
                
                // UI Controls
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Top bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Back button
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = rememberTranslatedText("Back"),
                                tint = Color.White
                            )
                        }
                        
                        // Flash toggle
                        IconButton(
                            onClick = {
                                isFlashEnabled = !isFlashEnabled
                                camera?.cameraControl?.enableTorch(isFlashEnabled)
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = if (isFlashEnabled) Icons.Default.WbSunny else Icons.Default.NightlightRound,
                                contentDescription = rememberTranslatedText("Toggle flash"),
                                tint = if (isFlashEnabled) Color.Yellow else Color.White
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.weight(1f))
                    
                    // Bottom instruction card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Black.copy(alpha = 0.7f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = rememberTranslatedText("Scan Product Barcode"),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = rememberTranslatedText("Position the barcode inside the frame to add a new product"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Normal
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Manual entry option
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .clickable {
                                        navController.navigate(Screen.AddProduct.createRoute("manual"))
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                
                                Spacer(modifier = Modifier.width(8.dp))
                                
                                Text(
                                    text = rememberTranslatedText("Enter barcode manually"),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Camera permission not granted UI
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = rememberTranslatedText("Camera Permission Required"),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = rememberTranslatedText("ToxiTrackers needs camera access to scan product barcodes"),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Button(
                    onClick = {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryGreen
                    )
                ) {
                    Text(rememberTranslatedText("Grant Permission"))
                }
            }
        }
    }

    // Cleanup when the screen is closed
    DisposableEffect(Unit) {
        onDispose {
            isNavigating = false
            processingBarcode = false
            barcodeDetected = false
        }
    }
}

@Composable
fun AddProductCameraPreview(
    context: Context,
    onBarcodeDetected: (List<Barcode>) -> Unit,
    onCameraInitialized: (Camera) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var previewUseCase by remember { mutableStateOf<Preview?>(null) }
    
    // Create a preview view
    val previewView = remember {
        PreviewView(context).apply {
            this.scaleType = PreviewView.ScaleType.FILL_CENTER
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }
    
    // Set up the preview
    LaunchedEffect(previewView) {
        Log.d("AddNewProductBarcodeScanner", "Setting up camera provider")
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                Log.d("AddNewProductBarcodeScanner", "Camera provider obtained successfully")
                
                // Set up the preview use case
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                previewUseCase = preview
                
                // Set up the image analyzer
                val imageAnalyzer = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(
                            Executors.newSingleThreadExecutor(),
                            BarcodeScanAnalyzer(
                                onBarcodeDetected = { barcodes -> 
                                    Log.d("AddNewProductBarcodeScanner", "Analyzer detected ${barcodes.size} barcodes")
                                    onBarcodeDetected(barcodes) 
                                },
                                onFailure = { 
                                    Log.e("AddNewProductBarcodeScanner", "Barcode scanning failed", it) 
                                }
                            )
                        )
                    }
                
                try {
                    // Unbind all use cases before rebinding
                    cameraProvider.unbindAll()
                    
                    // Bind use cases to camera
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalyzer
                    )
                    
                    Log.d("AddNewProductBarcodeScanner", "Camera bound successfully to lifecycle")
                    onCameraInitialized(camera)
                } catch (e: Exception) {
                    Log.e("AddNewProductBarcodeScanner", "Use case binding failed", e)
                }
            } catch (e: Exception) {
                Log.e("AddNewProductBarcodeScanner", "Camera provider failed to initialize", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }
    
    // Display the camera preview
    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize(),
    )
} 