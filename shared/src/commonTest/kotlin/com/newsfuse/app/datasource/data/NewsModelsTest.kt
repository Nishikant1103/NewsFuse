package com.newsfuse.app.datasource.data

import kotlin.test.Test
import kotlin.test.assertEquals

class NewsModelsTest {
    @Test
    fun newsRetainsFeedValuesAcrossPlatforms() {
        val article = RemoteNews(
            datePosted = "2026-07-29",
            newsTitle = "A title",
            newsDescription = "A description",
            newsLink = "https://example.com/article",
            newsImageLink = "https://example.com/image.jpg",
        )

        assertEquals("A title", article.newsTitle)
        assertEquals("https://example.com/article", article.newsLink)
    }
}
