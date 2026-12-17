package com.example.newsapp.core.data

import com.example.newsapp.core.common.IoDispatcher
import com.example.newsapp.core.domain.CategoryRepository
import com.example.newsapp.core.domain.NewsCategory
import com.example.newsapp.core.domain.SourceCounts
import com.example.newsapp.core.domain.SourceCounts.Failure
import com.example.newsapp.core.network.MissingNewsApiKeyException
import com.example.newsapp.core.network.NewsApiService
import com.example.newsapp.core.network.constant.NewsApiConstants
import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import java.io.EOFException
import java.io.IOException
import java.io.InterruptedIOException
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class NewsCategoryRepository @Inject constructor(
    private val service: NewsApiService,
    @param:IoDispatcher private val dispatcher: CoroutineDispatcher,
) : CategoryRepository {
    override suspend fun getSourceCounts(): SourceCounts = withContext(dispatcher) {
        try {
            val response = service.getSources()
            val body = response.body()
            if (!response.isSuccessful) {
                response.errorBody()?.close()
                return@withContext SourceCounts.Unavailable(
                    when (response.code()) {
                        NewsApiConstants.HttpCode.UNAUTHORIZED,
                        NewsApiConstants.HttpCode.FORBIDDEN -> Failure.AUTHENTICATION

                        NewsApiConstants.HttpCode.TOO_MANY_REQUESTS -> Failure.RATE_LIMIT
                        in NewsApiConstants.HttpCode.SERVER_ERROR_RANGE -> Failure.SERVER
                        else -> Failure.INVALID_RESPONSE
                    },
                )
            }
            if (body?.status != NewsApiConstants.STATUS_SUCCESS || body.sources == null) {
                return@withContext SourceCounts.Unavailable(
                    when (body?.code) {
                        NewsApiConstants.ErrorCode.API_KEY_MISSING,
                        NewsApiConstants.ErrorCode.API_KEY_INVALID,
                        NewsApiConstants.ErrorCode.API_KEY_DISABLED -> Failure.AUTHENTICATION

                        NewsApiConstants.ErrorCode.RATE_LIMITED,
                        NewsApiConstants.ErrorCode.API_KEY_EXHAUSTED -> Failure.RATE_LIMIT

                        else -> Failure.INVALID_RESPONSE
                    },
                )
            }
            val counts = body.sources.orEmpty().mapNotNull { source ->
                val id = source?.id?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                val category = NewsCategory.fromApiValue(source.category) ?: return@mapNotNull null
                id to category
            }.distinctBy { it.first }.groupingBy { it.second }.eachCount()
            SourceCounts.Available(NewsCategory.entries.associateWith { counts[it] ?: 0 })
        } catch (_: MissingNewsApiKeyException) {
            SourceCounts.Unavailable(Failure.MISSING_KEY)
        } catch (_: InterruptedIOException) {
            currentCoroutineContext().ensureActive()
            SourceCounts.Unavailable(Failure.TIMEOUT)
        } catch (_: MalformedJsonException) {
            SourceCounts.Unavailable(Failure.INVALID_RESPONSE)
        } catch (_: EOFException) {
            SourceCounts.Unavailable(Failure.INVALID_RESPONSE)
        } catch (_: JsonParseException) {
            SourceCounts.Unavailable(Failure.INVALID_RESPONSE)
        } catch (_: IOException) {
            currentCoroutineContext().ensureActive()
            SourceCounts.Unavailable(Failure.CONNECTION)
        }
    }
}
