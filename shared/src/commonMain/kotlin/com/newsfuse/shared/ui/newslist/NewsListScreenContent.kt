package com.newsfuse.shared.ui.newslist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults.cardColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.newsfuse.app.core.ui.theme.LocalAppDimensions
import com.newsfuse.app.datasource.data.News

@Composable
fun NewsListScreenContent(
    newsList: Set<News>,
    selectedFeedName: String?,
    emptyStateText: String,
    paddingValues: PaddingValues,
    onNewsItemClicked: (newsId: Int) -> Unit,
) {
    if (newsList.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .wrapContentSize(Alignment.Center),
        ) {
            Text(
                text = emptyStateText,
                modifier = Modifier.padding(LocalAppDimensions.dimen8),
            )
        }
        return
    }

    LazyColumn(
        state = rememberLazyListState(),
        modifier = Modifier.padding(paddingValues),
    ) {
        items(
            items = newsList.toList(),
            key = { news -> news.id },
        ) { news ->
            NewsListItem(
                news = news,
                selectedFeedName = selectedFeedName,
                onNewsItemClicked = onNewsItemClicked,
            )
        }
    }
}

@Composable
private fun NewsListItem(
    news: News,
    selectedFeedName: String?,
    onNewsItemClicked: (newsId: Int) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(
                horizontal = LocalAppDimensions.dimen16,
                vertical = LocalAppDimensions.dimen8,
            )
            .clickable { onNewsItemClicked(news.id) },
        colors = cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Text(
            text = news.newsTitle,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(LocalAppDimensions.dimen16),
            textAlign = TextAlign.Start,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "${selectedFeedName.orEmpty()} | ${news.datePosted.orEmpty()}",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier
                .fillMaxWidth()
                .padding(LocalAppDimensions.dimen16),
            textAlign = TextAlign.Right,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
