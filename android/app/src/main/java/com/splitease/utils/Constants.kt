package com.splitease.utils

/**
 * Application constants.
 */
object Constants {
    const val BASE_URL = "http://10.0.2.2:5001/api/"
    const val PREF_NAME = "splitease_prefs"
    const val KEY_TOKEN = "auth_token"
    const val KEY_REFRESH_TOKEN = "refresh_token"
    const val KEY_USER_ID = "user_id"
    const val KEY_USERNAME = "username"
    const val KEY_EMAIL = "email"
    const val KEY_DISPLAY_NAME = "display_name"

    // Expense categories
    val CATEGORIES = listOf(
        "general", "food", "transport", "entertainment",
        "shopping", "utilities", "rent", "travel"
    )

    // Category icons (Material Icons)
    val CATEGORY_ICONS = mapOf(
        "general" to "receipt",
        "food" to "restaurant",
        "transport" to "directions_car",
        "entertainment" to "movie",
        "shopping" to "shopping_cart",
        "utilities" to "power",
        "rent" to "home",
        "travel" to "flight"
    )
}
