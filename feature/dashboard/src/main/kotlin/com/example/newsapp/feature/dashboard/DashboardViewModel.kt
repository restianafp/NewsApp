package com.example.newsapp.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.domain.model.NewsCategory
import com.example.newsapp.core.domain.usecase.GetCategorySource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getCategorySource: GetCategorySource
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var categoryResult: ApiResult<List<NewsCategory>>? = null
    private var searchQuery = ""

    init {
        loadCategories()
    }

    fun onQueryChanged(query: String) {
        searchQuery = query
        _uiState.value = createState(query)
    }

    fun retry() {
        val state = uiState.value
        if (state.status is DashboardUiState.DashboardStatus.Failed ||
            (state.status == DashboardUiState.DashboardStatus.Loaded && state.categories.isEmpty())
        ) {
            loadCategories()
        }
    }

    private fun loadCategories() {
        if (loadJob?.isActive == true) return

        categoryResult = null
        _uiState.value = createState(searchQuery)

        loadJob = viewModelScope.launch {
            categoryResult = getCategorySource()
            _uiState.value = createState(searchQuery)
        }
    }

    private fun createState(query: String): DashboardUiState {
        val result = categoryResult

        val categories = when (result) {
            is ApiResult.Success -> result.data
            else -> emptyList()
        }.filter {
            it.apiValue.contains(query.trim(), ignoreCase = true)
        }.map {
            CategoryUiModel(it)
        }

        val status = when (result) {
            null -> DashboardUiState.DashboardStatus.Loading
            is ApiResult.Success -> DashboardUiState.DashboardStatus.Loaded
            is ApiResult.Error -> DashboardUiState.DashboardStatus.Failed(result.exception)
        }

        return DashboardUiState(
            categories = categories,
            status = status,
            searchQuery = query
        )
    }
}
