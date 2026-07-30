package com.newsfuse.app.datasource.remote

import com.newsfuse.app.datasource.data.RemoteNews

/**
 * Platform-independent boundary for loading RSS or Atom articles.
 */
interface FeedDataSource {
    suspend fun getNewsFromFeedUrl(rssFeedUrl: String): Result<Set<RemoteNews>>
}
