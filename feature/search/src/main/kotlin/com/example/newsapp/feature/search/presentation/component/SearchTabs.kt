package com.example.newsapp.feature.search.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.example.newsapp.feature.search.R
import com.example.newsapp.feature.search.presentation.SearchTab
import com.example.newsapp.core.ui.R as UiR

@Composable
fun SearchTabs(
    selectedTab: SearchTab,
    onTabSelected: (SearchTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val spacing = dimensionResource(UiR.dimen.news_space_medium)
    Row(
        modifier.fillMaxWidth()
            .padding(horizontal = dimensionResource(UiR.dimen.news_space_large))
            .selectableGroup(),
    ) {
        SearchTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val label = when (tab) {
                SearchTab.All -> R.string.search_tab_all
                SearchTab.Articles -> R.string.search_tab_articles
                SearchTab.Sources -> R.string.search_tab_sources
            }
            Column(
                modifier = Modifier.weight(1f).selectable(
                    selected = selected,
                    role = Role.Tab,
                    onClick = { onTabSelected(tab) },
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(label),
                    modifier = Modifier.padding(vertical = spacing),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) colors.primary else colors.onSurfaceVariant,
                )
                Box(
                    Modifier.fillMaxWidth().height(dimensionResource(UiR.dimen.news_tab_indicator_height))
                        .background(if (selected) colors.primary else colors.outlineVariant),
                )
            }
        }
    }
}
