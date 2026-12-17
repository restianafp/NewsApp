package com.example.newsapp.core.network

import java.io.IOException
import java.util.concurrent.TimeUnit
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MissingNewsApiKeyException : IOException("NewsAPI key is missing")

class NewsApiKeyInterceptor(private val apiKey: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != "newsapi.org" || !request.url.isHttps || request.url.port != 443) {
            return chain.proceed(request)
        }
        if (apiKey.isBlank()) throw MissingNewsApiKeyException()
        return chain.proceed(request.newBuilder().header("X-Api-Key", apiKey).build())
    }
}

object NewsApiClient {
    fun create(apiKey: String): NewsApiService {
        val client = OkHttpClient.Builder()
            .followRedirects(false)
            .followSslRedirects(false)
            .callTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(NewsApiKeyInterceptor(apiKey))
            .build()

        return Retrofit.Builder()
            .baseUrl("https://newsapi.org/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NewsApiService::class.java)
    }
}
