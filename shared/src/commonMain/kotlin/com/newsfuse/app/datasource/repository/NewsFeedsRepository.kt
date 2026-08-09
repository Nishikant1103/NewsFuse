package com.newsfuse.app.datasource.repository

import com.newsfuse.app.datasource.data.NewsFeed
import com.newsfuse.app.datasource.local.db.dao.FeedsDao
import com.newsfuse.app.datasource.local.db.dao.NewsDao
import com.newsfuse.app.datasource.local.db.entity.NewsFeedEntity
import com.newsfuse.app.datasource.local.db.entity.toNewsFeed
import com.newsfuse.app.datasource.remote.FeedDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class NewsFeedsRepository(
    private val newsDataSource: FeedDataSource,
    private val feedsDao: FeedsDao,
    private val newsDao: NewsDao,
    private val scheduleImmediateSync: () -> Unit = {},
) {
    suspend fun verifyNewsFeedLink(url: String): Boolean =
        newsDataSource.getNewsFromFeedUrl(url)
            .getOrNull()
            ?.isNotEmpty() == true

    suspend fun addFeedToLocalStorage(name: String, url: String) {
        feedsDao.insertFeedEntities(
            NewsFeedEntity(
                feedName = name,
                feedUrl = url,
            ),
        )
    }

    val getAllFeeds: Flow<List<NewsFeed>> = feedsDao.getAllFeedEntities()
        .map { entities -> entities.map(NewsFeedEntity::toNewsFeed) }

    suspend fun updateFeedSelection(feedId: Int) {
        feedsDao.updateSelection(feedId)
    }

    fun startImmediateSync() {
        scheduleImmediateSync()
    }

    suspend fun deleteFeed(id: Int) {
        if (feedsDao.getFeedById(id).first()?.selected == true) {
            newsDao.deleteAllNewsEntities()
        }
        feedsDao.deleteFeedById(id)
    }
}
