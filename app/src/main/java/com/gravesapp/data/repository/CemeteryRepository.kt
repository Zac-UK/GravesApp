package com.gravesapp.data.repository

import com.gravesapp.data.db.dao.CemeteryDao
import com.gravesapp.data.db.entities.CemeteryEntity
import com.gravesapp.data.db.relations.CemeteryWithGraveCount
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CemeteryRepository @Inject constructor(
    private val cemeteryDao: CemeteryDao
) {
    fun getAllCemeteriesWithGraveCount(): Flow<List<CemeteryWithGraveCount>> =
        cemeteryDao.getAllCemeteriesWithGraveCount()

    fun getCemeteryById(id: Long): Flow<CemeteryEntity?> =
        cemeteryDao.getCemeteryById(id)

    suspend fun insertCemetery(cemetery: CemeteryEntity): Long =
        cemeteryDao.insertCemetery(cemetery)

    suspend fun updateCemetery(cemetery: CemeteryEntity) =
        cemeteryDao.updateCemetery(cemetery)

    suspend fun deleteCemetery(cemetery: CemeteryEntity) =
        cemeteryDao.deleteCemetery(cemetery)

    suspend fun getAllCemeteries(): List<CemeteryEntity> =
        cemeteryDao.getAllCemeteries()
}
