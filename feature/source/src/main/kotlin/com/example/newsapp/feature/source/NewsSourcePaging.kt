package com.example.newsapp.feature.source

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.newsapp.core.domain.model.NewsSource

class NewsSourcePaging(
    private val sources: List<NewsSource>
) : PagingSource<Int, NewsSource>() {

    override suspend fun load(
        params: LoadParams<Int>
    ): LoadResult<Int, NewsSource> {

        val start = params.key ?: 0
        val end = minOf(start + params.loadSize, sources.size)

        return LoadResult.Page(
            data = sources.subList(start, end),
            prevKey = null,
            nextKey = if (end < sources.size) end else null
        )
    }

    override fun getRefreshKey(
        state: PagingState<Int, NewsSource>
    ): Int? = null
}