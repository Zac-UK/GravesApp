package com.gravesapp.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cemeteries")
data class CemeteryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val locationNote: String? = null,
    val centerLat: Double? = null,
    val centerLon: Double? = null,
    val createdAt: Long = System.currentTimeMillis()
)
