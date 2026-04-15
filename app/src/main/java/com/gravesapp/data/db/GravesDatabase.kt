package com.gravesapp.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.gravesapp.data.db.dao.CemeteryDao
import com.gravesapp.data.db.dao.GraveDao
import com.gravesapp.data.db.dao.MediaDao
import com.gravesapp.data.db.dao.PersonDao
import com.gravesapp.data.db.entities.CemeteryEntity
import com.gravesapp.data.db.entities.GraveEntity
import com.gravesapp.data.db.entities.MediaEntity
import com.gravesapp.data.db.entities.PersonEntity

@Database(
    entities = [
        CemeteryEntity::class,
        GraveEntity::class,
        PersonEntity::class,
        MediaEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GravesDatabase : RoomDatabase() {
    abstract fun cemeteryDao(): CemeteryDao
    abstract fun graveDao(): GraveDao
    abstract fun personDao(): PersonDao
    abstract fun mediaDao(): MediaDao
}
