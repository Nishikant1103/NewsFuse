package com.newsfuse.shared.time

import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val inputFormatters = listOf(
    "EEE, dd MMM yyyy HH:mm:ss z",
    "EEE, d MMM yyyy HH:mm:ss z",
    "EEE, dd MMM yyyy HH:mm:ss Z",
    "EEE, d MMM yyyy HH:mm:ss Z",
).map { DateTimeFormatter.ofPattern(it, Locale.US) }

private val outputFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.ROOT)

actual fun formatArticleDate(
    value: String,
): String {
    return inputFormatters.firstNotNullOfOrNull { formatter ->
        runCatching {
            ZonedDateTime.parse(value.trim(), formatter)
                .withZoneSameInstant(ZoneId.systemDefault())
                .format(outputFormatter)
        }.getOrNull()
    } ?: value
}
