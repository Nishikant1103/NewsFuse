package com.newsfuse.shared.url

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ExternalUrlTest {
    @Test
    fun trimsValidWebUrls() {
        assertEquals("https://example.com/article", normalizeExternalUrl(" https://example.com/article "))
        assertEquals("HTTP://example.com/article", normalizeExternalUrl("HTTP://example.com/article"))
    }

    @Test
    fun rejectsUnsupportedOrMalformedUrls() {
        assertNull(normalizeExternalUrl("javascript:alert(1)"))
        assertNull(normalizeExternalUrl("https://example.com/an article"))
        assertNull(normalizeExternalUrl(""))
    }
}
