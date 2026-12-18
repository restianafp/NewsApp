package com.example.newsapp.core.network

import com.example.newsapp.core.network.dto.NewsArticlesResponse
import com.example.newsapp.core.network.dto.NewsSourcesResponse
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {
    @GET("v2/top-headlines/sources")
    suspend fun getSources(
        @Query("category") category: String? = null
    ): Response<NewsSourcesResponse>

    @GET("v2/everything")
    suspend fun searchArticles(
        @Query("q") keyword: String,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): Response<NewsArticlesResponse>

    @GET("v2/everything")
    suspend fun getArticlesBySource(
        @Query("sources") source: String,
        @Query("q") keyword: String? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): Response<NewsArticlesResponse>
}
