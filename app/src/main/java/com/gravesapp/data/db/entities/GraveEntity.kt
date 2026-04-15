package com.gravesapp.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "graves",
    foreignKeys = [
        ForeignKey(
            entity = CemeteryEntity::class,
            parentColumns = ["id"],
            childColumns = ["cemeteryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("cemeteryId")]
)
data class GraveEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val cemeteryId: Long,
    val graveLabel: String? = null,
    val gpsLat: Double? = null,
    val gpsLon: Double? = null,
    val inscription: String? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
