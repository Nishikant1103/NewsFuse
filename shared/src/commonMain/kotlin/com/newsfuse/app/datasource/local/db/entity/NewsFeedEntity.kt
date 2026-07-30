package com.newsfuse.app.datasource.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.newsfuse.app.datasource.data.NewsFeed

@Entity(
    indices = [
        Index(value = ["feedUrl"], unique = true),
    ],
)
data class NewsFeedEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val feedName: String,
    val feedUrl: String,
    val selected: Boolean = false,
)

fun NewsFeedEntity.toNewsFeed(): NewsFeed = NewsFeed(
    id = id,
    feedName = feedName,
    feedUrl = feedUrl,
    selected = selected,
)
