package com.example.newsapp.core.domain

enum class NewsCategory(val apiValue: String, val isFeatured: Boolean = false) {
    TECHNOLOGY("technology", isFeatured = true),
    BUSINESS("business"),
    SPORTS("sports"),
    SCIENCE("science"),
    HEALTH("health"),
    ENTERTAINMENT("entertainment"),
    GENERAL("general");

    companion object {
        fun fromApiValue(value: String?): NewsCategory? =
            entries.firstOrNull { it.apiValue.equals(value?.trim(), ignoreCase = true) }
    }
}
