package com.gravesapp.ui.grave

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gravesapp.data.db.entities.GraveEntity
import com.gravesapp.data.db.entities.MediaEntity
import com.gravesapp.data.db.entities.PersonEntity
import com.gravesapp.data.repository.GraveRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GraveDetailState(
    val graveLabel: String = "",
    val inscription: String = "",
    val notes: String = "",
    val gpsLat: Double? = null,
    val gpsLon: Double? = null,
    val persons: List<PersonFormState> = listOf(PersonFormState()),
    val photos: List<Uri> = emptyList(),
    val isLoading: Boolean = true,
    val isSaved: Boolean = false
)

@HiltViewModel
class GraveDetailViewModel @Inject constructor(
    private val graveRepository: GraveRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GraveDetailState())
    val state: StateFlow<GraveDetailState> = _state.asStateFlow()

    private var graveEntity: GraveEntity? = null

    fun loadGrave(graveId: Long) {
        viewModelScope.launch {
            graveRepository.getGraveWithDetails(graveId).firstOrNull()?.let { details ->
                graveEntity = details.grave
                _state.update {
                    GraveDetailState(
                        graveLabel = details.grave.graveLabel ?: "",
                        inscription = details.grave.inscription ?: "",
                        notes = details.grave.notes ?: "",
                        gpsLat = details.grave.gpsLat,
                        gpsLon = details.grave.gpsLon,
                        persons = if (details.persons.isNotEmpty()) {
                            details.persons.map { p ->
                                PersonFormState(
                                    fullName = p.fullName,
                                    birthYear = p.birthYear?.toString() ?: "",
                                    deathYear = p.deathYear?.toString() ?: "",
                                    birthDateText = p.birthDateText ?: "",
                                    deathDateText = p.deathDateText ?: "",
                                    ageText = p.ageText ?: "",
                                    relationshipText = p.relationshipText ?: "",
                                    isExpanded = false,
                                    showDetails = false
                                )
                            }
                        } else {
                            listOf(PersonFormState())
                        },
                        photos = details.media.map { Uri.parse(it.filePath) },
                        isLoading = false
                    )
                }
            }
        }
    }

    fun updateGraveLabel(label: String) {
        _state.update { it.copy(graveLabel = label) }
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
        _state.update { it.copy(persons = it.persons + PersonFormState()) }
    }

    fun removePerson(index: Int) {
        _state.update { state ->
            if (state.persons.size > 1) {
                state.copy(persons = state.persons.toMutableList().apply { removeAt(index) })
            } else state
        }
    }

    fun save() {
        val grave = graveEntity ?: return
        val currentState = _state.value
        val validPersons = currentState.persons.filter { it.fullName.isNotBlank() }

        viewModelScope.launch {
            val updatedGrave = grave.copy(
                graveLabel = currentState.graveLabel.ifBlank { null },
                inscription = currentState.inscription.ifBlank { null },
                notes = currentState.notes.ifBlank { null }
            )

            val persons = validPersons.map {
                PersonEntity(
                    graveId = grave.id,
                    fullName = it.fullName.trim(),
                    birthYear = it.birthYear.toIntOrNull(),
                    deathYear = it.deathYear.toIntOrNull(),
                    birthDateText = it.birthDateText.ifBlank { null },
                    deathDateText = it.deathDateText.ifBlank { null },
                    ageText = it.ageText.ifBlank { null },
                    relationshipText = it.relationshipText.ifBlank { null }
                )
            }

            val media = currentState.photos.map {
                MediaEntity(graveId = grave.id, filePath = it.toString())
            }

            graveRepository.updateGraveWithPersonsAndMedia(updatedGrave, persons, media)
            _state.update { it.copy(isSaved = true) }
        }
    }

    fun deleteGrave() {
        val grave = graveEntity ?: return
        viewModelScope.launch {
            graveRepository.deleteGrave(grave)
            _state.update { it.copy(isSaved = true) }
        }
    }
}
