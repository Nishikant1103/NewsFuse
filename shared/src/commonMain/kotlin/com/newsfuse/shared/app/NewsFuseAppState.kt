package com.newsfuse.shared.app

import com.newsfuse.app.datasource.data.News
import com.newsfuse.app.datasource.data.NewsFeed
import com.newsfuse.app.datasource.local.db.NewsDatabase
import com.newsfuse.app.datasource.local.db.entity.toNewsFeed
import com.newsfuse.app.datasource.remote.FeedDataSource
import com.newsfuse.app.datasource.remote.NewsDataSource
import com.newsfuse.app.datasource.repository.NewsFeedsRepository
import com.newsfuse.app.datasource.repository.NewsRepository
import com.newsfuse.app.datasource.repository.NewsSynchronizer
import com.newsfuse.shared.time.formatArticleDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NewsFuseAppComponent(
    database: NewsDatabase,
    feedDataSource: FeedDataSource = NewsDataSource(),
    formatDate: (String) -> String = { formatArticleDate(it) },
    private val scheduleImmediateSync: (() -> Unit)? = null,
) {
    private val newsDao = database.newsDao()
    private val feedsDao = database.feedsDao()
    private val synchronizer = NewsSynchronizer(feedDataSource, feedsDao, newsDao)

    internal val newsRepository = NewsRepository(newsDao, feedsDao, formatDate)
    internal val feedsRepository = NewsFeedsRepository(feedDataSource, feedsDao, newsDao)

    internal suspend fun synchronizeAfterSelection() {
        scheduleImmediateSync?.invoke() ?: synchronizer.synchronizeSelectedFeed()
    }

    suspend fun synchronizeNow(): Result<Unit> = synchronizer.synchronizeSelectedFeed()
}

sealed interface AddFeedStatus {
    data object Idle : AddFeedStatus
    data object Loading : AddFeedStatus
    data object Added : AddFeedStatus
    data object Invalid : AddFeedStatus
}

sealed interface RefreshStatus {
    data object Idle : RefreshStatus
    data object Loading : RefreshStatus
    data object Failed : RefreshStatus
}

class NewsFuseAppState(
    private val component: NewsFuseAppComponent,
    private val scope: CoroutineScope = MainScope(),
) {
    val news: StateFlow<Set<News>> = component.newsRepository.getLatestNews.stateIn(
        scope,
        SharingStarted.Eagerly,
        emptySet(),
    )
    val feeds: StateFlow<List<NewsFeed>> = component.feedsRepository.getAllFeeds.stateIn(
        scope,
        SharingStarted.Eagerly,
        emptyList(),
    )
    val selectedFeed: StateFlow<NewsFeed?> = component.newsRepository.getSelectedFeed()
        .map { it?.toNewsFeed() }
        .stateIn(scope, SharingStarted.Eagerly, null)

    private val _addFeedStatus = MutableStateFlow<AddFeedStatus>(AddFeedStatus.Idle)
    val addFeedStatus: StateFlow<AddFeedStatus> = _addFeedStatus

    private val _refreshStatus = MutableStateFlow<RefreshStatus>(RefreshStatus.Idle)
    val refreshStatus: StateFlow<RefreshStatus> = _refreshStatus

    fun selectFeed(id: Int) {
        scope.launch {
            component.feedsRepository.updateFeedSelection(id)
            component.synchronizeAfterSelection()
        }
    }

    fun deleteFeed(id: Int) {
        scope.launch { component.feedsRepository.deleteFeed(id) }
    }

    fun addFeed(name: String, url: String) {
        if (_addFeedStatus.value is AddFeedStatus.Loading) return
        scope.launch {
            _addFeedStatus.value = AddFeedStatus.Loading
            if (component.feedsRepository.verifyNewsFeedLink(url)) {
                component.feedsRepository.addFeedToLocalStorage(name, url)
                _addFeedStatus.value = AddFeedStatus.Added
            } else {
                _addFeedStatus.value = AddFeedStatus.Invalid
            }
        }
    }

    fun consumeAddFeedResult() {
        _addFeedStatus.value = AddFeedStatus.Idle
    }

    fun refresh() {
        if (_refreshStatus.value is RefreshStatus.Loading) return
        _refreshStatus.value = RefreshStatus.Loading
        scope.launch {
            _refreshStatus.value = if (component.synchronizeNow().isSuccess) {
                RefreshStatus.Idle
            } else {
                RefreshStatus.Failed
            }
        }
    }

    fun consumeRefreshFailure() {
        if (_refreshStatus.value is RefreshStatus.Failed) {
            _refreshStatus.value = RefreshStatus.Idle
        }
    }

    fun close() {
        scope.cancel()
    }
}
