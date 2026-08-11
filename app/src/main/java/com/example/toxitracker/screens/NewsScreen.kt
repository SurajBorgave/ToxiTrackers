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
import com.example.toxitracker.ui.theme.LightSkyBlue
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.ui.theme.PureBlack
import com.example.toxitracker.ui.theme.SoftRed
import com.example.toxitracker.ui.theme.SurfaceLight
import com.example.toxitracker.utils.rememberTranslatedText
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
    // Translate tab titles
    val tabs = listOf(
        rememberTranslatedText(stringResource(id = R.string.general_news)),
        rememberTranslatedText(stringResource(id = R.string.health_concerns)),
        rememberTranslatedText(stringResource(id = R.string.ingredient_risks))
    )
    
    // Get current states
    val foodSafetyState by viewModel.foodSafetyNewsState.collectAsState()
    val trendingState by viewModel.trendingTopicsState.collectAsState()
    val productState by viewModel.productNewsState.collectAsState()
    
    // Load news for a commonly scanned ingredient as example
    // In a real app, this would come from user's scan history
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
                            painter = painterResource(id = R.drawable.newsimage),
                            contentDescription = stringResource(id = R.string.news),
                            modifier = Modifier
                                .size(28.dp)
                                .padding(end = 8.dp)
                        )
                        Text(
                            text = rememberTranslatedText(stringResource(id = R.string.news_title)),
                            style = MaterialTheme.typography.titleLarge,
                            color = PureBlack,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LightSkyBlue,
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
                contentColor = Color(0xFF1976D2), // Deep blue
                divider = {
                    Divider(
                        thickness = 2.dp,
                        color = Color(0xFF1976D2).copy(alpha = 0.2f)
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedTabIndex == index
                    val tabColor = when (index) {
                        0 -> SoftRed            // Food Safety - Red
                        1 -> Color(0xFFFFA726)  // Health Concerns - Orange
                        2 -> Color(0xFFFFD54F)  // Ingredient Risks - Amber
                        else -> SoftRed
                    }
                    
                    Tab(
                        text = { 
                            Text(
                                text = title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            ) 
                        },
                        selected = isSelected,
                        onClick = { selectedTabIndex = index },
                        selectedContentColor = tabColor,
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
                message = rememberTranslatedText(state.message),
                onRetry = { viewModel.loadFoodSafetyNews() }
            )
        }
        is NewsUiState.Success -> {
            NewsContentList(
                title = stringResource(id = R.string.food_safety_news),
                description = stringResource(id = R.string.food_safety_description),
                articles = state.articles,
                onArticleClick = { article ->
                    // Open the article in the browser
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(article.url))
                    navController.context.startActivity(intent)
                }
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
                message = rememberTranslatedText(state.message),
                onRetry = { 
                    viewModel.loadNewsForIngredient("artificial sweeteners") 
                }
            )
        }
        is NewsUiState.Success -> {
            NewsContentList(
                title = stringResource(id = R.string.health_nutrition_news),
                description = stringResource(id = R.string.health_nutrition_description),
                articles = state.articles,
                onArticleClick = { article ->
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(article.url))
                    navController.context.startActivity(intent)
                }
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
                message = rememberTranslatedText(state.message),
                onRetry = { viewModel.loadTrendingTopics() }
            )
        }
        is NewsUiState.Success -> {
            NewsContentList(
                title = stringResource(id = R.string.ingredient_safety_updates),
                description = stringResource(id = R.string.ingredient_safety_description),
                articles = state.articles,
                onArticleClick = { article ->
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(article.url))
                    navController.context.startActivity(intent)
                }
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
    onArticleClick: (Article) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 16.dp)) {
                Text(
                    text = rememberTranslatedText(title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )
                
                Text(
                    text = rememberTranslatedText(description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        items(articles) { article ->
            NewsArticleCard(
                article = article,
                onClick = { onArticleClick(article) }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun NewsArticleCard(article: Article, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column {
            // Article image
            article.urlToImage?.let { imageUrl ->
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = stringResource(id = R.string.article_image),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
            }
            
            // Article content
            Column(modifier = Modifier.padding(16.dp)) {
                // Source and date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    article.source?.let { source ->
                        Text(
                            text = rememberTranslatedText(source.name ?: stringResource(id = R.string.unknown_source)),
                            style = MaterialTheme.typography.labelMedium,
                            color = PrimaryGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Text(
                        text = rememberTranslatedText(formatDate(article.publishedAt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Title
                Text(
                    text = rememberTranslatedText(article.title ?: ""),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Description
                Text(
                    text = rememberTranslatedText(article.description ?: ""),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Read more button
                Text(
                    text = stringResource(id = R.string.read_more),
                    style = MaterialTheme.typography.labelMedium,
                    color = PrimaryGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
fun LoadingIndicator() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                color = PrimaryGreen,
                modifier = Modifier.size(48.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = rememberTranslatedText(stringResource(id = R.string.loading)),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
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
        Icon(
            painter = painterResource(id = R.drawable.ic_error),
            contentDescription = null,
            tint = SoftRed,
            modifier = Modifier.size(64.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = rememberTranslatedText(stringResource(id = R.string.unable_load_news)),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = rememberTranslatedText(message),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen
            )
        ) {
            Text(stringResource(id = R.string.retry))
        }
    }
}

// Add this utility function to format date strings
private fun formatDate(dateString: String?): String {
    if (dateString.isNullOrEmpty()) return "Unknown date"
    
    return try {
        // Simple formatting - in a real app, you might want to parse and format this properly
        val parts = dateString.split("T")
        if (parts.size >= 1) {
            parts[0] // Return just the date part
        } else {
            dateString
        }
    } catch (e: Exception) {
        "Unknown date"
    }
} 