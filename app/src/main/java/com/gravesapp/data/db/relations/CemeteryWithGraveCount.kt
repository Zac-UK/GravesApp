package com.gravesapp.data.db.relations

import androidx.room.Embedded
import com.gravesapp.data.db.entities.CemeteryEntity

data class CemeteryWithGraveCount(
    @Embedded val cemetery: CemeteryEntity,
    val graveCount: Int
)
