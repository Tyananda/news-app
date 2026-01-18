package com.example.newsapp.data.remote.dto

import com.example.newsapp.domain.model.ArticleModel

data class ArticleDto(
    val source: SourceDto,
    val author: String?,
    val title: String,
    val description: String?,
    val url: String,
    val urlToImage: String?,
    val publishedAt: String?,
    val content: String?
)

fun ArticleDto.toDomain(): ArticleModel {
    return ArticleModel(
        title = title,
        description = description.orEmpty(),
        imageUrl = urlToImage,
        url = url,
        sourceName = source.name
    )
}

