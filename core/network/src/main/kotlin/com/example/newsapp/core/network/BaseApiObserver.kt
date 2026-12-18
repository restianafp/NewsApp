package com.example.newsapp.core.network

import com.example.newsapp.core.common.ApiFailure
import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.network.constant.NewsApiConstants
import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import retrofit2.Response
import java.io.EOFException
import java.io.IOException
import java.io.InterruptedIOException

object BaseApiObserver {
    suspend fun <T : Any> execute(
        apiCall: suspend () -> Response<T>
    ): ApiResult<T> {
        return try {
            val response = apiCall()
            val body = response.body()

            when {
                !response.isSuccessful -> {
                    response.errorBody()?.close()
                    ApiResult.Error(handleHttpError(response.code()))
                }

                body == null -> {
                    ApiResult.Error(ApiFailure.INVALID_RESPONSE)
                }

                else -> ApiResult.Success(body)
            }

        } catch (_: MissingNewsApiKeyException) {
            ApiResult.Error(ApiFailure.MISSING_KEY)

        } catch (_: InterruptedIOException) {
            currentCoroutineContext().ensureActive()
            ApiResult.Error(ApiFailure.TIMEOUT)

        } catch (_: MalformedJsonException) {
            ApiResult.Error(ApiFailure.INVALID_RESPONSE)

        } catch (_: EOFException) {
            ApiResult.Error(ApiFailure.INVALID_RESPONSE)

        } catch (_: JsonParseException) {
            ApiResult.Error(ApiFailure.INVALID_RESPONSE)

        } catch (_: IOException) {
            currentCoroutineContext().ensureActive()
            ApiResult.Error(ApiFailure.CONNECTION)
        }
    }

    private fun handleHttpError(code: Int): ApiFailure {
        return when (code) {
            NewsApiConstants.HttpCode.UNAUTHORIZED,
            NewsApiConstants.HttpCode.FORBIDDEN ->
                ApiFailure.AUTHENTICATION

            NewsApiConstants.HttpCode.TOO_MANY_REQUESTS ->
                ApiFailure.RATE_LIMIT

            in NewsApiConstants.HttpCode.SERVER_ERROR_RANGE ->
                ApiFailure.SERVER

            else -> ApiFailure.INVALID_RESPONSE
        }
    }
}