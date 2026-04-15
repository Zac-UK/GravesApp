package com.gravesapp.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "persons",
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
data class PersonEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val graveId: Long,
    val fullName: String,
    val birthYear: Int? = null,
    val deathYear: Int? = null,
    val birthDateText: String? = null,
    val deathDateText: String? = null,
    val ageText: String? = null,
    val relationshipText: String? = null
)
