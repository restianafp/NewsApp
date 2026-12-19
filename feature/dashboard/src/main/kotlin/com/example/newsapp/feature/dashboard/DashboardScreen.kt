package com.example.newsapp.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.newsapp.core.common.toMessage
import com.example.newsapp.core.domain.model.NewsCategory
import com.example.newsapp.feature.dashboard.component.CategoryCard
import com.example.newsapp.core.ui.ErrorView
import com.example.newsapp.core.ui.LoadingView
import com.example.newsapp.core.ui.SearchInput
import com.example.newsapp.core.ui.R as UiR

@Composable
fun DashboardRoute(
    onCategorySelected: (NewsCategory) -> Unit = {},
    onSearchClick: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DashboardScreen(
        state = state,
        onSearchClick = onSearchClick,
        onRetry = viewModel::retry,
        onCategorySelected = onCategorySelected
    )
}

@Composable
private fun DashboardScreen(
    state: DashboardUiState,
    onSearchClick: () -> Unit,
    onRetry: () -> Unit,
    onCategorySelected: (NewsCategory) -> Unit,
) {
    val large = dimensionResource(UiR.dimen.news_space_large)
    val medium = dimensionResource(UiR.dimen.news_space_medium)
    val small = dimensionResource(UiR.dimen.news_space_small)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = large,
                    top = large,
                    end = large,
                    bottom = medium
                ),
            verticalArrangement = Arrangement.spacedBy(medium)
        ) {
            Text(
                text = stringResource(R.string.dashboard_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )

            SearchInput(
                query = "",
                onQueryChanged = {},
                placeholder = stringResource(UiR.string.search_articles_and_sources),
                onClick = onSearchClick,
            )
        }

        when (val status = state.status) {
            null, DashboardUiState.DashboardStatus.Loading -> {
                LoadingView()
            }

            DashboardUiState.DashboardStatus.Loaded -> {
                if (state.categories.isEmpty()) {
                    ErrorView(
                        title = stringResource(R.string.sources_unavailable),
                        image = R.drawable.baseline_close_24,
                        buttonText = stringResource(UiR.string.reload_button),
                        onButtonClick = onRetry
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            start = large,
                            end = large,
                            bottom = medium
                        ),
                        horizontalArrangement = Arrangement.spacedBy(small),
                        verticalArrangement = Arrangement.spacedBy(small)
                    ) {
                        items(
                            items = state.categories,
                            key = { it.category.apiValue },
                            span = {
                                GridItemSpan(
                                    if (it.category.isFeatured) maxLineSpan else 1
                                )
                            }
                        ) { item ->
                            val presentation = item.category.presentation()

                            CategoryCard(
                                title = stringResource(presentation.title),
                                artwork = presentation.artwork,
                                featured = item.category.isFeatured,
                                onClick = {
                                    onCategorySelected(item.category)
                                }
                            )
                        }
                    }
                }
            }

            is DashboardUiState.DashboardStatus.Failed -> {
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
