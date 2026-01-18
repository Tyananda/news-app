package com.example.newsapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.newsapp.ui.article.ArticleScreen
import com.example.newsapp.ui.category.CategoryScreen
import com.example.newsapp.ui.detail.ArticleDetailScreen
import com.example.newsapp.ui.source.SourceScreen

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Category.route
    ) {
        composable(Screen.Category.route) {
            CategoryScreen(navController)
        }
        composable(
            route = Screen.Source.route,
            arguments = listOf(
                navArgument("category") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val category =
                backStackEntry.arguments?.getString("category") ?: ""

            SourceScreen(
                category = category,
                onSourceClick = { source ->
                    navController.navigate(
                        Screen.Article.createRoute(source.id)
                    )
                },
            )
        }
        composable(
            route = Screen.Article.route,
            arguments = listOf(
                navArgument("sourceId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val sourceId =
                backStackEntry.arguments?.getString("sourceId") ?: ""

            ArticleScreen(
                sourceId = sourceId,
                onArticleClick = { article ->
                    navController.navigate(
                        Screen.ArticleDetail.createRoute(article.url)
                    )
                },
            )
        }

        composable(
            route = Screen.ArticleDetail.route,
            arguments = listOf(
                navArgument("url") {
                    type = NavType.StringType
                    nullable = false
                }
            )
        ) { backStackEntry ->
            val url = backStackEntry.arguments?.getString("url") ?: ""
            ArticleDetailScreen(url = url)
        }

    }
}
