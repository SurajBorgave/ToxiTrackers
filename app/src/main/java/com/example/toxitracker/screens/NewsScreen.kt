package com.example.toxitracker.screens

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
import com.example.toxitracker.ui.theme.PrimaryGreen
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
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryGreen,
                    titleContentColor = Color.White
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
                contentColor = PrimaryGreen
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        text = { Text(title) },
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        selectedContentColor = PrimaryGreen,
                        unselectedContentColor = Color.Gray
                    )
                }
            }
            
            // Content based on selected tab
            when (selectedTabIndex) {
                0 -> FoodSafetyNewsContent(viewModel, foodSafetyState)
                1 -> ProductRelatedNewsContent(viewModel, productState)
                2 -> TrendingTopicsContent(viewModel, trendingState)
            }
        }
    }
}

@Composable
fun FoodSafetyNewsContent(viewModel: NewsViewModel, state: NewsUiState) {
    when (state) {
        is NewsUiState.Loading -> {
            LoadingIndicator()
        }
        is NewsUiState.Error -> {
            ErrorView(message = state.message)
        }
        is NewsUiState.Success -> {
            NewsContentList(
                title = "Food Safety News",
                description = "Latest updates on food safety, recalls, and regulations",
                articles = state.articles,
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun ProductRelatedNewsContent(viewModel: NewsViewModel, state: NewsUiState) {
    when (state) {
        is NewsUiState.Loading -> {
            LoadingIndicator()
        }
        is NewsUiState.Error -> {
            ErrorView(message = state.message)
        }
        is NewsUiState.Success -> {
            NewsContentList(
                title = "Related to Your Products",
                description = "News about ingredients you've recently scanned",
                articles = state.articles,
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun TrendingTopicsContent(viewModel: NewsViewModel, state: NewsUiState) {
    when (state) {
        is NewsUiState.Loading -> {
            LoadingIndicator()
        }
        is NewsUiState.Error -> {
            ErrorView(message = state.message)
        }
        is NewsUiState.Success -> {
            NewsContentList(
                title = "Trending Topics",
                description = "What's hot in food safety and nutrition",
                articles = state.articles,
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun NewsContentList(
    title: String,
    description: String,
    articles: List<Article>,
    viewModel: NewsViewModel
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            // Featured article card (first article if available)
            if (articles.isNotEmpty()) {
                val featuredArticle = articles.first()
                FeaturedNewsCard(article = featuredArticle, viewModel = viewModel)
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
        
        // Alerts section (if this is safety news)
        if (title == "Food Safety News") {
            item {
                Text(
                    text = "⚠️ Recent Alerts",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Show first 3 articles as alerts
            val alertArticles = articles.take(3)
            items(alertArticles) { article ->
                AlertCard(article = article, viewModel = viewModel)
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            item {
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    text = "More News",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Rest of the articles
            val restOfArticles = articles.drop(3)
            items(restOfArticles) { article ->
                NewsCard(article = article, viewModel = viewModel)
                Spacer(modifier = Modifier.height(16.dp))
            }
        } else {
            // Regular news articles
            items(articles.drop(1)) { article ->
                NewsCard(article = article, viewModel = viewModel)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun FeaturedNewsCard(article: Article, viewModel: NewsViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* Open article detail */ },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Image
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(article.urlToImage ?: R.drawable.sample_news)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                error = painterResource(id = R.drawable.sample_news)
            )
            
            // Content
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = article.description ?: "No description available",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = article.source.name,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    
                    Text(
                        text = viewModel.formatPublishedDate(article.publishedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun NewsCard(article: Article, viewModel: NewsViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* Open article detail */ },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            // Image thumbnail
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(article.urlToImage ?: R.drawable.sample_news)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
                error = painterResource(id = R.drawable.sample_news)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Article text content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = article.source.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = PrimaryGreen
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = viewModel.formatPublishedDate(article.publishedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun AlertCard(article: Article, viewModel: NewsViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* Open article detail */ },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3F3)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Alert icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFD6D6)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_alert),
                    contentDescription = "Alert",
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Alert content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Text(
                    text = viewModel.formatPublishedDate(article.publishedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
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
        CircularProgressIndicator(color = PrimaryGreen)
    }
}

@Composable
fun ErrorView(message: String) {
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
    }
} 