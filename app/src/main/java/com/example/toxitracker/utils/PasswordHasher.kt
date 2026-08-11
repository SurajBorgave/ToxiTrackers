package com.example.toxitracker.utils

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/**
 * Utility class for securely hashing passwords using PBKDF2 principles
 * with SHA-256 and a random salt.
 */
class PasswordHasher {
    companion object {
        private const val SALT_BYTES = 32
        private const val HASH_ITERATIONS = 10000

        /**
         * Hash a password with a generated salt.
         * 
         * @param password The plaintext password to hash
         * @return A StoredPassword object containing the salt and hashed password
         */
        fun hashPassword(password: String): StoredPassword {
            // Generate random salt
            val salt = generateSalt()
            
            // Hash the password with the salt
            val hashedPassword = hashWithSalt(password, salt)
            
            // Return the salt and hashed password
            return StoredPassword(salt, hashedPassword)
        }
        
        /**
         * Verify a password against a stored hash and salt.
         * 
         * @param password The plaintext password to verify
         * @param storedPassword The StoredPassword object containing salt and hash
         * @return True if the password matches, false otherwise
         */
        fun verifyPassword(password: String, storedPassword: StoredPassword): Boolean {
            // Hash the input password with the stored salt
            val hashedPassword = hashWithSalt(password, storedPassword.salt)
            
            // Compare the hashed password with the stored hash
            return hashedPassword == storedPassword.hashedPassword
        }
        
        /**
         * Hash a password with a specific salt using SHA-256.
         */
        private fun hashWithSalt(password: String, salt: String): String {
            val saltBytes = Base64.getDecoder().decode(salt)
            val passwordBytes = password.toByteArray(Charsets.UTF_8)
            
            // Combine password and salt
            val combined = ByteArray(passwordBytes.size + saltBytes.size)
            System.arraycopy(passwordBytes, 0, combined, 0, passwordBytes.size)
            System.arraycopy(saltBytes, 0, combined, passwordBytes.size, saltBytes.size)
            
            // Create message digest with SHA-256
            val digest = MessageDigest.getInstance("SHA-256")
            
            // Apply multiple iterations of hashing
            var result = combined
            for (i in 0 until HASH_ITERATIONS) {
                result = digest.digest(result)
            }
            
            // Convert to Base64 string
            return Base64.getEncoder().encodeToString(result)
        }
        
        /**
         * Generate a random salt using SecureRandom.
         */
        private fun generateSalt(): String {
            val random = SecureRandom()
            val salt = ByteArray(SALT_BYTES)
            random.nextBytes(salt)
            return Base64.getEncoder().encodeToString(salt)
        }
    }
    
    /**
     * Data class to hold the salt and hashed password.
     */
    data class StoredPassword(
        val salt: String,
        val hashedPassword: String
    ) {
        /**
         * Convert to a map for Firestore storage.
         */
        fun toMap(): Map<String, String> {
            return mapOf(
                "salt" to salt,
                "hashedPassword" to hashedPassword
            )
        }
        
        companion object {
            /**
             * Create a StoredPassword from a Firestore map.
             */
            fun fromMap(map: Map<String, Any>): StoredPassword? {
                val salt = map["salt"] as? String ?: return null
                val hashedPassword = map["hashedPassword"] as? String ?: return null
                return StoredPassword(salt, hashedPassword)
            }
        }
    }
} 