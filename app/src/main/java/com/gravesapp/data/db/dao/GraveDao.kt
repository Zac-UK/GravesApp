package com.gravesapp.data.db.dao

import androidx.room.*
import com.gravesapp.data.db.entities.GraveEntity
import com.gravesapp.data.db.relations.GraveWithPersonsAndMedia
import kotlinx.coroutines.flow.Flow

@Dao
interface GraveDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrave(grave: GraveEntity): Long

    @Update
    suspend fun updateGrave(grave: GraveEntity)

    @Delete
    suspend fun deleteGrave(grave: GraveEntity)

    @Transaction
    @Query("SELECT * FROM graves WHERE cemeteryId = :cemeteryId ORDER BY createdAt DESC")
    fun getGravesForCemetery(cemeteryId: Long): Flow<List<GraveWithPersonsAndMedia>>

    @Transaction
    @Query("SELECT * FROM graves WHERE id = :graveId")
    fun getGraveWithDetails(graveId: Long): Flow<GraveWithPersonsAndMedia?>

    @Query("SELECT COUNT(*) FROM graves WHERE cemeteryId = :cemeteryId")
    fun getGraveCountForCemetery(cemeteryId: Long): Flow<Int>

    @Query("SELECT * FROM graves WHERE cemeteryId = :cemeteryId ORDER BY createdAt ASC")
    suspend fun getAllGravesForCemetery(cemeteryId: Long): List<GraveEntity>

    @Query("SELECT * FROM graves ORDER BY cemeteryId, createdAt ASC")
    suspend fun getAllGraves(): List<GraveEntity>
}
