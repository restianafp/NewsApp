package com.example.newsapp

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.newsapp.core.ui.NewsTheme
import com.example.newsapp.feature.article.ArticleDetailScreen
import com.example.newsapp.feature.article.ArticlesRoute
import com.example.newsapp.feature.dashboard.DashboardRoute
import com.example.newsapp.feature.search.presentation.SearchRoute
import com.example.newsapp.feature.source.SourcesRoute
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NewsTheme {
                val navController = rememberNavController()
                fun openArticles(sourceId: String, sourceName: String) {
                    val id = Uri.encode(sourceId)
                    val name = Uri.encode(sourceName)
                    navController.navigate("$ARTICLES/$id?$SOURCE_NAME=$name")
                }

                fun openArticle(url: String) {
                    navController.navigate("$ARTICLE_DETAIL?$ARTICLE_URL=${Uri.encode(url)}")
                }

                NavHost(navController = navController, startDestination = DASHBOARD) {
                    composable(DASHBOARD) {
                        DashboardRoute(
                            onSearchClick = { navController.navigate(SEARCH) },
                            onCategorySelected = { selection ->
                                navController.navigate("$SOURCES/${selection.apiValue}")
                            },
                        )
                    }
                    composable(SEARCH) {
                        SearchRoute(
                            onBackClick = { navController.popBackStack() },
                            onSourceSelected = { source -> openArticles(source.id, source.name) },
                            onArticleSelected = { article -> openArticle(article.url) },
                        )
                    }
                    composable(
                        route = "$SOURCES/{$CATEGORY}",
                        arguments = listOf(navArgument(CATEGORY) { type = NavType.StringType }),
                    ) { entry ->
                        val category = requireNotNull(entry.arguments?.getString(CATEGORY))
                        SourcesRoute(
                            category = category,
                            onSourceSelected = { source ->
                                openArticles(source.source, source.name)
                            },
                            onBackClick = { navController.popBackStack() },
                        )
                    }
                    composable(
                        route = "$ARTICLES/{$SOURCE_ID}?$SOURCE_NAME={$SOURCE_NAME}",
                        arguments = listOf(
                            navArgument(SOURCE_ID) { type = NavType.StringType },
                            navArgument(SOURCE_NAME) {
                                type = NavType.StringType
                                defaultValue = ""
                            },
                        ),
                    ) { entry ->
                        val sourceId = requireNotNull(entry.arguments?.getString(SOURCE_ID))
                        val sourceName = entry.arguments?.getString(SOURCE_NAME).orEmpty()
                        ArticlesRoute(
                            sourceId = sourceId,
                            sourceName = sourceName.ifBlank { sourceId },
                            onBackClick = { navController.popBackStack() },
                            onArticleSelected = { article ->
                                openArticle(article.url)
                            },
                        )
                    }
                    composable(
                        route = "$ARTICLE_DETAIL?$ARTICLE_URL={$ARTICLE_URL}",
                        arguments = listOf(
                            navArgument(ARTICLE_URL) {
                                type = NavType.StringType
                                defaultValue = ""
                            },
                        ),
                    ) { entry ->
                        ArticleDetailScreen(
                            url = entry.arguments?.getString(ARTICLE_URL).orEmpty(),
                            onBackClick = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }

    private companion object {
        const val DASHBOARD = "dashboard"
        const val SEARCH = "search"
        const val SOURCES = "sources"
        const val CATEGORY = "category"
        const val ARTICLES = "articles"
        const val SOURCE_ID = "sourceId"
        const val SOURCE_NAME = "sourceName"
        const val ARTICLE_DETAIL = "article_detail"
        const val ARTICLE_URL = "articleUrl"
    }
}
