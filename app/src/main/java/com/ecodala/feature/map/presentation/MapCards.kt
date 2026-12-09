package com.ecodala.feature.map.presentation

import com.ecodala.core.ui.theme.EcoPalette
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.ElectricScooter
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PedalBike
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ecodala.core.domain.model.RecyclingPoint
import com.ecodala.core.domain.model.Biotoilet
import com.ecodala.core.domain.model.EcoReport
import com.ecodala.core.domain.model.WaterStation
import com.ecodala.core.localization.LocalEcoStrings
import com.ecodala.core.localization.access
import com.ecodala.core.localization.accessible
import com.ecodala.core.localization.biotoiletStatusName
import com.ecodala.core.localization.biotoiletTypeName
import com.ecodala.core.localization.distance
import com.ecodala.core.localization.ecoReportSeverityName
import com.ecodala.core.localization.ecoReportStatusName
import com.ecodala.core.localization.family
import com.ecodala.core.localization.hours
import com.ecodala.core.localization.limited
import com.ecodala.core.localization.openDetails
import com.ecodala.core.localization.openReport
import com.ecodala.core.localization.standard
import com.ecodala.core.localization.type
import com.ecodala.core.localization.waterStationStatusName
import com.ecodala.core.localization.waterStationTypeName
import com.ecodala.core.ui.theme.EcoGreen
import kotlin.math.roundToInt
import org.osmdroid.util.GeoPoint
import androidx.compose.ui.res.stringResource
import com.ecodala.R
import com.ecodala.core.data.repository.RouteProfile
import com.ecodala.core.data.repository.StreetRoute

@Composable
internal fun RecyclingPointPreviewCard(
    point: RecyclingPoint,
    onClick: () -> Unit,
    onRouteClick: () -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    userLocation: GeoPoint?,
    routeActive: Boolean,
    selectedRouteMode: RouteMode,
    onRouteModeSelected: (RouteMode) -> Unit,
    streetRoute: StreetRoute?,
    routeLoading: Boolean,
    routeError: Boolean,
    modifier: Modifier = Modifier
) {
    val strings = LocalEcoStrings.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 46.dp, height = 4.dp)
                    .background(EcoPalette.Neutral86, RoundedCornerShape(4.dp))
                    .clickable { onExpandedChange(!expanded) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExpandedChange(!expanded) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(EcoPalette.Green93Variant3, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Recycling,
                        contentDescription = null,
                        tint = EcoGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.size(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = point.name.replace("Green ", "GreenPoint "),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.openUntil,
                        color = EcoPalette.Neutral43,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(EcoGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open details",
                        tint = Color.White
                    )
                }
            }

            if (!expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = EcoGreen,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = pointSummary(point),
                        color = EcoPalette.Green32Variant2,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                return@Column
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = EcoGreen,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = pointSummary(point),
                    color = EcoPalette.Green32Variant2,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoTile(
                    title = strings.acceptedItems,
                    value = point.acceptedWasteTypes.take(3).joinToString(", ") { strings.wasteTypeName(it) },
                    modifier = Modifier.weight(1f)
                )
                InfoTile(
                    title = strings.reward,
                    value = strings.points(point.rewardPoints),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MapCardActionButton(
                    label = "Route",
                    icon = Icons.Filled.LocationOn,
                    onClick = onRouteClick,
                    modifier = Modifier.weight(1f)
                )
                MapCardActionButton(
                    label = "Details",
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    onClick = onClick,
                    modifier = Modifier.weight(1f)
                )
            }

            if (routeActive) {
                Spacer(modifier = Modifier.height(14.dp))
                if (userLocation != null) {
                    RouteEstimateSection(
                        selectedMode = selectedRouteMode,
                        onModeSelected = onRouteModeSelected,
                        streetRoute = streetRoute,
                        routeLoading = routeLoading,
                        routeError = routeError
                    )
                }
            }
        }
    }
}

@Composable
private fun MapCardActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(EcoGreen)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
internal fun BiotoiletPreviewCard(
    toilet: Biotoilet,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalEcoStrings.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 46.dp, height = 4.dp)
                    .background(EcoPalette.Neutral86, RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(toilet.status.statusColor().copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Wc,
                        contentDescription = null,
                        tint = toilet.status.statusColor(),
                        modifier = Modifier.size(25.dp)
                    )
                }
                Spacer(modifier = Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = toilet.name,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${strings.biotoiletStatusName(toilet.status)} • ${strings.biotoiletTypeName(toilet.type)} • ${distanceLabel(toilet.distanceMeters)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(
                    text = ratingLabel(toilet.cleanlinessRating),
                    color = EcoGreen,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoTile(
                    title = strings.hours,
                    value = toilet.openingHours,
                    modifier = Modifier.weight(1f)
                )
                InfoTile(
                    title = strings.access,
                    value = buildString {
                        append(if (toilet.isAccessible) strings.accessible else strings.limited)
                        append(", ")
                        append(if (toilet.isFamilyFriendly) strings.family else strings.standard)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            MapCardActionButton(
                label = strings.openDetails,
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = onClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
internal fun WaterStationPreviewCard(
    station: WaterStation,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalEcoStrings.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        val strings = LocalEcoStrings.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 46.dp, height = 4.dp)
                    .background(EcoPalette.Neutral86, RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(station.status.statusColor().copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.WaterDrop,
                        contentDescription = null,
                        tint = station.status.statusColor(),
                        modifier = Modifier.size(25.dp)
                    )
                }
                Spacer(modifier = Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = station.name,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${strings.waterStationStatusName(station.status)} • ${strings.waterStationTypeName(station.waterType)} • ${distanceLabel(station.distanceMeters)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(
                    text = ratingLabel(station.rating),
                    color = EcoPalette.Blue46,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            MapCardActionButton(
                label = strings.openDetails,
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = onClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
internal fun EcoReportPreviewCard(
    report: EcoReport,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalEcoStrings.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        val strings = LocalEcoStrings.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 46.dp, height = 4.dp)
                    .background(EcoPalette.Neutral86, RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(report.status.statusColor(report.severity).copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = null,
                        tint = report.status.statusColor(report.severity),
                        modifier = Modifier.size(25.dp)
                    )
                }
                Spacer(modifier = Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = report.title,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${strings.ecoReportStatusName(report.status)} • ${strings.ecoReportSeverityName(report.severity)} • ${distanceLabel(report.distanceMeters)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(
                    text = "${report.verificationCount}",
                    color = EcoPalette.Orange46,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = report.wasteDescription,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(12.dp))
            MapCardActionButton(
                label = strings.openReport,
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = onClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RouteEstimateSection(
    selectedMode: RouteMode,
    onModeSelected: (RouteMode) -> Unit,
    streetRoute: StreetRoute?,
    routeLoading: Boolean,
    routeError: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RouteMode.values().forEach { mode ->
                RouteModeChip(
                    mode = mode,
                    selected = selectedMode == mode,
                    onClick = { onModeSelected(mode) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val message = when {
            routeLoading -> R.string.route_loading
            routeError -> R.string.route_unavailable
            streetRoute == null -> R.string.route_unsupported
            else -> R.string.route_estimate
        }
        Text(stringResource(message), style = MaterialTheme.typography.bodySmall)
        if (streetRoute != null) {
            val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
            Text(
                "© OpenStreetMap",
                modifier = Modifier.height(48.dp).clickable {
                    uriHandler.openUri("https://www.openstreetmap.org/fixthemap")
                }.padding(vertical = 12.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RouteMetricTile(LocalEcoStrings.current.distance, formatDistance(streetRoute.distanceMeters / 1000), Modifier.weight(1f))
                RouteMetricTile(stringResource(R.string.route_time), "≈ ${(streetRoute.durationSeconds / 60).roundToInt()} min", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RouteModeChip(
    mode: RouteMode,
    selected: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (selected) EcoGreen else MaterialTheme.colorScheme.surface
    val contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = mode.icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.size(5.dp))
        Text(
            text = stringResource(mode.label),
            color = contentColor,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RouteMetricTile(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun InfoTile(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(14.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            color = EcoGreen,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

internal enum class RouteMode(val label: Int, val profile: RouteProfile?, val icon: ImageVector) {
    Walk(R.string.route_walk, RouteProfile.Foot, Icons.AutoMirrored.Filled.DirectionsWalk),
    Bike(R.string.route_bike, RouteProfile.Bike, Icons.Filled.PedalBike),
    Scooter(R.string.route_scooter, null, Icons.Filled.ElectricScooter),
    Motorcycle(R.string.route_moto, null, Icons.Filled.TwoWheeler),
    Car(R.string.route_car, RouteProfile.Car, Icons.Filled.DirectionsCar),
    Taxi(R.string.route_taxi, RouteProfile.Car, Icons.Filled.LocalTaxi),
    Bus(R.string.route_bus, null, Icons.Filled.DirectionsBus)
}

private fun formatDistance(kilometers: Double): String =
    if (kilometers < 1) "${(kilometers * 1000).roundToInt()} m"
    else String.format(java.util.Locale.getDefault(), "%.1f km", kilometers)

private fun distanceLabel(meters: Int): String = if (meters > 0) formatDistance(meters / 1000.0) else "—"

private fun ratingLabel(rating: Double): String =
    if (rating > 0) String.format(java.util.Locale.getDefault(), "%.1f", rating) else "—"

private fun pointSummary(point: RecyclingPoint): String = "${ratingLabel(point.rating)} • ${distanceLabel(point.distanceMeters)}"
