package com.example.newsapp.data.remote.api

import com.example.newsapp.BuildConfig
import com.example.newsapp.data.remote.dto.ArticlesResponseDto
import retrofit2.http.GET
import retrofit2.http.Query
import com.example.newsapp.data.remote.dto.SourcesResponseDto

interface NewsApiService {
    @GET("v2/top-headlines/sources")
    suspend fun getSources(
        @Query("category") category: String,
        @Query("q") query: String?,
        @Query("apiKey") apiKey: String = BuildConfig.NEWS_API_KEY
    ): SourcesResponseDto

    @GET("v2/top-headlines")
    suspend fun getArticlesBySource(
        @Query("sources") sourceId: String,
        @Query("q") query: String?,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20,
        @Query("apiKey") apiKey: String = BuildConfig.NEWS_API_KEY
    ): ArticlesResponseDto

}
