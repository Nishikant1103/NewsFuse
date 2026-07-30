package com.newsfuse.app.datasource.data

/**
 * A news article as returned by a remote feed.
 */
data class RemoteNews(
    val datePosted: String?,
    val newsTitle: String,
    val newsDescription: String,
    val newsLink: String,
    val newsImageLink: String,
)
