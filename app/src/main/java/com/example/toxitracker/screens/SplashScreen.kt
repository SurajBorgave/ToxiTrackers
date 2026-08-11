package com.example.toxitracker.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.ui.theme.*
import com.example.toxitracker.utils.FirebaseAuthManager
import kotlinx.coroutines.delay

// Define colors for the UI elements
val ToxiGreen = Color(0xFF7DC242)
val TrackersBlue = Color(0xFF22A7D3)
val TaglineGray = Color(0xFF546E7A)
val FeatureTitleColor = Color(0xFF2C4E5B)
val FeatureSubtitleColor = Color(0xFF546E7A)
val BackgroundStartColor = Color(0xFFA0F5F5)
val BackgroundEndColor = Color(0xFFF3E98E)

@Composable
fun SplashScreen(navController: NavHostController) {
    var startAnimation by remember { mutableStateOf(false) }
    val alphaAnim = animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1500),
        label = "Alpha Animation"
    )

    val context = LocalContext.current
    val authManager = remember { FirebaseAuthManager(context) }

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(2000)

        // Check if user is already logged in
        if (authManager.isUserLoggedIn()) {
            // User is logged in, go to Home screen
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Splash.route) {
                    inclusive = true
                }
            }
        } else {
            // User is not logged in, go to Welcome screen
            navController.navigate(Screen.Welcome.route) {
                popUpTo(Screen.Splash.route) {
                    inclusive = true
                }
            }
        }
    }

    SplashScreenContent(alpha = alphaAnim.value)
}

@Composable
fun SplashScreenContent(alpha: Float) {
    // Background gradient - light greenish to light bluish
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        BackgroundStartColor,
                        BackgroundEndColor
                    )
                )
            )
    ) {
        // Background decorative elements (leaves, lemon slice, ginger)
        Image(
            painter = painterResource(id = R.drawable.splash_background_elements),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .alpha(alpha),
            contentScale = ContentScale.FillBounds
        )

        // Center content - Logo and tagline
        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = (-76).dp) // Move 2 cm up
                .alpha(alpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App name with two colors
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Toxi",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    color = ToxiGreen
                )
                Text(
                    text = "Trackers",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    color = TrackersBlue
                )
            }

            // Tagline
            Text(
                text = "Scan Smart. Live Healthy.",
                color = TaglineGray,
                fontSize = 28.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp)
            )
        }


        // Bottom feature icons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(top = 75.dp)
                .alpha(alpha),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Feature icons row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FeatureIcon(
                    icon = R.drawable.ic_ai_powered,
                    label = "Smart"
                )

                FeatureIcon(
                    icon = R.drawable.ic_compare_save,
                    label = "compare"
                )

                FeatureIcon(
                    icon = R.drawable.ic_no_toxins,
                    label = "Pure"
                )


                FeatureIcon(
                    icon = R.drawable.ic_clean_eating,
                    label = "Clean"
                )
            }

        }
        }
    }


@Composable
fun FeatureIcon(icon: Int, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(85.dp)
    ) {
        // Icon
        Image(
            painter = painterResource(id = icon),
            contentDescription = label,
            modifier = Modifier.size(48.dp) // Optional size for consistency
        )

        // Single-line label
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
