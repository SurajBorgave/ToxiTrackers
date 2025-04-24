package com.example.toxitracker.util

import android.annotation.SuppressLint
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.TimeUnit

class BarcodeScanAnalyzer(
    private val onBarcodeDetected: (List<Barcode>) -> Unit,
    private val onFailure: (Exception) -> Unit
) : ImageAnalysis.Analyzer {
    
    private val scanner = BarcodeScanning.getClient()
    private var lastAnalyzedTimestamp = 0L
    
    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val currentTimestamp = System.currentTimeMillis()
        
        // Process every 500 milliseconds to avoid overwhelming the system
        if (currentTimestamp - lastAnalyzedTimestamp >= TimeUnit.MILLISECONDS.toMillis(500)) {
            
            imageProxy.image?.let { image ->
                val inputImage = InputImage.fromMediaImage(
                    image, 
                    imageProxy.imageInfo.rotationDegrees
                )
                
                scanner.process(inputImage)
                    .addOnSuccessListener { barcodes ->
                        if (barcodes.isNotEmpty()) {
                            onBarcodeDetected(barcodes)
                        }
                    }
                    .addOnFailureListener { exception ->
                        onFailure(exception)
                    }
                    .addOnCompleteListener {
                        imageProxy.close()
                    }
                
                lastAnalyzedTimestamp = currentTimestamp
            } ?: imageProxy.close()
        } else {
            imageProxy.close()
        }
    }
} 