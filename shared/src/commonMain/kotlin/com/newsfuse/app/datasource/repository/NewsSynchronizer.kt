package com.newsfuse.app.datasource.repository

import com.newsfuse.app.datasource.local.db.dao.FeedsDao
import com.newsfuse.app.datasource.local.db.dao.NewsDao
import com.newsfuse.app.datasource.local.db.entity.NewsEntity
import com.newsfuse.app.datasource.remote.FeedDataSource
import kotlinx.coroutines.flow.first

class NewsSynchronizer(
    private val newsDataSource: FeedDataSource,
    private val feedsDao: FeedsDao,
    private val newsDao: NewsDao,
) {
    suspend fun synchronizeSelectedFeed(): Result<Unit> = runCatching {
        val feedUrl = feedsDao.getSelectedFeed().first()?.feedUrl
            ?: error("No news feed is selected")
        val remoteNews = newsDataSource.getNewsFromFeedUrl(feedUrl).getOrThrow()
        val entities = remoteNews.map { article ->
            NewsEntity(
                datePosted = article.datePosted.orEmpty(),
                newsTitle = article.newsTitle,
                newsDescription = article.newsDescription,
                newsLink = article.newsLink,
                newsImage = article.newsImageLink,
            )
        }
        newsDao.refreshNewsEntities(entities)
    }
}
