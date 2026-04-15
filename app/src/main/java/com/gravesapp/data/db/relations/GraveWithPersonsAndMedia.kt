package com.gravesapp.data.db.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.gravesapp.data.db.entities.GraveEntity
import com.gravesapp.data.db.entities.MediaEntity
import com.gravesapp.data.db.entities.PersonEntity

data class GraveWithPersonsAndMedia(
    @Embedded val grave: GraveEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "graveId"
    )
    val persons: List<PersonEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "graveId"
    )
    val media: List<MediaEntity>
)
