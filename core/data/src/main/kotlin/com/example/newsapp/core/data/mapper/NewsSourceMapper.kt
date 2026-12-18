package com.example.newsapp.core.data.mapper

import com.example.newsapp.core.domain.model.NewsCategory
import com.example.newsapp.core.domain.model.NewsSource
import com.example.newsapp.core.network.dto.NewsSourceDto

fun NewsSourceDto.toDomain(): NewsSource? {
    if (id.isNullOrBlank() || name.isNullOrBlank()) return null

    return NewsSource(
        id = id.orEmpty(),
        name = name.orEmpty(),
        description = description.orEmpty(),
        url = url.orEmpty(),
        category = NewsCategory.fromApiValue(category) ?: return null,
        language = language.orEmpty(),
        country = country.orEmpty()
    )
}