package com.example.newsapp.feature.source

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.domain.model.NewsSource
import com.example.newsapp.core.domain.usecase.GetSourceList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SourcesViewModel @Inject constructor(
    private val useCase: GetSourceList
) : ViewModel(){
    private val _uiState = MutableStateFlow(SourcesUiState())
    val uiState: StateFlow<SourcesUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var newsSourcesListResult: ApiResult<List<NewsSource>>? = null
    private var selectedCategory = ""
    private var searchQuery = ""

    // Pagination
    private val _pagedSources =
        MutableStateFlow<PagingData<NewsSource>>(PagingData.empty())
    val pagedSources = _pagedSources.asStateFlow()

    private var pagingJob: Job? = null

    fun onQueryChanged(query: String) {
        searchQuery = query
        _uiState.value = createState(query)
        updatePagination()
    }

    fun retry() {
        if (uiState.value.resultStatus is SourcesUiState.ResultStatus.Failed) {
            loadNewsSources()
        }
    }

    fun loadNewsSources(categoryValue: String? = selectedCategory) {
        if (loadJob?.isActive == true) return

        if (selectedCategory != categoryValue) selectedCategory = categoryValue.orEmpty()
        newsSourcesListResult = null
        _uiState.value = createState(searchQuery)

        loadJob = viewModelScope.launch {
            newsSourcesListResult = useCase.invoke(categoryValue)
            _uiState.value = createState(searchQuery)
            updatePagination()
        }
    }

    private fun updatePagination() {
        pagingJob?.cancel()

        val sources = _uiState.value.sources

        pagingJob = viewModelScope.launch {
            Pager(
                config = PagingConfig(
                    pageSize = 10,
                    initialLoadSize = 10,
                    prefetchDistance = 2,
                    enablePlaceholders = false
                ),
                pagingSourceFactory = {
                    NewsSourcePaging(sources)
                }
            ).flow.cachedIn(this).collect {
                _pagedSources.value = it
            }
        }
    }

    private fun createState(query: String): SourcesUiState {
        val searchTerm = query.trim()
        val result = newsSourcesListResult

        val newsSourceList = when (result) {
            is ApiResult.Success -> result.data
            else -> emptyList()
        }

        val status = when (result) {
            null -> SourcesUiState.ResultStatus.Loading
            is ApiResult.Success -> SourcesUiState.ResultStatus.Loaded
            is ApiResult.Error -> SourcesUiState.ResultStatus.Failed(result.exception)
        }

        return SourcesUiState(
            sources = newsSourceList.filter { it.name.contains(searchTerm, ignoreCase = true) },
            resultStatus = status,
            searchQuery = query
        )
    }

}
