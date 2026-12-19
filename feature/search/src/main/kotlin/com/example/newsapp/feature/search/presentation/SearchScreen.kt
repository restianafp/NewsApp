package com.example.newsapp.feature.search.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.newsapp.core.domain.model.NewsSource
import com.example.newsapp.core.ui.NewsTopBar
import com.example.newsapp.core.ui.SearchInput
import com.example.newsapp.feature.article.component.ArticleUiModel
import com.example.newsapp.feature.search.R
import com.example.newsapp.feature.search.presentation.component.SearchResults
import com.example.newsapp.feature.search.presentation.component.SearchTabs
import com.example.newsapp.core.ui.R as UiR

@Composable
fun SearchScreen(
    state: SearchUiState,
    onBackClick: () -> Unit,
    onQueryChanged: (String) -> Unit,
    onTabSelected: (SearchTab) -> Unit,
    onSourceSelected: (NewsSource) -> Unit,
    onArticleSelected: (ArticleUiModel) -> Unit,
    onLoadMore: () -> Unit,
    onRetrySources: () -> Unit,
    onRetryArticles: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    var focusedOnEntry by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!focusedOnEntry) {
            focusRequester.requestFocus()
            focusedOnEntry = true
        }
    }

    Column(
        modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
    ) {
        NewsTopBar(title = stringResource(R.string.search_title), onNavigationClick = onBackClick)
        SearchInput(
            query = state.query,
            onQueryChanged = onQueryChanged,
            placeholder = stringResource(UiR.string.search_articles_and_sources),
            modifier = Modifier
                .padding(horizontal = dimensionResource(UiR.dimen.news_space_large))
                .focusRequester(focusRequester),
        )
        SearchTabs(selectedTab = state.selectedTab, onTabSelected = onTabSelected)

        key(state.query.trim()) {
            val allListState = rememberLazyListState()
            val articlesListState = rememberLazyListState()
            val sourcesListState = rememberLazyListState()
            val listState = when (state.selectedTab) {
                SearchTab.All -> allListState
                SearchTab.Articles -> articlesListState
                SearchTab.Sources -> sourcesListState
            }
            SearchResults(
                state = state,
                listState = listState,
                onSeeAllSources = { onTabSelected(SearchTab.Sources) },
                onSourceSelected = onSourceSelected,
                onArticleSelected = onArticleSelected,
                onLoadMore = onLoadMore,
                onRetrySources = onRetrySources,
                onRetryArticles = onRetryArticles,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
