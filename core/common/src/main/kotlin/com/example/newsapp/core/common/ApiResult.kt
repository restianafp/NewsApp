package com.example.newsapp.core.common


sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val exception: ApiFailure) : ApiResult<Nothing>()
}

enum class ApiFailure {
    MISSING_KEY,
    AUTHENTICATION,
    RATE_LIMIT,
    SERVER,
    TIMEOUT,
    CONNECTION,
    INVALID_RESPONSE
}

fun ApiFailure.toMessage(): String {
    return when (this) {
        ApiFailure.MISSING_KEY ->
            "NewsAPI key is missing."
        ApiFailure.AUTHENTICATION ->
            "Unable to authenticate the request."
        ApiFailure.SERVER ->
            "Server is temporarily unavailable."
        ApiFailure.RATE_LIMIT ->
            "Too many requests. Try again later."
        ApiFailure.TIMEOUT ->
            "Request timed out. Please try again."
        ApiFailure.CONNECTION ->
            "Check your internet connection."
        ApiFailure.INVALID_RESPONSE ->
            "Unable to load data. Please try again."
    }
}