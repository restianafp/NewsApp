package com.example.newsapp.feature.article.component

import android.net.Uri
import android.widget.ImageView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import com.bumptech.glide.Glide
import com.example.newsapp.core.ui.NewsTheme
import com.example.newsapp.core.ui.R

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
    Box(
        modifier.clip(RoundedCornerShape(dimensionResource(R.dimen.news_corner_radius)))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        val imageUrl = remember(url) {
            url?.takeIf {
                val uri = Uri.parse(it)
                (uri.scheme.equals("https", ignoreCase = true) || uri.scheme.equals("http", ignoreCase = true)) &&
                    !uri.host.isNullOrBlank()
            }
        }
        if (imageUrl != null && !LocalInspectionMode.current) {
            val context = LocalContext.current
            val requests = remember(context) { Glide.with(context) }
            key(imageUrl) {
                AndroidView(
                    modifier = Modifier.matchParentSize(),
                    factory = { viewContext ->
                        ImageView(viewContext).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            requests.load(imageUrl).into(this)
                        }
                    },
                    onRelease = { requests.clear(it) },
                )
            }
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
