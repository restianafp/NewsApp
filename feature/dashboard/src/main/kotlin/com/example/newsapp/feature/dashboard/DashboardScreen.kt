package com.example.newsapp.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.newsapp.core.domain.NewsCategory
import com.example.newsapp.core.domain.SourceCounts
import com.example.newsapp.core.ui.CategoryCard
import com.example.newsapp.core.ui.SearchInput
import com.example.newsapp.core.ui.R as UiR

@Composable
fun DashboardRoute(
    onCategorySelected: (CategorySelected) -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnSelected by rememberUpdatedState(onCategorySelected)

    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.categorySelections.collect { currentOnSelected(it) }
        }
    }

    DashboardScreen(
        state = state,
        query = query,
        onQueryChanged = viewModel::onQueryChanged,
        onRetry = viewModel::retry,
        onCategorySelected = viewModel::onCategorySelected,
    )
}

@Composable
private fun DashboardScreen(
    state: DashboardUiState,
    query: String,
    onQueryChanged: (String) -> Unit,
    onRetry: () -> Unit,
    onCategorySelected: (NewsCategory) -> Unit,
) {
    val large = dimensionResource(UiR.dimen.news_space_large)
    val medium = dimensionResource(UiR.dimen.news_space_medium)
    val small = dimensionResource(UiR.dimen.news_space_small)
    Column(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(start = large, top = large, end = large, bottom = medium),
            verticalArrangement = Arrangement.spacedBy(medium),
        ) {
            Text(
                text = stringResource(R.string.dashboard_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )
            SearchInput(query, onQueryChanged, stringResource(R.string.dashboard_search))
            CountStatus(state.countStatus, onRetry)
        }

        if (state.categories.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(large), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.dashboard_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = large, end = large, bottom = medium),
                horizontalArrangement = Arrangement.spacedBy(small),
                verticalArrangement = Arrangement.spacedBy(small),
            ) {
                items(
                    items = state.categories,
                    key = { it.category.apiValue },
                    span = { GridItemSpan(if (it.category.isFeatured) maxLineSpan else 1) },
                ) { item ->
                    val presentation = item.category.presentation()
                    CategoryCard(
                        title = stringResource(presentation.title),
                        artwork = presentation.artwork,
                        sourceCount = item.sourceCount,
                        featured = item.category.isFeatured,
                        onClick = { onCategorySelected(item.category) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CountStatus(status: DashboardUiState.CountStatus, onRetry: () -> Unit) {
    if (status == DashboardUiState.CountStatus.Loaded) return

    Row(
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(UiR.dimen.news_space_small)),
    ) {
        val message = when (status) {
            DashboardUiState.CountStatus.Loading -> {
                CircularProgressIndicator(Modifier.size(dimensionResource(UiR.dimen.news_count_indicator)))
                R.string.sources_loading
            }
            is DashboardUiState.CountStatus.Failed -> when (status.reason) {
                SourceCounts.Failure.MISSING_KEY -> R.string.sources_key_missing
                SourceCounts.Failure.AUTHENTICATION -> R.string.sources_authentication
                SourceCounts.Failure.RATE_LIMIT -> R.string.sources_rate_limit
                SourceCounts.Failure.SERVER -> R.string.sources_server_error
                SourceCounts.Failure.TIMEOUT -> R.string.sources_timeout
                SourceCounts.Failure.CONNECTION -> R.string.sources_offline
                SourceCounts.Failure.INVALID_RESPONSE -> R.string.sources_unavailable
            }
            DashboardUiState.CountStatus.Loaded -> return
        }
        Text(
            text = stringResource(message),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (status is DashboardUiState.CountStatus.Failed) {
            TextButton(onClick = onRetry) { Text(stringResource(R.string.sources_retry)) }
        }
    }
}
