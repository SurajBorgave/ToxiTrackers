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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.util.BarcodeScanAnalyzer
import com.example.toxitracker.util.RequestCameraPermission
import com.google.mlkit.vision.barcode.common.Barcode
import java.util.concurrent.Executors

@Composable
fun BarcodeScannerScreen(
    navController: NavHostController
) {
    val context = LocalContext.current
    var hasCameraPermission by remember { mutableStateOf(false) }
    var isFlashEnabled by remember { mutableStateOf(false) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    
    // Handle barcode detection result
    var detectedBarcodes by remember { mutableStateOf<List<Barcode>?>(null) }
    var isNavigating by remember { mutableStateOf(false) }
    var barcodeDetected by remember { mutableStateOf(false) }
    
    // Animation values
    val scannerAlpha by animateFloatAsState(
        targetValue = if (barcodeDetected) 0.8f else 0f,
        animationSpec = tween(
            durationMillis = 300,
            easing = FastOutSlowInEasing
        ), label = "scannerAlpha"
    )
    
    RequestCameraPermission(
        context = context,
        onPermissionGranted = { hasCameraPermission = true },
        onPermissionDenied = { hasCameraPermission = false }
    )
    
    Box(modifier = Modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            CameraPreview(
                context = context,
                onBarcodeDetected = { barcodes ->
                    if (!isNavigating && barcodes.isNotEmpty()) {
                        detectedBarcodes = barcodes
                        // Get the first valid barcode
                        val barcode = barcodes.firstOrNull { !it.rawValue.isNullOrEmpty() }
                        
                        barcode?.let { validBarcode ->
                            val barcodeValue = validBarcode.rawValue
                            
                            if (barcodeValue != null) {
                                Log.d("BarcodeScannerScreen", "Barcode detected: $barcodeValue (Format: ${validBarcode.format})")
                                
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
                                        Log.w("BarcodeScannerScreen", "Non-standard product barcode format: ${validBarcode.format}")
                                        barcodeValue
                                    }
                                }
                                
                                barcodeDetected = true
                                
                                // Small delay to show animation before navigating
                                Handler(android.os.Looper.getMainLooper()).postDelayed({
                                    isNavigating = true
                                    // Navigate to product details screen with the normalized barcode
                                    navController.navigate(
                                        com.example.toxitracker.navigation.Screen.ProductDetails.createRoute(normalizedBarcode)
                                    )
                                }, 800) // Delay for 800ms to show the animation
                            }
                        }
                    }
                },
                onCameraInitialized = { cameraInstance ->
                    camera = cameraInstance
                }
            )
            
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
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = "Success",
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
                
                // Title and guidance text at the top
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(id = R.string.scanning_barcode),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(id = R.string.center_barcode),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
                
                // Bottom controls
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Option buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Manual Entry Button
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                                .clickable { /* Handle manual entry */ },
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White.copy(alpha = 0.2f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(vertical = 10.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(
                                    text = stringResource(id = R.string.manual_entry),
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        
                        // OCR Button
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                                .clickable { /* Handle OCR scan */ },
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White.copy(alpha = 0.2f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(vertical = 10.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(
                                    text = stringResource(id = R.string.scan_ingredient_list),
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Action buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Flash toggle
                        IconButton(
                            onClick = {
                                isFlashEnabled = !isFlashEnabled
                                camera?.cameraControl?.enableTorch(isFlashEnabled)
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = if (isFlashEnabled) R.drawable.ic_launcher_foreground 
                                    else R.drawable.ic_launcher_foreground
                                ),
                                contentDescription = if (isFlashEnabled) stringResource(id = R.string.flash_off) 
                                else stringResource(id = R.string.flash_on),
                                tint = Color.White
                            )
                        }
                        
                        // Close button
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                contentDescription = stringResource(id = R.string.close),
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        } else {
            // Camera permission denied UI
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Camera permission is required to scan barcodes",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text(text = stringResource(id = R.string.close))
                }
            }
        }
    }
}

@Composable
fun CameraPreview(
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
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            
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
                            onBarcodeDetected = onBarcodeDetected,
                            onFailure = { Log.e("BarcodeScannerScreen", "Barcode scanning failed", it) }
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
                
                onCameraInitialized(camera)
            } catch (e: Exception) {
                Log.e("BarcodeScannerScreen", "Use case binding failed", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }
    
    // Display the camera preview
    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize(),
    )
} 