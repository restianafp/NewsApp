package com.example.newsapp.feature.source

import com.example.newsapp.core.common.ApiFailure
import com.example.newsapp.core.domain.model.NewsSource

data class SourcesUiState(
    val sources: List<NewsSource> = emptyList(),
    val resultStatus: ResultStatus? = null,
    val searchQuery: String? = null
) {
    sealed interface ResultStatus {
        data object Loading : ResultStatus
        data object Loaded : ResultStatus
        data class Failed(val reason: ApiFailure) : ResultStatus
    }
}

data class SourceSelected(val source: String, val name: String)