package com.example.toxitracker.models

/**
 * Stores image URLs for a product
 */
data class ProductImages(
    val product: String? = null,
    val ingredients: String? = null,
    val nutrition: String? = null,
    val additional: Map<String, String> = emptyMap(),
    val lastUpdated: Long = 0
) {
    /**
     * Get all image URLs as a list
     */
    fun getAllImageUrls(): List<String> {
        val urls = mutableListOf<String>()
        product?.let { urls.add(it) }
        ingredients?.let { urls.add(it) }
        nutrition?.let { urls.add(it) }
        urls.addAll(additional.values)
        return urls
    }
    
    /**
     * Convert to a map for Firestore storage
     */
    fun toMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any>()
        product?.let { map["product"] = it }
        ingredients?.let { map["ingredients"] = it }
        nutrition?.let { map["nutrition"] = it }
        if (additional.isNotEmpty()) {
            map.putAll(additional)
        }
        return map
    }
    
    /**
     * Create a ProductImages object from a Firestore map
     */
    companion object {
        fun fromMap(map: Map<*, *>?): ProductImages {
            if (map == null) return ProductImages()
            
            val product = map["product"] as? String
            val ingredients = map["ingredients"] as? String
            val nutrition = map["nutrition"] as? String
            val lastUpdated = (map["lastUpdated"] as? Number)?.toLong() ?: 0
            
            // Extract additional images (anything that's not one of the standard images)
            val additional = mutableMapOf<String, String>()
            map.forEach { (key, value) ->
                if (key is String && value is String && 
                   key != "product" && key != "ingredients" && key != "nutrition") {
                    additional[key] = value
                }
            }
            
            return ProductImages(
                product = product,
                ingredients = ingredients,
                nutrition = nutrition,
                additional = additional,
                lastUpdated = lastUpdated
            )
        }
    }
} 