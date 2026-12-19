package com.example.newsapp.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun NewsTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigationClick: () -> Unit,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.news_top_bar_height))
            .padding(dimensionResource(R.dimen.news_space_xsmall))
    ) {
        IconButton(
            onClick = onNavigationClick,
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.back_button),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }

        Column(
            modifier
                .align(Alignment.Center)
                .padding(horizontal = dimensionResource(R.dimen.news_top_bar_title_inset))
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview
@Composable
private fun NewsTopBarPreview() {
    NewsTheme {
        NewsTopBar(title = "News Sources", onNavigationClick = {})
    }
}
