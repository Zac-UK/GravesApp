package com.gravesapp.data.db.dao

import androidx.room.*
import com.gravesapp.data.db.entities.MediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: MediaEntity): Long

    @Delete
    suspend fun deleteMedia(media: MediaEntity)

    @Query("SELECT * FROM media WHERE graveId = :graveId")
    fun getMediaForGrave(graveId: Long): Flow<List<MediaEntity>>

    @Query("SELECT * FROM media ORDER BY graveId")
    suspend fun getAllMedia(): List<MediaEntity>

    @Query("DELETE FROM media WHERE graveId = :graveId")
    suspend fun deleteMediaForGrave(graveId: Long)
}
