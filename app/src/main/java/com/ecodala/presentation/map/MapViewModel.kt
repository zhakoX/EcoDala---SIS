package com.ecodala.presentation.map

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecodala.data.repository.LocalEcoRepository
import com.ecodala.domain.model.RecyclingPoint
import com.ecodala.domain.model.WasteType
import com.ecodala.domain.repository.RecyclingPointsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MapUiState(
    val searchQuery: String = "",
    val selectedWasteType: WasteType? = null,
    val allPoints: List<RecyclingPoint> = emptyList(),
    val favouriteIds: Set<String> = emptySet(),
    val selectedPoint: RecyclingPoint? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val demoErrorEnabled: Boolean = false,
    val showList: Boolean = false,
    val favouriteSaveFailed: Boolean = false
) {
    val filteredPoints: List<RecyclingPoint>
        get() {
            val query = searchQuery.trim()
            val wasteType = selectedWasteType
            return allPoints.filter { point ->
                val matchesType = wasteType == null || wasteType in point.acceptedWasteTypes
                val matchesSearch = query.isEmpty() || point.name.contains(query, ignoreCase = true) ||
                    point.address.contains(query, ignoreCase = true) ||
                    point.acceptedWasteTypes.any { it.title.contains(query, ignoreCase = true) }
                matchesType && matchesSearch
            }
        }
}

class MapViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: LocalEcoRepository,
    private val recyclingPointsRepository: RecyclingPointsRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MapUiState(
        searchQuery = savedStateHandle["search"] ?: "",
        selectedWasteType = WasteType.entries.firstOrNull { it.name == savedStateHandle.get<String>("category") },
        showList = savedStateHandle["showList"] ?: false
    ))
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        Log.d("SIS4.MapViewModel", "init instance=${hashCode()}")
        viewModelScope.launch {
            repository.data.collect { data -> _uiState.update { it.copy(favouriteIds = data.favouriteIds) } }
        }
        refreshMapData()
    }

    private fun refreshMapData() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedPoint = null) }
            val demoErrorEnabled = _uiState.value.demoErrorEnabled
            val result = if (demoErrorEnabled) {
                repository.simulatePointsError()
            } else {
                try {
                    Result.success(recyclingPointsRepository.loadPoints())
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    Result.failure(error)
                }
            }
            val error = result.exceptionOrNull()
            val points = if (error != null && !demoErrorEnabled) {
                Log.w("EcoDala.Map", "Overpass request failed", error)
                recyclingPointsRepository.offlinePoints()
            } else {
                result.getOrDefault(emptyList()).also {
                    if (error == null) Log.i("EcoDala.Map", "Loaded ${it.size} points from Overpass")
                }
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    allPoints = points,
                    errorMessage = error?.let { failure -> failure.message ?: "Loading failed" },
                )
            }
        }
    }

    fun onSearchQueryChange(value: String) {
        savedStateHandle["search"] = value
        _uiState.update { it.copy(searchQuery = value, selectedPoint = null) }
    }

    fun onCategorySelected(type: WasteType?) {
        savedStateHandle["category"] = type?.name
        _uiState.update { it.copy(selectedWasteType = type, selectedPoint = null) }
    }

    fun onFavouriteClick(id: String) {
        viewModelScope.launch {
            try {
                repository.setFavourite(id)
                _uiState.update { it.copy(favouriteSaveFailed = false) }
            } catch (error: java.io.IOException) {
                Log.w("EcoDala.Map", "Could not save favourite", error)
                _uiState.update { it.copy(favouriteSaveFailed = true) }
            }
        }
    }

    fun onPointSelected(point: RecyclingPoint) { _uiState.update { it.copy(selectedPoint = point) } }
    fun onSelectionDismiss() { _uiState.update { it.copy(selectedPoint = null) } }
    fun onRetry() = refreshMapData()
    fun onDemoErrorClick() {
        _uiState.update { it.copy(demoErrorEnabled = true) }
        refreshMapData()
    }
    fun onDemoErrorDisabled() {
        _uiState.update { it.copy(demoErrorEnabled = false) }
        refreshMapData()
    }
    fun onListModeChange() {
        val showList = !_uiState.value.showList
        savedStateHandle["showList"] = showList
        _uiState.update { it.copy(showList = showList, selectedPoint = null) }
    }

    override fun onCleared() {
        Log.d("SIS4.MapViewModel", "onCleared instance=${hashCode()}")
    }
}
