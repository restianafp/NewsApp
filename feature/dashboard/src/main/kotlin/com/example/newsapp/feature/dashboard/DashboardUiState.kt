package com.example.newsapp.feature.dashboard

import com.example.newsapp.core.common.ApiFailure
import com.example.newsapp.core.domain.model.NewsCategory

data class DashboardUiState(
    val categories: List<CategoryUiModel> = emptyList(),
    val status: DashboardStatus? = null,
    val searchQuery: String? = null
) {
    sealed interface DashboardStatus {
        data object Loading : DashboardStatus
        data object Loaded : DashboardStatus
        data class Failed(val reason: ApiFailure) : DashboardStatus
    }
}

data class CategoryUiModel(val category: NewsCategory)