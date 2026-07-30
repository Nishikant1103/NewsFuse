package com.newsfuse.app.datasource.local.db.entity

import com.newsfuse.app.core.utility.TimeFormatter
import com.newsfuse.app.datasource.data.News

fun NewsEntity.toNews(): News =
    News(
        id = id,
        datePosted = TimeFormatter.getFormattedTime(
            inputFormat = listOf(
                "EEE, dd MMM yyyy HH:mm:ss z",
                "EEE, dd MMM yyyy HH:mm:ss Z",
            ),
            outputFormat = "dd.MM.yyyy HH:mm",
            datePosted,
        ) ?: datePosted,
        newsTitle = newsTitle,
        newsDescription = newsDescription,
        newsLink = newsLink,
        newsImageLink = newsImage,
    )
