package com.example.toxitracker.utils

import android.util.Log
import com.example.toxitracker.models.FamilyMember
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Manages the family health profile data
 */
class FamilyHealthProfileManager {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    
    /**
     * Add a new family member to the user's family health profile
     * 
     * @param familyMember The family member to add
     * @return SimpleResult with success/failure status
     */
    suspend fun addFamilyMember(familyMember: FamilyMember): SimpleResult {
        val userId = auth.currentUser?.uid ?: return SimpleResult(
            success = false,
            message = "User not authenticated",
            exception = Exception("User not authenticated")
        )
        
        try {
            Log.d(TAG, "Adding family member for user $userId")
            
            // Create a document reference with a generated ID
            val familyMemberRef = firestore.collection("users")
                .document(userId)
                .collection("familyHealthProfile")
                .document()
            
            // Create the data to save
            val familyMemberData = mapOf(
                "name" to familyMember.name,
                "age" to familyMember.age,
                "gender" to familyMember.gender,
                "relationship" to familyMember.relationship,
                "foodAllergies" to familyMember.foodAllergies,
                "healthConditions" to familyMember.healthConditions,
                "nutritionalDeficiencies" to familyMember.nutritionalDeficiencies,
                "dietaryPreferences" to familyMember.dietaryPreferences,
                "fitnessGoals" to familyMember.fitnessGoals,
                "activityLevel" to familyMember.activityLevel,
                "specialConsiderations" to familyMember.specialConsiderations,
                "additionalInfo" to familyMember.additionalInfo
            )
            
            // Save the family member
            familyMemberRef.set(familyMemberData).await()
            
            Log.d(TAG, "Family member added successfully")
            return SimpleResult(
                success = true,
                message = "Family member added successfully"
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error adding family member: ${e.message}", e)
            return SimpleResult(
                success = false,
                message = "Error adding family member: ${e.message}",
                exception = e
            )
        }
    }
    
    /**
     * Get all family members for the current user
     * 
     * @return List of FamilyMember objects
     */
    suspend fun getFamilyMembers(): List<FamilyMember> {
        val userId = auth.currentUser?.uid ?: return emptyList()
        
        return try {
            Log.d(TAG, "Getting family members for user $userId")
            
            val familyMembersRef = firestore.collection("users")
                .document(userId)
                .collection("familyHealthProfile")
                .get()
                .await()
            
            val familyMembers = familyMembersRef.documents.map { doc ->
                FamilyMember(
                    id = doc.id,
                    name = doc.getString("name") ?: "",
                    age = doc.getLong("age")?.toInt() ?: 0,
                    gender = doc.getString("gender") ?: "",
                    relationship = doc.getString("relationship") ?: "",
                    foodAllergies = doc.get("foodAllergies") as? List<String> ?: emptyList(),
                    healthConditions = doc.get("healthConditions") as? List<String> ?: emptyList(),
                    nutritionalDeficiencies = doc.get("nutritionalDeficiencies") as? List<String> ?: emptyList(),
                    dietaryPreferences = doc.get("dietaryPreferences") as? List<String> ?: emptyList(),
                    fitnessGoals = doc.get("fitnessGoals") as? List<String> ?: emptyList(),
                    activityLevel = doc.getString("activityLevel") ?: "",
                    specialConsiderations = doc.get("specialConsiderations") as? List<String> ?: emptyList(),
                    additionalInfo = doc.get("additionalInfo") as? Map<String, Any> ?: emptyMap()
                )
            }
            
            Log.d(TAG, "Retrieved ${familyMembers.size} family members")
            familyMembers
        } catch (e: Exception) {
            Log.e(TAG, "Error getting family members: ${e.message}", e)
            emptyList()
        }
    }
    
    /**
     * Update an existing family member
     * 
     * @param familyMember The family member to update
     * @return SimpleResult with success/failure status
     */
    suspend fun updateFamilyMember(familyMember: FamilyMember): SimpleResult {
        val userId = auth.currentUser?.uid ?: return SimpleResult(
            success = false,
            message = "User not authenticated",
            exception = Exception("User not authenticated")
        )
        
        try {
            Log.d(TAG, "Updating family member for user $userId")
            
            // Get reference to the family member document
            val familyMemberRef = firestore.collection("users")
                .document(userId)
                .collection("familyHealthProfile")
                .document(familyMember.id)
            
            // Create the data to update
            val familyMemberData = mapOf(
                "name" to familyMember.name,
                "age" to familyMember.age,
                "gender" to familyMember.gender,
                "relationship" to familyMember.relationship,
                "foodAllergies" to familyMember.foodAllergies,
                "healthConditions" to familyMember.healthConditions,
                "nutritionalDeficiencies" to familyMember.nutritionalDeficiencies,
                "dietaryPreferences" to familyMember.dietaryPreferences,
                "fitnessGoals" to familyMember.fitnessGoals,
                "activityLevel" to familyMember.activityLevel,
                "specialConsiderations" to familyMember.specialConsiderations,
                "additionalInfo" to familyMember.additionalInfo
            )
            
            // Update the family member
            familyMemberRef.update(familyMemberData).await()
            
            Log.d(TAG, "Family member updated successfully")
            return SimpleResult(
                success = true,
                message = "Family member updated successfully"
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error updating family member: ${e.message}", e)
            return SimpleResult(
                success = false,
                message = "Error updating family member: ${e.message}",
                exception = e
            )
        }
    }
    
    /**
     * Delete a family member
     * 
     * @param familyMemberId The ID of the family member to delete
     * @return SimpleResult with success/failure status
     */
    suspend fun deleteFamilyMember(familyMemberId: String): SimpleResult {
        val userId = auth.currentUser?.uid ?: return SimpleResult(
            success = false,
            message = "User not authenticated",
            exception = Exception("User not authenticated")
        )
        
        try {
            Log.d(TAG, "Deleting family member for user $userId")
            
            // Get reference to the family member document
            val familyMemberRef = firestore.collection("users")
                .document(userId)
                .collection("familyHealthProfile")
                .document(familyMemberId)
            
            // Delete the family member
            familyMemberRef.delete().await()
            
            Log.d(TAG, "Family member deleted successfully")
            return SimpleResult(
                success = true,
                message = "Family member deleted successfully"
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting family member: ${e.message}", e)
            return SimpleResult(
                success = false,
                message = "Error deleting family member: ${e.message}",
                exception = e
            )
        }
    }
    
    companion object {
        private const val TAG = "FamilyHealthProfileManager"
    }
} 