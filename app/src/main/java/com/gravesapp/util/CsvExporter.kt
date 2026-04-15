package com.gravesapp.util

import com.gravesapp.data.db.entities.CemeteryEntity
import com.gravesapp.data.db.entities.GraveEntity
import com.gravesapp.data.db.entities.MediaEntity
import com.gravesapp.data.db.entities.PersonEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CsvExporter @Inject constructor() {

    fun exportCemeteries(cemeteries: List<CemeteryEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("id,name,locationNote,centerLat,centerLon,createdAt")
        for (c in cemeteries) {
            sb.appendLine(
                "${c.id},${csvEscape(c.name)},${csvEscape(c.locationNote)},${c.centerLat ?: ""},${c.centerLon ?: ""},${c.createdAt}"
            )
        }
        return sb.toString()
    }

    fun exportGraves(graves: List<GraveEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("id,cemeteryId,graveLabel,gpsLat,gpsLon,inscription,notes,createdAt")
        for (g in graves) {
            sb.appendLine(
                "${g.id},${g.cemeteryId},${csvEscape(g.graveLabel)},${g.gpsLat ?: ""},${g.gpsLon ?: ""},${csvEscape(g.inscription)},${csvEscape(g.notes)},${g.createdAt}"
            )
        }
        return sb.toString()
    }

    fun exportPersons(persons: List<PersonEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("id,graveId,fullName,birthYear,deathYear,birthDateText,deathDateText,ageText,relationshipText")
        for (p in persons) {
            sb.appendLine(
                "${p.id},${p.graveId},${csvEscape(p.fullName)},${p.birthYear ?: ""},${p.deathYear ?: ""},${csvEscape(p.birthDateText)},${csvEscape(p.deathDateText)},${csvEscape(p.ageText)},${csvEscape(p.relationshipText)}"
            )
        }
        return sb.toString()
    }

    fun exportMedia(media: List<MediaEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("id,graveId,type,filePath,createdAt,caption")
        for (m in media) {
            sb.appendLine(
                "${m.id},${m.graveId},${csvEscape(m.type)},${csvEscape(m.filePath)},${m.createdAt},${csvEscape(m.caption)}"
            )
        }
        return sb.toString()
    }

    private fun csvEscape(value: String?): String {
        if (value == null) return ""
        return if (value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
