package com.example.newsapp.core.domain.usecase

import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.domain.model.NewsCategory
import com.example.newsapp.core.domain.repository.SourcesRepository
import javax.inject.Inject

class GetCategorySource @Inject constructor(private val repository: SourcesRepository) {
    suspend operator fun invoke(): ApiResult<List<NewsCategory>> = repository.getCategories()
}