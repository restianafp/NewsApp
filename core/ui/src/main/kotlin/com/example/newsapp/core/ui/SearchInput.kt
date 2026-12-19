package com.example.newsapp.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction

@Composable
fun SearchInput(
    query: String,
    onQueryChanged: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Box(if (onClick == null) Modifier else modifier.fillMaxWidth()) {
        val fieldModifier = if (onClick == null) modifier else Modifier.clearAndSetSemantics {}
        TextField(
            value = query,
            onValueChange = onQueryChanged,
            modifier = fieldModifier.fillMaxWidth(),
            singleLine = true,
            enabled = onClick == null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            placeholder = { Text(placeholder) },
            leadingIcon = { Icon(painterResource(R.drawable.ic_news_search), contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChanged("") }) {
                        Icon(painterResource(R.drawable.ic_news_clear), stringResource(R.string.search_clear))
                    }
                }
            },
            shape = RoundedCornerShape(dimensionResource(R.dimen.news_corner_radius)),
            colors = TextFieldDefaults.colors(
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface,
                focusedPlaceholderColor = colors.onSurfaceVariant,
                unfocusedPlaceholderColor = colors.onSurfaceVariant,
                focusedLeadingIconColor = colors.onSurfaceVariant,
                unfocusedLeadingIconColor = colors.onSurfaceVariant,
                focusedTrailingIconColor = colors.onSurfaceVariant,
                unfocusedTrailingIconColor = colors.onSurfaceVariant,
                cursorColor = colors.primary,
                focusedContainerColor = colors.surfaceVariant,
                unfocusedContainerColor = colors.surfaceVariant,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledContainerColor = colors.surfaceVariant,
                disabledPlaceholderColor = colors.onSurfaceVariant,
                disabledLeadingIconColor = colors.onSurfaceVariant,
                disabledIndicatorColor = Color.Transparent,
            ),
        )
        if (onClick != null) {
            Box(
                Modifier.matchParentSize()
                    .clickable(role = Role.Button, onClick = onClick)
                    .semantics { contentDescription = placeholder },
            )
        }
    }
}
