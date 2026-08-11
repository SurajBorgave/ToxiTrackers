package com.example.toxitracker.util

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.core.net.toFile
import java.io.File
import java.io.FileInputStream
import java.io.IOException

/**
 * Utility functions for handling image uploads
 */
object ImageUploadUtils {
    
    /**
     * Gets the file extension from a URI
     * @param context Android Context
     * @param uri URI to check
     * @return File extension or default "jpg"
     */
    fun getFileExtension(context: Context, uri: Uri): String {
        try {
            // Try content resolver first
            val contentResolver = context.contentResolver
            val mimeTypeMap = MimeTypeMap.getSingleton()
            
            return when {
                uri.scheme == ContentResolver.SCHEME_CONTENT -> {
                    val mime = contentResolver.getType(uri)
                    mime?.let { mimeTypeMap.getExtensionFromMimeType(it) } ?: "jpg"
                }
                uri.scheme == ContentResolver.SCHEME_FILE -> {
                    val path = uri.path
                    path?.substringAfterLast('.', "jpg") ?: "jpg"
                }
                else -> "jpg"
            }
        } catch (e: Exception) {
            // In case of any error, return jpg as default
            return "jpg"
        }
    }
    
    /**
     * Gets the MIME type from a file extension
     * @param extension File extension
     * @return MIME type string
     */
    fun getMimeType(extension: String): String {
        return when (extension.lowercase()) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "gif" -> "image/gif"
            "webp" -> "image/webp"
            "bmp" -> "image/bmp"
            else -> "image/jpeg"
        }
    }
    
    /**
     * Checks if a URI represents an image file
     * @param context Android Context
     * @param uri URI to check
     * @return Boolean indicating if it's an image
     */
    fun isImageFile(context: Context, uri: Uri): Boolean {
        val contentResolver = context.contentResolver
        val type = contentResolver.getType(uri)
        return type?.startsWith("image/") ?: false
    }
    
    /**
     * Creates a temporary file for an image
     * @param context Android Context
     * @param prefix File name prefix
     * @param extension File extension
     * @return Temporary File object
     */
    fun createTempImageFile(context: Context, prefix: String, extension: String = "jpg"): File {
        val storageDir = context.cacheDir
        return File.createTempFile(
            prefix,  // Prefix
            ".$extension",  // Suffix
            storageDir       // Directory
        )
    }
    
    /**
     * Gets the file size in bytes
     * @param context Android Context
     * @param uri URI to check
     * @return File size in bytes or -1 if error
     */
    fun getFileSize(context: Context, uri: Uri): Long {
        try {
            val contentResolver = context.contentResolver
            
            // For content URIs
            if (uri.scheme == ContentResolver.SCHEME_CONTENT) {
                contentResolver.openFileDescriptor(uri, "r")?.use { 
                    return it.statSize 
                }
            }
            
            // For file URIs
            if (uri.scheme == ContentResolver.SCHEME_FILE) {
                return try {
                    val file = uri.toFile()
                    file.length()
                } catch (e: Exception) {
                    -1
                }
            }
            
            return -1
        } catch (e: IOException) {
            return -1
        }
    }
} 