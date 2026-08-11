package com.example.toxitracker.screens

import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.toxitracker.R
import com.example.toxitracker.api.Article
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.ui.theme.LightLavender
import com.example.toxitracker.ui.theme.LightMagenta
import com.example.toxitracker.ui.theme.LightSkyBlue
import com.example.toxitracker.ui.theme. SkyBlue


import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.ui.theme.PureBlack
import com.example.toxitracker.ui.theme.SoftRed
import com.example.toxitracker.ui.theme.SurfaceLight

import com.example.toxitracker.viewmodel.NewsUiState
import com.example.toxitracker.viewmodel.NewsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(navController: NavHostController) {
    val context = LocalContext.current
    val viewModel: NewsViewModel = viewModel(
        factory = NewsViewModel.Factory(context)
    )
    
    // Tab selection state
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Food Safety", "Related to You", "Trending")
    
    // Get current states
    val foodSafetyState by viewModel.foodSafetyNewsState.collectAsState()
    val trendingState by viewModel.trendingTopicsState.collectAsState()
    val productState by viewModel.productNewsState.collectAsState()
    
    // Load news for a commonly scanned ingredient as example
    // In a real app, this would come from user's scan history
    // For now, we'll just use a placeholder
    remember {
        viewModel.loadNewsForIngredient("artificial sweeteners")
        true
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.news),
                            contentDescription = "News",
                            modifier = Modifier
                                .size(28.dp)
                                .padding(end = 8.dp)
                        )
                        Text(
                            text = "News & Alerts",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureBlack,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor =  LightSkyBlue
                ,
                    titleContentColor = PureBlack
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Tab selection
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = Color.White,
                contentColor = SoftRed
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        text = { Text(title) },
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        selectedContentColor = SoftRed,
                        unselectedContentColor = Color.Gray
                    )
                }
            }
            
            // Content based on selected tab
            when (selectedTabIndex) {
                0 -> FoodSafetyNewsContent(viewModel, foodSafetyState, navController)
                1 -> ProductRelatedNewsContent(viewModel, productState, navController)
                2 -> TrendingTopicsContent(viewModel, trendingState, navController)
            }
        }
    }
}

@Composable
fun FoodSafetyNewsContent(viewModel: NewsViewModel, state: NewsUiState, navController: NavHostController) {
    when (state) {
        is NewsUiState.Loading -> {
            LoadingIndicator()
        }
        is NewsUiState.Error -> {
            NewsErrorView(
                message = state.message,
                onRetry = { viewModel.loadFoodSafetyNews() }
            )
        }
        is NewsUiState.Success -> {
            NewsContentList(
                title = "Food Safety News",
                description = "Latest updates on food safety, recalls, and regulations",
                articles = state.articles,
                viewModel = viewModel,
                navController = navController
            )
        }
    }
}

@Composable
fun ProductRelatedNewsContent(viewModel: NewsViewModel, state: NewsUiState, navController: NavHostController) {
    when (state) {
        is NewsUiState.Loading -> {
            LoadingIndicator()
        }
        is NewsUiState.Error -> {
            NewsErrorView(
                message = state.message,
                onRetry = { viewModel.loadNewsForIngredient("artificial sweeteners") }
            )
        }
        is NewsUiState.Success -> {
            NewsContentList(
                title = "Related to Your Products",
                description = "News about ingredients you've recently scanned",
                articles = state.articles,
                viewModel = viewModel,
                navController = navController
            )
        }
    }
}

@Composable
fun TrendingTopicsContent(viewModel: NewsViewModel, state: NewsUiState, navController: NavHostController) {
    when (state) {
        is NewsUiState.Loading -> {
            LoadingIndicator()
        }
        is NewsUiState.Error -> {
            NewsErrorView(
                message = state.message,
                onRetry = { viewModel.loadTrendingTopics() }
            )
        }
        is NewsUiState.Success -> {
            NewsContentList(
                title = "Trending Topics",
                description = "Popular food safety and health topics",
                articles = state.articles,
                viewModel = viewModel,
                navController = navController
            )
        }
    }
}

// Add a helper function to open URLs outside the app
private fun openUrlInBrowser(url: String, context: android.content.Context) {
    try {
        val intent = Intent().apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse(url)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(
            context,
            "Unable to open article link",
            Toast.LENGTH_SHORT
        ).show()
        Log.e("NewsScreen", "Error opening URL: $url", e)
    }
}

@Composable
fun NewsContentList(
    title: String,
    description: String,
    articles: List<Article>,
    viewModel: NewsViewModel,
    navController: NavHostController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(articles) { article ->
                val context = LocalContext.current
                
                NewsCard(
                    article = article,
                    viewModel = viewModel,
                    onClick = {
                        if (article.url.isNotEmpty()) {
                            openUrlInBrowser(article.url, context)
                        } else {
                            // Show a toast if there's no URL to open
                            Toast.makeText(
                                context,
                                "No article link available",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun NewsCard(
    article: Article,
    viewModel: NewsViewModel,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceLight
        )
    ) {
        Column {
            // Indicate that the card is clickable
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SoftRed.copy(alpha = 0.05f))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tap to open original source",
                    style = MaterialTheme.typography.labelSmall,
                    color = PureBlack
                )
            }
            
            // Article Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                var isLoading by remember { mutableStateOf(true) }
                val imageUrl = article.getBestAvailableImageUrl()

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // Loading indicator
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = SoftRed,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(imageUrl)
                        .crossfade(true)
                        .error(R.drawable.newsimage)
                        .fallback(R.drawable.newsimage)
                        .placeholder(R.drawable.newsimage)
                        .build(),
                    contentDescription = article.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    onLoading = { isLoading = true },
                    onSuccess = { isLoading = false },
                    onError = {
                        isLoading = false
                        Log.e("NewsCard", "Error loading image: $imageUrl", it.result.throwable)
                    }
                )
            }

            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Category Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(SoftRed.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = article.category ?: "General",
                        color = PureBlack,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Title
                Text(
                    text = article.title.ifEmpty { "Untitled Article" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Description
                article.description?.let { description ->
                    if (description.isNotEmpty()) {
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureBlack,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        
                        // "Read Original Article" button - opens the original article URL in browser
                        Button(
                            onClick = onClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SoftRed
                            )
                        ) {
                            Text(
                                text = "Read Original Article",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = PureBlack
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                // Date and Source
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = try {
                            viewModel.formatPublishedDate(article.publishedAt)
                        } catch (e: Exception) {
                            article.publishedAt.ifEmpty { "Unknown date" }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = article.source.name.ifEmpty { "Unknown source" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun LoadingIndicator() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = SoftRed)
    }
}

@Composable
fun NewsErrorView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_error),
            contentDescription = "Error",
            modifier = Modifier.size(80.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Oops! Something went wrong",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = Color.Gray
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = onRetry,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(text = "Retry")
        }
    }
} 