package com.example.newsapp.feature.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.domain.model.ArticlePage
import com.example.newsapp.core.domain.model.NewsSource
import com.example.newsapp.core.domain.repository.ArticlesRepository
import com.example.newsapp.core.domain.usecase.GetSourceList
import com.example.newsapp.core.domain.usecase.SearchArticlesUseCase
import com.example.newsapp.feature.article.component.ArticleUiModel
import com.example.newsapp.feature.search.presentation.SearchUiState.ResultStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val getSourceList: GetSourceList,
    private val searchArticles: SearchArticlesUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState = _uiState.asStateFlow()

    private var allSources = emptyList<NewsSource>()
    private var sourceJob: Job? = null
    private var articleJob: Job? = null
    private var nextPage = 1

    init {
        loadSources()
    }

    fun onQueryChanged(query: String) {
        val state = uiState.value
        val keyword = query.trim()
        if (keyword == state.query.trim()) {
            _uiState.value = state.copy(query = query)
            return
        }

        articleJob?.cancel()
        articleJob = null
        nextPage = 1
        _uiState.value = state.copy(
            query = query,
            sources = matchingSources(keyword),
            articles = emptyList(),
            articleStatus = if (keyword.isEmpty()) ResultStatus.Idle else ResultStatus.Loading,
            hasMoreArticles = false,
            isLoadingMore = false,
            appendFailure = null,
        )
        if (keyword.isNotEmpty()) loadArticles(debounce = true)
    }

    fun onTabSelected(tab: SearchTab) {
        _uiState.value = uiState.value.copy(selectedTab = tab)
    }

    fun retrySources() {
        if (uiState.value.sourceStatus is ResultStatus.Failed) loadSources()
    }

    fun retryArticles() {
        val state = uiState.value
        if (state.articleStatus is ResultStatus.Failed || state.appendFailure != null) {
            loadArticles()
        }
    }

    fun loadMoreArticles() {
        val state = uiState.value
        if (state.selectedTab != SearchTab.Sources && state.hasMoreArticles && state.appendFailure == null) {
            loadArticles()
        }
    }

    private fun loadSources() {
        if (sourceJob?.isActive == true) return

        _uiState.value = uiState.value.copy(sourceStatus = ResultStatus.Loading)
        sourceJob = viewModelScope.launch {
            val result = getSourceList.invoke(categoryValue = null)
            val state = uiState.value
            _uiState.value = when (result) {
                is ApiResult.Success -> {
                    allSources = result.data
                    state.copy(
                        sources = matchingSources(state.query.trim()),
                        sourceStatus = ResultStatus.Loaded,
                    )
                }
                is ApiResult.Error -> state.copy(sourceStatus = ResultStatus.Failed(result.exception))
            }
        }
    }

    private fun matchingSources(keyword: String): List<NewsSource> {
        if (keyword.isEmpty()) return emptyList()
        return allSources.filter {
            it.name.contains(keyword, ignoreCase = true) ||
                it.description.contains(keyword, ignoreCase = true)
        }
    }

    private fun loadArticles(debounce: Boolean = false) {
        val state = uiState.value
        val keyword = state.query.trim()
        if (keyword.isEmpty() || articleJob?.isActive == true) return

        val page = nextPage
        _uiState.value = if (page == 1) {
            state.copy(articleStatus = ResultStatus.Loading)
        } else {
            state.copy(isLoadingMore = true, appendFailure = null)
        }
        articleJob = viewModelScope.launch {
            if (debounce) delay(400)
            val result = searchArticles.invoke(keyword, page)
            ensureActive()
            _uiState.value = createState(result, page)
        }
    }

    private fun createState(result: ApiResult<ArticlePage>, page: Int): SearchUiState {
        val state = uiState.value
        return when (result) {
            is ApiResult.Success -> {
                val data = result.data
                nextPage = page + 1
                val articles = data.articles.map {
                    ArticleUiModel(it.title, it.sourceName, it.author, it.publishedAt, it.url, it.imageUrl)
                }
                val pageEnd = page * ArticlesRepository.PAGE_SIZE
                val resultsReached = pageEnd - ArticlesRepository.PAGE_SIZE + data.rawArticleCount
                state.copy(
                    articles = state.articles + articles,
                    articleStatus = ResultStatus.Loaded,
                    hasMoreArticles = data.rawArticleCount > 0 &&
                        resultsReached < data.totalResults && pageEnd < DEVELOPER_RESULT_LIMIT,
                    isLoadingMore = false,
                )
            }
            is ApiResult.Error -> if (page == 1) {
                state.copy(articleStatus = ResultStatus.Failed(result.exception))
            } else {
                state.copy(isLoadingMore = false, appendFailure = result.exception)
            }
        }
    }

    private companion object {
        const val DEVELOPER_RESULT_LIMIT = 100
    }
}
