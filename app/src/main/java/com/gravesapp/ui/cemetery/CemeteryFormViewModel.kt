package com.gravesapp.ui.cemetery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gravesapp.data.db.entities.CemeteryEntity
import com.gravesapp.data.repository.CemeteryRepository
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

data class CemeteryFormState(
    val name: String = "",
    val locationNote: String = "",
    val centerLat: Double? = null,
    val centerLon: Double? = null,
    val nameError: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val savedCemeteryId: Long? = null,
    val locationStatus: String = ""
)

@HiltViewModel
class CemeteryFormViewModel @Inject constructor(
    private val repository: CemeteryRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {

    private val _state = MutableStateFlow(CemeteryFormState())
    val state: StateFlow<CemeteryFormState> = _state.asStateFlow()

    private var editingCemetery: CemeteryEntity? = null

    fun loadCemetery(cemeteryId: Long) {
        viewModelScope.launch {
            repository.getCemeteryById(cemeteryId).firstOrNull()?.let { cemetery ->
                editingCemetery = cemetery
                _state.update {
                    it.copy(
                        name = cemetery.name,
                        locationNote = cemetery.locationNote ?: "",
                        centerLat = cemetery.centerLat,
                        centerLon = cemetery.centerLon
                    )
                }
            }
        }
    }

    fun updateName(name: String) {
        _state.update { it.copy(name = name, nameError = false) }
    }

    fun updateLocationNote(note: String) {
        _state.update { it.copy(locationNote = note) }
    }

    fun fetchGps() {
        viewModelScope.launch {
            _state.update { it.copy(locationStatus = "Getting location...") }
            when (val result = locationHelper.getCurrentLocation()) {
                is LocationResult.Success -> {
                    _state.update {
                        it.copy(
                            centerLat = result.lat,
                            centerLon = result.lon,
                            locationStatus = "GPS locked (±${result.accuracyMeters.toInt()}m)"
                        )
                    }
                }
                is LocationResult.Stale -> {
                    _state.update {
                        it.copy(
                            centerLat = result.lat,
                            centerLon = result.lon,
                            locationStatus = "Using last fix (±${result.accuracyMeters.toInt()}m)"
                        )
                    }
                }
                is LocationResult.Unavailable -> {
                    _state.update { it.copy(locationStatus = "GPS unavailable") }
                }
            }
        }
    }

    fun save(navigateToRecording: Boolean) {
        val currentState = _state.value
        if (currentState.name.isBlank()) {
            _state.update { it.copy(nameError = true) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            val existing = editingCemetery
            if (existing != null) {
                val updated = existing.copy(
                    name = currentState.name.trim(),
                    locationNote = currentState.locationNote.trim().ifBlank { null },
                    centerLat = currentState.centerLat,
                    centerLon = currentState.centerLon
                )
                repository.updateCemetery(updated)
                _state.update {
                    it.copy(
                        isLoading = false,
                        isSaved = true,
                        savedCemeteryId = if (navigateToRecording) updated.id else null
                    )
                }
            } else {
                val cemetery = CemeteryEntity(
                    name = currentState.name.trim(),
                    locationNote = currentState.locationNote.trim().ifBlank { null },
                    centerLat = currentState.centerLat,
                    centerLon = currentState.centerLon
                )
                val id = repository.insertCemetery(cemetery)
                _state.update {
                    it.copy(
                        isLoading = false,
                        isSaved = true,
                        savedCemeteryId = if (navigateToRecording) id else null
                    )
                }
            }
        }
    }
}
