package com.newsfuse.app.view.about

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.newsfuse.app.R
import com.newsfuse.shared.ui.about.AboutScreenContent

@Composable
fun AboutScreen(paddingValues: PaddingValues) {
    AboutScreenContent(
        paddingValues = paddingValues,
        title = stringResource(R.string.about_title),
        developerName = stringResource(R.string.developer_name),
        contactEmail = stringResource(R.string.contact_email),
        websiteUrl = stringResource(R.string.website_url),
        aggregatorNote = stringResource(R.string.news_aggregator_note),
    )
}
