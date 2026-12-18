package com.example.newsapp.di

import com.example.newsapp.BuildConfig
import com.example.newsapp.core.common.IoDispatcher
import com.example.newsapp.core.data.ArticlesRepositoryImpl
import com.example.newsapp.core.data.SourcesRepositoryImpl
import com.example.newsapp.core.domain.repository.ArticlesRepository
import com.example.newsapp.core.domain.repository.SourcesRepository
import com.example.newsapp.core.network.NewsApiClient
import com.example.newsapp.core.network.NewsApiService
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

@Module
@InstallIn(SingletonComponent::class)
abstract class CategoryRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindCategoryRepository(repository: SourcesRepositoryImpl): SourcesRepository

    @Binds
    @Singleton
    abstract fun bindArticlesRepository(repository: ArticlesRepositoryImpl): ArticlesRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DashboardDependencies {
    @Provides
    @Singleton
    fun provideNewsApiService(): NewsApiService = NewsApiClient.create(BuildConfig.NEWS_API_KEY)

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
}
