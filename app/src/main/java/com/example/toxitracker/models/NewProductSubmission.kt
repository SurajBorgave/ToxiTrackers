package com.example.toxitracker.models

/**
 * Represents the data collected during new product submission
 */
data class NewProductSubmission(
    val barcode: String = "",
    val name: String = "",
    val brand: String = "",
    val category: String = "",
    val quantity: String = "",
    val ingredients: String = "",
    val productImageUri: String? = null,
    val ingredientsImageUri: String? = null,
    val nutritionImageUri: String? = null,
    val nutritionalInfo: Map<String, String> = emptyMap(),
    val servingInfo: ServingInfo = ServingInfo(),
    val healthScore: Int = 0,
    val allergens: List<String> = emptyList(),
    val additives: List<String> = emptyList(),
    val labels: List<String> = emptyList(),
    val dietaryType: DietaryType = DietaryType.NOT_SPECIFIED,
    val notRecommendedFor: List<String> = emptyList(),
    val certifications: List<String> = emptyList(),
    val userId: String? = null,
    val submissionTime: Long = System.currentTimeMillis()
)

/**
 * Represents the steps in the product submission process
 */
enum class ProductSubmissionStep {
    BARCODE_ENTRY,
    BASIC_INFO,
    PHOTOS,
    INGREDIENTS,
    NUTRITIONAL_INFO,
    ADDITIONAL_INFO,
    REVIEW
}

/**
 * Represents a nutritional value with its unit
 */
data class NutritionalValue(
    val name: String,
    val value: String = "",
    val unit: String = "g",
    val per100g: Boolean = true
)

/**
 * Common nutritional values to collect
 */
object CommonNutritionalValues {
    val values = listOf(
        NutritionalValue("Energy", unit = "kcal"),
        NutritionalValue("Fat", unit = "g"),
        NutritionalValue("Saturated Fat", unit = "g"),
        NutritionalValue("Carbohydrates", unit = "g"),
        NutritionalValue("Sugars", unit = "g"),
        NutritionalValue("Fiber", unit = "g"),
        NutritionalValue("Protein", unit = "g"),
        NutritionalValue("Salt", unit = "g"),
        NutritionalValue("Sodium", unit = "mg")
    )
}

/**
 * Product serving size information
 */
data class ServingInfo(
    val size: String = "",
    val unit: String = "g"
)

/**
 * Represents the dietary type of a food product
 */
enum class DietaryType {
    VEGETARIAN,
    NON_VEGETARIAN,
    VEGAN,
    NOT_SPECIFIED
}

/**
 * Common food categories
 */
object FoodCategories {
    val categories = listOf(
        "Beverages",
        "Bread and bakery products",
        "Breakfast cereals",
        "Canned foods",
        "Dairy products",
        "Desserts",
        "Frozen foods",
        "Fruits and vegetables",
        "Grains and pasta",
        "Meat and poultry",
        "Seafood",
        "Snacks",
        "Condiments and sauces",
        "Sweets and chocolates",
        "Prepared meals",
        "Other"
    )
}

/**
 * Common food labels
 */
object FoodLabels {
    val labels = listOf(
        "FSSAI",
        "Vegetarian",
        "Non-vegetarian",
        "Vegan",
        "Gluten-free",
        "Organic",
        "Natural",
        "No preservatives",
        "No artificial colors",
        "No artificial flavors",
        "Low sugar",
        "Low fat",
        "Low sodium",
        "High protein",
        "Fortified"
    )
}

/**
 * Common allergens
 */
object CommonAllergens {
    val allergens = listOf(
        "Milk",
        "Eggs",
        "Fish",
        "Shellfish",
        "Tree nuts",
        "Peanuts",
        "Wheat",
        "Soybeans",
        "Sesame",
        "Mustard",
        "Celery",
        "Sulphites",
        "Lupin",
        "Molluscs"
    )
}

/**
 * Common food additives
 */
object CommonAdditives {
    val additives = listOf(
        "Artificial sweeteners",
        "Food colorings",
        "Flavor enhancers",
        "Preservatives",
        "Antioxidants",
        "Emulsifiers",
        "Stabilizers",
        "Thickeners",
        "Gelling agents",
        "Acidity regulators",
        "Anti-caking agents",
        "Glazing agents",
        "Flour treatment agents",
        "Propellants",
        "Raising agents"
    )
}

/**
 * Special groups for whom products may not be recommended
 */
object NotRecommendedGroups {
    val groups = listOf(
        "Children under 5 years",
        "Pregnant women",
        "Lactating women",
        "People with high blood pressure",
        "Diabetic patients",
        "People with heart conditions"
    )
}

/**
 * Common food certifications
 */
object FoodCertifications {
    val certifications = listOf(
        "FSSAI",
        "ISO 22000",
        "HACCP",
        "Organic",
        "Halal",
        "Kosher",
        "Fair Trade",
        "Gluten-Free",
        "Non-GMO Project",
        "Vegan"
    )
} 