package com.example.newsapp.core.network

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET

interface NewsApiService {
    @GET("v2/top-headlines/sources")
    suspend fun getSources(): Response<NewsSourcesResponse>
}

data class NewsSourcesResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("code") val code: String?,
    @SerializedName("sources") val sources: List<NewsSourceDto?>?,
)

data class NewsSourceDto(
    @SerializedName("id") val id: String?,
    @SerializedName("category") val category: String?,
)
