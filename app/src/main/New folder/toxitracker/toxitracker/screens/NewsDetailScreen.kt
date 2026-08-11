package com.example.toxitracker.screens

import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.toxitracker.R
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.viewmodel.NewsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsDetailScreen(
    navController: NavHostController,
    newsId: String?
) {
    val context = LocalContext.current
    val viewModel: NewsViewModel = viewModel(
        factory = NewsViewModel.Factory(context)
    )
    
    // Add logging to debug
    Log.d("NewsDetailScreen", "Received newsId: $newsId")
    
    // State to track loading attempts
    var loadAttempts by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    
    // Article state that can be updated
    var article by remember { mutableStateOf<com.example.toxitracker.api.Article?>(null) }
    
    // Load article on first composition
    LaunchedEffect(newsId) {
        Log.d("NewsDetailScreen", "LaunchedEffect triggered with newsId: $newsId")
        if (newsId.isNullOrEmpty()) {
            Log.e("NewsDetailScreen", "News ID is null or empty, can't load article")
            isLoading = false
            return@LaunchedEffect
        }
        
        // Try to get the article directly
        var foundArticle = viewModel.getArticleById(newsId)
        
        if (foundArticle != null) {
            Log.d("NewsDetailScreen", "Article found immediately: ${foundArticle.title}")
            article = foundArticle
            isLoading = false
            return@LaunchedEffect
        }
        
        // If not found, load all news categories and try again
        Log.d("NewsDetailScreen", "Article not found immediately, loading all categories...")
        viewModel.loadFoodSafetyNews()
        viewModel.loadTrendingTopics()
        viewModel.loadNewsForIngredient("artificial sweeteners")
        
        // Wait for data to load (add a small delay)
        kotlinx.coroutines.delay(1000)
        
        // Try again after loading
        foundArticle = viewModel.getArticleById(newsId)
        if (foundArticle != null) {
            Log.d("NewsDetailScreen", "Article found after loading categories: ${foundArticle.title}")
            article = foundArticle
        } else {
            Log.e("NewsDetailScreen", "Article still not found after loading categories")
            
            // Try one more time with a regenerated ID (in case the hash is different)
            // This helps if there was any issue with ID generation between screens
            val potentialArticles = viewModel.getAllCachedArticles()
            Log.d("NewsDetailScreen", "Checking ${potentialArticles.size} cached articles for match")
            
            // Look for articles with matching title or URL that might have a different ID
            val matchingArticle = potentialArticles.firstOrNull { 
                it.title.contains(newsId) || it.url.contains(newsId) || newsId.contains(it.title.hashCode().toString())
            }
            
            if (matchingArticle != null) {
                Log.d("NewsDetailScreen", "Found possible matching article: ${matchingArticle.title}")
                article = matchingArticle
            }
        }
        
        isLoading = false
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Article Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            article?.let {
                                val shareIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, it.title)
                                    putExtra(Intent.EXTRA_TEXT, "${it.title}\n\n${it.description ?: ""}\n\nRead more at: ${it.url}")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Article"))
                            }
                        }
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryGreen,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading -> {
                    // Loading state
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = PrimaryGreen)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Loading article...",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
                article != null -> {
                    // Article content
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Article Image with loading state
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                        ) {
                            var imageLoading by remember { mutableStateOf(true) }
                            val imageUrl = article?.getBestAvailableImageUrl()

                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                if (imageLoading) {
                                    CircularProgressIndicator(
                                        color = PrimaryGreen,
                                        modifier = Modifier.size(48.dp)
                                    )
                                }
                            }

                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(imageUrl)
                                    .crossfade(true)
                                    .error(R.drawable.newsimage)
                                    .fallback(R.drawable.newsimage)
                                    .placeholder(R.drawable.newsimage)
                                    .build(),
                                contentDescription = "Article Image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                onLoading = { imageLoading = true },
                                onSuccess = { imageLoading = false },
                                onError = {
                                    imageLoading = false
                                    Log.e("NewsDetailScreen", "Error loading image: $imageUrl", it.result.throwable)
                                }
                            )
                        }

                        // Article Content
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            // Category
                            Box(
                                modifier = Modifier
                                    .padding(bottom = 8.dp)
                            ) {
                                Surface(
                                    color = PrimaryGreen.copy(alpha = 0.1f),
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = article?.category ?: "General",
                                        color = PrimaryGreen,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Title
                            Text(
                                text = article?.title?.ifEmpty { "Untitled Article" } ?: "Untitled Article",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Metadata row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Date
                                Text(
                                    text = try {
                                        viewModel.formatPublishedDate(article?.publishedAt ?: "")
                                    } catch (e: Exception) {
                                        article?.publishedAt?.ifEmpty { "Unknown date" } ?: "Unknown date"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                
                                // Source
                                Text(
                                    text = "Source: ${article?.source?.name?.ifEmpty { "Unknown source" } ?: "Unknown source"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (!article?.author.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "By ${article?.author}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Description
                            article?.description?.let { description ->
                                if (description.isNotEmpty()) {
                                    Text(
                                        text = description,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }

                            // Full content
                            article?.content?.let { content ->
                                if (content.isNotEmpty()) {
                                    Text(
                                        text = content,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                            
                            // URL Link
                            article?.url?.let { url ->
                                if (url.isNotEmpty()) {
                                    Divider(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                                        thickness = 1.dp
                                    )
                                    
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(12.dp)
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = "Source URL:",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            
                                            Spacer(modifier = Modifier.height(4.dp))
                                            
                                            // Clickable URL text
                                            Text(
                                                text = url,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = MaterialTheme.colorScheme.primary
                                                ),
                                                modifier = Modifier.clickable {
                                                    try {
                                                        val intent = Intent().apply {
                                                            action = Intent.ACTION_VIEW
                                                            data = android.net.Uri.parse(url)
                                                        }
                                                        context.startActivity(intent)
                                                    } catch (e: Exception) {
                                                        Toast.makeText(
                                                            context,
                                                            "Unable to open URL",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                },
                                                maxLines = 2,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                                textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                                            )
                                            
                                            Spacer(modifier = Modifier.height(8.dp))
                                            
                                            // Add a tap to open prompt
                                            Text(
                                                text = "Tap to open in browser",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                            )
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }

                            // Read more button
                            if (article?.url?.isNotEmpty() == true) {
                                Button(
                                    onClick = {
                                        try {
                                            val currentArticle = article // Store in local variable for smart casting
                                            if (currentArticle != null) {
                                                val intent = Intent().apply {
                                                    action = Intent.ACTION_VIEW
                                                    data = android.net.Uri.parse(currentArticle.url)
                                                }
                                                context.startActivity(intent)
                                            }
                                        } catch (e: Exception) {
                                            val currentArticle = article // Store in local variable for smart casting
                                            Toast.makeText(
                                                context,
                                                "Unable to open article link",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            if (currentArticle != null) {
                                                Log.e("NewsDetailScreen", "Error opening URL: ${currentArticle.url}", e)
                                            } else {
                                                Log.e("NewsDetailScreen", "Error opening URL: article is null", e)
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PrimaryGreen
                                    )
                                ) {
                                    Text("Read Full Article")
                                }
                            }
                        }
                    }
                }
                else -> {
                    // Error state with retry button
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Article not found",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        
                        Text(
                            text = "The article you're looking for could not be loaded.",
                            modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Button(
                            onClick = { 
                                // Retry loading
                                isLoading = true
                                loadAttempts++
                                
                                // Re-trigger the LaunchedEffect
                                if (newsId != null) {
                                    viewModel.clearCache()
                                    viewModel.loadFoodSafetyNews()
                                    viewModel.loadTrendingTopics()
                                    viewModel.loadNewsForIngredient("artificial sweeteners")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryGreen
                            )
                        ) {
                            Text("Retry Loading")
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Button(
                            onClick = { navController.popBackStack() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Gray
                            )
                        ) {
                            Text("Go Back")
                        }
                    }
                }
            }
        }
    }
} 