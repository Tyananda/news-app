package com.example.newsapp.domain.usecase

import com.example.newsapp.domain.model.SourceModel
import com.example.newsapp.domain.repository.NewsRepository
import javax.inject.Inject

class GetSourcesByCategoryUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    suspend operator fun invoke(category: String, query: String? = null): Result<List<SourceModel>> {
        return repository.getSources(category, query)
    }
}
