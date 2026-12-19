package com.example.newsapp.feature.search.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.newsapp.core.common.ApiFailure
import com.example.newsapp.core.common.toMessage
import com.example.newsapp.core.domain.model.NewsSource
import com.example.newsapp.core.ui.ErrorView
import com.example.newsapp.core.ui.LoadingView
import com.example.newsapp.feature.article.component.ArticleCard
import com.example.newsapp.feature.article.component.ArticleUiModel
import com.example.newsapp.feature.search.R
import com.example.newsapp.feature.search.presentation.SearchTab
import com.example.newsapp.feature.search.presentation.SearchUiState
import com.example.newsapp.feature.search.presentation.SearchUiState.ResultStatus
import com.example.newsapp.feature.source.presentation.SourceCard
import com.example.newsapp.core.ui.R as UiR

@Composable
fun SearchResults(
    state: SearchUiState,
    listState: LazyListState,
    onSeeAllSources: () -> Unit,
    onSourceSelected: (NewsSource) -> Unit,
    onArticleSelected: (ArticleUiModel) -> Unit,
    onLoadMore: () -> Unit,
    onRetrySources: () -> Unit,
    onRetryArticles: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tab = state.selectedTab
    val sources = if (tab == SearchTab.All) state.sources.take(3) else state.sources
    val articles = state.articles
    val sourceStatus = state.sourceStatus
    val articleStatus = state.articleStatus
    val canLoadMore = tab != SearchTab.Sources &&
        state.hasMoreArticles && !state.isLoadingMore && state.appendFailure == null
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)
    val spacing = dimensionResource(UiR.dimen.news_space_medium)

    LaunchedEffect(listState, articles.size, canLoadMore) {
        if (canLoadMore && articles.isNotEmpty()) {
            val lastArticleKey = "article-${articles.lastIndex}"
            snapshotFlow {
                val layout = listState.layoutInfo
                listState.isScrollInProgress && layout.visibleItemsInfo.any { item ->
                    item.key == lastArticleKey &&
                        item.offset < layout.viewportEndOffset &&
                        item.offset + item.size > layout.viewportStartOffset
                }
            }.collect { lastArticleVisible ->
                if (lastArticleVisible) currentOnLoadMore()
            }
        }
    }

    val showSources = tab != SearchTab.Articles &&
        (sources.isNotEmpty() || sourceStatus != ResultStatus.Loaded)
    val showArticles = tab != SearchTab.Sources && state.query.isNotBlank() &&
        (articles.isNotEmpty() || articleStatus != ResultStatus.Loaded || state.hasMoreArticles)
    val showEmpty = state.query.isNotBlank() && when (tab) {
        SearchTab.All -> !showSources && !showArticles
        SearchTab.Articles -> !showArticles
        SearchTab.Sources -> !showSources
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        state = listState,
        contentPadding = PaddingValues(horizontal = dimensionResource(UiR.dimen.news_space_large), vertical = spacing),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(UiR.dimen.news_space_small)),
    ) {
        if (showSources) {
            if (tab == SearchTab.All && state.query.isNotBlank()) {
                item(key = "source-header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            stringResource(R.string.search_matching_sources),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (state.sources.size > sources.size) {
                            TextButton(onClick = onSeeAllSources) {
                                Text(stringResource(R.string.search_see_all))
                            }
                        }
                    }
                }
            }
            when (sourceStatus) {
                ResultStatus.Loading -> item(key = "source-loading") {
                    LoadingView(Modifier.fillMaxWidth(), title = stringResource(R.string.search_loading_sources))
                }
                is ResultStatus.Failed -> item(key = "source-error") {
                    SearchError(sourceStatus.reason, onRetrySources)
                }
                else -> Unit
            }
            items(sources, key = { "source-${it.id}" }) { source ->
                SourceCard(source, onClick = { onSourceSelected(source) })
            }
        }

        if (showArticles) {
            if (tab == SearchTab.All) {
                item(key = "article-header") {
                    Text(
                        stringResource(R.string.search_matching_articles),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            when (articleStatus) {
                ResultStatus.Loading -> item(key = "article-loading") {
                    LoadingView(Modifier.fillMaxWidth(), title = stringResource(R.string.search_loading_articles))
                }
                is ResultStatus.Failed -> item(key = "article-error") {
                    SearchError(articleStatus.reason, onRetryArticles)
                }
                else -> Unit
            }
            items(count = articles.size, key = { "article-$it" }) { index ->
                val article = articles[index]
                ArticleCard(article, onClick = { onArticleSelected(article) })
                if (index < articles.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }

            when {
                state.isLoadingMore -> item(key = "append-loading") {
                    LoadingView(Modifier.fillMaxWidth(), title = stringResource(R.string.search_loading_more))
                }
                state.appendFailure != null -> item(key = "append-error") {
                    SearchError(state.appendFailure, onRetryArticles)
                }
                articles.isEmpty() && canLoadMore -> item(key = "continue-articles") {
                    TextButton(onClick = onLoadMore) {
                        Text(stringResource(R.string.search_load_more))
                    }
                }
            }
        }

        if (showEmpty) {
            item(key = "empty-results") {
                Text(
                    text = stringResource(R.string.search_no_results),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SearchError(reason: ApiFailure, onRetry: () -> Unit) {
    ErrorView(
        title = reason.toMessage(),
        image = UiR.drawable.ic_news_clear,
        buttonText = stringResource(UiR.string.retry_button),
        onButtonClick = onRetry,
    )
}
