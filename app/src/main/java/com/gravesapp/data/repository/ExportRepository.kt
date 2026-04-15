package com.gravesapp.data.repository

import com.gravesapp.data.db.dao.CemeteryDao
import com.gravesapp.data.db.dao.GraveDao
import com.gravesapp.data.db.dao.MediaDao
import com.gravesapp.data.db.dao.PersonDao
import com.gravesapp.data.db.entities.CemeteryEntity
import com.gravesapp.data.db.entities.GraveEntity
import com.gravesapp.data.db.entities.MediaEntity
import com.gravesapp.data.db.entities.PersonEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExportRepository @Inject constructor(
    private val cemeteryDao: CemeteryDao,
    private val graveDao: GraveDao,
    private val personDao: PersonDao,
    private val mediaDao: MediaDao
) {
    suspend fun getAllCemeteries(): List<CemeteryEntity> = cemeteryDao.getAllCemeteries()

    suspend fun getAllGraves(): List<GraveEntity> = graveDao.getAllGraves()

    suspend fun getAllPersons(): List<PersonEntity> = personDao.getAllPersons()

    suspend fun getAllMedia(): List<MediaEntity> = mediaDao.getAllMedia()

    suspend fun getGravesForCemetery(cemeteryId: Long): List<GraveEntity> =
        graveDao.getAllGravesForCemetery(cemeteryId)
}
