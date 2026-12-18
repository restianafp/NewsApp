package com.example.newsapp.core.domain.usecase

import com.example.newsapp.core.common.ApiResult
import com.example.newsapp.core.domain.model.ArticlePage
import com.example.newsapp.core.domain.repository.ArticlesRepository
import javax.inject.Inject

class SearchArticlesUseCase @Inject constructor(private val repository: ArticlesRepository) {
    suspend fun invoke(keyword: String, page: Int): ApiResult<ArticlePage> =
        repository.searchArticles(keyword, page)
}
