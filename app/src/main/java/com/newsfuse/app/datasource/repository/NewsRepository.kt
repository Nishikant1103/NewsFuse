package com.newsfuse.app.datasource.repository


import com.newsfuse.app.datasource.data.News
import com.newsfuse.app.datasource.local.db.dao.FeedsDao
import com.newsfuse.app.datasource.local.db.dao.NewsDao
import com.newsfuse.app.datasource.local.db.entity.NewsEntity
import com.newsfuse.app.datasource.local.db.entity.NewsFeedEntity
import com.newsfuse.app.datasource.local.db.entity.toNews
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NewsRepository(
    private val newsDao: NewsDao,
    private val feedsDao: FeedsDao,
) {
    val getLatestNews: Flow<Set<News>> = newsDao.getAllNewsEntities()
        .map { newsEntityList ->
            newsEntityList?.map { newsEntity ->
                newsEntity.toNews()
            }?.toSet() ?: emptySet()
        }

    fun getNewsById(newsId: Int): Flow<NewsEntity?> = newsDao.getNewsEntityById(newsId)

    fun getSelectedFeed(): Flow<NewsFeedEntity?> = feedsDao.getSelectedFeed()
}
