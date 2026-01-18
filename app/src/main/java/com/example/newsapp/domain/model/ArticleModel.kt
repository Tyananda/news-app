package com.example.newsapp.domain.model

data class ArticleModel(
    val title: String,
    val description: String,
    val imageUrl: String?,
    val url: String,
    val sourceName: String
)
