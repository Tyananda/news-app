package com.example.newsapp.di

import com.example.newsapp.domain.repository.NewsRepository
import com.example.newsapp.domain.usecase.GetArticlesBySourceUseCase
import com.example.newsapp.domain.usecase.GetSourcesByCategoryUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object UseCaseModule {

    @Provides
    fun provideGetSourcesByCategoryUseCase(
        repository: NewsRepository
    ): GetSourcesByCategoryUseCase {
        return GetSourcesByCategoryUseCase(repository)
    }

    @Provides
    fun provideGetArticlesBySourceUseCase(
        repository: NewsRepository
    ): GetArticlesBySourceUseCase {
        return GetArticlesBySourceUseCase(repository)
    }
}
