package com.newsfuse.app.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.newsfuse.shared.ui.theme.NewsFuseThemeContent

@Composable
fun NewsFuseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable() () -> Unit
) {
    NewsFuseThemeContent(
        darkTheme = darkTheme,
        typography = AppTypography,
        content = content,
    )
}
