package com.example.newsapp.core.domain.model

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

data class NewsSource(
    val id: String,
    val name: String,
    val description: String,
    val url: String,
    val category: NewsCategory,
    val language: String,
    val country: String
)
