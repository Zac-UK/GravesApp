package com.gravesapp.data.db.dao

import androidx.room.*
import com.gravesapp.data.db.entities.PersonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerson(person: PersonEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersons(persons: List<PersonEntity>): List<Long>

    @Update
    suspend fun updatePerson(person: PersonEntity)

    @Delete
    suspend fun deletePerson(person: PersonEntity)

    @Query("SELECT * FROM persons WHERE graveId = :graveId")
    fun getPersonsForGrave(graveId: Long): Flow<List<PersonEntity>>

    @Query("SELECT * FROM persons ORDER BY graveId")
    suspend fun getAllPersons(): List<PersonEntity>

    @Query("DELETE FROM persons WHERE graveId = :graveId")
    suspend fun deletePersonsForGrave(graveId: Long)
}
