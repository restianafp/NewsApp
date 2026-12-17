package com.example.newsapp.core.domain

import javax.inject.Inject

interface CategoryRepository {
    suspend fun getSourceCounts(): SourceCounts
}

sealed interface SourceCounts {
    data class Available(val counts: Map<NewsCategory, Int>) : SourceCounts
    data class Unavailable(val reason: Failure) : SourceCounts

    enum class Failure {
        MISSING_KEY, AUTHENTICATION, RATE_LIMIT, SERVER, TIMEOUT, CONNECTION, INVALID_RESPONSE
    }
}

class GetCategorySourceCounts @Inject constructor(private val repository: CategoryRepository) {
    suspend operator fun invoke(): SourceCounts = repository.getSourceCounts()
}
