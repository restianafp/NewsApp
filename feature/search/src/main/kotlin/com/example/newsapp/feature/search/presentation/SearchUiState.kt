package com.example.newsapp.feature.search.presentation

import com.example.newsapp.core.common.ApiFailure
import com.example.newsapp.core.domain.model.NewsSource
import com.example.newsapp.feature.article.component.ArticleUiModel

enum class SearchTab { All, Articles, Sources }

data class SearchUiState(
    val query: String = "",
    val selectedTab: SearchTab = SearchTab.All,
    val sources: List<NewsSource> = emptyList(),
    val articles: List<ArticleUiModel> = emptyList(),
    val sourceStatus: ResultStatus = ResultStatus.Loading,
    val articleStatus: ResultStatus = ResultStatus.Idle,
    val hasMoreArticles: Boolean = false,
    val isLoadingMore: Boolean = false,
    val appendFailure: ApiFailure? = null,
) {
    sealed interface ResultStatus {
        data object Idle : ResultStatus
        data object Loading : ResultStatus
        data object Loaded : ResultStatus
        data class Failed(val reason: ApiFailure) : ResultStatus
    }
}
