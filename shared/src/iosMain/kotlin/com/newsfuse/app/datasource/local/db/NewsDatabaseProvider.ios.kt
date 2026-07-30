package com.newsfuse.app.datasource.local.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

object NewsDatabaseProvider {
    private val database: NewsDatabase by lazy {
        Room.databaseBuilder<NewsDatabase>(
            name = "$documentDirectory/$DATABASE_NAME",
        )
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.Default)
            .build()
    }

    suspend fun getDatabase(): NewsDatabase =
        database.also { it.seedDefaultFeedsIfEmpty() }

    @OptIn(ExperimentalForeignApi::class)
    private val documentDirectory: String
        get() {
            val directoryUrl = NSFileManager.defaultManager.URLForDirectory(
                directory = NSDocumentDirectory,
                inDomain = NSUserDomainMask,
                appropriateForURL = null,
                create = true,
                error = null,
            )
            return requireNotNull(directoryUrl?.path) {
                "Unable to locate the iOS documents directory"
            }
        }

    private const val DATABASE_NAME = "news_database"
}
