package com.example.newsapp.core.network.dto

import com.google.gson.annotations.SerializedName

data class NewsSourcesResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("code") val code: String?,
    @SerializedName("sources") val sources: List<NewsSourceDto?>?,
)

data class NewsSourceDto(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("url")
    val url: String? = null,

    @SerializedName("category")
    val category: String? = null,

    @SerializedName("language")
    val language: String? = null,

    @SerializedName("country")
    val country: String? = null
)
