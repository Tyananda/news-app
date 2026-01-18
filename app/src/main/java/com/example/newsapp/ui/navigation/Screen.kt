package com.example.newsapp.ui.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    object Category : Screen("category")
    object Source : Screen("source/{category}") {
        fun createRoute(category: String) = "source/$category"
    }
    object Article : Screen("article/{sourceId}") {
        fun createRoute(sourceId: String) = "article/$sourceId"
    }
    object ArticleDetail : Screen("article_detail?url={url}") {
        fun createRoute(url: String) =
            "article_detail?url=${Uri.encode(url)}"
    }
}
