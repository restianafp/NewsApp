package com.example.newsapp.feature.dashboard

import androidx.lifecycle.viewModelScope
import app.cash.turbine.test
import com.example.newsapp.core.domain.GetCategorySourceCounts
import com.example.newsapp.core.domain.model.NewsCategory
import com.example.newsapp.core.domain.SourceCounts
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val getCounts = mockk<GetCategorySourceCounts>()
    private val available = SourceCounts.Available(
        NewsCategory.entries.associateWith { if (it == NewsCategory.TECHNOLOGY) 4 else 0 },
    )
    private lateinit var viewModel: DashboardViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        coEvery { getCounts() } returns available
    }

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun `starts with seven local categories and one featured card while counts load`() = runTest {
        viewModel = DashboardViewModel(getCounts)
        val initial = viewModel.uiState.value

        assertEquals(DashboardUiState.CountStatus.Loading, initial.countStatus)
        assertEquals(NewsCategory.entries, initial.categories.map { it.category })
        assertEquals(
            listOf(NewsCategory.TECHNOLOGY),
            initial.categories.filter { it.category.isFeatured }.map { it.category },
        )
        assertTrue(initial.categories.all { it.sourceCount == null })
    }

    @Test
    fun `shows retrieved counts including valid zero`() = runTest {
        viewModel = DashboardViewModel(getCounts)
        runCurrent()

        val state = viewModel.uiState.value
        assertEquals(DashboardUiState.CountStatus.Loaded, state.countStatus)
        assertEquals(4, state.categories.first().sourceCount)
        assertEquals(0, state.categories.last().sourceCount)
    }

    @Test
    fun `keeps local categories and retries after failure`() = runTest {
        val failure = SourceCounts.Failure.CONNECTION
        coEvery { getCounts() } returnsMany listOf(SourceCounts.Unavailable(failure), available)
        viewModel = DashboardViewModel(getCounts)
        runCurrent()

        assertEquals(DashboardUiState.CountStatus.Failed(failure), viewModel.uiState.value.countStatus)
        assertEquals(7, viewModel.uiState.value.categories.size)
        assertNull(viewModel.uiState.value.categories.first().sourceCount)

        viewModel.retry()
        runCurrent()

        assertEquals(DashboardUiState.CountStatus.Loaded, viewModel.uiState.value.countStatus)
        coVerify(exactly = 2) { getCounts() }
    }

    @Test
    fun `debounces search ignores case and whitespace and filters featured card`() = runTest {
        viewModel = DashboardViewModel(getCounts)
        runCurrent()

        viewModel.onQueryChanged("  sCi  ")
        runCurrent()
        advanceTimeBy(249)
        assertEquals(7, viewModel.uiState.value.categories.size)
        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf(NewsCategory.SCIENCE), viewModel.uiState.value.categories.map { it.category })

        viewModel.onQueryChanged("tech")
        runCurrent()
        advanceTimeBy(250)
        runCurrent()
        assertEquals(listOf(NewsCategory.TECHNOLOGY), viewModel.uiState.value.categories.map { it.category })
        coVerify(exactly = 1) { getCounts() }
    }

    @Test
    fun `shows empty search results and restores all categories on clear`() = runTest {
        viewModel = DashboardViewModel(getCounts)
        viewModel.onQueryChanged("world")
        runCurrent()
        advanceTimeBy(250)
        runCurrent()
        assertTrue(viewModel.uiState.value.categories.isEmpty())

        viewModel.onQueryChanged("")
        runCurrent()
        assertEquals(7, viewModel.uiState.value.categories.size)
        coVerify(exactly = 1) { getCounts() }
    }

    @Test
    fun `emits one category selection event`() = runTest {
        viewModel = DashboardViewModel(getCounts)

        viewModel.categorySelections.test {
            viewModel.onCategorySelected(NewsCategory.BUSINESS)
            assertEquals(CategorySelected(NewsCategory.BUSINESS), awaitItem())
            expectNoEvents()
        }
    }
}
