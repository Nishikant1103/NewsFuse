package com.newsfuse.app.datasource.data

/**
 * A news article exposed to the presentation layer.
 */
data class News(
    val id: Int,
    val datePosted: String?,
    val newsTitle: String,
    val newsDescription: String,
    val newsLink: String,
    val newsImageLink: String,
)
