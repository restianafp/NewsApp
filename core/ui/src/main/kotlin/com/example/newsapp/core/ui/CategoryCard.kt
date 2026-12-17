package com.example.newsapp.core.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun CategoryCard(
    title: String,
    @DrawableRes artwork: Int?,
    sourceCount: Int?,
    featured: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val corner = RoundedCornerShape(dimensionResource(R.dimen.news_corner_radius))
    val small = dimensionResource(R.dimen.news_space_small)
    val medium = dimensionResource(R.dimen.news_space_medium)
    val count = sourceCount?.let { pluralStringResource(R.plurals.card_source_count, it, it) }
    val countLabel = count ?: stringResource(R.string.card_count_unavailable)
    val height = dimensionResource(if (featured) R.dimen.card_featured_height else R.dimen.card_regular_height)

    Box(
        modifier
            .fillMaxWidth()
            .heightIn(min = height)
            .clip(corner)
            .background(colorResource(R.color.news_card_fallback))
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
                        colorResource(R.color.news_card_shadow_clear),
                        colorResource(R.color.news_card_shadow),
                    ),
                ),
            ),
        )
        Text(
            text = count ?: stringResource(R.string.card_count_unknown),
            modifier = Modifier.align(Alignment.TopEnd).padding(small)
                .background(colorResource(R.color.news_card_badge), corner)
                .padding(horizontal = small, vertical = dimensionResource(R.dimen.news_space_xsmall))
                .clearAndSetSemantics { contentDescription = countLabel },
            color = colorResource(R.color.news_card_badge_text),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = title,
            modifier = Modifier.align(Alignment.BottomStart).padding(medium),
            color = colorResource(R.color.news_card_text),
            fontSize = if (featured) 20.sp else 16.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
