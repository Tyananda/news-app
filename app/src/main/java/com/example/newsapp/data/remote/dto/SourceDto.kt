package com.example.newsapp.data.remote.dto

import com.example.newsapp.domain.model.SourceModel

data class SourceDto(
    val id: String?,
    val name: String,
    val description: String?,
    val url: String?,
    val category: String?,
    val language: String?,
    val country: String?
)

fun SourceDto.toDomain(): SourceModel {
    return SourceModel(
        id = id.orEmpty(),
        name = name,
        description = description.orEmpty()
    )
}


