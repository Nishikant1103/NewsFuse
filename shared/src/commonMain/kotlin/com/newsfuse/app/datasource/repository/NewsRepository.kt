package com.newsfuse.app.datasource.repository

import com.newsfuse.app.datasource.data.News
import com.newsfuse.app.datasource.local.db.dao.FeedsDao
import com.newsfuse.app.datasource.local.db.dao.NewsDao
import com.newsfuse.app.datasource.local.db.entity.NewsEntity
import com.newsfuse.app.datasource.local.db.entity.NewsFeedEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NewsRepository(
    private val newsDao: NewsDao,
    private val feedsDao: FeedsDao,
    private val formatDate: (String) -> String = { it },
) {
    val getLatestNews: Flow<Set<News>> = newsDao.getAllNewsEntities()
        .map { entities -> entities.map(::toNews).toSet() }

    fun getNewsById(newsId: Int): Flow<NewsEntity?> =
        newsDao.getNewsEntityById(newsId)

    fun getNews(newsId: Int): Flow<News?> =
        newsDao.getNewsEntityById(newsId).map { it?.let(::toNews) }

    fun getSelectedFeed(): Flow<NewsFeedEntity?> =
        feedsDao.getSelectedFeed()

    private fun toNews(entity: NewsEntity): News = News(
        id = entity.id,
        datePosted = formatDate(entity.datePosted),
        newsTitle = entity.newsTitle,
        newsDescription = entity.newsDescription,
        newsLink = entity.newsLink,
        newsImageLink = entity.newsImage,
    )
}
