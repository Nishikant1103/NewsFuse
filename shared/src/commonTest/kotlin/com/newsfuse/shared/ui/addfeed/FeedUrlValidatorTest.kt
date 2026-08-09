package com.newsfuse.shared.ui.addfeed

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FeedUrlValidatorTest {
    @Test
    fun acceptsAbsoluteHttpUrls() {
        assertTrue(isValidFeedUrl("https://example.com/feed.xml"))
        assertTrue(isValidFeedUrl("http://news.example.org/rss"))
    }

    @Test
    fun rejectsUnsupportedOrIncompleteUrls() {
        assertFalse(isValidFeedUrl("example.com/feed.xml"))
        assertFalse(isValidFeedUrl("ftp://example.com/feed.xml"))
        assertFalse(isValidFeedUrl("https://localhost/feed.xml"))
        assertFalse(isValidFeedUrl("https://example.com/a feed.xml"))
    }
}
