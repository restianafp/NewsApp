package com.example.newsapp.feature.source

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.newsapp.core.common.toMessage
import com.example.newsapp.core.domain.model.NewsSource
import com.example.newsapp.core.ui.ErrorView
import com.example.newsapp.core.ui.LoadingView
import com.example.newsapp.core.ui.NewsTopBar
import com.example.newsapp.core.ui.R as UiR
import com.example.newsapp.core.ui.SearchInput
import com.example.newsapp.feature.source.presentation.SourceCard

@Composable
fun SourcesRoute(
    category: String,
    onBackClick: () -> Unit = {},
    onSourceSelected: (SourceSelected) -> Unit = {},
    viewModel: SourcesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pagedSources = viewModel.pagedSources.collectAsLazyPagingItems()

    LaunchedEffect(category) {
        viewModel.loadNewsSources(category)
    }

    SourcesScreen(
        category = category,
        query = state.searchQuery.orEmpty(),
        state = state,
        pagedSources = pagedSources,
        onQueryChanged = viewModel::onQueryChanged,
        onBackClick = onBackClick,
        onRetry = viewModel::retry,
        onSourceSelected = onSourceSelected
    )
}

@Composable
private fun SourcesScreen(
    category: String,
    query: String = "",
    state: SourcesUiState,
    pagedSources: LazyPagingItems<NewsSource>,
    onQueryChanged: (String) -> Unit = {},
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onSourceSelected: (SourceSelected) -> Unit,
) {
    val large = dimensionResource(UiR.dimen.news_space_large)
    val medium = dimensionResource(UiR.dimen.news_space_medium)
    Column(
        Modifier.fillMaxSize()
            .background(colorResource(UiR.color.news_background))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = large, top = large, end = large, bottom = medium),
    ) {
        NewsTopBar(
            title = category.replaceFirstChar { it.titlecase() },
            onNavigationClick = onBackClick,
        )
        SearchInput(query, onQueryChanged, stringResource(R.string.txt_search_news_source))
        when (val status = state.resultStatus) {
            null, SourcesUiState.ResultStatus.Loading -> {
                LoadingView()
            }
            SourcesUiState.ResultStatus.Loaded -> {
                SourceList(
                    pagedSources = pagedSources,
                    isLoadingMore = false,
                    totalSources = state.sources.size,
                    onSourceClick = onSourceSelected
                )
            }
            is SourcesUiState.ResultStatus.Failed -> {
                ErrorView(
                    title = status.reason.toMessage(),
                    image = R.drawable.baseline_close_24,
                    buttonText = stringResource(UiR.string.reload_button),
                    onButtonClick = onRetry
                )
            }
        }
    }
}

@Composable
private fun SourceList(
    pagedSources: LazyPagingItems<NewsSource>,
    isLoadingMore: Boolean,
    totalSources: Int,
    onSourceClick: (SourceSelected) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(dimensionResource(UiR.dimen.news_space_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(UiR.dimen.news_space_medium))
    ) {
        items(
            count = pagedSources.itemCount,
            key = pagedSources.itemKey { it.id }
        ) { index ->
            pagedSources[index]?.let { source ->
                SourceCard(source = source, onSourceClick)
            }
        }

        if (isLoadingMore) {
            item {
                LoadingView(
                    modifier = Modifier.fillMaxWidth(),
                    title = stringResource(R.string.sources_loading_more),
                    subtitle = stringResource(R.string.sources_showing_count, pagedSources.itemCount, totalSources)
                )
            }
        }
    }
}
