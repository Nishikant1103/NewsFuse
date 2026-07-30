package com.newsfuse.app.datasource.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class NewsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val datePosted: String = "",
    val newsTitle: String = "",
    val newsDescription: String = "",
    val newsLink: String = "",
    val newsImage: String = "",
)
