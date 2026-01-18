package com.example.newsapp.util

sealed class StateUiUtil<out T> {
    data class Loading(val message : String = "") : StateUiUtil<Nothing>()
    data class Error(val message: String, val data: ErrorResponse? = null) : StateUiUtil<Nothing>()
    data class Success<out T>(val data: T) : StateUiUtil<T>()
    data object TokenExpired : StateUiUtil<Nothing>()
    data object NoConnection : StateUiUtil<Nothing>()
    data class Suspended(val message : String) : StateUiUtil<Nothing>()
}