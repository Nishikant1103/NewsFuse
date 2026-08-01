package com.newsfuse.app.view.newslist

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.newsfuse.app.R
import com.newsfuse.app.core.Injector
import com.newsfuse.shared.ui.newslist.NewsListScreenContent

@Composable
fun NewsListScreen(
    paddingValues: PaddingValues,
    onNewsItemClicked: (newsId: Int) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel = remember { Injector.getNewsListViewModel(context) }
    val newsList by viewModel.getLatestNewsSet.collectAsState()
    val selectedFeed by viewModel.getSelectedFeed.collectAsState()

    NewsListScreenContent(
        newsList = newsList,
        selectedFeedName = selectedFeed?.feedName,
        emptyStateText = stringResource(R.string.no_selected_feed_empty_state_text),
        paddingValues = paddingValues,
        onNewsItemClicked = onNewsItemClicked,
    )
}
