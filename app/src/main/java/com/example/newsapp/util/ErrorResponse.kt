package com.example.newsapp.util

data class ErrorResponse(
    val message: String? = null,
    val status: Boolean? = null,
    var code: Int? = null
)