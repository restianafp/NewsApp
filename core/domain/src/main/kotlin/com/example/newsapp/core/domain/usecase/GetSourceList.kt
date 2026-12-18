package com.example.newsapp.core.domain.usecase

import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.domain.model.NewsSource
import com.example.newsapp.core.domain.repository.SourcesRepository
import javax.inject.Inject

class GetSourceList @Inject constructor(private val repository: SourcesRepository) {
    suspend fun invoke(categoryValue: String?): ApiResult<List<NewsSource>> = repository.getSourcesByCategory(categoryValue.orEmpty())
}