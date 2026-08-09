package com.newsfuse.shared.time

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ArticleDateFormatterTest {
    @Test
    fun formatsNumericOffset() {
        assertDisplayFormat(formatArticleDate("Wed, 29 Jul 2026 12:00:00 +0200"))
    }

    @Test
    fun formatsNamedUtcTimeZone() {
        assertDisplayFormat(formatArticleDate("Wed, 29 Jul 2026 10:00:00 GMT"))
    }

    @Test
    fun preservesUnsupportedDates() {
        assertEquals("not a date", formatArticleDate("not a date"))
    }

    private fun assertDisplayFormat(value: String) {
        assertTrue(value.matches(Regex("\\d{2}\\.\\d{2}\\.\\d{4} \\d{2}:\\d{2}")), value)
    }
}
