package com.example.newsapp.core.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource

@Composable
fun NewsTheme(content: @Composable () -> Unit) {
    val base = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    MaterialTheme(
        colorScheme = base.copy(
            primary = colorResource(R.color.news_accent),
            background = colorResource(R.color.news_background),
            surface = colorResource(R.color.news_background),
            surfaceVariant = colorResource(R.color.news_surface),
            onBackground = colorResource(R.color.news_text),
            onSurface = colorResource(R.color.news_text),
            onSurfaceVariant = colorResource(R.color.news_secondary),
        ),
        content = content,
    )
}
