package com.example.toxitracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toxitracker.models.ScanHistory
import com.example.toxitracker.repositories.ScanHistoryRepository
import com.example.toxitracker.utils.FirebaseAuthManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.ui.graphics.Color

class ScanHistoryViewModel : ViewModel() {
    
    private val repository = ScanHistoryRepository()
    
    private val _historyItems = MutableStateFlow<List<ScanHistory>>(emptyList())
    val historyItems: StateFlow<List<ScanHistory>> = _historyItems.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    private val _currentUserId = MutableStateFlow<String?>(null)
    
    private val _migrationStatus = MutableStateFlow<MigrationStatus?>(null)
    val migrationStatus: StateFlow<MigrationStatus?> = _migrationStatus.asStateFlow()
    
    fun loadUserHistory(userId: String) {
        _isLoading.value = true
        _error.value = null
        _currentUserId.value = userId
        
        viewModelScope.launch {
            try {
                // Try to migrate data first
                migrateUserHistory(userId)
                
                // Now load from the new structure
                val result = repository.getUserHistory(userId)
                
                result.fold(
                    onSuccess = { history ->
                        _historyItems.value = history
                        _isLoading.value = false
                    },
                    onFailure = { exception ->
                        _error.value = "Failed to load history: ${exception.message}"
                        _isLoading.value = false
                    }
                )
            } catch (e: Exception) {
                _error.value = "Unexpected error: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    
    fun deleteScanItem(scanId: String) {
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                val userId = _currentUserId.value
                val result = if (userId != null) {
                    repository.deleteScan(userId, scanId)
                } else {
                    repository.deleteScan(scanId) // Fallback to legacy method
                }
                
                result.fold(
                    onSuccess = { success ->
                        // Remove item from the list
                        if (success) {
                            _historyItems.value = _historyItems.value.filter { it.id != scanId }
                        }
                        _isLoading.value = false
                    },
                    onFailure = { exception ->
                        _error.value = "Failed to delete scan: ${exception.message}"
                        _isLoading.value = false
                    }
                )
            } catch (e: Exception) {
                _error.value = "Unexpected error: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    
    fun clearAllHistory(userId: String) {
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                val result = repository.clearUserHistory(userId)
                
                result.fold(
                    onSuccess = { success ->
                        if (success) {
                            _historyItems.value = emptyList()
                        }
                        _isLoading.value = false
                    },
                    onFailure = { exception ->
                        _error.value = "Failed to clear history: ${exception.message}"
                        _isLoading.value = false
                    }
                )
            } catch (e: Exception) {
                _error.value = "Unexpected error: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Migrate user history data from old collection structure to new user-based structure
     */
    private suspend fun migrateUserHistory(userId: String) {
        _migrationStatus.value = MigrationStatus.IN_PROGRESS
        
        try {
            val result = repository.migrateUserHistory(userId)
            
            result.fold(
                onSuccess = { count ->
                    _migrationStatus.value = if (count > 0) {
                        MigrationStatus.COMPLETED(count)
                    } else {
                        MigrationStatus.NOT_NEEDED
                    }
                },
                onFailure = { exception ->
                    _migrationStatus.value = MigrationStatus.FAILED(exception.message ?: "Unknown error")
                }
            )
        } catch (e: Exception) {
            _migrationStatus.value = MigrationStatus.FAILED(e.message ?: "Unknown error")
        }
    }
    
    fun formatDate(timestamp: java.util.Date): String {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' h:mm a", Locale.getDefault())
        return dateFormat.format(timestamp)
    }
    
    /**
     * Format a timestamp into a relative time string (e.g. "2 hours ago")
     */
    fun formatTimeAgo(date: java.util.Date): String {
        val now = java.util.Date()
        val diffInMillis = now.time - date.time
        
        // Convert to seconds
        val seconds = diffInMillis / 1000
        
        return when {
            seconds < 60 -> "just now"
            seconds < 60 * 60 -> "${seconds / 60} minutes ago"
            seconds < 60 * 60 * 24 -> "${seconds / (60 * 60)} hours ago"
            seconds < 60 * 60 * 24 * 30 -> "${seconds / (60 * 60 * 24)} days ago"
            seconds < 60 * 60 * 24 * 365 -> "${seconds / (60 * 60 * 24 * 30)} months ago"
            else -> "${seconds / (60 * 60 * 24 * 365)} years ago"
        }
    }
    
    fun getScoreColor(score: Int): androidx.compose.ui.graphics.Color {
        return when {
            score >= 80 -> androidx.compose.ui.graphics.Color.Green
            score >= 50 -> androidx.compose.ui.graphics.Color(0xFFFFA500) // Orange
            else -> androidx.compose.ui.graphics.Color.Red
        }
    }
    
    fun getVerdictColor(verdict: String): Color {
        return when (verdict.lowercase()) {
            "recommended" -> Color.Green
            "conditionally_recommended" -> Color(0xFFFFA500) // Orange
            "not_recommended" -> Color.Red
            else -> Color.Gray
        }
    }
}

sealed class MigrationStatus {
    object IN_PROGRESS : MigrationStatus()
    object NOT_NEEDED : MigrationStatus()
    data class COMPLETED(val count: Int) : MigrationStatus()
    data class FAILED(val error: String) : MigrationStatus()
} 