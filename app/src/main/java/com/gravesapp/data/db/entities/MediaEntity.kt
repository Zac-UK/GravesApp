package com.gravesapp.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "media",
    foreignKeys = [
        ForeignKey(
            entity = GraveEntity::class,
            parentColumns = ["id"],
            childColumns = ["graveId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("graveId")]
)
data class MediaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val graveId: Long,
    val type: String = "photo",
    val filePath: String,
    val createdAt: Long = System.currentTimeMillis(),
    val caption: String? = null
)
