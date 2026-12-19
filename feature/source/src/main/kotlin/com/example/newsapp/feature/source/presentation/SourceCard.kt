package com.example.newsapp.feature.source.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.example.newsapp.core.domain.model.NewsSource
import com.example.newsapp.feature.source.R
import com.example.newsapp.feature.source.SourceSelected
import com.example.newsapp.core.ui.R as UiR

@Composable
fun SourceCard(
    source: NewsSource,
    onClick: (SourceSelected) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(dimensionResource(UiR.dimen.news_corner_radius))
    val secondaryColor = colorResource(UiR.color.news_secondary)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colorResource(UiR.color.news_background))
            .border(dimensionResource(UiR.dimen.news_border_width), secondaryColor.copy(alpha = 0.35f), shape)
            .clickable { onClick(SourceSelected(source.id, source.name)) }
            .padding(dimensionResource(UiR.dimen.news_space_large)),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(
                text = source.name,
                modifier = Modifier.weight(1f),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(UiR.color.news_text)
                )
            )

            Image(
                painter = painterResource(R.drawable.ic_arrow_right),
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(UiR.dimen.news_icon_size)),
                colorFilter = ColorFilter.tint(secondaryColor)
            )
        }

        Spacer(modifier = Modifier.height(dimensionResource(UiR.dimen.news_space_compact)))

        BasicText(
            text = source.url,
            style = TextStyle(
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = secondaryColor
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(dimensionResource(UiR.dimen.news_space_compact)))

        BasicText(
            text = source.description,
            style = TextStyle(
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = secondaryColor
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(dimensionResource(UiR.dimen.news_space_medium)))

        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(UiR.dimen.news_space_large)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SourceInfo(
                icon = R.drawable.ic_location,
                text = source.country
            )

            SourceInfo(
                icon = R.drawable.ic_language,
                text = source.language
            )
        }
    }
}

@Composable
private fun SourceInfo(
    @DrawableRes icon: Int,
    text: String
) {
    val secondaryColor = colorResource(UiR.color.news_secondary)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(UiR.dimen.news_space_xsmall))
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(dimensionResource(UiR.dimen.news_icon_size_small)),
            colorFilter = ColorFilter.tint(secondaryColor)
        )

        BasicText(
            text = text,
            style = TextStyle(
                fontSize = 12.sp,
                color = secondaryColor
            )
        )
    }
}