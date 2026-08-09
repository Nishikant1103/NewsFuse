package com.newsfuse.app.datasource.repository

import com.newsfuse.app.datasource.data.RemoteNews
import com.newsfuse.app.datasource.local.db.dao.FeedsDao
import com.newsfuse.app.datasource.local.db.dao.NewsDao
import com.newsfuse.app.datasource.local.db.entity.NewsEntity
import com.newsfuse.app.datasource.local.db.entity.NewsFeedEntity
import com.newsfuse.app.datasource.remote.FeedDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RepositoryTest {
    @Test
    fun synchronizerReplacesNewsFromSelectedFeed() = runTest {
        val feeds = FakeFeedsDao(
            NewsFeedEntity(id = 7, feedName = "Example", feedUrl = "https://example.com/rss", selected = true),
        )
        val news = FakeNewsDao()
        val remote = RemoteNews(
            datePosted = "date",
            newsTitle = "title",
            newsDescription = "description",
            newsLink = "https://example.com/article",
            newsImageLink = "https://example.com/image.jpg",
        )

        val result = NewsSynchronizer(FakeFeedDataSource(setOf(remote)), feeds, news)
            .synchronizeSelectedFeed()

        assertTrue(result.isSuccess)
        assertEquals("title", news.entities.value.single().newsTitle)
        assertEquals("https://example.com/image.jpg", news.entities.value.single().newsImage)
    }

    @Test
    fun deletingSelectedFeedAlsoClearsItsNews() = runTest {
        val selected = NewsFeedEntity(
            id = 3,
            feedName = "Selected",
            feedUrl = "https://example.com/rss",
            selected = true,
        )
        val feeds = FakeFeedsDao(selected)
        val news = FakeNewsDao(listOf(NewsEntity(id = 1, newsTitle = "old")))
        val repository = NewsFeedsRepository(FakeFeedDataSource(emptySet()), feeds, news)

        repository.deleteFeed(selected.id)

        assertTrue(news.entities.value.isEmpty())
        assertTrue(feeds.feeds.value.isEmpty())
    }
}

private class FakeFeedDataSource(
    private val articles: Set<RemoteNews>,
) : FeedDataSource {
    override suspend fun getNewsFromFeedUrl(rssFeedUrl: String): Result<Set<RemoteNews>> =
        Result.success(articles)
}

private class FakeFeedsDao(vararg initial: NewsFeedEntity) : FeedsDao {
    val feeds = MutableStateFlow(initial.toList())

    override suspend fun insertFeedEntities(newsFeedEntity: NewsFeedEntity) {
        feeds.value += newsFeedEntity
    }

    override fun getAllFeedEntities(): Flow<List<NewsFeedEntity>> = feeds
    override suspend fun countFeeds(): Int = feeds.value.size
    override fun getSelectedFeed(): Flow<NewsFeedEntity?> =
        MutableStateFlow(feeds.value.firstOrNull { it.selected })

    override suspend fun deleteFeedById(id: Int) {
        feeds.value = feeds.value.filterNot { it.id == id }
    }

    override fun getFeedById(id: Int): Flow<NewsFeedEntity?> =
        MutableStateFlow(feeds.value.firstOrNull { it.id == id })

    override suspend fun updateSelection(id: Int) {
        feeds.value = feeds.value.map { it.copy(selected = it.id == id) }
    }
}

private class FakeNewsDao(
    initial: List<NewsEntity> = emptyList(),
) : NewsDao {
    val entities = MutableStateFlow(initial)

    override fun getAllNewsEntities(): Flow<List<NewsEntity>> = entities

    override suspend fun deleteAllNewsEntities() {
        entities.value = emptyList()
    }

    override suspend fun insertNewsEntities(newsList: List<NewsEntity>) {
        entities.value += newsList
    }

    override fun getNewsEntityById(newsId: Int): Flow<NewsEntity?> =
        MutableStateFlow(entities.value.firstOrNull { it.id == newsId })

    override suspend fun refreshNewsEntities(newsList: List<NewsEntity>) {
        entities.value = newsList
    }
}
