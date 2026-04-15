package com.gravesapp.data.repository

import androidx.room.withTransaction
import com.gravesapp.data.db.GravesDatabase
import com.gravesapp.data.db.dao.GraveDao
import com.gravesapp.data.db.dao.MediaDao
import com.gravesapp.data.db.dao.PersonDao
import com.gravesapp.data.db.entities.GraveEntity
import com.gravesapp.data.db.entities.MediaEntity
import com.gravesapp.data.db.entities.PersonEntity
import com.gravesapp.data.db.relations.GraveWithPersonsAndMedia
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GraveRepository @Inject constructor(
    private val database: GravesDatabase,
    private val graveDao: GraveDao,
    private val personDao: PersonDao,
    private val mediaDao: MediaDao
) {
    fun getGravesForCemetery(cemeteryId: Long): Flow<List<GraveWithPersonsAndMedia>> =
        graveDao.getGravesForCemetery(cemeteryId)

    fun getGraveWithDetails(graveId: Long): Flow<GraveWithPersonsAndMedia?> =
        graveDao.getGraveWithDetails(graveId)

    fun getGraveCountForCemetery(cemeteryId: Long): Flow<Int> =
        graveDao.getGraveCountForCemetery(cemeteryId)

    suspend fun saveGraveWithPersonsAndMedia(
        grave: GraveEntity,
        persons: List<PersonEntity>,
        mediaList: List<MediaEntity>
    ): Long {
        return database.withTransaction {
            val graveId = graveDao.insertGrave(grave)
            val personsWithGraveId = persons.map { it.copy(graveId = graveId) }
            val mediaWithGraveId = mediaList.map { it.copy(graveId = graveId) }
            personDao.insertPersons(personsWithGraveId)
            mediaWithGraveId.forEach { mediaDao.insertMedia(it) }
            graveId
        }
    }

    suspend fun updateGraveWithPersonsAndMedia(
        grave: GraveEntity,
        persons: List<PersonEntity>,
        mediaList: List<MediaEntity>
    ) {
        database.withTransaction {
            graveDao.updateGrave(grave)
            personDao.deletePersonsForGrave(grave.id)
            personDao.insertPersons(persons.map { it.copy(graveId = grave.id) })
        }
    }

    suspend fun deleteGrave(grave: GraveEntity) =
        graveDao.deleteGrave(grave)
}
