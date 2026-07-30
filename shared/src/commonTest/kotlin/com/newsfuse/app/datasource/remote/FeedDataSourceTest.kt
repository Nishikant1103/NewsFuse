package com.newsfuse.app.datasource.remote

import com.newsfuse.app.datasource.data.RemoteNews
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class FeedDataSourceTest {
    @Test
    fun contractCanBeImplementedInCommonCode() = runTest {
        val expected = RemoteNews(null, "Title", "", "https://example.com", "")
        val dataSource = object : FeedDataSource {
            override suspend fun getNewsFromFeedUrl(
                rssFeedUrl: String,
            ): Result<Set<RemoteNews>> = Result.success(setOf(expected))
        }

        assertEquals(setOf(expected), dataSource.getNewsFromFeedUrl("feed").getOrThrow())
    }
}
