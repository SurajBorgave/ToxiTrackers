package com.example.toxitracker.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.viewmodels.UserViewModel
import com.example.toxitracker.viewmodels.UserViewModelFactory

@Composable
fun ProfileAvatar(
    modifier: Modifier = Modifier,
    size: Int = 40,
    userViewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory(LocalContext.current)
    )
) {
    val profilePhotoUrl by userViewModel.profilePhotoUrl.collectAsState()
    
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(PrimaryGreen.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center
    ) {
        if (!profilePhotoUrl.isNullOrEmpty()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(profilePhotoUrl)
                    .transformations(CircleCropTransformation())
                    .crossfade(true)
                    .build(),
                contentDescription = "Profile Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile Avatar",
                tint = PrimaryGreen,
                modifier = Modifier.size((size * 0.6).dp)
            )
        }
    }
} 