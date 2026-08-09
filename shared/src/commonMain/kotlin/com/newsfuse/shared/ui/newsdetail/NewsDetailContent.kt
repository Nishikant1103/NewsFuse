package com.newsfuse.shared.ui.newsdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.newsfuse.app.core.ui.theme.LocalAppDimensions
import com.newsfuse.app.datasource.data.News
import com.newsfuse.shared.url.normalizeExternalUrl
import coil3.compose.AsyncImage

@Composable
fun NewsDetailContent(
    newsDetail: News?,
    paddingValues: PaddingValues,
    goToArticleText: String,
    openArticleIcon: @Composable (onClick: () -> Unit) -> Unit,
    onOpenInBrowser: (String) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(LocalAppDimensions.dimen16),
            elevation = CardDefaults.cardElevation(LocalAppDimensions.dimen2),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = newsDetail?.newsTitle.orEmpty(),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(LocalAppDimensions.dimen16),
                    textAlign = TextAlign.Start,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = newsDetail?.newsDescription.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = LocalAppDimensions.dimen16),
                    textAlign = TextAlign.Start,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                newsDetail?.newsImageLink
                    ?.takeIf(String::isNotEmpty)
                    ?.let { imageUrl ->
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    vertical = LocalAppDimensions.dimen16,
                                    horizontal = LocalAppDimensions.dimen4,
                                ),
                            alignment = Alignment.Center,
                        )
                    }

                Spacer(modifier = Modifier.weight(1f))

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    newsDetail?.newsLink
                        ?.let(::normalizeExternalUrl)
                        ?.let { newsLink ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center,
                            ) {
                                openArticleIcon {
                                    onOpenInBrowser(newsLink)
                                }
                            }
                            Text(
                                text = goToArticleText,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(LocalAppDimensions.dimen2),
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    Text(
                        text = newsDetail?.datePosted.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(LocalAppDimensions.dimen16),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
