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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.toxitracker.util.TextRecognizerAnalyzer
import com.example.toxitracker.utils.FirebaseAuthManager
import com.example.toxitracker.utils.IngredientsDataManager
import com.google.mlkit.vision.barcode.common.Barcode
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

@Composable
fun BarcodeScannerScreen(
    navController: NavHostController
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var hasCameraPermission by remember { mutableStateOf(false) }
    var isFlashEnabled by remember { mutableStateOf(false) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    
    // Current scanning mode
    var scanMode by remember { mutableStateOf(ScanMode.BARCODE) }
    
    // For barcode detection
    var detectedBarcodes by remember { mutableStateOf<List<Barcode>?>(null) }
    var isNavigating by remember { mutableStateOf(false) }
    var barcodeDetected by remember { mutableStateOf(false) }
    
    // For text recognition
    var isProcessingIngredients by remember { mutableStateOf(false) }
    var ingredientSaveSuccess by remember { mutableStateOf<Boolean?>(null) }
    var currentBarcode by remember { mutableStateOf<String?>(null) }
    
    // Auth manager to get current user
    val authManager = remember { FirebaseAuthManager(context) }
    val ingredientsManager = remember { IngredientsDataManager() }
    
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
            when (scanMode) {
                ScanMode.BARCODE -> {
                    // Barcode scanning mode
                    CameraPreviewForBarcode(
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
                }
                
                ScanMode.TEXT -> {
                    // Text scanning mode for ingredients
                    CameraPreviewForTextRecognition(
                        context = context,
                        onIngredientsDetected = { ingredients, productName ->
                            if (!isProcessingIngredients && !ingredients.isBlank() && currentBarcode != null) {
                                isProcessingIngredients = true
                                
                                // Try to save the ingredients
                                coroutineScope.launch {
                                    val userId = authManager.getCurrentUser()?.uid
                                    val success = ingredientsManager.saveIngredientsData(
                                        barcode = currentBarcode!!,
                                        ingredients = ingredients,
                                        productName = productName,
                                        userId = userId
                                    )
                                    
                                    ingredientSaveSuccess = success
                                    isProcessingIngredients = false
                                    
                                    // Wait 2 seconds and navigate back to product details
                                    Handler(android.os.Looper.getMainLooper()).postDelayed({
                                        navController.navigate(
                                            com.example.toxitracker.navigation.Screen.ProductDetails.createRoute(currentBarcode!!)
                                        )
                                    }, 2000)
                                }
                            }
                        },
                        onCameraInitialized = { cameraInstance ->
                            camera = cameraInstance
                        }
                    )
                }
            }
            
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
            
            // Success or failure message for ingredient scanning
            AnimatedVisibility(
                visible = ingredientSaveSuccess != null,
                enter = fadeIn(animationSpec = tween(300)),
                exit = fadeOut(animationSpec = tween(300)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    containerColor = if (ingredientSaveSuccess == true) Color.Green else Color.Red
                ) {
                    Text(
                        text = if (ingredientSaveSuccess == true) 
                            stringResource(id = R.string.ingredients_saved)
                        else if (currentBarcode == null)
                            stringResource(id = R.string.please_scan_barcode_first)
                        else
                            stringResource(id = R.string.ingredients_save_failed),
                        color = Color.White
                    )
                }
            }
            
            // Loading indicator for ingredient processing
            if (isProcessingIngredients) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            
            // Barcode/Text detection frame overlay
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (!isProcessingIngredients && ingredientSaveSuccess == null) {
                    Canvas(modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp)
                    ) {
                        val frameWidth = size.width * 0.8f
                        val frameHeight = if (scanMode == ScanMode.BARCODE) size.height * 0.3f else size.height * 0.5f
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
                
                // Title and guidance text at the top
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = when (scanMode) {
                            ScanMode.BARCODE -> stringResource(id = R.string.scanning_barcode)
                            ScanMode.TEXT -> stringResource(id = R.string.scanning_ingredients)
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (scanMode) {
                            ScanMode.BARCODE -> stringResource(id = R.string.center_barcode)
                            ScanMode.TEXT -> stringResource(id = R.string.center_ingredients)
                        },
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
                                .clickable { 
                                    // Navigate to manual barcode entry
                                    navController.navigate("product_details_screen/manual")
                                },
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
                                .clickable { 
                                    if (scanMode == ScanMode.BARCODE) {
                                        // Use detected barcode first, or if that's null, try to get one from navigation
                                        currentBarcode = detectedBarcodes?.firstOrNull()?.rawValue
                                        
                                        // Only switch to text mode if we have a barcode
                                        if (currentBarcode != null) {
                                            scanMode = ScanMode.TEXT
                                        } else {
                                            // Show a message to scan a barcode first
                                            ingredientSaveSuccess = false
                                            // Flash the card to indicate it's not active yet
                                            Handler(android.os.Looper.getMainLooper()).postDelayed({
                                                ingredientSaveSuccess = null
                                            }, 3000) // Longer display time for better visibility
                                        }
                                    } else {
                                        scanMode = ScanMode.BARCODE
                                    }
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (scanMode == ScanMode.TEXT) 
                                    PrimaryGreen.copy(alpha = 0.8f) // More visible when active
                                else 
                                    Color.White.copy(alpha = 0.2f)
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
                                    painter = painterResource(id = R.drawable.text_scan),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(
                                    text = if (scanMode == ScanMode.BARCODE) 
                                        stringResource(id = R.string.scan_ingredient_list)
                                    else 
                                        stringResource(id = R.string.scan_barcode),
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
                                    id = if (isFlashEnabled) R.drawable.flashlight_on 
                                    else R.drawable.flashlight_off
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
fun CameraPreviewForBarcode(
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

@Composable
fun CameraPreviewForTextRecognition(
    context: Context,
    onIngredientsDetected: (String, String?) -> Unit,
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
            
            // Set up the image analyzer for text recognition
            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(
                        Executors.newSingleThreadExecutor(),
                        TextRecognizerAnalyzer(
                            onIngredientsDetected = onIngredientsDetected,
                            onFailure = { Log.e("BarcodeScannerScreen", "Text recognition failed", it) }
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

// Enum for scan modes
enum class ScanMode {
    BARCODE, TEXT
} 