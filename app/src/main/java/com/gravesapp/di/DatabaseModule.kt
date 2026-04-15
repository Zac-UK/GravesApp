package com.gravesapp.di

import android.content.Context
import androidx.room.Room
import com.gravesapp.data.db.GravesDatabase
import com.gravesapp.data.db.dao.CemeteryDao
import com.gravesapp.data.db.dao.GraveDao
import com.gravesapp.data.db.dao.MediaDao
import com.gravesapp.data.db.dao.PersonDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GravesDatabase {
        return Room.databaseBuilder(
            context,
            GravesDatabase::class.java,
            "graves_database"
        ).build()
    }

    @Provides
    fun provideCemeteryDao(database: GravesDatabase): CemeteryDao = database.cemeteryDao()

    @Provides
    fun provideGraveDao(database: GravesDatabase): GraveDao = database.graveDao()

    @Provides
    fun providePersonDao(database: GravesDatabase): PersonDao = database.personDao()

    @Provides
    fun provideMediaDao(database: GravesDatabase): MediaDao = database.mediaDao()
}
