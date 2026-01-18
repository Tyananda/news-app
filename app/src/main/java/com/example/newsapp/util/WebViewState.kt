package com.example.newsapp.util

sealed class WebViewState {
    object Loading : WebViewState()
    object Success : WebViewState()
    data class Error(val message: String) : WebViewState()
}
