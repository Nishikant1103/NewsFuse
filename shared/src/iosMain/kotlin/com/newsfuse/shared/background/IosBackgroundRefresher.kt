package com.newsfuse.shared.background

import com.newsfuse.app.datasource.local.db.NewsDatabaseProvider
import com.newsfuse.shared.app.NewsFuseAppComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class IosBackgroundRefresher {
    private var refreshScope: CoroutineScope? = null

    fun refresh(completion: (Boolean) -> Unit) {
        if (refreshScope != null) {
            completion(false)
            return
        }

        val scope = MainScope()
        refreshScope = scope
        scope.launch {
            val success = runCatching {
                NewsFuseAppComponent(NewsDatabaseProvider.getDatabase())
                    .synchronizeNow()
                    .isSuccess
            }.getOrDefault(false)
            completion(success)
            scope.cancel()
            refreshScope = null
        }
    }

    fun cancel() {
        refreshScope?.cancel()
        refreshScope = null
    }
}
