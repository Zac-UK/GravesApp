package com.gravesapp.ui.grave

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gravesapp.data.db.entities.GraveEntity
import com.gravesapp.data.db.entities.MediaEntity
import com.gravesapp.data.db.entities.PersonEntity
import com.gravesapp.data.repository.CemeteryRepository
import com.gravesapp.data.repository.GraveRepository
import com.gravesapp.util.LocationHelper
import com.gravesapp.util.LocationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PersonFormState(
    val fullName: String = "",
    val birthYear: String = "",
    val deathYear: String = "",
    val birthDateText: String = "",
    val deathDateText: String = "",
    val ageText: String = "",
    val relationshipText: String = "",
    val isExpanded: Boolean = true,
    val showDetails: Boolean = false
)

data class RecentGraveEntry(
    val label: String,
    val personName: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class GraveRecordingState(
    val cemeteryName: String = "",
    val graveLabel: String = "",
    val inscription: String = "",
    val notes: String = "",
    val persons: List<PersonFormState> = listOf(PersonFormState()),
    val photos: List<Uri> = emptyList(),
    val locationResult: LocationResult = LocationResult.Unavailable,
    val graveCount: Int = 0,
    val isSaving: Boolean = false,
    val showNoPersonDialog: Boolean = false,
    val saveError: String? = null,
    val recentGraves: List<RecentGraveEntry> = emptyList(),
    val showMoreDetails: Boolean = false
)

@HiltViewModel
class GraveRecordingViewModel @Inject constructor(
    private val cemeteryRepository: CemeteryRepository,
    private val graveRepository: GraveRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {

    private val _state = MutableStateFlow(GraveRecordingState())
    val state: StateFlow<GraveRecordingState> = _state.asStateFlow()

    private var cemeteryId: Long = 0
    private var lastSavedLabel: String? = null

    fun toggleMoreDetails() {
        _state.update { it.copy(showMoreDetails = !it.showMoreDetails) }
    }

    fun initialize(cemeteryId: Long) {
        this.cemeteryId = cemeteryId

        viewModelScope.launch {
            cemeteryRepository.getCemeteryById(cemeteryId).firstOrNull()?.let { cemetery ->
                _state.update { it.copy(cemeteryName = cemetery.name) }
            }
        }

        viewModelScope.launch {
            graveRepository.getGraveCountForCemetery(cemeteryId).collect { count ->
                _state.update { it.copy(graveCount = count) }
            }
        }

        refreshLocation()
    }

    fun updateGraveLabel(label: String) {
        _state.update { it.copy(graveLabel = label) }
    }

    fun incrementLabel() {
        val current = _state.value.graveLabel
        val regex = Regex("(.*?)(\\d+)$")
        val match = regex.find(current)
        if (match != null) {
            val prefix = match.groupValues[1]
            val number = match.groupValues[2].toIntOrNull() ?: return
            _state.update { it.copy(graveLabel = "$prefix${number + 1}") }
        }
    }

    fun updateInscription(text: String) {
        _state.update { it.copy(inscription = text) }
    }

    fun updateNotes(text: String) {
        _state.update { it.copy(notes = text) }
    }

    fun updatePerson(index: Int, updater: (PersonFormState) -> PersonFormState) {
        _state.update { state ->
            val newPersons = state.persons.toMutableList()
            if (index in newPersons.indices) {
                newPersons[index] = updater(newPersons[index])
            }
            state.copy(persons = newPersons)
        }
    }

    fun addPerson() {
        _state.update { state ->
            state.copy(persons = state.persons + PersonFormState())
        }
    }

    fun removePerson(index: Int) {
        _state.update { state ->
            if (state.persons.size > 1) {
                state.copy(persons = state.persons.toMutableList().apply { removeAt(index) })
            } else {
                state
            }
        }
    }

    fun addPhoto(uri: Uri) {
        _state.update { it.copy(photos = it.photos + uri) }
    }

    fun removePhoto(uri: Uri) {
        _state.update { it.copy(photos = it.photos.filter { p -> p != uri }) }
    }

    fun refreshLocation() {
        viewModelScope.launch {
            val result = locationHelper.getCurrentLocation()
            _state.update { it.copy(locationResult = result) }
        }
    }

    fun dismissNoPersonDialog() {
        _state.update { it.copy(showNoPersonDialog = false) }
    }

    fun saveGraveAndNext(forceWithoutPerson: Boolean = false) {
        val currentState = _state.value
        val validPersons = currentState.persons.filter { it.fullName.isNotBlank() }

        if (validPersons.isEmpty() && !forceWithoutPerson) {
            _state.update { it.copy(showNoPersonDialog = true) }
            return
        }

        performSave(currentState, validPersons) {
            val incrementedLabel = incrementLabelString(currentState.graveLabel)
            val recentEntry = RecentGraveEntry(
                label = currentState.graveLabel.ifBlank { "#${_state.value.graveCount}" },
                personName = validPersons.firstOrNull()?.fullName ?: "(no name)"
            )
            _state.update {
                GraveRecordingState(
                    cemeteryName = it.cemeteryName,
                    graveLabel = incrementedLabel,
                    graveCount = it.graveCount,
                    locationResult = it.locationResult,
                    recentGraves = (listOf(recentEntry) + it.recentGraves).take(5)
                )
            }
        }
    }

    fun saveGraveAndDuplicate(forceWithoutPerson: Boolean = false) {
        val currentState = _state.value
        val validPersons = currentState.persons.filter { it.fullName.isNotBlank() }

        if (validPersons.isEmpty() && !forceWithoutPerson) {
            _state.update { it.copy(showNoPersonDialog = true) }
            return
        }

        performSave(currentState, validPersons) {
            val incrementedLabel = incrementLabelString(currentState.graveLabel)
            val duplicatedPersons = currentState.persons.map { person ->
                person.copy(fullName = "", isExpanded = true)
            }
            val recentEntry = RecentGraveEntry(
                label = currentState.graveLabel.ifBlank { "#${_state.value.graveCount}" },
                personName = validPersons.firstOrNull()?.fullName ?: "(no name)"
            )
            _state.update {
                GraveRecordingState(
                    cemeteryName = it.cemeteryName,
                    graveLabel = incrementedLabel,
                    persons = duplicatedPersons,
                    graveCount = it.graveCount,
                    locationResult = it.locationResult,
                    recentGraves = (listOf(recentEntry) + it.recentGraves).take(5)
                )
            }
        }
    }

    private fun performSave(
        currentState: GraveRecordingState,
        validPersons: List<PersonFormState>,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, showNoPersonDialog = false) }

            try {
                val location = currentState.locationResult
                val lat = when (location) {
                    is LocationResult.Success -> location.lat
                    is LocationResult.Stale -> location.lat
                    else -> null
                }
                val lon = when (location) {
                    is LocationResult.Success -> location.lon
                    is LocationResult.Stale -> location.lon
                    else -> null
                }

                val grave = GraveEntity(
                    cemeteryId = cemeteryId,
                    graveLabel = currentState.graveLabel.ifBlank { null },
                    gpsLat = lat,
                    gpsLon = lon,
                    inscription = currentState.inscription.ifBlank { null },
                    notes = currentState.notes.ifBlank { null }
                )

                val persons = validPersons.map {
                    PersonEntity(
                        graveId = 0,
                        fullName = it.fullName.trim(),
                        birthYear = it.birthYear.toIntOrNull(),
                        deathYear = it.deathYear.toIntOrNull(),
                        birthDateText = it.birthDateText.ifBlank { null },
                        deathDateText = it.deathDateText.ifBlank { null },
                        ageText = it.ageText.ifBlank { null },
                        relationshipText = it.relationshipText.ifBlank { null }
                    )
                }

                val mediaList = currentState.photos.map {
                    MediaEntity(
                        graveId = 0,
                        filePath = it.toString()
                    )
                }

                graveRepository.saveGraveWithPersonsAndMedia(grave, persons, mediaList)
                _state.update { it.copy(isSaving = false) }
                refreshLocation()
                onSuccess()
            } catch (e: Exception) {
                _state.update { it.copy(isSaving = false, saveError = e.message) }
            }
        }
    }

    private fun incrementLabelString(label: String): String {
        val regex = Regex("(.*?)(\\d+)$")
        val match = regex.find(label) ?: return label
        val prefix = match.groupValues[1]
        val number = match.groupValues[2].toIntOrNull() ?: return label
        return "$prefix${number + 1}"
    }
}
