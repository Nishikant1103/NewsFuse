package com.newsfuse.app.datasource.local.db

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase

object NewsDatabaseProvider {
    @Volatile
    private var instance: NewsDatabase? = null

    fun getDatabase(context: Context): NewsDatabase {
        return instance ?: synchronized(this) {
            instance ?: buildDatabase(context.applicationContext).also {
                instance = it
            }
        }
    }

    private fun buildDatabase(context: Context): NewsDatabase =
        Room.databaseBuilder<NewsDatabase>(
            context = context,
            name = context.getDatabasePath(DATABASE_NAME).absolutePath,
        )
            .addCallback(
                object : androidx.room.RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        db.execSQL(
                            "INSERT INTO NewsFeedEntity (feedName, feedUrl, selected) VALUES ('The New York Times', 'https://rss.nytimes.com/services/xml/rss/nyt/HomePage.xml', 1)",
                        )
                        db.execSQL(
                            "INSERT INTO NewsFeedEntity (feedName, feedUrl, selected) VALUES ('Süddeutsche', 'https://rss.sueddeutsche.de/alles', 0)",
                        )
                        db.execSQL(
                            "INSERT INTO NewsFeedEntity (feedName, feedUrl, selected) VALUES ('The Hindu', 'https://www.thehindu.com/feeder/default.rss', 0)",
                        )
                    }
                },
            )
            .fallbackToDestructiveMigration(false)
            .build()

    private const val DATABASE_NAME = "news_database"
}
