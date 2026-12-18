package com.example.newsapp.core.domain.repository

import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.domain.model.ArticlePage

interface ArticlesRepository {
    suspend fun getArticlesBySource(sourceId: String, page: Int): ApiResult<ArticlePage>

    suspend fun searchArticles(keyword: String, page: Int): ApiResult<ArticlePage>

    companion object {
        const val PAGE_SIZE = 10
    }
}
