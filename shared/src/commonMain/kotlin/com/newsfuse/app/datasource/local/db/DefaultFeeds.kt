package com.newsfuse.app.datasource.local.db

import com.newsfuse.app.datasource.local.db.entity.NewsFeedEntity

internal val defaultFeeds = listOf(
    NewsFeedEntity(
        feedName = "The New York Times",
        feedUrl = "https://rss.nytimes.com/services/xml/rss/nyt/HomePage.xml",
        selected = true,
    ),
    NewsFeedEntity(
        feedName = "Süddeutsche",
        feedUrl = "https://rss.sueddeutsche.de/alles",
    ),
    NewsFeedEntity(
        feedName = "The Hindu",
        feedUrl = "https://www.thehindu.com/feeder/default.rss",
    ),
)

internal suspend fun NewsDatabase.seedDefaultFeedsIfEmpty() {
    val feedsDao = feedsDao()
    if (feedsDao.countFeeds() == 0) {
        defaultFeeds.forEach { feedsDao.insertFeedEntities(it) }
    }
}
