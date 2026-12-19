package com.example.newsapp.feature.dashboard.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.newsapp.core.ui.NewsTheme
import com.example.newsapp.feature.dashboard.R
import com.example.newsapp.core.ui.R as UiR

@Composable
fun CategoryCard(
    title: String,
    @DrawableRes artwork: Int?,
    featured: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val corner = RoundedCornerShape(dimensionResource(UiR.dimen.news_corner_radius))
    val medium = dimensionResource(UiR.dimen.news_space_medium)
    val height = dimensionResource(if (featured) UiR.dimen.card_featured_height else UiR.dimen.card_regular_height)

    Box(
        modifier
            .fillMaxWidth()
            .heightIn(min = height)
            .clip(corner)
            .background(colorResource(UiR.color.news_card_fallback))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        if (artwork != null) {
            Image(
                painter = painterResource(artwork),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    listOf(
                        colorResource(UiR.color.news_card_shadow_clear),
                        colorResource(UiR.color.news_card_shadow),
                    ),
                ),
            ),
        )
        Text(
            text = title,
            modifier = Modifier.align(Alignment.BottomStart).padding(medium),
            color = colorResource(UiR.color.news_card_text),
            style = if (featured) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Preview
@Composable
private fun CategoryCardPreview() {
    NewsTheme {
        CategoryCard(
            title = stringResource(R.string.category_technology),
            artwork = UiR.drawable.ic_news_clear,
            featured = true,
            onClick = {},
        )
    }
}
