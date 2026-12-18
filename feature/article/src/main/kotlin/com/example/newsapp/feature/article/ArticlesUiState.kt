package com.example.newsapp.feature.article

import com.example.newsapp.core.common.ApiFailure
import com.example.newsapp.feature.article.component.ArticleUiModel

data class ArticlesUiState(
    val articles: List<ArticleUiModel> = emptyList(),
    val resultStatus: ResultStatus = ResultStatus.Loading,
    val hasMore: Boolean = false,
    val isLoadingMore: Boolean = false,
    val appendFailure: ApiFailure? = null,
) {
    sealed interface ResultStatus {
        data object Loading : ResultStatus
        data object Loaded : ResultStatus
        data class Failed(val reason: ApiFailure) : ResultStatus
    }
}
