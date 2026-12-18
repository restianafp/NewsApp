package com.example.newsapp.core.data

import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.data.mapper.toDomain
import com.example.newsapp.core.domain.model.NewsCategory
import com.example.newsapp.core.domain.model.NewsSource
import com.example.newsapp.core.domain.repository.SourcesRepository
import com.example.newsapp.core.network.BaseApiObserver
import com.example.newsapp.core.network.NewsApiService
import javax.inject.Inject


class SourcesRepositoryImpl @Inject constructor(
    private val service: NewsApiService,
) : SourcesRepository {
    override suspend fun getCategories(): ApiResult<List<NewsCategory>> {
        val result = BaseApiObserver.execute { service.getSources() }
        return when (result) {
            is ApiResult.Success -> {
                val categories = result.data.sources.orEmpty()
                    .mapNotNull { it?.toDomain()?.category }
                    .distinct()

                ApiResult.Success(categories)
            }
            is ApiResult.Error -> result
        }
    }

    override suspend fun getSourcesByCategory(category: String): ApiResult<List<NewsSource>> {
        val result = BaseApiObserver.execute { service.getSources(category.takeIf { it.trim().isNotBlank() }) }
        return when (result) {
            is ApiResult.Success -> {
                val newsSource = result.data.sources.orEmpty()
                    .mapNotNull { it?.toDomain() }

                ApiResult.Success(newsSource)
            }
            is ApiResult.Error -> result
        }
    }

}
