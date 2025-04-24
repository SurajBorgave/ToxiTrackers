package com.example.toxitracker.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.launch
import com.example.toxitracker.utils.GeminiApiManager

// Data class to represent chat messages
data class ChatMessage(
    val content: String,
    val isUserMessage: Boolean = false,
    val isPending: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiChatScreen(navController: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    
    // Hard-coded default API key - no need to fetch from storage
    val apiKey = "AIzaSyAkN7fmeOkdmiFkfwev0sY5n-iBHcwQ1Ok" // Using the API key from the screenshot
    
    // State for chat messages
    val chatMessages = remember { mutableStateListOf<ChatMessage>() }
    
    // State for input text
    var userInput by remember { mutableStateOf("") }
    
    // State for loading indicator
    var isLoading by remember { mutableStateOf(false) }
    
    // Lazy list state to scroll to the bottom when a new message is added
    val listState = rememberLazyListState()
    
    // Initialize with a welcome message
    val welcomeMessage = stringResource(id = R.string.gemini_welcome_message)
    LaunchedEffect(Unit) {
        chatMessages.add(
            ChatMessage(
                content = welcomeMessage,
                isUserMessage = false
            )
        )
    }
    
    // Scroll to bottom effect
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.size - 1)
        }
    }
    
    fun scrollToBottom() {
        scope.launch {
            if (chatMessages.isNotEmpty()) {
                listState.animateScrollToItem(chatMessages.size - 1)
            }
        }
    }
             
*+
    / Function to handle sending messages0+3/
67
    fun sendMessage() {
        if (userInput.isBlank()) return
        
        // Add user message to chat
        val userMessage = userInput.trim()
        chatMessages.add(ChatMessage(content = userMessage, isUserMessage = true))
        userInput = ""
        
        // Add loading message
        chatMessages.add(ChatMessage(content = "...", isPending = true, isUserMessage = false))
        
        // Set loading state
        isLoading = true
        
        // Scroll to bottom
        scrollToBottom()
        
        // Clear focus
        focusManager.clearFocus()
        
        // Get response from Gemini API
        scope.launch {
            try {
                // Configure the generative model with the correct model name
                val generativeModel = GenerativeModel(
                    modelName = "gemini-2.0-flash", // Fixed model name
                    apiKey = apiKey,

                    \nerationConfig = generationConfig {
                        temperature = 0.7f
+
topK = 40
                        topP = 0.95f
                        maxOutputTokens = 1000
                    }
                )
                
                // Construct the prompt with context about nutrition and toxicity
                val prompt = """
                    You are a nutritional assistant for the ToxiTracker app, which helps users identify 
                    potentially harmful ingredients in food products. Please provide helpful information about 
                    $userMessage in the context of nutrition, food safety, and potential toxicity.
                    Keep your response concise and focused on the user's query.
                """.trimIndent()
                
                // Generate content
                val response = generativeModel.generateContent(prompt)
                
                // Remove loading message
                chatMessages.removeAt(chatMessages.lastIndex)
                
                // Add bot response
                chatMessages.add(
                    ChatMessage(
                        content = response.text ?: "I'm sorry, I couldn't generate a response.",
                        isUserMessage = false
                    )
                )
            } catch (e: Exception) {
                // Remove loading message
                chatMessages.removeAt(chatMessages.lastIndex)
                
                // Add error message
               chatMessages.add(
                    ChatMessage(
                        content = "Sorry, I encountered an error: ${e.message ?: "Unknown error"}. Please try again later.",
                        isUserMessage = false
                    )
                )
                
                // Show error toast
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                // End loading state
                isLoading = false
                
                // Scroll to bottom after getting response
                scrollToBottom()
            }
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF6FFF9),
                        Color(0xFFE8F5EC)
                    )
                )
            )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.robot),
                                contentDescription = "Chatbot",
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .padding(6.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "ToxiTracker",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Nutrition Assistant",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_back),
                                contentDescription = "Back",
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = PrimaryGreen,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    ),
                    modifier = Modifier.shadow(elevation = 8.dp)
                )
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Chat messages area
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(chatMessages) { message ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(animationSpec = tween(300)) + slideInVertically(
                                initialOffsetY = { 50 },
                                animationSpec = tween(300)
                            ),
                            exit = fadeOut()
                        ) {
                            ChatBubble(message = message)
                        }
                    }
                }
                
                // Input area at the bottom
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .shadow(elevation = 4.dp, shape = RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Text input field
                        TextField(
                            value = userInput,
                            onValueChange = { userInput = it },
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            placeholder = { 
                                Text(
                                    stringResource(id = R.string.type_message_hint),
                                    color = Color.Gray.copy(alpha = 0.7f)
                                ) 
                            },
                            colors = TextFieldDefaults.textFieldColors(
                                containerColor = Color.White,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = PrimaryGreen
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { sendMessage() }),
                            singleLine = false,
                            maxLines = 3
                        )
                        
                        // Send button
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(4.dp, CircleShape)
                                .clip(CircleShape)
                                .background(
                                    if (userInput.isNotBlank() && !isLoading) 
                                        PrimaryGreen 
                                    else 
                                        Color.LightGray
                                )
                                .clickable(enabled = userInput.isNotBlank() && !isLoading) { 
                                    sendMessage() 
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_send),
                                    contentDescription = "Send",
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (message.isUserMessage) Arrangement.End else Arrangement.Start
    ) {
        if (!message.isUserMessage) {
            // Bot avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE0E0E0), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.robot),
                    contentDescription = "Bot",
                    modifier = Modifier
                        .size(32.dp)
                        .padding(2.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = if (message.isUserMessage) 20.dp else 0.dp,
                        topEnd = if (message.isUserMessage) 0.dp else 20.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    )
                )
                .shadow(
                    elevation = 2.dp,
                    shape = RoundedCornerShape(
                        topStart = if (message.isUserMessage) 20.dp else 0.dp,
                        topEnd = if (message.isUserMessage) 0.dp else 20.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    ),
                    clip = true
                )
                .background(
                    color = if (message.isUserMessage) {
                        PrimaryGreen
                    } else if (message.isPending) {
                        Color.LightGray
                    } else {
                        Color.White
                    }
                )
                .padding(16.dp)
        ) {
            if (message.isPending) {
                Row(
                    modifier = Modifier.width(40.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.Gray)
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.Gray)
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.Gray)
                    )
                }
            } else {
                Text(
                    text = message.content,
                    color = if (message.isUserMessage) Color.White else Color.Black.copy(alpha = 0.8f),
                    textAlign = if (message.isPending) TextAlign.Center else TextAlign.Start
                )
            }
        }
        
        if (message.isUserMessage) {
            Spacer(modifier = Modifier.width(8.dp))
            // User avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE0E0E0), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_profile),
                    contentDescription = "User",
                    modifier = Modifier
                        .size(32.dp)
                        .padding(2.dp)
                )
            }
        }
    }
} 