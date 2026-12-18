package com.example.newsapp.core.domain.repository

import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.domain.model.NewsCategory
import com.example.newsapp.core.domain.model.NewsSource
import javax.inject.Inject

interface SourcesRepository {
    suspend fun getCategories(): ApiResult<List<NewsCategory>>

    suspend fun getSourcesByCategory(category: String): ApiResult<List<NewsSource>>
}
