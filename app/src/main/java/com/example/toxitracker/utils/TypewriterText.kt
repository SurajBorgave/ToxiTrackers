package com.example.toxitracker.utils

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import kotlinx.coroutines.delay

/**
 * A composable that displays text with a typewriter effect.
 * 
 * @param text The text to display
 * @param modifier Modifier for styling
 * @param color The color of the text
 * @param style The style of the text
 * @param typingSpeed The speed at which characters appear (in milliseconds)
 */
@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    typingSpeed: Long = 30
) {
    var visibleText by remember { mutableStateOf("") }
    var currentIndex by remember { mutableStateOf(0) }
    
    // Reset if text changes
    LaunchedEffect(text) {
        visibleText = ""
        currentIndex = 0
    }
    
    // Typewriter effect
    LaunchedEffect(text, currentIndex) {
        if (currentIndex < text.length) {
            delay(typingSpeed)
            visibleText = text.substring(0, currentIndex + 1)
            currentIndex++
        }
    }
    
    Text(
        text = visibleText,
        modifier = modifier,
        color = color,
        style = style
    )
} 