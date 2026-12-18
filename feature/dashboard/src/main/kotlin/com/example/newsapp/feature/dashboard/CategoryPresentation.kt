package com.example.newsapp.feature.dashboard

import com.example.newsapp.core.domain.model.NewsCategory

internal data class CategoryPresentation(val title: Int, val artwork: Int)

internal fun NewsCategory.presentation(): CategoryPresentation = when (this) {
    NewsCategory.TECHNOLOGY -> CategoryPresentation(R.string.category_technology, R.drawable.category_technology)
    NewsCategory.BUSINESS -> CategoryPresentation(R.string.category_business, R.drawable.category_business)
    NewsCategory.SPORTS -> CategoryPresentation(R.string.category_sports, R.drawable.category_sports)
    NewsCategory.SCIENCE -> CategoryPresentation(R.string.category_science, R.drawable.category_science)
    NewsCategory.HEALTH -> CategoryPresentation(R.string.category_health, R.drawable.category_health)
    NewsCategory.ENTERTAINMENT -> CategoryPresentation(R.string.category_entertainment, R.drawable.category_entertainment)
    NewsCategory.GENERAL -> CategoryPresentation(R.string.category_general, R.drawable.category_general)
}
