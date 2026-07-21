package com.example.newsfuse.datasource.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.newsfuse.datasource.local.db.dao.FeedsDao
import com.example.newsfuse.datasource.local.db.dao.NewsDao
import com.example.newsfuse.datasource.local.db.entity.NewsEntity
import com.example.newsfuse.datasource.local.db.entity.NewsFeedEntity

@Database(
    entities = [NewsEntity::class, NewsFeedEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NewsDatabase : RoomDatabase() {
    abstract fun newsDao(): NewsDao
    abstract fun feedsDao(): FeedsDao

    companion object {
        @Volatile
        private var INSTANCE: NewsDatabase? = null

        fun getDatabase(context: Context): NewsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NewsDatabase::class.java,
                    "news_database"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            db.execSQL(
                                "INSERT INTO NewsFeedEntity (feedName, feedUrl, selected) VALUES ('Süddeutsche', 'https://rss.sueddeutsche.de/alles', 1)"
                            )
                            db.execSQL(
                                "INSERT INTO NewsFeedEntity (feedName, feedUrl, selected) VALUES ('The New York Times', 'https://rss.nytimes.com/services/xml/rss/nyt/HomePage.xml', 0)"
                            )
                            db.execSQL(
                                "INSERT INTO NewsFeedEntity (feedName, feedUrl, selected) VALUES ('The Hindu', 'https://www.thehindu.com/feeder/default.rss', 0)"
                            )
                        }
                    })
                    .fallbackToDestructiveMigration(false)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
