package com.example.toxitracker.models

import com.google.firebase.firestore.DocumentId

/**
 * Data class representing a family member's health profile
 */
data class FamilyMember(
    @DocumentId val id: String = "",
    val name: String = "",
    val age: Int = 0,
    val gender: String = "",
    val relationship: String = "", // parent_male, parent_female, child_male, child_female, etc.
    val foodAllergies: List<String> = emptyList(),
    val healthConditions: List<String> = emptyList(),
    val nutritionalDeficiencies: List<String> = emptyList(),
    val dietaryPreferences: List<String> = emptyList(),
    val fitnessGoals: List<String> = emptyList(),
    val activityLevel: String = "",
    val specialConsiderations: List<String> = emptyList(),
    val additionalInfo: Map<String, Any> = emptyMap()
)

/**
 * Enum class representing the different family member relationships
 */
enum class FamilyRelationship(val displayName: String) {
    PARENT_MALE("Parent (Male)"),
    PARENT_FEMALE("Parent (Female)"),
    CHILD_MALE("Child (Male)"),
    CHILD_FEMALE("Child (Female)"),
    OTHER("Other Family Member")
} 