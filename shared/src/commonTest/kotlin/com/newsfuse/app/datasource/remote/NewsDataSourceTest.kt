package com.newsfuse.app.datasource.remote

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NewsDataSourceTest {
    private val dataSource = NewsDataSource()

    @Test
    fun parsesRssItemWithMediaImage() = runTest {
        val articles = dataSource.parse(
            """
            <rss version="2.0" xmlns:media="http://search.yahoo.com/mrss/">
              <channel>
                <title>Example</title>
                <link>https://example.com</link>
                <description>Example feed</description>
                <item>
                  <title>RSS title</title>
                  <link>https://example.com/rss-story</link>
                  <description><![CDATA[<p>RSS <strong>description</strong></p>]]></description>
                  <pubDate>Wed, 29 Jul 2026 10:00:00 +0000</pubDate>
                  <media:content url="https://example.com/rss.jpg" type="image/jpeg"/>
                </item>
              </channel>
            </rss>
            """.trimIndent(),
        )

        val article = articles.single()
        assertEquals("RSS title", article.newsTitle)
        assertEquals("RSS description", article.newsDescription)
        assertEquals("https://example.com/rss-story", article.newsLink)
        assertEquals("https://example.com/rss.jpg", article.newsImageLink)
    }

    @Test
    fun parsesAtomEntryAndPrefersAlternateLink() = runTest {
        val articles = dataSource.parse(
            """
            <feed xmlns="http://www.w3.org/2005/Atom">
              <title>Example Atom</title>
              <id>https://example.com/</id>
              <updated>2026-07-29T10:00:00Z</updated>
              <entry>
                <title>Atom title</title>
                <id>https://example.com/atom-story</id>
                <updated>2026-07-29T10:00:00Z</updated>
                <link rel="related" href="https://example.com/preview"/>
                <link rel="alternate" href="https://example.com/atom-story"/>
                <summary>Atom summary</summary>
              </entry>
            </feed>
            """.trimIndent(),
        )

        val article = articles.single()
        assertEquals("Atom title", article.newsTitle)
        assertEquals("https://example.com/atom-story", article.newsLink)
        assertTrue(article.newsDescription.contains("Atom summary"))
    }
}
