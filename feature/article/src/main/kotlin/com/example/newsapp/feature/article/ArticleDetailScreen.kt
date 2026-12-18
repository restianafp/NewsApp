package com.example.newsapp.feature.article

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.newsapp.core.ui.ErrorView
import com.example.newsapp.core.ui.LoadingView
import com.example.newsapp.core.ui.NewsTopBar
import com.example.newsapp.core.ui.R as UiR

@Composable
fun ArticleDetailScreen(
    url: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val validUrl = remember(url) { Uri.parse(url).isArticleWebUrl() }
    var isLoading by remember(url) { mutableStateOf(validUrl) }
    var hasFailed by remember(url) { mutableStateOf(false) }

    Column(modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        NewsTopBar(
            title = stringResource(R.string.article_detail_title),
            onNavigationClick = onBackClick,
        )

        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            if (!validUrl || hasFailed) {
                ErrorView(
                    title = stringResource(
                        if (validUrl) R.string.article_detail_load_error else R.string.article_detail_invalid_url
                    ),
                    image = UiR.drawable.ic_news_clear,
                    buttonText = stringResource(
                        if (validUrl) R.string.articles_retry else R.string.article_detail_back
                    ),
                    onButtonClick = {
                        if (validUrl) {
                            isLoading = true
                            hasFailed = false
                        } else {
                            onBackClick()
                        }
                    },
                )
            } else {
                ArticleWebView(
                    url = url,
                    onLoadingChanged = { isLoading = it },
                    onError = {
                        isLoading = false
                        hasFailed = true
                    },
                    modifier = Modifier.fillMaxSize(),
                )
                if (isLoading) {
                    LoadingView(title = stringResource(R.string.article_detail_loading))
                }
            }
        }
    }
}
