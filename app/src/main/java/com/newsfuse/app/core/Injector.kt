package com.newsfuse.app.core

import android.content.Context
import com.newsfuse.app.datasource.local.db.NewsDatabase
import com.newsfuse.app.datasource.local.db.NewsDatabaseProvider
import com.newsfuse.app.datasource.local.db.dao.FeedsDao
import com.newsfuse.app.datasource.local.db.dao.NewsDao
import com.newsfuse.app.datasource.remote.NewsDataSource
import com.newsfuse.app.datasource.repository.NewsFeedsRepository
import com.newsfuse.app.datasource.repository.NewsRepository
import com.newsfuse.app.view.addfeed.AddFeedViewModel
import com.newsfuse.app.view.newsdetail.NewsDetailViewModel
import com.newsfuse.app.view.newsfeeds.NewsFeedsViewModel
import com.newsfuse.app.view.newslist.NewsListViewModel

/**
 * Injector is a simple service locator for providing dependencies throughout the app.
 *
 * This class provides static methods to create and retrieve instances of repositories,
 * DAOs, databases, data sources, and ViewModels. It is used to manually wire dependencies
 * without a dependency injection framework.
 *
 * Usage:
 *   - Call the static methods to obtain ViewModels or repositories, passing the required Context.
 *   - Example: val viewModel = Injector.getNewsListViewModel(context)
 **/
class Injector {
    companion object {

        private fun getNewsDatabase(context: Context): NewsDatabase {
            return NewsDatabaseProvider.getDatabase(context)
        }

        private fun getNewsDao(context: Context): NewsDao {
            return getNewsDatabase(context).newsDao()
        }

        private fun getNewsRepository(context: Context): NewsRepository {
            return NewsRepository(
                newsDao = getNewsDao(context),
                feedsDao = getFeedsDao(context)
            )
        }

        fun getNewsListViewModel(context: Context): NewsListViewModel {
            return NewsListViewModel(getNewsRepository(context))
        }

        fun getNewsDetailViewModel(context: Context): NewsDetailViewModel {
            return NewsDetailViewModel(getNewsRepository(context))
        }

        private fun getFeedsDao(context: Context): FeedsDao {
            return getNewsDatabase(context).feedsDao()
        }

        private fun getNewsDataSource(): NewsDataSource {
            return NewsDataSource()
        }

        private fun getNewsFeedRepository(context: Context): NewsFeedsRepository {
            return NewsFeedsRepository(
                newsDataSource = getNewsDataSource(),
                feedsDao = getFeedsDao(context),
                newsDao = getNewsDao(context),
                context = context
            )
        }

        fun getAddFeedViewModel(context: Context): AddFeedViewModel {
            return AddFeedViewModel(getNewsFeedRepository(context))
        }

        fun getNewsFeedsViewModel(context: Context): NewsFeedsViewModel {
            return NewsFeedsViewModel(getNewsFeedRepository(context))
        }
    }
}
