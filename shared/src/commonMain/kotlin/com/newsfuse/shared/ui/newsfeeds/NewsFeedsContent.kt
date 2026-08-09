package com.newsfuse.shared.ui.newsfeeds

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.newsfuse.app.core.ui.theme.LocalAppDimensions
import com.newsfuse.app.datasource.data.NewsFeed

data class NewsFeedsStrings(
    val emptyState: String,
    val deleteConfirmation: String,
    val confirm: String,
    val cancel: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsFeedsContent(
    feeds: List<NewsFeed>,
    paddingValues: PaddingValues,
    strings: NewsFeedsStrings,
    onDeleteFeed: (Int) -> Unit,
    onSelectFeed: (Int) -> Unit,
    onAddFeed: () -> Unit,
    addIcon: @Composable () -> Unit,
    selectIcon: @Composable () -> Unit,
    deleteIcon: @Composable () -> Unit,
) {
    var feedPendingDeletion by remember { mutableStateOf<Int?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
    ) {
        if (feeds.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = strings.emptyState,
                    modifier = Modifier.padding(LocalAppDimensions.dimen8),
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(feeds, key = NewsFeed::id) { feed ->
                    SwipeableFeedItem(
                        feed = feed,
                        onSelect = { onSelectFeed(feed.id) },
                        onDelete = { feedPendingDeletion = feed.id },
                        selectIcon = selectIcon,
                        deleteIcon = deleteIcon,
                    )
                }
            }
        }

        FloatingActionButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(LocalAppDimensions.dimen32),
            onClick = onAddFeed,
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            content = addIcon,
        )
    }

    feedPendingDeletion?.let { feedId ->
        BasicAlertDialog(onDismissRequest = { feedPendingDeletion = null }) {
            Surface(
                modifier = Modifier.wrapContentWidth().wrapContentHeight(),
                shape = MaterialTheme.shapes.large,
                tonalElevation = AlertDialogDefaults.TonalElevation,
            ) {
                Column(modifier = Modifier.padding(LocalAppDimensions.dimen16)) {
                    Text(strings.deleteConfirmation)
                    Spacer(modifier = Modifier.height(LocalAppDimensions.dimen32))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        TextButton(
                            onClick = {
                                feedPendingDeletion = null
                                onDeleteFeed(feedId)
                            },
                        ) { Text(strings.confirm) }
                        Spacer(modifier = Modifier.weight(1f))
                        TextButton(onClick = { feedPendingDeletion = null }) {
                            Text(strings.cancel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeableFeedItem(
    feed: NewsFeed,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
    selectIcon: @Composable () -> Unit,
    deleteIcon: @Composable () -> Unit,
) {
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> onSelect()
                SwipeToDismissBoxValue.EndToStart -> onDelete()
                SwipeToDismissBoxValue.Settled -> Unit
            }
            true
        },
    )
    LaunchedEffect(state.currentValue) {
        if (state.currentValue != SwipeToDismissBoxValue.Settled) state.reset()
    }

    SwipeToDismissBox(
        state = state,
        modifier = Modifier.fillMaxWidth(),
        backgroundContent = {
            when (state.dismissDirection) {
                SwipeToDismissBoxValue.StartToEnd -> ActionBackground(
                    alignment = Alignment.CenterStart,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    content = selectIcon,
                )
                SwipeToDismissBoxValue.EndToStart -> ActionBackground(
                    alignment = Alignment.CenterEnd,
                    color = MaterialTheme.colorScheme.errorContainer,
                    content = deleteIcon,
                )
                SwipeToDismissBoxValue.Settled -> Unit
            }
        },
    ) {
        ListItem(headlineContent = { FeedCard(feed) })
    }
}

@Composable
private fun ActionBackground(
    alignment: Alignment,
    color: androidx.compose.ui.graphics.Color,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize().background(color).padding(LocalAppDimensions.dimen16),
        contentAlignment = alignment,
    ) { content() }
}

@Composable
private fun FeedCard(feed: NewsFeed) {
    Card(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
        border = if (feed.selected) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary) else null,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        val color = MaterialTheme.colorScheme.onSurfaceVariant
        Text(
            text = feed.feedName,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth().padding(LocalAppDimensions.dimen16),
            color = color,
        )
        Text(
            text = feed.feedUrl,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.fillMaxWidth().padding(LocalAppDimensions.dimen16),
            color = color,
        )
    }
}
