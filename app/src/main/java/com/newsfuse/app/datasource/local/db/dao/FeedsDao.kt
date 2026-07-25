package com.newsfuse.app.datasource.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.newsfuse.app.datasource.local.db.entity.NewsFeedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedsDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFeedEntities(newsFeedEntity: NewsFeedEntity)

    @Query("Select * from NewsFeedEntity ORDER BY selected DESC, feedName ASC")
    fun getAllFeedEntities(): Flow<List<NewsFeedEntity>>

    @Query("Select * from NewsFeedEntity WHERE selected = true")
    fun getSelectedFeed(): Flow<NewsFeedEntity?>

    @Query("DELETE from NewsFeedEntity WHERE id = :id")
    suspend fun deleteFeedById(id: Int)

    @Query("Select * from NewsFeedEntity WHERE id = :id")
    fun getFeedById(id: Int): Flow<NewsFeedEntity?>

    @Query("""
        UPDATE NewsFeedEntity
        SET selected = CASE WHEN id = :id THEN 1 ELSE 0 END
    """)
    suspend fun updateSelection(id: Int)


}
