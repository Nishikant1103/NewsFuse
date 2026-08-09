package com.newsfuse.app.core

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.newsfuse.app.core.NewsApplication.Companion.IMMEDIATE_NEWS_SYNC
import com.newsfuse.app.datasource.local.db.NewsDatabase
import com.newsfuse.app.datasource.local.db.NewsDatabaseProvider
import com.newsfuse.app.workers.NewsProviderWorker
import com.newsfuse.shared.app.NewsFuseAppComponent

/**
 * Injector is a simple service locator for providing dependencies throughout the app.
 *
 * Creates the shared application component and supplies Android-only adapters.
 **/
class Injector {
    companion object {

        private fun getNewsDatabase(context: Context): NewsDatabase {
            return NewsDatabaseProvider.getDatabase(context)
        }

        private fun scheduleImmediateSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = OneTimeWorkRequestBuilder<NewsProviderWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                IMMEDIATE_NEWS_SYNC,
                ExistingWorkPolicy.REPLACE,
                request,
            )
        }

        fun getAppComponent(context: Context): NewsFuseAppComponent = NewsFuseAppComponent(
            database = getNewsDatabase(context),
            scheduleImmediateSync = { scheduleImmediateSync(context) },
        )
    }
}
