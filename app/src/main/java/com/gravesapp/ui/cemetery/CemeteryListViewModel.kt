package com.gravesapp.ui.cemetery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gravesapp.data.db.entities.CemeteryEntity
import com.gravesapp.data.db.relations.CemeteryWithGraveCount
import com.gravesapp.data.repository.CemeteryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CemeteryListViewModel @Inject constructor(
    private val repository: CemeteryRepository
) : ViewModel() {

    val cemeteries: StateFlow<List<CemeteryWithGraveCount>> = repository
        .getAllCemeteriesWithGraveCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteCemetery(cemetery: CemeteryEntity) {
        viewModelScope.launch {
            repository.deleteCemetery(cemetery)
        }
    }
}
