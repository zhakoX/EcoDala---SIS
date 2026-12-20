package com.ecodala.feature.map.presentation

import com.ecodala.core.ui.theme.EcoTypeScale
import com.ecodala.core.ui.theme.EcoPalette
import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.drawable.BitmapDrawable
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.ElectricScooter
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PedalBike
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import com.ecodala.R
import com.ecodala.core.domain.model.RouteCoordinate
import com.ecodala.core.domain.model.RouteProfile
import com.ecodala.core.domain.model.StreetRoute
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.koin.androidx.compose.koinViewModel
import com.ecodala.core.domain.model.RecyclingPoint
import com.ecodala.core.domain.model.Biotoilet
import com.ecodala.core.domain.model.BiotoiletStatus
import com.ecodala.core.domain.model.BiotoiletType
import com.ecodala.core.domain.model.EcoReport
import com.ecodala.core.domain.model.EcoReportSeverity
import com.ecodala.core.domain.model.EcoReportStatus
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.domain.model.WaterStation
import com.ecodala.core.domain.model.WaterStationStatus
import com.ecodala.core.domain.model.WaterStationType
import com.ecodala.core.localization.LocalEcoStrings
import com.ecodala.core.localization.access
import com.ecodala.core.localization.accessible
import com.ecodala.core.localization.biotoiletStatusName
import com.ecodala.core.localization.biotoiletTypeName
import com.ecodala.core.localization.biotoilets
import com.ecodala.core.localization.distance
import com.ecodala.core.localization.ecoReportSeverityName
import com.ecodala.core.localization.ecoReportStatusName
import com.ecodala.core.localization.ecoReports
import com.ecodala.core.localization.family
import com.ecodala.core.localization.free
import com.ecodala.core.localization.freeOnly
import com.ecodala.core.localization.highSeverity
import com.ecodala.core.localization.highlyRated
import com.ecodala.core.localization.hours
import com.ecodala.core.localization.limited
import com.ecodala.core.localization.nearest
import com.ecodala.core.localization.openDetails
import com.ecodala.core.localization.openNow
import com.ecodala.core.localization.openReport
import com.ecodala.core.localization.paid
import com.ecodala.core.localization.refill
import com.ecodala.core.localization.standard
import com.ecodala.core.localization.type
import com.ecodala.core.localization.waterStationStatusName
import com.ecodala.core.localization.waterStationTypeName
import com.ecodala.core.localization.waterStations
import com.ecodala.core.ui.components.EcoErrorState
import com.ecodala.core.ui.components.EcoInlineLoading
import com.ecodala.core.ui.theme.EcoDalaTheme
import com.ecodala.core.ui.theme.EcoGreen
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.CancellationTokenSource

import kotlinx.coroutines.launch


import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.Polygon

@Composable
fun MapRoute(
    onPointDetailsClick: (String) -> Unit,
    onBiotoiletDetailsClick: (String) -> Unit,
    onWaterStationDetailsClick: (String) -> Unit,
    onEcoReportDetailsClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MapViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MapScreen(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onMapLayerSelected = viewModel::onMapLayerSelected,
        onWasteTypeSelected = viewModel::onWasteTypeSelected,
        onBiotoiletFilterToggle = viewModel::toggleBiotoiletFilter,
        onWaterStationFilterToggle = viewModel::toggleWaterStationFilter,
        onEcoReportFilterToggle = viewModel::toggleEcoReportFilter,
        onPointSelected = viewModel::onPointSelected,
        onBiotoiletSelected = viewModel::onBiotoiletSelected,
        onWaterStationSelected = viewModel::onWaterStationSelected,
        onEcoReportSelected = viewModel::onEcoReportSelected,
        onRouteClick = viewModel::onRouteRequested,
        onPointClick = { onPointDetailsClick(it.id) },
        onBiotoiletClick = { onBiotoiletDetailsClick(it.id) },
        onWaterStationClick = { onWaterStationDetailsClick(it.id) },
        onEcoReportClick = { onEcoReportDetailsClick(it.id) },
        onRetryClick = viewModel::refreshMapData,
        onStreetRouteRequested = { start, destination, profile ->
            viewModel.requestStreetRoute(RouteCoordinate(start.latitude, start.longitude), destination, profile)
        },
        modifier = modifier
    )
}

@Composable
fun MapScreen(
    uiState: MapUiState,
    onSearchQueryChange: (String) -> Unit,
    onMapLayerSelected: (MapLayer) -> Unit,
    onWasteTypeSelected: (WasteType?) -> Unit,
    onBiotoiletFilterToggle: (BiotoiletFilterOption) -> Unit,
    onWaterStationFilterToggle: (WaterStationFilterOption) -> Unit,
    onEcoReportFilterToggle: (EcoReportFilterOption) -> Unit,
    onPointSelected: (RecyclingPoint) -> Unit,
    onBiotoiletSelected: (Biotoilet) -> Unit,
    onWaterStationSelected: (WaterStation) -> Unit,
    onEcoReportSelected: (EcoReport) -> Unit,
    onRouteClick: (RecyclingPoint) -> Unit,
    onPointClick: (RecyclingPoint) -> Unit,
    onBiotoiletClick: (Biotoilet) -> Unit,
    onWaterStationClick: (WaterStation) -> Unit,
    onEcoReportClick: (EcoReport) -> Unit,
    modifier: Modifier = Modifier,
    onRetryClick: () -> Unit = {},
    onStreetRouteRequested: (GeoPoint, RecyclingPoint, RouteProfile) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    val routingState = uiState.streetRouteState
    var showPointList by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasLocationPermission by remember {
        mutableStateOf(context.hasLocationPermission())
    }
    var deviceLocationEnabled by remember {
        mutableStateOf(context.isDeviceLocationEnabled())
    }
    var userLocation by remember { mutableStateOf<GeoPoint?>(null) }
    var userLocationAccuracyMeters by remember { mutableStateOf<Float?>(null) }
    var locationLoading by remember { mutableStateOf(false) }
    var locationServiceDisabled by remember {
        mutableStateOf(hasLocationPermission && !deviceLocationEnabled)
    }
    val locatedState = remember(uiState, userLocation, hasLocationPermission, deviceLocationEnabled) {
        val fix = userLocation?.takeIf { hasLocationPermission && deviceLocationEnabled }
        uiState.located(fix?.let { com.ecodala.core.domain.model.MapPosition(it.latitude, it.longitude) })
    }
    if (showPointList) {
        RecyclingPointList(
            state = locatedState,
            retry = onRetryClick,
            close = { showPointList = false },
            openToilet = { showPointList = false; onBiotoiletClick(it) },
            openWater = { showPointList = false; onWaterStationClick(it) },
            open = { showPointList = false; onPointClick(it) }
        )
    }
    val initialPoint = uiState.selectedPoint ?: locatedState.filteredPoints.firstOrNull()
    val initialBiotoilet = uiState.selectedBiotoilet ?: locatedState.filteredBiotoilets.firstOrNull()
    val initialWaterStation = uiState.selectedWaterStation ?: locatedState.filteredWaterStations.firstOrNull()
    val initialEcoReport = uiState.selectedEcoReport ?: uiState.filteredEcoReports.firstOrNull()
    val initialGeoPoint = when (uiState.mapLayer) {
        MapLayer.Biotoilets -> initialBiotoilet?.toGeoPoint() ?: GeoPoint(43.238949, 76.889709)
        MapLayer.WaterStations -> initialWaterStation?.toGeoPoint() ?: GeoPoint(43.238949, 76.889709)
        MapLayer.EcoReports -> initialEcoReport?.toGeoPoint() ?: GeoPoint(43.238949, 76.889709)
        MapLayer.Recycling -> initialPoint?.toGeoPoint() ?: GeoPoint(43.238949, 76.889709)
    }
    var mapView by remember { mutableStateOf<MapView?>(null) }
    val coroutineScope = rememberCoroutineScope()
    var isPreviewExpanded by remember { mutableStateOf(false) }
    var selectedRouteMode by rememberSaveable { mutableStateOf(RouteMode.Walk) }
    var pendingRouteMode by rememberSaveable { mutableStateOf<RouteMode?>(null) }
    val routeForSelection = routingState.takeIf {
        it.pointId == uiState.routeDestination?.id && it.profile == selectedRouteMode.profile
    }
    val fusedLocationClient = remember(context) {
        LocationServices.getFusedLocationProviderClient(context)
    }
    val locationPermissionPrefs = remember(context) {
        context.getSharedPreferences("map_permission", Context.MODE_PRIVATE)
    }
    var showLocationPermissionPrompt by remember {
        mutableStateOf(
            !hasLocationPermission &&
                locationPermissionPrefs.getString(LOCATION_CHOICE_KEY, null) != LOCATION_CHOICE_NEVER
        )
    }

    fun updateUserLocation(location: Location?) {
        location ?: return
        val target = GeoPoint(location.latitude, location.longitude)
        userLocation = target
        userLocationAccuracyMeters = if (location.hasAccuracy()) location.accuracy else null
        locationLoading = false
        coroutineScope.launch {
            val targetZoom = when {
                location.hasAccuracy() && location.accuracy <= 30f -> 17.5
                location.hasAccuracy() && location.accuracy <= 100f -> 16.5
                else -> 15.5
            }
            mapView?.controller?.setZoom(targetZoom)
            mapView?.controller?.animateTo(target)
        }
    }

    @SuppressLint("MissingPermission")
    fun startPreciseLocationUpdates() {
        locationLoading = true
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1_500L)
            .setMinUpdateIntervalMillis(700L)
            .setMaxUpdateDelayMillis(2_000L)
            .setMaxUpdates(5)
            .build()
        lateinit var callback: LocationCallback
        callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val bestLocation = result.locations
                    .filter { it.latitude != 0.0 && it.longitude != 0.0 }
                    .minByOrNull { if (it.hasAccuracy()) it.accuracy else Float.MAX_VALUE }
                    ?: result.lastLocation

                updateUserLocation(bestLocation)

                if (bestLocation?.hasAccuracy() == true && bestLocation.accuracy <= 25f) {
                    fusedLocationClient.removeLocationUpdates(callback)
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
    }

    @SuppressLint("MissingPermission")
    fun loadUserLocation() {
        if (!context.hasLocationPermission()) return
        if (!context.isDeviceLocationEnabled()) {
            locationServiceDisabled = true
            locationLoading = false
            return
        }

        locationServiceDisabled = false
        locationLoading = true

        val cancellationTokenSource = CancellationTokenSource()
        fusedLocationClient
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationTokenSource.token)
            .addOnSuccessListener { location ->
                if (location != null) {
                    updateUserLocation(location)
                    if (!location.hasAccuracy() || location.accuracy > 25f) {
                        startPreciseLocationUpdates()
                    }
                } else {
                    startPreciseLocationUpdates()
                }
            }
            .addOnFailureListener {
                fusedLocationClient.lastLocation
                    .addOnSuccessListener { location ->
                        if (location != null) {
                            updateUserLocation(location)
                            startPreciseLocationUpdates()
                        } else {
                            startPreciseLocationUpdates()
                        }
                    }
            }
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (hasLocationPermission) {
            loadUserLocation()
        }
    }

    fun requestOrMoveToUserLocation() {
        deviceLocationEnabled = context.isDeviceLocationEnabled()
        if (hasLocationPermission) {
            loadUserLocation()
        } else {
            showLocationPermissionPrompt = true
        }
    }

    LaunchedEffect(Unit) {
        if (hasLocationPermission) {
            loadUserLocation()
        }
    }

    DisposableEffect(lifecycleOwner, hasLocationPermission) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                deviceLocationEnabled = context.isDeviceLocationEnabled()
                if (hasLocationPermission && deviceLocationEnabled) {
                    locationServiceDisabled = false
                    loadUserLocation()
                } else if (hasLocationPermission) {
                    locationServiceDisabled = true
                }
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(uiState.selectedPoint?.id) {
        isPreviewExpanded = false
        uiState.selectedPoint?.let { point ->
            mapView?.controller?.setZoom(14.5)
            mapView?.controller?.animateTo(point.toGeoPoint())
        }
    }

    LaunchedEffect(uiState.routeDestination?.id) {
        uiState.routeDestination?.let { point ->
            mapView?.controller?.setZoom(13.4)
            mapView?.controller?.animateTo(point.toGeoPoint())
        }
    }

    val pendingMode = pendingRouteMode
    val routeStart = userLocation
    val routeTarget = uiState.selectedPoint
    if (pendingMode != null && routeStart != null && routeTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingRouteMode = null },
            title = { Text(stringResource(R.string.route_consent_title)) },
            text = { Text(stringResource(R.string.route_consent_body)) },
            confirmButton = {
                TextButton(onClick = {
                    pendingRouteMode = null
                    selectedRouteMode = pendingMode
                    onRouteClick(routeTarget)
                    pendingMode.profile?.let { onStreetRouteRequested(routeStart, routeTarget, it) }
                }) { Text(stringResource(R.string.route_continue)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingRouteMode = null }) { Text(stringResource(android.R.string.cancel)) }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OpenStreetMapView(
            modifier = Modifier.fillMaxSize(),
            initialCenter = initialGeoPoint,
            points = if (uiState.mapLayer == MapLayer.Recycling) locatedState.filteredPoints else emptyList(),
            biotoilets = if (uiState.mapLayer == MapLayer.Biotoilets) locatedState.filteredBiotoilets else emptyList(),
            waterStations = if (uiState.mapLayer == MapLayer.WaterStations) locatedState.filteredWaterStations else emptyList(),
            ecoReports = if (uiState.mapLayer == MapLayer.EcoReports) uiState.filteredEcoReports else emptyList(),
            selectedPoint = if (uiState.mapLayer == MapLayer.Recycling) uiState.selectedPoint else null,
            selectedBiotoilet = uiState.selectedBiotoilet,
            selectedWaterStation = uiState.selectedWaterStation,
            selectedEcoReport = uiState.selectedEcoReport,
            routeDestination = uiState.routeDestination,
            userLocation = userLocation,
            userLocationAccuracyMeters = userLocationAccuracyMeters,
            streetRoutePoints = routeForSelection?.route?.points.orEmpty().map { GeoPoint(it.latitude, it.longitude) },
            onMapReady = { mapView = it },
            onPointSelected = onPointSelected,
            onBiotoiletSelected = onBiotoiletSelected,
            onWaterStationSelected = onWaterStationSelected,
            onEcoReportSelected = onEcoReportSelected
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(top = 24.dp)
        ) {
            MapSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                onListClick = { onMapLayerSelected(MapLayer.Recycling); showPointList = true }
            )

            Spacer(modifier = Modifier.height(14.dp))

            WasteFilterRow(
                selectedLayer = uiState.mapLayer,
                onMapLayerSelected = onMapLayerSelected,
                selectedWasteType = uiState.selectedWasteType,
                onWasteTypeSelected = onWasteTypeSelected,
                biotoiletFilter = uiState.biotoiletFilter,
                onBiotoiletFilterToggle = onBiotoiletFilterToggle,
                waterStationFilter = uiState.waterStationFilter,
                onWaterStationFilterToggle = onWaterStationFilterToggle,
                ecoReportFilter = uiState.ecoReportFilter,
                onEcoReportFilterToggle = onEcoReportFilterToggle
            )

            if (locationServiceDisabled) {
                Spacer(modifier = Modifier.height(12.dp))
                LocationServiceHint(
                    onEnableClick = {
                        context.openLocationSettings()
                    }
                )
            }

            if (uiState.isLoading) {
                Spacer(modifier = Modifier.height(12.dp))
                EcoInlineLoading(label = "Refreshing map data...")
            }

            uiState.errorMessage?.let { message ->
                Spacer(modifier = Modifier.height(12.dp))
                EcoErrorState(
                    message = "Showing saved data where available. $message",
                    onRetryClick = onRetryClick
                )
            }
        }

        if (
            (uiState.mapLayer == MapLayer.Recycling && locatedState.filteredPoints.isEmpty()) ||
            (uiState.mapLayer == MapLayer.Biotoilets && locatedState.filteredBiotoilets.isEmpty()) ||
            (uiState.mapLayer == MapLayer.WaterStations && locatedState.filteredWaterStations.isEmpty()) ||
            (uiState.mapLayer == MapLayer.EcoReports && uiState.filteredEcoReports.isEmpty())
        ) {
            EmptyMapResult(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 28.dp)
            )
        }

        if (
            showLocationPermissionPrompt &&
            !hasLocationPermission
        ) {
            if (!deviceLocationEnabled) {
                LocationEnablePromptCard(
                    onTurnOnClick = {
                        context.openLocationSettings()
                    },
                    onNeverClick = {
                        locationPermissionPrefs.edit { putString(LOCATION_CHOICE_KEY, LOCATION_CHOICE_NEVER) }
                        showLocationPermissionPrompt = false
                    },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                )
            } else {
                LocationChoicePromptCard(
                    onAlwaysClick = {
                        locationPermissionPrefs.edit { putString(LOCATION_CHOICE_KEY, LOCATION_CHOICE_ALWAYS) }
                        showLocationPermissionPrompt = false
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    onOneTimeClick = {
                        showLocationPermissionPrompt = false
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    onNeverClick = {
                        locationPermissionPrefs.edit { putString(LOCATION_CHOICE_KEY, LOCATION_CHOICE_NEVER) }
                        showLocationPermissionPrompt = false
                    },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                )
            }
        }

        MapFloatingControls(
            onMyLocationClick = ::requestOrMoveToUserLocation,
            isLocationLoading = locationLoading,
            accuracyMeters = userLocationAccuracyMeters,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = 18.dp,
                    bottom = if (uiState.selectedPoint != null) {
                        if (isPreviewExpanded) 316.dp else 162.dp
                    } else {
                        92.dp
                    }
                )
        )

        if (uiState.mapLayer == MapLayer.EcoReports) {
            uiState.selectedEcoReport?.let { report ->
                EcoReportPreviewCard(
                    report = report,
                    onClick = { onEcoReportClick(report) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 0.dp)
                )
            }
        } else if (uiState.mapLayer == MapLayer.WaterStations) {
            uiState.selectedWaterStation?.let { station ->
                WaterStationPreviewCard(
                    station = station,
                    onClick = { onWaterStationClick(station) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 0.dp)
                )
            }
        } else if (uiState.mapLayer == MapLayer.Biotoilets) {
            uiState.selectedBiotoilet?.let { toilet ->
                BiotoiletPreviewCard(
                    toilet = toilet,
                    onClick = { onBiotoiletClick(toilet) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 0.dp)
                )
            }
        } else {
            uiState.selectedPoint?.let { point ->
            RecyclingPointPreviewCard(
                point = point,
                onClick = { onPointClick(point) },
                onRouteClick = {
                    if (userLocation == null) {
                        requestOrMoveToUserLocation()
                    } else {
                        isPreviewExpanded = true
                        if (selectedRouteMode.profile == null) onRouteClick(point)
                        else pendingRouteMode = selectedRouteMode
                    }
                },
                expanded = isPreviewExpanded,
                onExpandedChange = { isPreviewExpanded = it },
                userLocation = userLocation,
                routeActive = uiState.routeDestination?.id == point.id,
                selectedRouteMode = selectedRouteMode,
                onRouteModeSelected = { mode ->
                    if (mode.profile == null) selectedRouteMode = mode
                    else pendingRouteMode = mode
                },
                streetRoute = routeForSelection?.route,
                routeLoading = routeForSelection?.loading == true,
                routeError = routeForSelection?.failed == true,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 0.dp)
            )
            }
        }
    }
}

@Composable
private fun MapFloatingControls(
    onMyLocationClick: () -> Unit,
    isLocationLoading: Boolean,
    accuracyMeters: Float?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(if (accuracyMeters != null) 72.dp else 50.dp)
                .clickable(onClick = onMyLocationClick),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = "My location",
                    tint = if (isLocationLoading) MaterialTheme.colorScheme.onSurfaceVariant else EcoGreen,
                    modifier = Modifier.size(24.dp)
                )
                accuracyMeters?.let {
                    Text(
                        text = "±${it.roundToInt()}m",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = EcoTypeScale.Size10,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationEnablePromptCard(
    onTurnOnClick: () -> Unit,
    onNeverClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        val strings = LocalEcoStrings.current
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(EcoPalette.Green94Variant2, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = EcoGreen,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Turn on phone location",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "First enable location on your phone. Then EcoDala will ask permission and show your exact position on the map.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            LocationPromptButton(
                label = "Turn on phone location",
                containerColor = EcoGreen,
                contentColor = Color.White,
                onClick = onTurnOnClick
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Never",
                modifier = Modifier.clickable(onClick = onNeverClick),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun LocationChoicePromptCard(
    onAlwaysClick: () -> Unit,
    onOneTimeClick: () -> Unit,
    onNeverClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(EcoPalette.Blue94, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = null,
                    tint = EcoPalette.Blue54,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Location access",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Choose how EcoDala can use your location on the map. After your choice, Android will ask for system permission.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            LocationPromptButton(
                label = "Always",
                containerColor = EcoGreen,
                contentColor = Color.White,
                onClick = onAlwaysClick
            )

            Spacer(modifier = Modifier.height(10.dp))

            LocationPromptButton(
                label = "One time",
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface,
                onClick = onOneTimeClick
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Never",
                modifier = Modifier.clickable(onClick = onNeverClick),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun LocationPermissionHint(onRequestClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onRequestClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = null,
            tint = EcoGreen,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.size(10.dp))
        Text(
            text = "Enable location to show nearby recycling points",
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun LocationPermissionPromptCard(
    onAllowClick: () -> Unit,
    onLaterClick: () -> Unit,
    onNeverClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(EcoPalette.Blue94, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = null,
                    tint = EcoPalette.Blue54,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Геолокацияны қосамыз ба?",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "EcoDala картада сенің орныңды көрсетіп, жақын recycling point-терді табуға көмектеседі.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            LocationPromptButton(
                label = "Рұқсат беру",
                containerColor = EcoGreen,
                contentColor = Color.White,
                onClick = onAllowClick
            )

            Spacer(modifier = Modifier.height(10.dp))

            LocationPromptButton(
                label = "Кейін",
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface,
                onClick = onLaterClick
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Геолокациясыз жалғастыру",
                modifier = Modifier.clickable(onClick = onNeverClick),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun LocationPromptButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun LocationServiceHint(onEnableClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onEnableClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.MyLocation,
            contentDescription = null,
            tint = EcoPalette.Blue54,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.size(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Turn on phone location",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Enable GPS to show your exact position",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun MapSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onListClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = EcoPalette.Neutral44,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.size(14.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = EcoTypeScale.Size15
            ),
            decorationBox = { innerTextField ->
                if (query.isEmpty()) {
                    Text(
                        text = LocalEcoStrings.current.searchLocation,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = EcoTypeScale.Size15
                    )
                }
                innerTextField()
            }
        )
        IconButton(onClick = onListClick) {
            Icon(Icons.Filled.FilterList, androidx.compose.ui.res.stringResource(com.ecodala.R.string.recycling_list), tint = EcoGreen)
        }
    }
}

@Composable
private fun EmptyMapResult(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = EcoGreen,
            modifier = Modifier.size(30.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.no_points),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.recycling_search_hint),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private const val LOCATION_CHOICE_KEY = "location_choice"
private const val LOCATION_CHOICE_ALWAYS = "always"
private const val LOCATION_CHOICE_NEVER = "never"

internal fun Context.hasLocationPermission(): Boolean {
    val fineLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarseLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fineLocation == PackageManager.PERMISSION_GRANTED ||
        coarseLocation == PackageManager.PERMISSION_GRANTED
}

internal fun Context.isDeviceLocationEnabled(): Boolean {
    val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        locationManager.isLocationEnabled
    } else {
        locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }
}

private fun Context.openLocationSettings() {
    startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
}

@Preview(name = "Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun MapScreenPreview() {
    EcoDalaTheme(darkTheme = androidx.compose.foundation.isSystemInDarkTheme()) {
        MapScreen(
            uiState = MapUiState(),
            onSearchQueryChange = {},
            onMapLayerSelected = {},
            onWasteTypeSelected = {},
            onBiotoiletFilterToggle = {},
            onWaterStationFilterToggle = {},
            onEcoReportFilterToggle = {},
            onPointSelected = {},
            onBiotoiletSelected = {},
            onWaterStationSelected = {},
            onEcoReportSelected = {},
            onRouteClick = {},
            onPointClick = {},
            onBiotoiletClick = {},
            onWaterStationClick = {},
            onEcoReportClick = {}
        )
    }
}
