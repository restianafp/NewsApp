package com.example.newsapp.core.data

import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.data.mapper.toDomain
import com.example.newsapp.core.domain.model.ArticlePage
import com.example.newsapp.core.domain.repository.ArticlesRepository
import com.example.newsapp.core.network.BaseApiObserver
import com.example.newsapp.core.network.NewsApiService
import javax.inject.Inject

class ArticlesRepositoryImpl @Inject constructor(
    private val service: NewsApiService,
) : ArticlesRepository {
    override suspend fun getArticlesBySource(sourceId: String, page: Int): ApiResult<ArticlePage> {
        val result = BaseApiObserver.execute {
            service.getArticlesBySource(
                source = sourceId,
                page = page,
                pageSize = ArticlesRepository.PAGE_SIZE,
            )
        }
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data.toDomain())
            is ApiResult.Error -> result
        }
    }

    override suspend fun searchArticles(keyword: String, page: Int): ApiResult<ArticlePage> {
        val result = BaseApiObserver.execute {
            service.searchArticles(keyword = keyword, page = page, pageSize = ArticlesRepository.PAGE_SIZE)
        }
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data.toDomain())
            is ApiResult.Error -> result
        }
    }
}
