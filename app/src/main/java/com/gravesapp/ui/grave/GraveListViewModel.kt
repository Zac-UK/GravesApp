package com.gravesapp.ui.grave

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gravesapp.data.db.entities.GraveEntity
import com.gravesapp.data.db.relations.GraveWithPersonsAndMedia
import com.gravesapp.data.repository.GraveRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GraveListViewModel @Inject constructor(
    private val graveRepository: GraveRepository
) : ViewModel() {

    private var _graves: StateFlow<List<GraveWithPersonsAndMedia>>? = null

    fun getGraves(cemeteryId: Long): StateFlow<List<GraveWithPersonsAndMedia>> {
        return _graves ?: graveRepository.getGravesForCemetery(cemeteryId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
            .also { _graves = it }
    }

    fun deleteGrave(grave: GraveEntity) {
        viewModelScope.launch {
            graveRepository.deleteGrave(grave)
        }
    }
}
