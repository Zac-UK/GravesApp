package com.gravesapp.util

import com.gravesapp.data.db.entities.CemeteryEntity
import com.gravesapp.data.db.entities.GraveEntity
import com.gravesapp.data.db.entities.MediaEntity
import com.gravesapp.data.db.entities.PersonEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class ExportData(val cemeteries: List<CemeteryExport>)

@Serializable
data class CemeteryExport(
    val id: Long,
    val name: String,
    val locationNote: String? = null,
    val centerLat: Double? = null,
    val centerLon: Double? = null,
    val createdAt: Long,
    val graves: List<GraveExport> = emptyList()
)

@Serializable
data class GraveExport(
    val id: Long,
    val cemeteryId: Long,
    val graveLabel: String? = null,
    val gpsLat: Double? = null,
    val gpsLon: Double? = null,
    val inscription: String? = null,
    val notes: String? = null,
    val createdAt: Long,
    val persons: List<PersonExport> = emptyList(),
    val media: List<MediaExport> = emptyList()
)

@Serializable
data class PersonExport(
    val id: Long,
    val graveId: Long,
    val fullName: String,
    val birthYear: Int? = null,
    val deathYear: Int? = null,
    val birthDateText: String? = null,
    val deathDateText: String? = null,
    val ageText: String? = null,
    val relationshipText: String? = null
)

@Serializable
data class MediaExport(
    val id: Long,
    val graveId: Long,
    val type: String,
    val filePath: String,
    val createdAt: Long,
    val caption: String? = null
)

@Singleton
class JsonExporter @Inject constructor() {

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
    }

    fun export(
        cemeteries: List<CemeteryEntity>,
        graves: List<GraveEntity>,
        persons: List<PersonEntity>,
        media: List<MediaEntity>
    ): String {
        val personsByGrave = persons.groupBy { it.graveId }
        val mediaByGrave = media.groupBy { it.graveId }
        val gravesByCemetery = graves.groupBy { it.cemeteryId }

        val exportData = ExportData(
            cemeteries = cemeteries.map { c ->
                CemeteryExport(
                    id = c.id,
                    name = c.name,
                    locationNote = c.locationNote,
                    centerLat = c.centerLat,
                    centerLon = c.centerLon,
                    createdAt = c.createdAt,
                    graves = (gravesByCemetery[c.id] ?: emptyList()).map { g ->
                        GraveExport(
                            id = g.id,
                            cemeteryId = g.cemeteryId,
                            graveLabel = g.graveLabel,
                            gpsLat = g.gpsLat,
                            gpsLon = g.gpsLon,
                            inscription = g.inscription,
                            notes = g.notes,
                            createdAt = g.createdAt,
                            persons = (personsByGrave[g.id] ?: emptyList()).map { p ->
                                PersonExport(
                                    id = p.id,
                                    graveId = p.graveId,
                                    fullName = p.fullName,
                                    birthYear = p.birthYear,
                                    deathYear = p.deathYear,
                                    birthDateText = p.birthDateText,
                                    deathDateText = p.deathDateText,
                                    ageText = p.ageText,
                                    relationshipText = p.relationshipText
                                )
                            },
                            media = (mediaByGrave[g.id] ?: emptyList()).map { m ->
                                MediaExport(
                                    id = m.id,
                                    graveId = m.graveId,
                                    type = m.type,
                                    filePath = m.filePath,
                                    createdAt = m.createdAt,
                                    caption = m.caption
                                )
                            }
                        )
                    }
                )
            }
        )

        return json.encodeToString(exportData)
    }
}
