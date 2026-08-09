package com.newsfuse.shared.url

fun normalizeExternalUrl(value: String): String? {
    val url = value.trim()
    if (url.any(Char::isWhitespace)) return null
    return url.takeIf {
        it.startsWith("https://", ignoreCase = true) ||
            it.startsWith("http://", ignoreCase = true)
    }
}
