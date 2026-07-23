package com.newsfuse.app.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import com.newsfuse.app.datasource.data.News
import com.newsfuse.app.datasource.local.db.NewsDatabase
import com.newsfuse.app.datasource.local.db.dao.FeedsDao
import com.newsfuse.app.datasource.local.db.dao.NewsDao
import com.newsfuse.app.datasource.local.db.entity.NewsEntity
import com.newsfuse.app.datasource.remote.NewsDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext


class NewsProviderWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {
    private val newsDao: NewsDao =
        NewsDatabase.getDatabase(context).newsDao()

    private val feedsDao: FeedsDao =
        NewsDatabase.getDatabase(context).feedsDao()
    private val newsDataSource: NewsDataSource =
        NewsDataSource()

    override suspend fun doWork(): Result {
        return try {
            val feedUrl = feedsDao
                .getSelectedFeed()
                .first()
                ?.feedUrl

            if (feedUrl.isNullOrBlank()) {
                return Result.failure()
            }

            val newsResult = newsDataSource.getNewsFromFeedUrl(feedUrl)

            if (!newsResult.isSuccess) return Result.failure()
            val news = newsResult.getOrNull().orEmpty()
            val entities = news.map { item ->
                NewsEntity(
                    datePosted = item.datePosted ?: "",
                    newsTitle = item.newsTitle,
                    newsDescription = item.newsDescription,
                    newsLink = item.newsLink,
                    newsImage = item.newsImageLink
                )
            }

            newsDao.refreshNewsEntities(entities)

            Result.success()

        } catch (e: Exception) {

            val errorData = Data.Builder()
                .putString("error_message", e.message)
                .build()

            Result.failure(errorData)
        }
    }
}
