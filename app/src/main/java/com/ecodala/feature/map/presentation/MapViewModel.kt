package com.ecodala.feature.map.presentation

import com.ecodala.core.domain.repository.RecyclingPointsRepository
import kotlinx.coroutines.CancellationException
import androidx.lifecycle.ViewModel
import com.ecodala.core.domain.model.MapPosition
import com.ecodala.core.domain.model.RouteCoordinate
import com.ecodala.core.domain.model.RouteProfile
import com.ecodala.core.domain.model.StreetRoute
import com.ecodala.core.domain.repository.StreetRouteRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.viewModelScope
import com.ecodala.core.domain.repository.FacilityNotesRepository
import com.ecodala.core.domain.model.Biotoilet
import com.ecodala.core.domain.model.BiotoiletStatus
import com.ecodala.core.domain.model.BiotoiletType
import com.ecodala.core.domain.model.EcoReport
import com.ecodala.core.domain.model.EcoReportSeverity
import com.ecodala.core.domain.model.EcoReportStatus
import com.ecodala.core.domain.model.RecyclingPoint
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.domain.model.WaterStation
import com.ecodala.core.domain.model.WaterStationStatus
import com.ecodala.core.domain.model.WaterStationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MapUiState(
    val searchQuery: String = "",
    val nearest: Boolean = false,
    val offline: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val allPoints: List<RecyclingPoint> = emptyList(),
    val allBiotoilets: List<Biotoilet> = emptyList(),
    val allWaterStations: List<WaterStation> = emptyList(),
    val allEcoReports: List<EcoReport> = emptyList(),
    val mapLayer: MapLayer = MapLayer.Recycling,
    val selectedWasteType: WasteType? = null,
    val selectedPoint: RecyclingPoint? = null,
    val selectedBiotoilet: Biotoilet? = null,
    val selectedWaterStation: WaterStation? = null,
    val selectedEcoReport: EcoReport? = null,
    val routeDestination: RecyclingPoint? = null,
    val biotoiletFilter: BiotoiletFilter = BiotoiletFilter(),
    val waterStationFilter: WaterStationFilter = WaterStationFilter(),
    val ecoReportFilter: EcoReportFilter = EcoReportFilter(),
    val streetRouteState: StreetRouteUiState = StreetRouteUiState()
) {
    fun located(position: MapPosition?): MapUiState {
        fun distance(lat: Double, lon: Double) = position?.metersTo(MapPosition(lat, lon))
        return copy(
            allPoints = allPoints.map { it.copy(distanceMeters = distance(it.latitude, it.longitude)) },
            allBiotoilets = allBiotoilets.map { it.copy(distanceMeters = distance(it.latitude, it.longitude)) },
            allWaterStations = allWaterStations.map { it.copy(distanceMeters = distance(it.latitude, it.longitude)) }
        )
    }

    val filteredPoints: List<RecyclingPoint>
        get() {
            val normalizedQuery = searchQuery.trim().lowercase()

            val filtered = allPoints.filter { point ->
                val matchesWasteType = selectedWasteType == null ||
                    selectedWasteType in point.acceptedWasteTypes
                val matchesQuery = normalizedQuery.isBlank() ||
                    point.name.lowercase().contains(normalizedQuery) ||
                    point.address.lowercase().contains(normalizedQuery) ||
                    point.acceptedWasteTypes.any { it.title.lowercase().contains(normalizedQuery) }

                matchesWasteType && matchesQuery
            }
            return if (nearest) filtered.sortedBy { it.distanceMeters ?: Int.MAX_VALUE } else filtered
        }

    val filteredBiotoilets: List<Biotoilet>
        get() {
            val normalizedQuery = searchQuery.trim().lowercase()

            return allBiotoilets.filter { toilet ->
                val matchesQuery = normalizedQuery.isBlank() ||
                    toilet.name.lowercase().contains(normalizedQuery) ||
                    toilet.address.lowercase().contains(normalizedQuery)
                val matchesFree = !biotoiletFilter.freeOnly || toilet.type == BiotoiletType.Free
                val matchesPaid = !biotoiletFilter.paidOnly || toilet.type == BiotoiletType.Paid
                val matchesAccessible = !biotoiletFilter.accessibleOnly || toilet.isAccessible == true
                val matchesHighlyRated = !biotoiletFilter.highlyRatedOnly || toilet.cleanlinessRating?.let { it >= 4.3 } == true
                val matchesOpenNow = !biotoiletFilter.openNowOnly || toilet.status == BiotoiletStatus.Open

                matchesQuery && matchesFree && matchesPaid && matchesAccessible && matchesHighlyRated && matchesOpenNow &&
                    (!biotoiletFilter.listed24 || toilet.facts?.listedAs24Hours == true)
            }
        }

    val filteredWaterStations: List<WaterStation>
        get() {
            val normalizedQuery = searchQuery.trim().lowercase()
            val filtered = allWaterStations.filter { station ->
                val matchesQuery = normalizedQuery.isBlank() ||
                    station.name.lowercase().contains(normalizedQuery) ||
                    station.address.lowercase().contains(normalizedQuery)
                val matchesFree = !waterStationFilter.freeOnly ||
                    station.waterType == WaterStationType.FreeDrinkingWater
                val matchesOpen = !waterStationFilter.openNowOnly ||
                    station.status == WaterStationStatus.Available
                val matchesRated = !waterStationFilter.highlyRatedOnly ||
                    station.rating?.let { it >= 4.5 } == true
                val matchesRefill = !waterStationFilter.refillOnly ||
                    station.facts?.bottleRefill == true || station.waterType == WaterStationType.RefillStation

                matchesQuery && matchesFree && matchesOpen && matchesRated && matchesRefill &&
                    (!waterStationFilter.listed24 || station.facts?.listedAs24Hours == true)
            }

            return if (waterStationFilter.nearestOnly) {
                filtered.sortedBy { it.distanceMeters ?: Int.MAX_VALUE }
            } else {
                filtered
            }
        }

    val filteredEcoReports: List<EcoReport>
        get() {
            val normalizedQuery = searchQuery.trim().lowercase()
            val filtered = allEcoReports.filter { report ->
                val matchesQuery = normalizedQuery.isBlank() ||
                    report.title.lowercase().contains(normalizedQuery) ||
                    report.address.lowercase().contains(normalizedQuery) ||
                    report.wasteDescription.lowercase().contains(normalizedQuery)
                val matchesOpen = !ecoReportFilter.activeOnly ||
                    report.status in listOf(EcoReportStatus.Submitted, EcoReportStatus.Verified, EcoReportStatus.InProgress)
                val matchesHigh = !ecoReportFilter.highSeverityOnly || report.severity == EcoReportSeverity.High
                val matchesVerified = !ecoReportFilter.verifiedOnly || report.status == EcoReportStatus.Verified
                val matchesResolved = !ecoReportFilter.resolvedOnly || report.status == EcoReportStatus.Resolved

                matchesQuery && matchesOpen && matchesHigh && matchesVerified && matchesResolved
            }

            return if (ecoReportFilter.nearestOnly) filtered.sortedBy { it.distanceMeters } else filtered
        }
}

enum class MapLayer {
    Recycling,
    Biotoilets,
    WaterStations,
    EcoReports
}

data class BiotoiletFilter(
    val freeOnly: Boolean = false,
    val paidOnly: Boolean = false,
    val accessibleOnly: Boolean = false,
    val listed24: Boolean = false,
    val highlyRatedOnly: Boolean = false,
    val openNowOnly: Boolean = false
)

data class WaterStationFilter(
    val freeOnly: Boolean = false,
    val openNowOnly: Boolean = false,
    val listed24: Boolean = false,
    val highlyRatedOnly: Boolean = false,
    val nearestOnly: Boolean = false,
    val refillOnly: Boolean = false
)

data class EcoReportFilter(
    val activeOnly: Boolean = false,
    val highSeverityOnly: Boolean = false,
    val verifiedOnly: Boolean = false,
    val resolvedOnly: Boolean = false,
    val nearestOnly: Boolean = false
)

data class StreetRouteUiState(
    val pointId: String? = null,
    val profile: RouteProfile? = null,
    val route: StreetRoute? = null,
    val loading: Boolean = false,
    val failed: Boolean = false
)

class MapViewModel(
    private val notes: FacilityNotesRepository,
    private val facilities: com.ecodala.core.domain.repository.FacilitiesRepository,
    private val pointsRepository: RecyclingPointsRepository,
    private val routing: StreetRouteRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var routingJob: Job? = null

    private var refreshJob: kotlinx.coroutines.Job? = null

    init {
        com.ecodala.core.logging.AppLogger.d("MapViewModel init")
        refreshMapData()
    }

    fun refreshMapData() {
        val layer = _uiState.value.mapLayer
        refreshJob?.cancel()
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        refreshJob = viewModelScope.launch {
            try {
                when (layer) {
                    MapLayer.Recycling -> {
                        val points = pointsRepository.loadPoints()
                        _uiState.update { it.copy(allPoints = points.points, offline = points.offline) }
                    }
                    MapLayer.Biotoilets -> {
                        val points = facilities.toilets()
                        _uiState.update { it.copy(allBiotoilets = points.points, offline = points.offline) }
                    }
                    MapLayer.WaterStations -> {
                        val points = facilities.waterStations()
                        _uiState.update { it.copy(allWaterStations = points.points, offline = points.offline) }
                    }
                    MapLayer.EcoReports -> {
                        val reports = notes.all()
                        _uiState.update { it.copy(allEcoReports = reports, offline = false) }
                    }
                }
                _uiState.update { it.copy(isLoading = false) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Unable to load map data.") }
            }
        }
    }

    fun requestStreetRoute(origin: RouteCoordinate, point: RecyclingPoint, profile: RouteProfile) {
        val current = _uiState.value.streetRouteState
        if (current.loading && current.pointId == point.id && current.profile == profile) return
        routingJob?.cancel()
        _uiState.update { it.copy(streetRouteState = StreetRouteUiState(point.id, profile, loading = true)) }
        routingJob = viewModelScope.launch {
            try {
                val route = routing.load(origin, RouteCoordinate(point.latitude, point.longitude), profile)
                _uiState.update { it.copy(streetRouteState = StreetRouteUiState(point.id, profile, route)) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update { it.copy(streetRouteState = StreetRouteUiState(point.id, profile, failed = true)) }
            }
        }
    }

    fun onSearchQueryChange(value: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = value,
                selectedPoint = null,
                selectedBiotoilet = null,
                selectedWaterStation = null,
                selectedEcoReport = null,
                routeDestination = null
            )
        }
    }

    override fun onCleared() {
        com.ecodala.core.logging.AppLogger.d("MapViewModel onCleared")
        super.onCleared()
    }

    fun onMapLayerSelected(layer: MapLayer) {
        if (layer == _uiState.value.mapLayer) return
        _uiState.update { state ->
            state.copy(
                mapLayer = layer,
                selectedPoint = null,
                selectedBiotoilet = null,
                selectedWaterStation = null,
                selectedEcoReport = null,
                routeDestination = null
            )
        }
        refreshMapData()
    }

    fun onWasteTypeSelected(type: WasteType?) {
        _uiState.update { state ->
            state.copy(
                selectedWasteType = type,
                selectedPoint = null,
                selectedBiotoilet = null,
                selectedWaterStation = null,
                selectedEcoReport = null,
                routeDestination = null
            )
        }
    }

    fun onPointSelected(point: RecyclingPoint) {
        _uiState.update { it.copy(selectedPoint = point, selectedBiotoilet = null, selectedWaterStation = null, selectedEcoReport = null) }
    }

    fun onBiotoiletSelected(toilet: Biotoilet) {
        _uiState.update { it.copy(selectedBiotoilet = toilet, selectedPoint = null, selectedWaterStation = null, selectedEcoReport = null) }
    }

    fun onWaterStationSelected(station: WaterStation) {
        _uiState.update { it.copy(selectedWaterStation = station, selectedPoint = null, selectedBiotoilet = null, selectedEcoReport = null) }
    }

    fun onEcoReportSelected(report: EcoReport) {
        _uiState.update { it.copy(selectedEcoReport = report, selectedPoint = null, selectedBiotoilet = null, selectedWaterStation = null) }
    }

    fun toggleBiotoiletFilter(option: BiotoiletFilterOption) {
        _uiState.update { state ->
            val filter = state.biotoiletFilter
            state.copy(
                selectedBiotoilet = null,
                biotoiletFilter = when (option) {
                    BiotoiletFilterOption.Free -> filter.copy(freeOnly = !filter.freeOnly, paidOnly = false)
                    BiotoiletFilterOption.Paid -> filter.copy(paidOnly = !filter.paidOnly, freeOnly = false)
                    BiotoiletFilterOption.Accessible -> filter.copy(accessibleOnly = !filter.accessibleOnly)
                    BiotoiletFilterOption.Listed24 -> filter.copy(listed24 = !filter.listed24)
                    BiotoiletFilterOption.HighlyRated -> filter.copy(highlyRatedOnly = !filter.highlyRatedOnly)
                    BiotoiletFilterOption.OpenNow -> filter.copy(openNowOnly = !filter.openNowOnly)
                }
            )
        }
    }

    fun toggleWaterStationFilter(option: WaterStationFilterOption) {
        _uiState.update { state ->
            val filter = state.waterStationFilter
            state.copy(
                selectedWaterStation = null,
                waterStationFilter = when (option) {
                    WaterStationFilterOption.Free -> filter.copy(freeOnly = !filter.freeOnly)
                    WaterStationFilterOption.OpenNow -> filter.copy(openNowOnly = !filter.openNowOnly)
                    WaterStationFilterOption.Listed24 -> filter.copy(listed24 = !filter.listed24)
                    WaterStationFilterOption.HighlyRated -> filter.copy(highlyRatedOnly = !filter.highlyRatedOnly)
                    WaterStationFilterOption.Nearest -> filter.copy(nearestOnly = !filter.nearestOnly)
                    WaterStationFilterOption.Refill -> filter.copy(refillOnly = !filter.refillOnly)
                }
            )
        }
    }

    fun toggleEcoReportFilter(option: EcoReportFilterOption) {
        _uiState.update { state ->
            val filter = state.ecoReportFilter
            state.copy(
                selectedEcoReport = null,
                ecoReportFilter = when (option) {
                    EcoReportFilterOption.Active -> filter.copy(activeOnly = !filter.activeOnly, resolvedOnly = false)
                    EcoReportFilterOption.HighSeverity -> filter.copy(highSeverityOnly = !filter.highSeverityOnly)
                    EcoReportFilterOption.Verified -> filter.copy(verifiedOnly = !filter.verifiedOnly)
                    EcoReportFilterOption.Resolved -> filter.copy(resolvedOnly = !filter.resolvedOnly, activeOnly = false)
                    EcoReportFilterOption.Nearest -> filter.copy(nearestOnly = !filter.nearestOnly)
                }
            )
        }
    }

    fun onRouteRequested(point: RecyclingPoint) {
        _uiState.update { it.copy(selectedPoint = point, routeDestination = point) }
    }
}

enum class BiotoiletFilterOption {
    Free,
    Paid,
    Accessible,
    Listed24,
    HighlyRated,
    OpenNow
}

enum class WaterStationFilterOption {
    Free,
    OpenNow,
    Listed24,
    HighlyRated,
    Nearest,
    Refill
}

enum class EcoReportFilterOption {
    Active,
    HighSeverity,
    Verified,
    Resolved,
    Nearest
}

private val RecyclingPoint.primaryWasteType: WasteType?
    get() = acceptedWasteTypes.firstOrNull()
