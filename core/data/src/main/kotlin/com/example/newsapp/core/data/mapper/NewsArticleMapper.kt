package com.example.newsapp.core.data.mapper

import com.example.newsapp.core.domain.model.ArticlePage
import com.example.newsapp.core.domain.model.NewsArticle
import com.example.newsapp.core.network.dto.NewsArticleDto
import com.example.newsapp.core.network.dto.NewsArticlesResponse

fun NewsArticleDto.toDomain(): NewsArticle? {
    if (title.isNullOrBlank() || url.isNullOrBlank()) {
        return null
    }

    return NewsArticle(
        sourceId = source?.id.orEmpty(),
        sourceName = source?.name.orEmpty(),
        author = author.orEmpty(),
        title = title.orEmpty(),
        description = description.orEmpty(),
        url = url.orEmpty(),
        imageUrl = urlToImage.orEmpty(),
        publishedAt = publishedAt.orEmpty(),
        content = content.orEmpty()
    )
}

fun NewsArticlesResponse.toDomain(): ArticlePage {
    return ArticlePage(
        articles = articles.orEmpty()
            .mapNotNull { it?.toDomain() },
        totalResults = totalResults ?: 0,
        rawArticleCount = articles.orEmpty().size,
    )
}

