package com.example.newsapp.feature.source

import androidx.lifecycle.viewModelScope
import com.example.newsapp.core.common.ApiFailure
import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.domain.model.NewsCategory
import com.example.newsapp.core.domain.model.NewsSource
import com.example.newsapp.core.domain.usecase.GetSourceList
import com.example.newsapp.feature.source.SourcesUiState.ResultStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.cancel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SourcesViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val getSources = mockk<GetSourceList>()
    private val viewModel = SourcesViewModel(getSources)
    private val alpha = NewsSource("alpha", "Alpha News", "", "", NewsCategory.BUSINESS, "en", "us")
    private val beta = alpha.copy(id = "beta", name = "Beta News", description = "Alpha coverage")

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun `loads the selected category and ignores duplicate requests in flight`() = runTest {
        coEvery { getSources.invoke("business") } returns ApiResult.Success(listOf(alpha, beta))

        viewModel.loadNewsSources("business")
        viewModel.loadNewsSources("business")
        assertEquals(ResultStatus.Loading, viewModel.uiState.value.resultStatus)
        runCurrent()

        assertEquals(ResultStatus.Loaded, viewModel.uiState.value.resultStatus)
        assertEquals(listOf(alpha, beta), viewModel.uiState.value.sources)
        viewModel.retry()
        runCurrent()
        coVerify(exactly = 1) { getSources.invoke("business") }
    }

    @Test
    fun `filters by name and refreshes paging without another API request`() = runTest {
        coEvery { getSources.invoke("business") } returns ApiResult.Success(listOf(alpha, beta))
        viewModel.loadNewsSources("business")
        runCurrent()
        val initialPage = viewModel.pagedSources.value

        viewModel.onQueryChanged("  aLpHa  ")
        runCurrent()

        assertEquals("  aLpHa  ", viewModel.uiState.value.searchQuery)
        assertEquals(listOf(alpha), viewModel.uiState.value.sources)
        assertNotSame(initialPage, viewModel.pagedSources.value)
        viewModel.onQueryChanged("missing")
        assertTrue(viewModel.uiState.value.sources.isEmpty())
        viewModel.onQueryChanged("")
        assertEquals(listOf(alpha, beta), viewModel.uiState.value.sources)
        coVerify(exactly = 1) { getSources.invoke("business") }
    }

    @Test
    fun `retries the selected category after failure and keeps the query`() = runTest {
        coEvery { getSources.invoke("business") } returnsMany listOf(
            ApiResult.Error(ApiFailure.TIMEOUT),
            ApiResult.Success(listOf(alpha, beta)),
        )
        viewModel.loadNewsSources("business")
        viewModel.onQueryChanged("beta")
        runCurrent()

        assertEquals(ResultStatus.Failed(ApiFailure.TIMEOUT), viewModel.uiState.value.resultStatus)
        viewModel.retry()
        viewModel.retry()
        runCurrent()

        assertEquals(ResultStatus.Loaded, viewModel.uiState.value.resultStatus)
        assertEquals(listOf(beta), viewModel.uiState.value.sources)
        coVerify(exactly = 2) { getSources.invoke("business") }
    }
}
