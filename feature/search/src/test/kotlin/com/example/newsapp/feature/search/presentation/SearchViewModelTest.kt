package com.example.newsapp.feature.search.presentation

import androidx.lifecycle.viewModelScope
import com.example.newsapp.core.common.ApiFailure
import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.domain.model.ArticlePage
import com.example.newsapp.core.domain.model.NewsArticle
import com.example.newsapp.core.domain.model.NewsCategory
import com.example.newsapp.core.domain.model.NewsSource
import com.example.newsapp.core.domain.usecase.GetSourceList
import com.example.newsapp.core.domain.usecase.SearchArticlesUseCase
import com.example.newsapp.feature.search.presentation.SearchUiState.ResultStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val getSources = mockk<GetSourceList>()
    private val search = mockk<SearchArticlesUseCase>()
    private val alpha = NewsSource("alpha", "Alpha News", "", "", NewsCategory.BUSINESS, "en", "us")
    private val beta = alpha.copy(id = "beta", name = "Beta", description = "Alpha coverage")
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        coEvery { getSources.invoke(null) } returns ApiResult.Success(listOf(alpha, beta))
    }

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun `caches sources and filters by name and description while articles debounce`() = runTest {
        coEvery { search.invoke("ALPHA", 1) } returns page("Match", total = 1, rawCount = 1)
        viewModel = SearchViewModel(getSources, search)
        assertEquals(SearchTab.All, viewModel.uiState.value.selectedTab)
        assertEquals(ResultStatus.Loading, viewModel.uiState.value.sourceStatus)
        runCurrent()
        assertEquals(ResultStatus.Idle, viewModel.uiState.value.articleStatus)
        assertTrue(viewModel.uiState.value.sources.isEmpty())
        coVerify(exactly = 0) { search.invoke(any(), any()) }

        viewModel.onQueryChanged("Al")
        advanceTimeBy(200)
        viewModel.onQueryChanged(" ALPHA ")
        assertEquals(" ALPHA ", viewModel.uiState.value.query)
        assertEquals(listOf(alpha, beta), viewModel.uiState.value.sources)
        advanceTimeBy(399)
        runCurrent()
        coVerify(exactly = 0) { search.invoke(any(), any()) }

        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf("Match"), viewModel.uiState.value.articles.map { it.title })
        viewModel.onQueryChanged("ALPHA")
        viewModel.onTabSelected(SearchTab.Sources)
        viewModel.onTabSelected(SearchTab.Articles)
        advanceTimeBy(400)
        runCurrent()

        assertEquals(SearchTab.Articles, viewModel.uiState.value.selectedTab)
        assertEquals(listOf("Match"), viewModel.uiState.value.articles.map { it.title })
        coVerify(exactly = 1) { getSources.invoke(null) }
        coVerify(exactly = 1) { search.invoke("ALPHA", 1) }
        coVerify(exactly = 0) { search.invoke("Al", any()) }
    }

    @Test
    fun `cancels an in flight append and ignores its result after a new query`() = runTest {
        val latePage = CompletableDeferred<ApiResult<ArticlePage>>()
        coEvery { search.invoke("alpha", 1) } returns page("Old first page", total = 20)
        coEvery { search.invoke("alpha", 2) } coAnswers { withContext(NonCancellable) { latePage.await() } }
        coEvery { search.invoke("beta", 1) } returns page("New first page", total = 1, rawCount = 1)
        viewModel = SearchViewModel(getSources, search)

        viewModel.onQueryChanged("alpha")
        advanceTimeBy(400)
        runCurrent()
        viewModel.loadMoreArticles()
        runCurrent()
        assertTrue(viewModel.uiState.value.isLoadingMore)
        viewModel.onQueryChanged("beta")
        assertTrue(viewModel.uiState.value.articles.isEmpty())
        advanceTimeBy(400)
        runCurrent()
        latePage.complete(page("Old second page", total = 20))
        runCurrent()

        assertEquals(listOf("New first page"), viewModel.uiState.value.articles.map { it.title })
        assertFalse(viewModel.uiState.value.isLoadingMore)
        coVerify(exactly = 1) { search.invoke("beta", 1) }
    }

    @Test
    fun clearingSearchCancelsPendingWorkAndRetainsCachedSources() = runTest {
        coEvery { search.invoke("beta", 1) } returns page("New match", total = 1, rawCount = 1)
        viewModel = SearchViewModel(getSources, search)
        runCurrent()
        viewModel.onQueryChanged("alpha")
        runCurrent()
        viewModel.onQueryChanged("  ")
        advanceTimeBy(400)
        runCurrent()

        assertEquals(ResultStatus.Idle, viewModel.uiState.value.articleStatus)
        assertTrue(viewModel.uiState.value.articles.isEmpty())
        assertTrue(viewModel.uiState.value.sources.isEmpty())
        viewModel.onQueryChanged("beta")
        assertEquals(listOf(beta), viewModel.uiState.value.sources)
        coVerify(exactly = 0) { search.invoke(any(), any()) }
        coVerify(exactly = 1) { getSources.invoke(null) }
    }

    @Test
    fun `retries source and article failures independently`() = runTest {
        coEvery { getSources.invoke(null) } returnsMany listOf(
            ApiResult.Error(ApiFailure.CONNECTION),
            ApiResult.Success(listOf(alpha)),
        )
        coEvery { search.invoke("alpha", 1) } returnsMany listOf(
            ApiResult.Error(ApiFailure.TIMEOUT),
            page("Found", total = 1, rawCount = 1),
        )
        viewModel = SearchViewModel(getSources, search)
        viewModel.onQueryChanged("alpha")
        advanceTimeBy(400)
        runCurrent()

        assertEquals(ResultStatus.Failed(ApiFailure.CONNECTION), viewModel.uiState.value.sourceStatus)
        assertEquals(ResultStatus.Failed(ApiFailure.TIMEOUT), viewModel.uiState.value.articleStatus)
        viewModel.retrySources()
        runCurrent()
        assertEquals(listOf(alpha), viewModel.uiState.value.sources)
        assertEquals(ResultStatus.Failed(ApiFailure.TIMEOUT), viewModel.uiState.value.articleStatus)
        coVerify(exactly = 1) { search.invoke("alpha", 1) }

        viewModel.retryArticles()
        runCurrent()
        assertEquals(ResultStatus.Loaded, viewModel.uiState.value.articleStatus)
        assertEquals(listOf("Found"), viewModel.uiState.value.articles.map { it.title })
        coVerify(exactly = 2) { getSources.invoke(null) }
        coVerify(exactly = 2) { search.invoke("alpha", 1) }
    }

    @Test
    fun `pagination is shared by article tabs and retries a failed append without losing results`() = runTest {
        coEvery { search.invoke("alpha", 1) } returns page("First", total = 25)
        coEvery { search.invoke("alpha", 2) } returnsMany listOf(
            ApiResult.Error(ApiFailure.SERVER),
            ApiResult.Success(ArticlePage(emptyList(), totalResults = 25, rawArticleCount = 10)),
        )
        coEvery { search.invoke("alpha", 3) } returns ApiResult.Success(ArticlePage(emptyList(), totalResults = 25))
        viewModel = SearchViewModel(getSources, search)
        viewModel.onQueryChanged("alpha")
        advanceTimeBy(400)
        runCurrent()

        viewModel.onTabSelected(SearchTab.Sources)
        viewModel.loadMoreArticles()
        runCurrent()
        coVerify(exactly = 0) { search.invoke("alpha", 2) }

        viewModel.onTabSelected(SearchTab.Articles)
        viewModel.loadMoreArticles()
        viewModel.loadMoreArticles()
        runCurrent()
        assertEquals(ApiFailure.SERVER, viewModel.uiState.value.appendFailure)
        assertEquals(listOf("First"), viewModel.uiState.value.articles.map { it.title })

        viewModel.onTabSelected(SearchTab.All)
        viewModel.retryArticles()
        runCurrent()
        assertTrue(viewModel.uiState.value.hasMoreArticles)

        viewModel.loadMoreArticles()
        runCurrent()
        assertFalse(viewModel.uiState.value.hasMoreArticles)
        assertEquals(listOf("First"), viewModel.uiState.value.articles.map { it.title })
        coVerify(exactly = 2) { search.invoke("alpha", 2) }
        coVerify(exactly = 1) { search.invoke("alpha", 3) }
    }

    private fun page(title: String, total: Int, rawCount: Int = 10) = ApiResult.Success(
        ArticlePage(
            articles = listOf(NewsArticle("source", "News", "", title, "", "https://example.com", "", "", "")),
            totalResults = total,
            rawArticleCount = rawCount,
        ),
    )
}
