package com.newsfuse.app.view.newsdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsfuse.app.datasource.data.News
import com.newsfuse.app.datasource.local.db.entity.toNews
import com.newsfuse.app.datasource.repository.NewsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class NewsDetailViewModel(private val repository: NewsRepository) : ViewModel() {
    fun newsDetail(newsId: Int): StateFlow<News?> =
        repository.getNewsById(newsId).map {
            it?.toNews()
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )
}
