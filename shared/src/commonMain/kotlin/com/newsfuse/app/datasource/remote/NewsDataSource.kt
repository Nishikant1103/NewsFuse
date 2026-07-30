package com.newsfuse.app.datasource.remote

import com.newsfuse.app.datasource.data.RemoteNews
import com.fleeksoft.ksoup.Ksoup
import com.prof18.rssparser.RssParser
import com.prof18.rssparser.model.RssItem

class NewsDataSource(
    private val parser: RssParser = RssParser(),
) : FeedDataSource {

    override suspend fun getNewsFromFeedUrl(
        rssFeedUrl: String,
    ): Result<Set<RemoteNews>> = runCatching {
        parser.getRssChannel(rssFeedUrl).items.toRemoteNews().also { articles ->
            check(articles.isNotEmpty()) {
                "No news items found in the feed: $rssFeedUrl"
            }
        }
    }

    internal suspend fun parse(xml: String): Set<RemoteNews> =
        parser.parse(xml).items.toRemoteNews()

    private fun List<RssItem>.toRemoteNews(): Set<RemoteNews> =
        map { item ->
            RemoteNews(
                datePosted = item.pubDate,
                newsTitle = item.title.orEmpty(),
                newsDescription = htmlToText(
                    item.content
                    ?.takeIf(String::isNotBlank)
                    ?: item.description.orEmpty(),
                ),
                newsLink = item.link.orEmpty(),
                newsImageLink = item.image.orEmpty(),
            )
        }.toSet()

    private fun htmlToText(html: String): String =
        if (html.isBlank()) "" else Ksoup.parse(html).text()
}
