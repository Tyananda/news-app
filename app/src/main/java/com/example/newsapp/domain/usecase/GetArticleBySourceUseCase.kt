package com.example.newsapp.domain.usecase

import com.example.newsapp.domain.model.ArticleModel
import com.example.newsapp.domain.repository.NewsRepository
import javax.inject.Inject

class GetArticlesBySourceUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    suspend operator fun invoke(
        sourceId: String,
        query: String? = null,
        page: Int
    ): Result<List<ArticleModel>> {
        return repository.getArticlesBySource(sourceId, query, page)
    }
}
