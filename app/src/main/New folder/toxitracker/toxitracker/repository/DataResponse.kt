package com.example.toxitracker.repository

import androidx.compose.ui.graphics.ImageBitmap

data class DataResponse(
    val isUser: Int,
    val prompt: String,
    val imageUri: String,
)

data class ChatMessage(
    val isUser: Boolean,
    val message: String,
    val image: ImageBitmap? = null,
    val timestamp: Long = System.currentTimeMillis()
)
