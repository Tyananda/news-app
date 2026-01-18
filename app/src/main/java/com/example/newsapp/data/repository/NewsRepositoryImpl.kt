package com.example.newsapp.data.repository

import com.example.newsapp.data.remote.api.NewsApiService
import com.example.newsapp.data.remote.dto.toDomain
import com.example.newsapp.domain.model.ArticleModel
import com.example.newsapp.domain.model.SourceModel
import com.example.newsapp.domain.repository.NewsRepository
import javax.inject.Inject

class NewsRepositoryImpl @Inject constructor(
    private val api: NewsApiService
) : NewsRepository {

    override suspend fun getSources(category: String, query: String?): Result<List<SourceModel>> =
        runCatching {
            api.getSources(category, query)
                .sources
                .map { it.toDomain() }
        }

    override suspend fun getArticlesBySource(
        sourceId: String,
        query: String?,
        page: Int
    ): Result<List<ArticleModel>> {
        return try {
            val response = api.getArticlesBySource(
                sourceId = sourceId,
                query = query,
                page = page
            )

            val articles = response.articles.map { it.toDomain() }
            Result.success(articles)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}

