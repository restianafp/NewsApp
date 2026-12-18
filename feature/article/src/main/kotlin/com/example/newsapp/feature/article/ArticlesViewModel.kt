package com.example.newsapp.feature.article

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.domain.model.ArticlePage
import com.example.newsapp.core.domain.repository.ArticlesRepository
import com.example.newsapp.core.domain.usecase.GetArticleList
import com.example.newsapp.feature.article.component.ArticleUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ArticlesViewModel @Inject constructor(
    private val useCase: GetArticleList,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ArticlesUiState())
    val uiState = _uiState.asStateFlow()

    private var sourceId: String? = null
    private var nextPage = 1
    private var loadJob: Job? = null

    fun loadArticles(sourceId: String) {
        if (this.sourceId == sourceId) return

        loadJob?.cancel()
        loadJob = null
        this.sourceId = sourceId
        nextPage = 1
        _uiState.value = ArticlesUiState()
        loadPage()
    }

    fun loadMore() {
        val state = uiState.value
        if (state.hasMore && state.appendFailure == null) loadPage()
    }

    fun retry() {
        val state = uiState.value
        if (state.resultStatus is ArticlesUiState.ResultStatus.Failed || state.appendFailure != null) {
            loadPage()
        }
    }

    private fun loadPage() {
        val selectedSource = sourceId ?: return
        if (loadJob?.isActive == true) return

        val page = nextPage
        _uiState.value = if (page == 1) {
            ArticlesUiState()
        } else {
            uiState.value.copy(isLoadingMore = true, appendFailure = null)
        }

        loadJob = viewModelScope.launch {
            val result = useCase.invoke(selectedSource, page)
            ensureActive()
            _uiState.value = createState(result, page)
        }
    }

    private fun createState(result: ApiResult<ArticlePage>, page: Int): ArticlesUiState {
        val state = uiState.value
        return when (result) {
            is ApiResult.Success -> {
                val data = result.data
                nextPage = page + 1
                val articles = data.articles.map {
                    ArticleUiModel(
                        it.title,
                        it.sourceName,
                        it.author,
                        it.publishedAt,
                        it.url,
                        it.imageUrl
                    )
                }
                val resultsReached = (page - 1) * ArticlesRepository.PAGE_SIZE + data.rawArticleCount
                state.copy(
                    articles = state.articles + articles,
                    resultStatus = ArticlesUiState.ResultStatus.Loaded,
                    hasMore = data.rawArticleCount > 0 &&
                        resultsReached < data.totalResults &&
                        page * ArticlesRepository.PAGE_SIZE < DEVELOPER_RESULT_LIMIT,
                    isLoadingMore = false,
                )
            }
            is ApiResult.Error -> if (page == 1) {
                ArticlesUiState(resultStatus = ArticlesUiState.ResultStatus.Failed(result.exception))
            } else {
                state.copy(isLoadingMore = false, appendFailure = result.exception)
            }
        }
    }

    private companion object {
        const val DEVELOPER_RESULT_LIMIT = 100
    }
}
