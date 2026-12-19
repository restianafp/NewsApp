package com.example.newsapp.feature.dashboard

import androidx.lifecycle.viewModelScope
import com.example.newsapp.core.common.ApiFailure
import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.domain.model.NewsCategory
import com.example.newsapp.core.domain.usecase.GetCategorySource
import com.example.newsapp.feature.dashboard.DashboardUiState.DashboardStatus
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val getCategories = mockk<GetCategorySource>()
    private val categories = listOf(NewsCategory.BUSINESS, NewsCategory.TECHNOLOGY)
    private lateinit var viewModel: DashboardViewModel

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
    fun `loads categories from the use case on creation`() = runTest {
        coEvery { getCategories() } returns ApiResult.Success(categories)
        viewModel = DashboardViewModel(getCategories)

        assertEquals(DashboardStatus.Loading, viewModel.uiState.value.status)
        assertTrue(viewModel.uiState.value.categories.isEmpty())
        runCurrent()

        assertEquals(DashboardStatus.Loaded, viewModel.uiState.value.status)
        assertEquals(categories, viewModel.uiState.value.categories.map { it.category })
        viewModel.retry()
        runCurrent()
        coVerify(exactly = 1) { getCategories() }
    }

    @Test
    fun `retries a failed category request once and publishes an empty success`() = runTest {
        coEvery { getCategories() } returnsMany listOf(
            ApiResult.Error(ApiFailure.CONNECTION),
            ApiResult.Success(emptyList()),
        )
        viewModel = DashboardViewModel(getCategories)
        runCurrent()
        assertEquals(DashboardStatus.Failed(ApiFailure.CONNECTION), viewModel.uiState.value.status)

        viewModel.retry()
        viewModel.retry()
        assertEquals(DashboardStatus.Loading, viewModel.uiState.value.status)
        runCurrent()

        assertEquals(DashboardStatus.Loaded, viewModel.uiState.value.status)
        assertTrue(viewModel.uiState.value.categories.isEmpty())
        coVerify(exactly = 2) { getCategories() }
    }

    @Test
    fun reloadsAnEmptyDashboard() = runTest {
        coEvery { getCategories() } returnsMany listOf(
            ApiResult.Success(emptyList()),
            ApiResult.Success(categories),
        )
        viewModel = DashboardViewModel(getCategories)
        runCurrent()
        assertEquals(DashboardStatus.Loaded, viewModel.uiState.value.status)
        assertTrue(viewModel.uiState.value.categories.isEmpty())

        viewModel.retry()
        assertEquals(DashboardStatus.Loading, viewModel.uiState.value.status)
        runCurrent()

        assertEquals(categories, viewModel.uiState.value.categories.map { it.category })
        coVerify(exactly = 2) { getCategories() }
    }

    @Test
    fun `filters loaded categories locally and restores them when cleared`() = runTest {
        coEvery { getCategories() } returns ApiResult.Success(categories)
        viewModel = DashboardViewModel(getCategories)
        viewModel.onQueryChanged("  TeCh  ")
        runCurrent()

        assertEquals(listOf(NewsCategory.TECHNOLOGY), viewModel.uiState.value.categories.map { it.category })
        viewModel.onQueryChanged("unmatched")
        assertTrue(viewModel.uiState.value.categories.isEmpty())
        viewModel.onQueryChanged("")
        assertEquals(categories, viewModel.uiState.value.categories.map { it.category })
        coVerify(exactly = 1) { getCategories() }
    }
}
