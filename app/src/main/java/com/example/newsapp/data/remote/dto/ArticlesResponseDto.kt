package com.example.newsapp.data.remote.dto

data class ArticlesResponseDto(
    val status: String,
    val totalResults: Int,
    val articles: List<ArticleDto>
)