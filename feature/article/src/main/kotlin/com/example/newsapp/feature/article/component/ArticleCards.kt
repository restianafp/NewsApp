package com.example.newsapp.feature.article.component

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.newsapp.core.ui.NewsTheme
import com.example.newsapp.core.ui.R
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ArticleUiModel(
    val title: String,
    val sourceName: String?,
    val author: String?,
    val publishedAt: String?,
    val url: String,
    val urlToImage: String?,
)

@Composable
fun FeaturedArticleCard(
    article: ArticleUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = dimensionResource(R.dimen.news_space_medium)
    Column(
        modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = spacing),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.news_space_small)),
    ) {
        ArticleImage(article.urlToImage, Modifier.fillMaxWidth().aspectRatio(16f / 10f))
        Text(
            text = article.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        ArticlePublication(article)
    }
}

@Composable
fun ArticleCard(
    article: ArticleUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = dimensionResource(R.dimen.news_space_medium)
    Row(
        modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = spacing),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.news_space_xsmall)),
        ) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            ArticlePublication(article)
        }
        ArticleImage(article.urlToImage, Modifier.size(dimensionResource(R.dimen.news_thumbnail_size)))
    }
}

@Composable
private fun ArticlePublication(article: ArticleUiModel) {
    val publication = listOfNotNull(article.sourceName, article.author, article.publishedAt)
        .filter { it.isNotBlank() }
        .distinct()
        .joinToString(" • ")
    if (publication.isNotEmpty()) {
        Text(
            text = publication,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ArticleImage(url: String?, modifier: Modifier) {
    val preview = LocalInspectionMode.current
    val bitmap = key(url, preview) {
        val loaded by produceState<ImageBitmap?>(initialValue = null) {
            if (!preview && !url.isNullOrBlank()) {
                value = withContext(Dispatchers.IO) {
                    try {
                        val imageUrl = URL(url)
                        if (imageUrl.protocol != "https" && imageUrl.protocol != "http") {
                            return@withContext null
                        }
                        val connection = imageUrl.openConnection() as HttpURLConnection
                        try {
                            connection.connectTimeout = 5_000
                            connection.readTimeout = 5_000
                            connection.inputStream.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                        } finally {
                            connection.disconnect()
                        }
                    } catch (_: IOException) {
                        null
                    }
                }
            }
        }
        loaded
    }
    Box(
        modifier.clip(RoundedCornerShape(dimensionResource(R.dimen.news_corner_radius)))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ArticleCardsPreview() {
    val article = ArticleUiModel(
        title = "New satellite images track changes in coastal wetlands",
        sourceName = "Science Daily",
        author = "Morgan Lee",
        publishedAt = "Dec 19, 2026",
        url = "https://example.com/article",
        urlToImage = null,
    )
    NewsTheme {
        Column(Modifier.padding(dimensionResource(R.dimen.news_space_medium))) {
            FeaturedArticleCard(article, onClick = {})
            ArticleCard(
                article.copy(title = "Researchers publish a new map of ocean currents"),
                onClick = {},
            )
        }
    }
}
