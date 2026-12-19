package com.ecodala.feature.map.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.repository.FacilitiesRepository
import com.ecodala.core.domain.model.Biotoilet
import com.ecodala.core.domain.model.WaterStation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FacilityDetailsState(val toilet: Biotoilet? = null, val waterStation: WaterStation? = null, val error: Boolean = false, val saved: Boolean = false, val saving: Boolean = false, val saveError: Boolean = false)

class FacilityDetailsViewModel(private val handle: SavedStateHandle, private val repository: FacilitiesRepository, private val notes: com.ecodala.core.domain.repository.FacilityNotesRepository) : ViewModel() {
    private val state = MutableStateFlow(FacilityDetailsState())
    val uiState = state.asStateFlow()
    init { load() }

    fun save(issue: String, rating: Int) {
        val item = state.value
        if (item.saving) return
        state.value = item.copy(saving = true, saved = false, saveError = false)
        viewModelScope.launch {
            try {
                val toilet = item.toilet
                if (toilet != null) {
                    notes.add(toilet.name, toilet.address, toilet.latitude, toilet.longitude, issue, rating)
                } else {
                    val water = checkNotNull(item.waterStation)
                    notes.add(water.name, water.address, water.latitude, water.longitude, issue, rating)
                }
                state.value = item.copy(saved = true)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                state.value = item.copy(saveError = true)
            }
        }
    }

    fun load() {
        state.value = FacilityDetailsState()
        viewModelScope.launch {
            try {
                val toilet = handle.get<String>("toiletId")?.let { repository.toilet(it) }
                val water = handle.get<String>("stationId")?.let { repository.waterStation(it) }
                state.value = FacilityDetailsState(toilet, water, toilet == null && water == null)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                state.value = FacilityDetailsState(error = true)
            }
        }
    }
}
