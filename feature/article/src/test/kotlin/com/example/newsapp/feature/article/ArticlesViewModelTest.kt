package com.example.newsapp.feature.article

import androidx.lifecycle.viewModelScope
import com.example.newsapp.core.common.ApiFailure
import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.domain.model.ArticlePage
import com.example.newsapp.core.domain.model.NewsArticle
import com.example.newsapp.core.domain.usecase.GetArticleList
import com.example.newsapp.feature.article.ArticlesUiState.ResultStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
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
class ArticlesViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val getArticles = mockk<GetArticleList>()
    private val viewModel = ArticlesViewModel(getArticles)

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
    fun `initial failure retries page one and reopening the same source keeps the result`() = runTest {
        coEvery { getArticles.invoke("alpha", 1) } returnsMany listOf(
            ApiResult.Error(ApiFailure.TIMEOUT),
            page("First", total = 1, rawCount = 1),
        )

        viewModel.loadArticles("alpha")
        viewModel.loadArticles("alpha")
        assertEquals(ResultStatus.Loading, viewModel.uiState.value.resultStatus)
        runCurrent()
        assertEquals(ResultStatus.Failed(ApiFailure.TIMEOUT), viewModel.uiState.value.resultStatus)

        viewModel.retry()
        runCurrent()
        viewModel.loadArticles("alpha")
        runCurrent()

        assertEquals(ResultStatus.Loaded, viewModel.uiState.value.resultStatus)
        assertEquals(listOf("First"), viewModel.uiState.value.articles.map { it.title })
        assertFalse(viewModel.uiState.value.hasMore)
        coVerify(exactly = 2) { getArticles.invoke("alpha", 1) }
    }

    @Test
    fun `append failure keeps existing articles and retry requests the same page once`() = runTest {
        coEvery { getArticles.invoke("alpha", 1) } returns page("First", total = 20)
        coEvery { getArticles.invoke("alpha", 2) } returnsMany listOf(
            ApiResult.Error(ApiFailure.CONNECTION),
            page("Second", total = 20),
        )

        viewModel.loadArticles("alpha")
        runCurrent()
        assertTrue(viewModel.uiState.value.hasMore)

        viewModel.loadMore()
        viewModel.loadMore()
        assertTrue(viewModel.uiState.value.isLoadingMore)
        assertEquals(listOf("First"), viewModel.uiState.value.articles.map { it.title })
        runCurrent()
        assertEquals(ApiFailure.CONNECTION, viewModel.uiState.value.appendFailure)
        assertFalse(viewModel.uiState.value.isLoadingMore)

        viewModel.loadMore()
        viewModel.retry()
        viewModel.retry()
        runCurrent()

        assertEquals(listOf("First", "Second"), viewModel.uiState.value.articles.map { it.title })
        assertEquals(null, viewModel.uiState.value.appendFailure)
        assertFalse(viewModel.uiState.value.hasMore)
        viewModel.loadMore()
        runCurrent()
        coVerify(exactly = 1) { getArticles.invoke("alpha", 1) }
        coVerify(exactly = 2) { getArticles.invoke("alpha", 2) }
        coVerify(exactly = 0) { getArticles.invoke("alpha", 3) }
    }

    @Test
    fun `switching sources restarts page one and ignores a late result`() = runTest {
        val oldPage = CompletableDeferred<ApiResult<ArticlePage>>()
        coEvery { getArticles.invoke("alpha", 1) } coAnswers { withContext(NonCancellable) { oldPage.await() } }
        coEvery { getArticles.invoke("beta", 1) } returns page("New", total = 1, rawCount = 1)

        viewModel.loadArticles("alpha")
        runCurrent()
        viewModel.loadArticles("beta")
        runCurrent()
        oldPage.complete(page("Old", total = 20))
        runCurrent()

        assertEquals(listOf("New"), viewModel.uiState.value.articles.map { it.title })
        coVerify(exactly = 1) { getArticles.invoke("beta", 1) }
    }

    @Test
    fun `stops at an empty API page even when total results are higher`() = runTest {
        coEvery { getArticles.invoke("alpha", 1) } returns page("First", total = 50)
        coEvery { getArticles.invoke("alpha", 2) } returns ApiResult.Success(ArticlePage(emptyList(), 50))

        viewModel.loadArticles("alpha")
        runCurrent()
        viewModel.loadMore()
        runCurrent()
        viewModel.loadMore()
        runCurrent()

        assertEquals(listOf("First"), viewModel.uiState.value.articles.map { it.title })
        assertFalse(viewModel.uiState.value.hasMore)
        coVerify(exactly = 0) { getArticles.invoke("alpha", 3) }
    }

    @Test
    fun `stops at the developer limit despite a higher total and fewer mapped articles`() = runTest {
        coEvery { getArticles.invoke("alpha", any()) } returns page("Mapped", total = 500)

        viewModel.loadArticles("alpha")
        runCurrent()
        repeat(10) {
            viewModel.loadMore()
            runCurrent()
        }

        assertFalse(viewModel.uiState.value.hasMore)
        assertEquals(10, viewModel.uiState.value.articles.size)
        coVerify(exactly = 10) { getArticles.invoke("alpha", any()) }
        coVerify(exactly = 0) { getArticles.invoke("alpha", 11) }
    }

    private fun page(title: String, total: Int, rawCount: Int = 10) = ApiResult.Success(
        ArticlePage(
            articles = listOf(NewsArticle("source", "News", "", title, "", "https://example.com", "", "", "")),
            totalResults = total,
            rawArticleCount = rawCount,
        ),
    )
}
