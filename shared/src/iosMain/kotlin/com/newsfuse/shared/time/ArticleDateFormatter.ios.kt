package com.newsfuse.shared.time

import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale

private val inputPatterns = listOf(
    "EEE, dd MMM yyyy HH:mm:ss z",
    "EEE, d MMM yyyy HH:mm:ss z",
    "EEE, dd MMM yyyy HH:mm:ss Z",
    "EEE, d MMM yyyy HH:mm:ss Z",
)

actual fun formatArticleDate(
    value: String,
): String {
    val locale = NSLocale(localeIdentifier = "en_US_POSIX")
    val trimmed = value.trim()

    val date = inputPatterns.firstNotNullOfOrNull { pattern ->
        NSDateFormatter().apply {
            dateFormat = pattern
            this.locale = locale
        }.dateFromString(trimmed)
    } ?: return value

    return NSDateFormatter().apply {
        dateFormat = "dd.MM.yyyy HH:mm"
        this.locale = locale
    }.stringFromDate(date)
}
