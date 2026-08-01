package com.newsfuse.shared.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.window.ComposeUIViewController
import com.newsfuse.shared.ui.about.AboutScreenContent
import com.newsfuse.shared.ui.theme.NewsFuseThemeContent

fun MainViewController() = ComposeUIViewController {
    NewsFuseThemeContent {
        AboutScreenContent(
            paddingValues = PaddingValues(),
            title = "About NewsFuse",
            developerName = "Nishikant Choudhary",
            contactEmail = "Contact: newsfuse.app@gmail.com",
            websiteUrl = "https://github.com/nishikantchoudhary/NewsFuse",
            aggregatorNote = "NewsFuse aggregates content from RSS and Atom feeds.",
        )
    }
}
