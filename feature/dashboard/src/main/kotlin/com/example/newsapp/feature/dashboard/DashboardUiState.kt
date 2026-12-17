package com.example.newsapp.feature.dashboard

import com.example.newsapp.core.domain.NewsCategory
import com.example.newsapp.core.domain.SourceCounts

data class DashboardUiState(
    val categories: List<CategoryUiModel>,
    val countStatus: CountStatus,
) {
    sealed interface CountStatus {
        data object Loading : CountStatus
        data object Loaded : CountStatus
        data class Failed(val reason: SourceCounts.Failure) : CountStatus
    }
}

data class CategoryUiModel(val category: NewsCategory, val sourceCount: Int?)

data class CategorySelected(val category: NewsCategory)
