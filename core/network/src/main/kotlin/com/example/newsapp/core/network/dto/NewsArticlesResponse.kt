package com.example.newsapp.core.network.dto

import com.google.gson.annotations.SerializedName

data class NewsArticlesResponse(
    @SerializedName("status")
    val status: String? = null,

    @SerializedName("totalResults")
    val totalResults: Int? = null,

    @SerializedName("articles")
    val articles: List<NewsArticleDto?>? = null,

    @SerializedName("code")
    val code: String? = null,

    @SerializedName("message")
    val message: String? = null
)

data class NewsArticleDto(
    @SerializedName("source")
    val source: ArticleSourceDto? = null,

    @SerializedName("author")
    val author: String? = null,

    @SerializedName("title")
    val title: String? = null,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("url")
    val url: String? = null,

    @SerializedName("urlToImage")
    val urlToImage: String? = null,

    @SerializedName("publishedAt")
    val publishedAt: String? = null,

    @SerializedName("content")
    val content: String? = null
)

data class ArticleSourceDto(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("name")
    val name: String? = null
)
