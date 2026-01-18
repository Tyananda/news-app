package com.example.newsapp.domain.repository

import com.example.newsapp.domain.model.ArticleModel
import com.example.newsapp.domain.model.SourceModel

interface NewsRepository {
    suspend fun getSources(category: String, query: String?): Result<List<SourceModel>>
    suspend fun getArticlesBySource(
        sourceId: String,
        query: String?,
        page: Int
    ): Result<List<ArticleModel>>
}
