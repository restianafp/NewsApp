package com.example.newsapp.feature.search.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.newsapp.core.domain.model.NewsSource
import com.example.newsapp.feature.article.component.ArticleUiModel

@Composable
fun SearchRoute(
    onBackClick: () -> Unit,
    onSourceSelected: (NewsSource) -> Unit,
    onArticleSelected: (ArticleUiModel) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SearchScreen(
        state = state,
        onBackClick = onBackClick,
        onQueryChanged = viewModel::onQueryChanged,
        onTabSelected = viewModel::onTabSelected,
        onSourceSelected = onSourceSelected,
        onArticleSelected = onArticleSelected,
        onLoadMore = viewModel::loadMoreArticles,
        onRetrySources = viewModel::retrySources,
        onRetryArticles = viewModel::retryArticles,
    )
}
