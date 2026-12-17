package com.example.newsapp.core.network.constant

object NewsApiConstants {
    const val STATUS_SUCCESS = "ok"

    object HttpCode {
        const val UNAUTHORIZED = 401
        const val FORBIDDEN = 403
        const val TOO_MANY_REQUESTS = 429
        val SERVER_ERROR_RANGE = 500..599
    }

    object ErrorCode {
        const val API_KEY_MISSING = "apiKeyMissing"
        const val API_KEY_INVALID = "apiKeyInvalid"
        const val API_KEY_DISABLED = "apiKeyDisabled"
        const val RATE_LIMITED = "rateLimited"
        const val API_KEY_EXHAUSTED = "apiKeyExhausted"
    }
}
