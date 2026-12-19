package com.example.newsapp.core.data

import com.example.newsapp.core.common.ApiFailure
import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.domain.model.NewsCategory
import com.example.newsapp.core.domain.model.NewsSource
import com.example.newsapp.core.network.MissingNewsApiKeyException
import com.example.newsapp.core.network.NewsApiService
import com.example.newsapp.core.network.dto.NewsSourceDto
import com.example.newsapp.core.network.dto.NewsSourcesResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response

class SourcesRepositoryImplTest {
    private val service = mockk<NewsApiService>()
    private val repository = SourcesRepositoryImpl(service)

    @Test
    fun `returns distinct categories from valid source records`() = runTest {
        coEvery { service.getSources() } returns response(
            source("one", "technology"),
            source("two", " Technology "),
            source("three", "business"),
            source("four", "world"),
            source("five", null),
            source(null, "health"),
            null,
        )

        assertEquals(
            ApiResult.Success(listOf(NewsCategory.TECHNOLOGY, NewsCategory.BUSINESS)),
            repository.getCategories(),
        )
        coVerify(exactly = 1) { service.getSources() }
    }

    @Test
    fun `an empty or missing source array yields an empty result`() = runTest {
        for (sources in listOf<List<NewsSourceDto?>?>(emptyList(), null)) {
            coEvery { service.getSources() } returns Response.success(NewsSourcesResponse("ok", null, sources))

            assertEquals(ApiResult.Success(emptyList<NewsCategory>()), repository.getCategories())
        }
    }

    @Test
    fun `passes the selected category and maps the returned sources`() = runTest {
        coEvery { service.getSources("business") } returns response(source("one", "business"), null)

        val expected = NewsSource("one", "Source one", "Description", "https://example.com", NewsCategory.BUSINESS, "en", "us")
        assertEquals(ApiResult.Success(listOf(expected)), repository.getSourcesByCategory("business"))
        coVerify(exactly = 1) { service.getSources("business") }
    }

    @Test
    fun `omits the category when requesting all sources`() = runTest {
        coEvery { service.getSources(null) } returns response()

        assertEquals(ApiResult.Success(emptyList<NewsSource>()), repository.getSourcesByCategory("  "))
        coVerify(exactly = 1) { service.getSources(null) }
    }

    @Test
    fun `maps authentication rate limit and server errors`() = runTest {
        val failures = mapOf(401 to ApiFailure.AUTHENTICATION, 429 to ApiFailure.RATE_LIMIT, 503 to ApiFailure.SERVER)
        for ((status, failure) in failures) {
            coEvery { service.getSources() } returns Response.error(status, "".toResponseBody())
            assertEquals(ApiResult.Error(failure), repository.getCategories())
        }
    }

    @Test
    fun `maps missing key timeout and connection loss`() = runTest {
        val failures = mapOf(
            MissingNewsApiKeyException() to ApiFailure.MISSING_KEY,
            SocketTimeoutException() to ApiFailure.TIMEOUT,
            UnknownHostException() to ApiFailure.CONNECTION,
        )
        for ((error, failure) in failures) {
            coEvery { service.getSources() } throws error
            assertEquals(ApiResult.Error(failure), repository.getCategories())
        }
    }

    @Test
    fun `cancellation propagates to the caller`() = runTest {
        coEvery { service.getSources() } throws CancellationException("Test cancellation")

        val result = runCatching { repository.getCategories() }
        assertEquals(CancellationException::class, result.exceptionOrNull()?.let { it::class })
    }

    private fun response(vararg sources: NewsSourceDto?) =
        Response.success(NewsSourcesResponse("ok", null, sources.toList()))

    private fun source(id: String?, category: String?) = NewsSourceDto(
        id = id,
        name = "Source $id",
        description = "Description",
        url = "https://example.com",
        category = category,
        language = "en",
        country = "us",
    )
}
