package com.gravesapp.data.db.dao

import androidx.room.*
import com.gravesapp.data.db.entities.CemeteryEntity
import com.gravesapp.data.db.relations.CemeteryWithGraveCount
import kotlinx.coroutines.flow.Flow

@Dao
interface CemeteryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCemetery(cemetery: CemeteryEntity): Long

    @Update
    suspend fun updateCemetery(cemetery: CemeteryEntity)

    @Delete
    suspend fun deleteCemetery(cemetery: CemeteryEntity)

    @Query(
        """
        SELECT c.*, COUNT(g.id) AS graveCount
        FROM cemeteries c
        LEFT JOIN graves g ON g.cemeteryId = c.id
        GROUP BY c.id
        ORDER BY c.createdAt DESC
        """
    )
    fun getAllCemeteriesWithGraveCount(): Flow<List<CemeteryWithGraveCount>>

    @Query("SELECT * FROM cemeteries WHERE id = :id")
    fun getCemeteryById(id: Long): Flow<CemeteryEntity?>

    @Query("SELECT * FROM cemeteries ORDER BY name ASC")
    suspend fun getAllCemeteries(): List<CemeteryEntity>
}
