package com.example.newsapp.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.core.domain.GetCategorySourceCounts
import com.example.newsapp.core.domain.NewsCategory
import com.example.newsapp.core.domain.SourceCounts
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getCategorySourceCounts: GetCategorySourceCounts,
) : ViewModel() {
    private val queryInput = MutableStateFlow("")
    val query = queryInput.asStateFlow()

    private val sourceCounts = MutableStateFlow<SourceCounts?>(null)
    private val selections = Channel<CategorySelected>(Channel.BUFFERED)
    val categorySelections = selections.receiveAsFlow()

    private var loadJob: Job? = null

    val uiState: StateFlow<DashboardUiState> = combine(
        queryInput
            .map { it.trim().lowercase(Locale.ROOT) }
            .distinctUntilChanged()
            .debounce { if (it.isEmpty()) 0L else SEARCH_DEBOUNCE_MS },
        sourceCounts,
        ::createState,
    ).stateIn(viewModelScope, SharingStarted.Eagerly, createState("", null))

    init {
        loadCounts()
    }

    fun onQueryChanged(query: String) {
        queryInput.value = query
    }

    fun onCategorySelected(category: NewsCategory) {
        selections.trySend(CategorySelected(category))
    }

    fun retry() {
        if (sourceCounts.value is SourceCounts.Unavailable) loadCounts()
    }

    private fun loadCounts() {
        if (loadJob?.isActive == true) return
        sourceCounts.value = null
        loadJob = viewModelScope.launch {
            sourceCounts.value = getCategorySourceCounts()
        }
    }

    private fun createState(query: String, counts: SourceCounts?): DashboardUiState {
        val categories = NewsCategory.entries.filter { it.apiValue.contains(query) }.map { category ->
            CategoryUiModel(category, (counts as? SourceCounts.Available)?.counts?.get(category))
        }
        val countStatus = when (counts) {
            null -> DashboardUiState.CountStatus.Loading
            is SourceCounts.Available -> DashboardUiState.CountStatus.Loaded
            is SourceCounts.Unavailable -> DashboardUiState.CountStatus.Failed(counts.reason)
        }
        return DashboardUiState(categories, countStatus)
    }

    companion object {
        private const val SEARCH_DEBOUNCE_MS = 250L
    }
}
