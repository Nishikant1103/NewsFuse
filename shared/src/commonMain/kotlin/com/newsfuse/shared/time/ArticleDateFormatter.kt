package com.newsfuse.shared.time

/**
 * Formats the RFC 822/RFC 1123 dates commonly returned by RSS feeds.
 *
 * The source instant is converted to the device's current time zone before display.
 */
expect fun formatArticleDate(value: String): String
