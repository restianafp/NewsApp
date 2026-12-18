package com.example.newsapp.core.data

import com.example.newsapp.core.domain.model.NewsCategory
import com.example.newsapp.core.domain.SourceCounts
import com.example.newsapp.core.domain.SourceCounts.Failure
import com.example.newsapp.core.network.MissingNewsApiKeyException
import com.example.newsapp.core.network.NewsApiService
import com.example.newsapp.core.network.NewsSourceDto
import com.example.newsapp.core.network.NewsSourcesResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class SourcesRepositoryImplTest {
    private val service = mockk<NewsApiService>()

    @Test
    fun `counts each identifiable source once and ignores unsupported or incomplete entries`() = runTest {
        coEvery { service.getSources() } returns Response.success(
            NewsSourcesResponse(
                "ok", null, listOf(
                    NewsSourceDto("one", "technology"),
                    NewsSourceDto("one", "technology"),
                    NewsSourceDto("two", " Technology "),
                    NewsSourceDto("three", "business"),
                    NewsSourceDto("four", "world"),
                    NewsSourceDto("five", null),
                    NewsSourceDto(null, "health"),
                    null,
                ),
            ),
        )

        val result = repository().getSourceCounts() as SourceCounts.Available
        assertEquals(2, result.counts[NewsCategory.TECHNOLOGY])
        assertEquals(1, result.counts[NewsCategory.BUSINESS])
        assertEquals(0, result.counts[NewsCategory.HEALTH])
        assertEquals(NewsCategory.entries.toSet(), result.counts.keys)
        coVerify(exactly = 1) { service.getSources() }
    }

    @Test
    fun `a successful empty array yields zero for all categories`() = runTest {
        coEvery { service.getSources() } returns Response.success(NewsSourcesResponse("ok", null, emptyList()))

        assertEquals(
            SourceCounts.Available(NewsCategory.entries.associateWith { 0 }),
            repository().getSourceCounts(),
        )
    }

    @Test
    fun `a missing sources array yields unavailable counts`() = runTest {
        coEvery { service.getSources() } returns Response.success(NewsSourcesResponse("ok", null, null))

        assertEquals(SourceCounts.Unavailable(Failure.INVALID_RESPONSE), repository().getSourceCounts())
    }

    @Test
    fun `maps authentication rate limit and server errors`() = runTest {
        val failures = mapOf(401 to Failure.AUTHENTICATION, 429 to Failure.RATE_LIMIT, 503 to Failure.SERVER)
        for ((status, failure) in failures) {
            coEvery { service.getSources() } returns Response.error(status, "".toResponseBody())
            assertEquals(SourceCounts.Unavailable(failure), repository().getSourceCounts())
        }
    }

    @Test
    fun `maps missing key timeout and connection loss`() = runTest {
        val failures = mapOf(
            MissingNewsApiKeyException() to Failure.MISSING_KEY,
            SocketTimeoutException() to Failure.TIMEOUT,
            UnknownHostException() to Failure.CONNECTION,
        )
        for ((error, failure) in failures) {
            coEvery { service.getSources() } throws error
            assertEquals(SourceCounts.Unavailable(failure), repository().getSourceCounts())
        }
    }

    @Test
    fun `cancellation propagates to the caller`() = runTest {
        coEvery { service.getSources() } throws CancellationException("Test cancellation")

        val result = runCatching { repository().getSourceCounts() }
        assertEquals(CancellationException::class, result.exceptionOrNull()?.let { it::class })
    }

    private fun kotlinx.coroutines.test.TestScope.repository() =
        SourcesRepositoryImpl(service, StandardTestDispatcher(testScheduler))
}
