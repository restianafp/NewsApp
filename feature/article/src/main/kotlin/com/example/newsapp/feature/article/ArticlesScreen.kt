package com.example.newsapp.feature.article

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.newsapp.core.common.toMessage
import com.example.newsapp.core.ui.ErrorView
import com.example.newsapp.core.ui.LoadingView
import com.example.newsapp.core.ui.NewsTopBar
import com.example.newsapp.core.ui.R as UiR

@Composable
fun ArticlesRoute(
    sourceId: String,
    sourceName: String,
    onBackClick: () -> Unit,
    onArticleSelected: (ArticleUiModel) -> Unit,
    viewModel: ArticlesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var query by remember(sourceId) { mutableStateOf("") }

    LaunchedEffect(sourceId) {
        viewModel.loadArticles(sourceId)
    }

    ArticlesScreen(
        sourceName = sourceName,
        query = query,
        state = state,
        onQueryChanged = { query = it },
        onBackClick = onBackClick,
        onArticleSelected = onArticleSelected,
        onLoadMore = viewModel::loadMore,
        onRetry = viewModel::retry,
    )
}

@Composable
fun ArticlesScreen(
    modifier: Modifier = Modifier,
    sourceName: String,
    query: String,
    state: ArticlesUiState,
    onQueryChanged: (String) -> Unit,
    onBackClick: () -> Unit,
    onArticleSelected: (ArticleUiModel) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
) {
    val spacing = dimensionResource(UiR.dimen.news_space_medium)
    Column(modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
        NewsTopBar(title = sourceName, onNavigationClick = onBackClick)
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChanged,
            modifier = Modifier.fillMaxWidth().padding(horizontal = spacing),
            label = { Text(stringResource(R.string.articles_search)) },
            singleLine = true,
        )
        ArticlesList(
            state = state,
            onLoadMore = onLoadMore,
            onArticleSelected = onArticleSelected,
            onRetry = onRetry,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun ArticlesList(
    state: ArticlesUiState,
    onArticleSelected: (ArticleUiModel) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)
    val spacing = dimensionResource(UiR.dimen.news_space_medium)
    val articles = state.articles
    val canLoadMore = state.hasMore && !state.isLoadingMore && state.appendFailure == null
    val status = state.resultStatus

    if (articles.isEmpty() && !state.hasMore) {
        Box(modifier.fillMaxWidth().padding(spacing), contentAlignment = Alignment.Center) {
            when (status) {
                ArticlesUiState.ResultStatus.Loading ->
                    LoadingView(title = stringResource(R.string.articles_loading))
                is ArticlesUiState.ResultStatus.Failed -> ErrorView(
                    title = status.reason.toMessage(),
                    image = UiR.drawable.ic_news_clear,
                    buttonText = stringResource(R.string.articles_retry),
                    onButtonClick = onRetry,
                )
                ArticlesUiState.ResultStatus.Loaded -> Text(
                    text = stringResource(R.string.articles_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }

    LaunchedEffect(listState, articles.size, canLoadMore) {
        if (canLoadMore && articles.isNotEmpty()) {
            snapshotFlow {
                val layout = listState.layoutInfo
                layout.visibleItemsInfo.any { item ->
                    item.key == articles.lastIndex &&
                        item.offset < layout.viewportEndOffset &&
                        item.offset + item.size > layout.viewportStartOffset
                }
            }.collect { lastArticleVisible ->
                if (lastArticleVisible) currentOnLoadMore()
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        state = listState,
        contentPadding = PaddingValues(spacing),
    ) {
        items(count = articles.size, key = { it }) { index ->
            val article = articles[index]
            if (index == 0) {
                FeaturedArticleCard(article, onClick = { onArticleSelected(article) })
            } else {
                ArticleCard(article, onClick = { onArticleSelected(article) })
            }
            if (index < articles.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        when {
            state.isLoadingMore -> item {
                LoadingView(
                    modifier = Modifier.fillMaxWidth(),
                    title = stringResource(R.string.articles_loading_more),
                )
            }
            state.appendFailure != null -> item {
                ErrorView(
                    title = state.appendFailure.toMessage(),
                    image = UiR.drawable.ic_news_clear,
                    buttonText = stringResource(R.string.articles_retry),
                    onButtonClick = onRetry,
                )
            }
            articles.isEmpty() && canLoadMore -> item {
                TextButton(onClick = onLoadMore) {
                    Text(stringResource(R.string.articles_load_more))
                }
            }
        }
    }
}
