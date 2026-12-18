package com.example.newsapp.feature.article

import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun ArticleWebView(
    url: String,
    onLoadingChanged: (Boolean) -> Unit,
    onError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnLoadingChanged by rememberUpdatedState(onLoadingChanged)
    val currentOnError by rememberUpdatedState(onError)
    if (!Uri.parse(url).isArticleWebUrl()) {
        LaunchedEffect(url) { currentOnError() }
        return
    }

    key(url) {
        AndroidView(
            modifier = modifier,
            factory = { context ->
                WebView(context).apply {
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    webViewClient = object : WebViewClient() {
                        private var mainFrameUrl = url

                        override fun shouldOverrideUrlLoading(
                            view: WebView,
                            request: WebResourceRequest,
                        ): Boolean {
                            val blocked = !request.url.isArticleWebUrl()
                            if (request.isForMainFrame) {
                                if (blocked) currentOnError() else mainFrameUrl = request.url.toString()
                            }
                            return blocked
                        }

                        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                            mainFrameUrl = url
                            currentOnLoadingChanged(true)
                        }

                        override fun onPageFinished(view: WebView, url: String) {
                            if (url == mainFrameUrl) currentOnLoadingChanged(false)
                        }

                        override fun onReceivedError(
                            view: WebView,
                            request: WebResourceRequest,
                            error: WebResourceError,
                        ) {
                            if (request.isForMainFrame) currentOnError()
                        }

                        override fun onReceivedHttpError(
                            view: WebView,
                            request: WebResourceRequest,
                            errorResponse: WebResourceResponse,
                        ) {
                            if (request.isForMainFrame) currentOnError()
                        }

                        override fun onReceivedSslError(
                            view: WebView,
                            handler: SslErrorHandler,
                            error: SslError,
                        ) {
                            handler.cancel()
                            if (error.url == mainFrameUrl) currentOnError()
                        }
                    }
                    loadUrl(url)
                }
            },
            onRelease = { view ->
                view.webViewClient = WebViewClient()
                view.stopLoading()
                view.destroy()
            },
        )
    }
}

internal fun Uri.isArticleWebUrl(): Boolean =
    (scheme.equals("https", ignoreCase = true) || scheme.equals("http", ignoreCase = true)) &&
        !host.isNullOrBlank()
