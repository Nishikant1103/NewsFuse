package com.newsfuse.app.view.newslist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsfuse.app.datasource.data.News
import com.newsfuse.app.datasource.data.NewsFeed
import com.newsfuse.app.datasource.local.db.entity.toNewsFeed
import com.newsfuse.app.datasource.repository.NewsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@Suppress("unused")
class NewsListViewModel(private val newsRepository: NewsRepository) : ViewModel() {
    val getLatestNewsSet: StateFlow<Set<News>> =
        newsRepository.getLatestNews.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptySet()
        )


    val getSelectedFeed: StateFlow<NewsFeed?> = newsRepository.getSelectedFeed().map {
        it?.toNewsFeed()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null
    )
}
