package com.example.toxitracker.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.toxitracker.R
import com.example.toxitracker.models.FamilyMember
import com.example.toxitracker.models.FamilyRelationship
import com.example.toxitracker.navigation.Screen
import com.example.toxitracker.navigation.Screen.Companion.createRoute
import com.example.toxitracker.ui.theme.PrimaryGreen
import com.example.toxitracker.utils.FamilyHealthProfileManager
import com.example.toxitracker.utils.rememberTranslatedText
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyHealthProfileListScreen(navController: NavHostController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val familyManager = remember { FamilyHealthProfileManager() }
    
    var isLoading by remember { mutableStateOf(true) }
    var familyMembers by remember { mutableStateOf<List<FamilyMember>>(emptyList()) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var selectedMemberForDeletion by remember { mutableStateOf<FamilyMember?>(null) }
    
    // Load family members
    LaunchedEffect(Unit) {
        try {
            val members = familyManager.getFamilyMembers()
            familyMembers = members
            isLoading = false
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Error loading family members: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
            isLoading = false
        }
    }
    
    // Delete confirmation dialog
    if (showDeleteConfirmDialog && selectedMemberForDeletion != null) {
        AlertDialog(
            onDismissRequest = { 
                showDeleteConfirmDialog = false
                selectedMemberForDeletion = null
            },
            title = { Text(text = rememberTranslatedText("Confirm Deletion")) },
            text = { 
                Text(
                    text = rememberTranslatedText("Are you sure you want to delete ${selectedMemberForDeletion?.name}?")
                ) 
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            selectedMemberForDeletion?.id?.let { memberId ->
                                val result = familyManager.deleteFamilyMember(memberId)
                                if (result.success) {
                                    // Refresh the list
                                    familyMembers = familyMembers.filter { it.id != memberId }
                                    Toast.makeText(
                                        context,
                                        "Family member deleted successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Error deleting family member: ${result.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                            showDeleteConfirmDialog = false
                            selectedMemberForDeletion = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = rememberTranslatedText("Delete"))
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showDeleteConfirmDialog = false
                        selectedMemberForDeletion = null
                    }
                ) {
                    Text(text = rememberTranslatedText("Cancel"))
                }
            }
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = rememberTranslatedText("Family Health Profiles"),
                        fontWeight = FontWeight.SemiBold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate(Screen.FamilyMemberAddEdit.route + "/new")
                },
                containerColor = PrimaryGreen
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Family Member",
                    tint = Color.White
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F7FA)),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(color = PrimaryGreen)
                }
                familyMembers.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = rememberTranslatedText("No family members yet"),
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                navController.navigate(Screen.FamilyMemberAddEdit.route + "/new")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryGreen
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = rememberTranslatedText("Add Family Member"))
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(familyMembers) { member ->
                            FamilyMemberCard(
                                familyMember = member,
                                onEditClick = {
                                    navController.navigate(
                                        Screen.FamilyMemberAddEdit.route + "/${member.id}"
                                    )
                                },
                                onDeleteClick = {
                                    selectedMemberForDeletion = member
                                    showDeleteConfirmDialog = true
                                }
                            )
                        }
                        // Extra space at bottom for floating action button
                        item {
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FamilyMemberCard(
    familyMember: FamilyMember,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar/Icon based on relationship type
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(getRelationshipColor(familyMember.relationship)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Member details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = familyMember.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = getRelationshipDisplayName(familyMember.relationship),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${familyMember.age} years • ${familyMember.gender}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            
            // Actions
            Row {
                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = PrimaryGreen
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

// Helper function to get color based on relationship
@Composable
fun getRelationshipColor(relationship: String): Color {
    return when {
        relationship.contains("parent_male") -> Color(0xFF5C6BC0) // Blue for father
        relationship.contains("parent_female") -> Color(0xFFEC407A) // Pink for mother
        relationship.contains("child_male") -> Color(0xFF42A5F5) // Light blue for son
        relationship.contains("child_female") -> Color(0xFFF48FB1) // Light pink for daughter
        else -> PrimaryGreen // Default green
    }
}

// Helper function to get display name for relationship
@Composable
fun getRelationshipDisplayName(relationship: String): String {
    return when (relationship) {
        "parent_male" -> rememberTranslatedText("Father")
        "parent_female" -> rememberTranslatedText("Mother")
        "child_male" -> rememberTranslatedText("Son")
        "child_female" -> rememberTranslatedText("Daughter")
        else -> rememberTranslatedText("Family Member")
    }
} 