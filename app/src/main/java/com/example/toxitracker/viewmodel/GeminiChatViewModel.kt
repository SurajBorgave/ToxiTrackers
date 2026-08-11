package com.example.toxitracker.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.toxitracker.repository.ChatMessage
import com.example.toxitracker.utils.LanguageManager
import com.example.toxitracker.utils.translate
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GeminiChatViewModel(private val context: Context) : ViewModel() {

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val toxiTrackerPrompt = """
        You are a nutritional assistant for the ToxiTracker app, which helps users identify 
        potentially harmful ingredients in food products. Please provide helpful information about 
        %s in the context of nutrition, food safety, and potential toxicity.
        Keep your response concise and focused on the user's query.
    """

    fun sendMessage(
        userMessage: String, 
        bitmap: Bitmap? = null, 
        imageBitmap: ImageBitmap? = null,
        apiKey: String
    ) {
        if (userMessage.isBlank()) return

        // Add user message to chat
        val userImageBitmap = imageBitmap ?: bitmap?.asImageBitmap()
        val userChatMessage = ChatMessage(
            isUser = true,
            message = userMessage,
            image = userImageBitmap
        )
        _chatMessages.value = _chatMessages.value + userChatMessage

        _isLoading.value = true
        _errorMessage.value = null

        // Format the prompt with the user message
        val formattedPrompt = String.format(toxiTrackerPrompt, userMessage)

        viewModelScope.launch {
            try {
                val generativeModel = GenerativeModel(
                    modelName = "gemini-1.5-flash",
                    apiKey = apiKey
                )

                val response = if (bitmap != null) {
                    val inputContent = content {
                        image(bitmap)
                        text(formattedPrompt)
                    }
                    generativeModel.generateContent(inputContent)
                } else {
                    generativeModel.generateContent(formattedPrompt)
                }

                val responseText = response.text ?: "No response received"
                
                // Translate the Gemini response
                val translatedResponse = responseText.translate(context, LanguageManager.LANGUAGE_ENGLISH)
                
                // Add AI response to chat
                val aiMessage = ChatMessage(
                    isUser = false,
                    message = translatedResponse
                )
                _chatMessages.value = _chatMessages.value + aiMessage
            } catch (e: Exception) {
                // Translate error message as well
                val errorMsg = "Error: ${e.message}"
                val translatedError = try {
                    errorMsg.translate(context, LanguageManager.LANGUAGE_ENGLISH)
                } catch (e2: Exception) {
                    errorMsg
                }
                
                val errorResponse = ChatMessage(
                    isUser = false,
                    message = translatedError
                )
                _chatMessages.value = _chatMessages.value + errorResponse
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearChat() {
        _chatMessages.value = emptyList()
        _errorMessage.value = null
    }
    
    /**
     * Factory to provide context to the ViewModel
     */
    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(GeminiChatViewModel::class.java)) {
                return GeminiChatViewModel(context) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
} 