package com.newsfuse.app.datasource.data

/**
 * An RSS or Atom feed configured by the user.
 */
data class NewsFeed(
    val id: Int,
    val feedName: String,
    val feedUrl: String,
    val selected: Boolean,
)
