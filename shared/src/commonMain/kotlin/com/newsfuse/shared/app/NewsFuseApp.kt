package com.newsfuse.shared.app

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.newsfuse.app.datasource.data.News
import com.newsfuse.shared.ui.about.AboutScreenContent
import com.newsfuse.shared.ui.addfeed.AddFeedContent
import com.newsfuse.shared.ui.addfeed.AddFeedStrings
import com.newsfuse.shared.ui.newsdetail.NewsDetailContent
import com.newsfuse.shared.ui.newsfeeds.NewsFeedsContent
import com.newsfuse.shared.ui.newsfeeds.NewsFeedsStrings
import com.newsfuse.shared.ui.newslist.NewsListScreenContent
import com.newsfuse.shared.generated.resources.Res
import com.newsfuse.shared.generated.resources.about_icon_description
import com.newsfuse.shared.generated.resources.about_title
import com.newsfuse.shared.generated.resources.add_feed_button
import com.newsfuse.shared.generated.resources.add_feed_help
import com.newsfuse.shared.generated.resources.add_feed_icon_description
import com.newsfuse.shared.generated.resources.add_feed_invalid_url
import com.newsfuse.shared.generated.resources.add_feed_name_label
import com.newsfuse.shared.generated.resources.add_feed_url_label
import com.newsfuse.shared.generated.resources.aggregator_note
import com.newsfuse.shared.generated.resources.app_name
import com.newsfuse.shared.generated.resources.back_action
import com.newsfuse.shared.generated.resources.cancel_action
import com.newsfuse.shared.generated.resources.confirm_action
import com.newsfuse.shared.generated.resources.contact_email
import com.newsfuse.shared.generated.resources.delete_feed_confirmation
import com.newsfuse.shared.generated.resources.delete_feed_icon_description
import com.newsfuse.shared.generated.resources.developer_name
import com.newsfuse.shared.generated.resources.feed_added
import com.newsfuse.shared.generated.resources.feeds_icon_description
import com.newsfuse.shared.generated.resources.feeds_empty_state
import com.newsfuse.shared.generated.resources.go_to_article
import com.newsfuse.shared.generated.resources.invalid_feed
import com.newsfuse.shared.generated.resources.internet_connection_restored
import com.newsfuse.shared.generated.resources.ic_add
import com.newsfuse.shared.generated.resources.ic_about
import com.newsfuse.shared.generated.resources.ic_back
import com.newsfuse.shared.generated.resources.ic_delete
import com.newsfuse.shared.generated.resources.ic_feeds
import com.newsfuse.shared.generated.resources.ic_open_article
import com.newsfuse.shared.generated.resources.ic_select_feed
import com.newsfuse.shared.generated.resources.no_selected_feed_empty_state
import com.newsfuse.shared.generated.resources.no_internet_connection
import com.newsfuse.shared.generated.resources.open_article_icon_description
import com.newsfuse.shared.generated.resources.refresh_failed
import com.newsfuse.shared.generated.resources.select_feed_icon_description
import com.newsfuse.shared.generated.resources.website_url
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.painterResource

data class NewsFuseStrings(
    val appName: String,
    val backAction: String,
    val emptyNews: String,
    val goToArticle: String,
    val addFeed: AddFeedStrings,
    val feeds: NewsFeedsStrings,
    val feedAdded: String,
    val invalidFeed: String,
    val refreshFailed: String,
    val connectionRestored: String,
    val noInternetConnection: String,
    val aboutTitle: String,
    val developerName: String,
    val contactEmail: String,
    val websiteUrl: String,
    val aggregatorNote: String,
    val addFeedIconDescription: String,
    val selectFeedIconDescription: String,
    val deleteFeedIconDescription: String,
    val openArticleIconDescription: String,
    val feedsIconDescription: String,
    val aboutIconDescription: String,
)

sealed interface NewsFuseRoute {
    data object NewsList : NewsFuseRoute
    data class NewsDetail(val news: News) : NewsFuseRoute
    data object Feeds : NewsFuseRoute
    data object AddFeed : NewsFuseRoute
    data object About : NewsFuseRoute
}

class NewsFuseNavigator {
    private val routes = mutableStateListOf<NewsFuseRoute>(NewsFuseRoute.NewsList)
    val current: NewsFuseRoute get() = routes.last()
    val canGoBack: Boolean get() = routes.size > 1

    fun navigate(route: NewsFuseRoute) {
        routes.add(route)
    }

    fun back(): Boolean {
        if (!canGoBack) return false
        routes.removeAt(routes.lastIndex)
        return true
    }

    fun showNewsList() {
        routes.clear()
        routes.add(NewsFuseRoute.NewsList)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsFuseApp(
    state: NewsFuseAppState,
    onOpenUrl: (String) -> Unit,
    isConnected: Boolean? = null,
    navigator: NewsFuseNavigator = remember { NewsFuseNavigator() },
) {
    val strings = newsFuseStrings()
    val route = navigator.current
    val news by state.news.collectAsState()
    val feeds by state.feeds.collectAsState()
    val selectedFeed by state.selectedFeed.collectAsState()
    val addFeedStatus by state.addFeedStatus.collectAsState()
    val refreshStatus by state.refreshStatus.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var previousConnection by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) { state.refresh() }
    LaunchedEffect(isConnected) {
        val connected = isConnected ?: return@LaunchedEffect
        if (connected != previousConnection) {
            snackbar.showSnackbar(
                if (connected) strings.connectionRestored else strings.noInternetConnection,
            )
            previousConnection = connected
        }
    }
    LaunchedEffect(addFeedStatus) {
        when (addFeedStatus) {
            AddFeedStatus.Added -> {
                snackbar.showSnackbar(strings.feedAdded)
                if (navigator.current is NewsFuseRoute.AddFeed) navigator.back()
                state.consumeAddFeedResult()
            }
            AddFeedStatus.Invalid -> {
                snackbar.showSnackbar(strings.invalidFeed)
                state.consumeAddFeedResult()
            }
            else -> Unit
        }
    }
    LaunchedEffect(refreshStatus) {
        if (refreshStatus is RefreshStatus.Failed) {
            snackbar.showSnackbar(strings.refreshFailed)
            state.consumeRefreshFailure()
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(strings.appName) },
                    navigationIcon = {
                        if (navigator.canGoBack) {
                            IconButton(onClick = { navigator.back() }) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_back),
                                    contentDescription = strings.backAction,
                                )
                            }
                        }
                    },
                    actions = {
                        if (route is NewsFuseRoute.NewsList) {
                            IconButton(onClick = { navigator.navigate(NewsFuseRoute.Feeds) }) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_feeds),
                                    contentDescription = strings.feedsIconDescription,
                                )
                            }
                            IconButton(onClick = { navigator.navigate(NewsFuseRoute.About) }) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_about),
                                    contentDescription = strings.aboutIconDescription,
                                )
                            }
                        }
                    },
                )
                if (refreshStatus is RefreshStatus.Loading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when (val current = route) {
            NewsFuseRoute.NewsList -> NewsListScreenContent(
                newsList = news,
                selectedFeedName = selectedFeed?.feedName,
                emptyStateText = strings.emptyNews,
                paddingValues = padding,
                onNewsItemClicked = { navigator.navigate(NewsFuseRoute.NewsDetail(it)) },
            )
            is NewsFuseRoute.NewsDetail -> NewsDetailContent(
                newsDetail = current.news,
                paddingValues = padding,
                goToArticleText = strings.goToArticle,
                openArticleIcon = { onClick ->
                    IconButton(onClick = onClick) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_open_article),
                            contentDescription = strings.openArticleIconDescription,
                        )
                    }
                },
                onOpenInBrowser = onOpenUrl,
            )
            NewsFuseRoute.Feeds -> NewsFeedsContent(
                feeds = feeds,
                paddingValues = padding,
                strings = strings.feeds,
                onDeleteFeed = state::deleteFeed,
                onSelectFeed = { id ->
                    state.selectFeed(id)
                    navigator.showNewsList()
                },
                onAddFeed = { navigator.navigate(NewsFuseRoute.AddFeed) },
                addIcon = {
                    Icon(
                        painter = painterResource(Res.drawable.ic_add),
                        contentDescription = strings.addFeedIconDescription,
                    )
                },
                selectIcon = {
                    Icon(
                        painter = painterResource(Res.drawable.ic_select_feed),
                        contentDescription = strings.selectFeedIconDescription,
                    )
                },
                deleteIcon = {
                    Icon(
                        painter = painterResource(Res.drawable.ic_delete),
                        contentDescription = strings.deleteFeedIconDescription,
                    )
                },
            )
            NewsFuseRoute.AddFeed -> AddFeedContent(
                paddingValues = padding,
                strings = strings.addFeed,
                loading = addFeedStatus is AddFeedStatus.Loading,
                onSubmit = state::addFeed,
            )
            NewsFuseRoute.About -> AboutScreenContent(
                paddingValues = padding,
                title = strings.aboutTitle,
                developerName = strings.developerName,
                contactEmail = strings.contactEmail,
                websiteUrl = strings.websiteUrl,
                aggregatorNote = strings.aggregatorNote,
            )
        }
    }
}

@Composable
private fun newsFuseStrings() = NewsFuseStrings(
    appName = stringResource(Res.string.app_name),
    backAction = stringResource(Res.string.back_action),
    emptyNews = stringResource(Res.string.no_selected_feed_empty_state),
    goToArticle = stringResource(Res.string.go_to_article),
    addFeed = AddFeedStrings(
        help = stringResource(Res.string.add_feed_help),
        nameLabel = stringResource(Res.string.add_feed_name_label),
        urlLabel = stringResource(Res.string.add_feed_url_label),
        invalidUrl = stringResource(Res.string.add_feed_invalid_url),
        addButton = stringResource(Res.string.add_feed_button),
    ),
    feeds = NewsFeedsStrings(
        emptyState = stringResource(Res.string.feeds_empty_state),
        deleteConfirmation = stringResource(Res.string.delete_feed_confirmation),
        confirm = stringResource(Res.string.confirm_action),
        cancel = stringResource(Res.string.cancel_action),
    ),
    feedAdded = stringResource(Res.string.feed_added),
    invalidFeed = stringResource(Res.string.invalid_feed),
    refreshFailed = stringResource(Res.string.refresh_failed),
    connectionRestored = stringResource(Res.string.internet_connection_restored),
    noInternetConnection = stringResource(Res.string.no_internet_connection),
    aboutTitle = stringResource(Res.string.about_title),
    developerName = stringResource(Res.string.developer_name),
    contactEmail = stringResource(Res.string.contact_email),
    websiteUrl = stringResource(Res.string.website_url),
    aggregatorNote = stringResource(Res.string.aggregator_note),
    addFeedIconDescription = stringResource(Res.string.add_feed_icon_description),
    selectFeedIconDescription = stringResource(Res.string.select_feed_icon_description),
    deleteFeedIconDescription = stringResource(Res.string.delete_feed_icon_description),
    openArticleIconDescription = stringResource(Res.string.open_article_icon_description),
    feedsIconDescription = stringResource(Res.string.feeds_icon_description),
    aboutIconDescription = stringResource(Res.string.about_icon_description),
)
