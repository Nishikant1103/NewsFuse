package com.newsfuse.app.datasource.remote

import android.util.Log
import com.newsfuse.app.datasource.data.RemoteNews
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.parser.Parser
import java.net.URL

/**
 * Enhanced Data source for fetching news articles from various RSS and Atom feed formats.
 *
 * This class uses robust fallback logic to handle the structural differences across various
 * news providers and feed standards.
 */
class NewsDataSource : FeedDataSource {

    /**
     * Fetches news articles from the given feed URL.
     *
     * @param rssFeedUrl The URL of the RSS/Atom feed to fetch news from.
     * @return [Result.success] with a set of [RemoteNews] if successful, or [Result.failure] with an exception.
     */
    override suspend fun getNewsFromFeedUrl(rssFeedUrl: String): Result<Set<RemoteNews>> {
        val newsSet = mutableSetOf<RemoteNews>()
        try {
            // Some RSS feeds require a User-Agent to avoid 403 Forbidden errors
            val connection = URL(rssFeedUrl).openConnection()
            connection.setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36"
            )

            val document: Document = Jsoup.parse(
                connection.getInputStream(),
                "UTF-8",
                "",
                Parser.xmlParser()
            )

            // Support both RSS (<item>) and Atom (<entry>) formats
            val items = document.select("item, entry")

            if (items.isNotEmpty()) {
                for (item in items) {
                    newsSet.add(parseItem(item))
                }
                return Result.success(newsSet)
            } else {
                return Result.failure(Exception("No news items found in the feed: $rssFeedUrl"))
            }
        } catch (exception: Exception) {
            Log.e("NewsDataSource", "Failed to fetch news from $rssFeedUrl due to $exception")
            return Result.failure(exception)
        }
    }

    /**
     * Parses an individual feed item using a prioritized fallback strategy for different XML tags.
     */
    private fun parseItem(element: Element): RemoteNews {
        val title = element.selectFirstText("title")
        
        // Link handling: RSS uses <link>, Atom uses <link href="...">
        val link = element.selectFirstAttr("link", "href").ifBlank { 
            element.selectFirstText("link") 
        }

        // Description/Content handling: Prioritize full content if available
        val rawDescription = element.selectFirstText("content\\:encoded", "content", "description", "summary")
        
        // Date handling: Support standard RSS pubDate and various Atom date tags
        val date = element.selectFirstText("pubDate", "dc\\:date", "published", "updated", "created")

        // Image parsing: Check standard media tags first, then enclosures, then thumbnail tags
        var imageLink = element.selectFirstAttr("media\\:content", "url")
            .ifBlank { element.selectFirstAttr("enclosure", "url") }
            .ifBlank { element.selectFirstAttr("media\\:thumbnail", "url") }
            .ifBlank { element.selectFirstAttr("image", "href") }

        // Ultimate fallback: If no image tag exists, try to scrape an <img> from the HTML content
        if (imageLink.isBlank()) {
            imageLink = extractImageFromHtml(rawDescription)
        }

        return RemoteNews(
            datePosted = date,
            newsTitle = title,
            newsDescription = Jsoup.parse(rawDescription).text(), // Strip HTML tags for a clean preview
            newsLink = link,
            newsImageLink = imageLink
        )
    }

    /**
     * Helper to try multiple selectors and return the first non-blank text value.
     */
    private fun Element.selectFirstText(vararg selectors: String): String {
        for (selector in selectors) {
            val text = this.select(selector).first()?.text()
            if (!text.isNullOrBlank()) return text
        }
        return ""
    }

    /**
     * Helper to try multiple selectors and return the first non-blank attribute value.
     */
    private fun Element.selectFirstAttr(selector: String, attribute: String): String {
        return this.select(selector).first()?.attr(attribute) ?: ""
    }

    /**
     * Attempts to find the first image URL within a string of HTML.
     */
    private fun extractImageFromHtml(html: String): String {
        if (html.isBlank()) return ""
        return try {
            val doc = Jsoup.parse(html)
            val img = doc.select("img").first()
            // Try absolute URL first if base URI was provided, otherwise raw src
            img?.absUrl("src")?.ifBlank { img.attr("src") } ?: ""
        } catch (e: Exception) {
            ""
        }
    }
}
