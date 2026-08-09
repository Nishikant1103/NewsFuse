package com.newsfuse.app.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.newsfuse.app.datasource.local.db.NewsDatabaseProvider
import com.newsfuse.app.datasource.local.db.dao.FeedsDao
import com.newsfuse.app.datasource.local.db.dao.NewsDao
import com.newsfuse.app.datasource.remote.NewsDataSource
import com.newsfuse.app.datasource.repository.NewsSynchronizer


class NewsProviderWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams) {
    private val newsDao: NewsDao =
        NewsDatabaseProvider.getDatabase(context).newsDao()

    private val feedsDao: FeedsDao =
        NewsDatabaseProvider.getDatabase(context).feedsDao()
    private val newsDataSource: NewsDataSource =
        NewsDataSource()

    private val newsSynchronizer = NewsSynchronizer(
        newsDataSource = newsDataSource,
        feedsDao = feedsDao,
        newsDao = newsDao,
    )

    override suspend fun doWork(): Result {
        val result = newsSynchronizer.synchronizeSelectedFeed()
        return if (result.isSuccess) Result.success() else Result.failure()
    }
}
