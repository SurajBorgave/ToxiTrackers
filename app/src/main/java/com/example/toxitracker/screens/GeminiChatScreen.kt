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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.AccountCircle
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.repository.ChatMessage
import com.example.toxitracker.utils.TypewriterText
import com.example.toxitracker.utils.rememberTranslatedText
import com.example.toxitracker.viewmodel.GeminiChatViewModel
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiChatScreen(
    navController: NavHostController,
    viewModel: GeminiChatViewModel = viewModel(
        factory = GeminiChatViewModel.Factory(LocalContext.current)
    )
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    
    val chatMessages by viewModel.chatMessages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    
    val lazyListState = rememberLazyListState()
    
    var userInput by remember { mutableStateOf("") }
    
    // Effect to scroll to bottom when new messages arrive
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            lazyListState.animateScrollToItem(chatMessages.size - 1)
        }
    }
<<<<<<< HEAD

    fun scrollToBottom() {
        scope.launch {
            if (chatMessages.isNotEmpty()) {
                listState.animateScrollToItem(chatMessages.size - 1)
            }
        }
    }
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

                    generationConfig = generationConfig {
                    temperature = 0.7f

                    topK = 40
                    topP = 0.95f
                    maxOutputTokens = 1000
                }

                val generativeModel = GenerativeModel(
                    modelName = "gemini-2.0-flash",
                    apiKey = apiKey,
                    generationConfig = generationConfig {
                        temperature = 0.7f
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
=======
    
    // API key for Gemini - would be better to load this from a secure source
    val apiKey = "AIzaSyAkN7fmeOkdmiFkfwev0sY5n-iBHcwQ1Ok"
    
    Surface(
        color = Color(0xFFF8F9FA),
        modifier = Modifier.fillMaxSize()
>>>>>>> e30ec68 (Initial commit)
    ) {
        Scaffold(
            topBar = {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(elevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = ModernBlue),
                    shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                ) {
                    TopAppBar(
                        title = { 
                            Text(
                                text = rememberTranslatedText(stringResource(id = R.string.bot)),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            ) 
                        },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    Icons.Default.ArrowBack, 
                                    contentDescription = stringResource(id = R.string.back),
                                    tint = Color.White
                                )
                            }
                        },
                        actions = {
                            if (chatMessages.isNotEmpty()) {
                                IconButton(onClick = { viewModel.clearChat() }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = rememberTranslatedText(stringResource(id = R.string.clear_chat)),
                                        tint = Color.White
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Chat messages
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        state = lazyListState,
                        contentPadding = PaddingValues(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(chatMessages) { message ->
                            ChatMessageItem(message = message)
                        }
                        
                        if (isLoading) {
                            item {
                                LoadingMessageItem()
                            }
                        }
                    }
                    
                    // Error message
                    AnimatedVisibility(visible = errorMessage != null) {
                        errorMessage?.let {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFFFEBEE)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = it,
                                    color = Color(0xFFD32F2F),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    
                    // Input section
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .shadow(elevation = 8.dp, shape = RoundedCornerShape(24.dp)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Text input
                            OutlinedTextField(
                                value = userInput,
                                onValueChange = { userInput = it },
                                placeholder = { 
                                    Text(
                                        text = rememberTranslatedText(stringResource(id = R.string.type_message_hint)),
                                        color = Color.Gray
                                    ) 
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp),
                                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = {
                                    if (userInput.isNotEmpty()) {
                                        viewModel.sendMessage(userInput, null, null, apiKey)
                                        userInput = ""
                                        focusManager.clearFocus()
                                    }
                                }),
                                singleLine = true,
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    focusedBorderColor = ModernBlue,
                                    unfocusedBorderColor = Color.LightGray,
                                    cursorColor = ModernBlue,
                                    containerColor = Color.White
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                            
                            // Send button
                            Card(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(48.dp),
                                shape = CircleShape,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (userInput.isNotEmpty()) ModernBlue else Color.LightGray
                                )
                            ) {
                                IconButton(
                                    onClick = {
                                        if (userInput.isNotEmpty()) {
                                            viewModel.sendMessage(userInput, null, null, apiKey)
                                            userInput = ""
                                            focusManager.clearFocus()
                                        }
                                    },
                                    enabled = userInput.isNotEmpty(),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Send,
                                        contentDescription = rememberTranslatedText(stringResource(id = R.string.send_message)),
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                
                // Initial empty state
                if (chatMessages.isEmpty() && !isLoading) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                            .align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Card(
                            modifier = Modifier
                                .size(100.dp)
                                .shadow(elevation = 8.dp, shape = CircleShape),
                            shape = CircleShape,
                            colors = CardDefaults.cardColors(
                                containerColor = ModernLightBlue
                            )
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountCircle,
                                    contentDescription = rememberTranslatedText(stringResource(id = R.string.bot_avatar)),
                                    modifier = Modifier.size(64.dp),
                                    tint = ModernBlue
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = rememberTranslatedText(stringResource(id = R.string.toxitracker_assistant)),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ModernDarkText
                                )
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Text(
                                    text = rememberTranslatedText(stringResource(id = R.string.ask_about_nutrition)),
                                    style = MaterialTheme.typography.bodyLarge,
                                    textAlign = TextAlign.Center,
                                    color = ModernDarkText.copy(alpha = 0.7f)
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
fun ChatMessageItem(message: ChatMessage) {
    val isUser = message.isUser
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(
                        topStart = if (isUser) 16.dp else 4.dp,
                        topEnd = if (isUser) 4.dp else 16.dp,
                        bottomStart = 16.dp,
                        bottomEnd = 16.dp
                    )
                ),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) ModernLightGreen else ModernLightBlue
            ),
            shape = RoundedCornerShape(
                topStart = if (isUser) 16.dp else 4.dp,
                topEnd = if (isUser) 4.dp else 16.dp,
                bottomStart = 16.dp,
                bottomEnd = 16.dp
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Avatar for bot messages
                if (!isUser) {
                    Card(
                        shape = CircleShape,
                        colors = CardDefaults.cardColors(containerColor = ModernBlue),
                        modifier = Modifier
                            .size(36.dp)
                            .shadow(4.dp, CircleShape)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountCircle,
                                contentDescription = rememberTranslatedText(stringResource(id = R.string.bot_avatar)),
                                modifier = Modifier.size(24.dp),
                                tint = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }
                
                // Message content
                Column(modifier = Modifier.weight(1f)) {
                    if (!isUser) {
                        TypewriterText(
                            text = message.message,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    } else {
                        Text(
                            text = message.message,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = ModernDarkText
                            )
                        )
                    }
                }
                
                // Avatar for user messages
                if (isUser) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Card(
                        shape = CircleShape,
                        colors = CardDefaults.cardColors(containerColor = ModernGreen),
                        modifier = Modifier
                            .size(36.dp)
                            .shadow(4.dp, CircleShape)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountCircle,
                                contentDescription = rememberTranslatedText(stringResource(id = R.string.user_avatar)),
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoadingMessageItem() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 64.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Card(
            shape = RoundedCornerShape(
                topStart = 4.dp,
                topEnd = 16.dp,
                bottomStart = 16.dp,
                bottomEnd = 16.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = ModernLightPink
            ),
            modifier = Modifier.shadow(4.dp, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Card(
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = ModernPink),
                    modifier = Modifier
                        .size(36.dp)
                        .shadow(4.dp, CircleShape)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Text(
                    text = "Thinking...",
                    color = ModernDarkText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
} 