package com.gravesapp.ui.export

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gravesapp.data.repository.CemeteryRepository
import com.gravesapp.data.repository.ExportRepository
import com.gravesapp.util.CsvExporter
import com.gravesapp.util.JsonExporter
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject

data class ExportState(
    val cemeteries: List<Pair<Long, String>> = emptyList(),
    val selectedCemeteryId: Long? = null,
    val isExporting: Boolean = false,
    val exportResult: String? = null,
    val exportError: String? = null
)

@HiltViewModel
class ExportViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cemeteryRepository: CemeteryRepository,
    private val exportRepository: ExportRepository,
    private val csvExporter: CsvExporter,
    private val jsonExporter: JsonExporter
) : ViewModel() {

    private val _state = MutableStateFlow(ExportState())
    val state: StateFlow<ExportState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val cemeteries = cemeteryRepository.getAllCemeteries()
            _state.update {
                it.copy(cemeteries = cemeteries.map { c -> c.id to c.name })
            }
        }
    }

    fun selectCemetery(id: Long?) {
        _state.update { it.copy(selectedCemeteryId = id) }
    }

    fun clearResult() {
        _state.update { it.copy(exportResult = null, exportError = null) }
    }

    fun exportCsv(outputUri: Uri) {
        viewModelScope.launch {
            _state.update { it.copy(isExporting = true, exportResult = null, exportError = null) }
            try {
                withContext(Dispatchers.IO) {
                    val selectedId = _state.value.selectedCemeteryId

                    val cemeteries = if (selectedId != null) {
                        exportRepository.getAllCemeteries().filter { it.id == selectedId }
                    } else {
                        exportRepository.getAllCemeteries()
                    }

                    val allGraves = if (selectedId != null) {
                        exportRepository.getGravesForCemetery(selectedId)
                    } else {
                        exportRepository.getAllGraves()
                    }

                    val graveIds = allGraves.map { it.id }.toSet()
                    val allPersons = exportRepository.getAllPersons().filter { it.graveId in graveIds }
                    val allMedia = exportRepository.getAllMedia().filter { it.graveId in graveIds }

                    val cemeteriesCsv = csvExporter.exportCemeteries(cemeteries)
                    val gravesCsv = csvExporter.exportGraves(allGraves)
                    val personsCsv = csvExporter.exportPersons(allPersons)
                    val mediaCsv = csvExporter.exportMedia(allMedia)

                    context.contentResolver.openOutputStream(outputUri)?.use { os ->
                        ZipOutputStream(BufferedOutputStream(os)).use { zip ->
                            zip.putNextEntry(ZipEntry("cemeteries.csv"))
                            zip.write(cemeteriesCsv.toByteArray(Charsets.UTF_8))
                            zip.closeEntry()

                            zip.putNextEntry(ZipEntry("graves.csv"))
                            zip.write(gravesCsv.toByteArray(Charsets.UTF_8))
                            zip.closeEntry()

                            zip.putNextEntry(ZipEntry("persons.csv"))
                            zip.write(personsCsv.toByteArray(Charsets.UTF_8))
                            zip.closeEntry()

                            zip.putNextEntry(ZipEntry("media.csv"))
                            zip.write(mediaCsv.toByteArray(Charsets.UTF_8))
                            zip.closeEntry()
                        }
                    }
                }
                _state.update { it.copy(isExporting = false, exportResult = "CSV exported successfully") }
            } catch (e: Exception) {
                _state.update { it.copy(isExporting = false, exportError = "Export failed: ${e.message}") }
            }
        }
    }

    fun exportJson(outputUri: Uri) {
        viewModelScope.launch {
            _state.update { it.copy(isExporting = true, exportResult = null, exportError = null) }
            try {
                withContext(Dispatchers.IO) {
                    val selectedId = _state.value.selectedCemeteryId

                    val cemeteries = if (selectedId != null) {
                        exportRepository.getAllCemeteries().filter { it.id == selectedId }
                    } else {
                        exportRepository.getAllCemeteries()
                    }

                    val allGraves = if (selectedId != null) {
                        exportRepository.getGravesForCemetery(selectedId)
                    } else {
                        exportRepository.getAllGraves()
                    }

                    val graveIds = allGraves.map { it.id }.toSet()
                    val allPersons = exportRepository.getAllPersons().filter { it.graveId in graveIds }
                    val allMedia = exportRepository.getAllMedia().filter { it.graveId in graveIds }

                    val jsonString = jsonExporter.export(cemeteries, allGraves, allPersons, allMedia)

                    context.contentResolver.openOutputStream(outputUri)?.use { os ->
                        os.write(jsonString.toByteArray(Charsets.UTF_8))
                    }
                }
                _state.update { it.copy(isExporting = false, exportResult = "JSON exported successfully") }
            } catch (e: Exception) {
                _state.update { it.copy(isExporting = false, exportError = "Export failed: ${e.message}") }
            }
        }
    }
}
