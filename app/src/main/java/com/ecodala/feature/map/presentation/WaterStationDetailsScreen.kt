package com.ecodala.feature.map.presentation

import com.ecodala.core.ui.theme.EcoTypeScale
import com.ecodala.core.ui.theme.EcoPalette
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.res.stringResource
import com.ecodala.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject
import com.ecodala.core.domain.model.WaterStation
import com.ecodala.core.domain.model.WaterStationIssueType
import com.ecodala.core.domain.model.WaterStationStatus
import com.ecodala.core.localization.LocalEcoStrings
import com.ecodala.core.localization.buildRouteWithMaps
import com.ecodala.core.localization.distance
import com.ecodala.core.localization.gps
import com.ecodala.core.localization.rating
import com.ecodala.core.localization.reviews
import com.ecodala.core.localization.savedWithPoints
import com.ecodala.core.localization.submitReport
import com.ecodala.core.localization.type
import com.ecodala.core.localization.uploadUpdatedPhoto
import com.ecodala.core.localization.verifyStationInformation
import com.ecodala.core.localization.waterQualityAndReports
import com.ecodala.core.localization.waterStationIssueName
import com.ecodala.core.localization.waterStationStatusName
import com.ecodala.core.localization.waterStationTypeName
import com.ecodala.core.localization.waterStations
import com.ecodala.core.localization.workingHours
import com.ecodala.core.ui.theme.EcoGreen

@Composable
fun WaterStationDetailsRoute(
    stationId: String?,
    onBackClick: () -> Unit,
    onBuildRouteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state: FacilityDetailsViewModel = org.koin.androidx.compose.koinViewModel()
    val details by state.uiState.collectAsStateWithLifecycle()
    val item = details.waterStation
    if (item != null) {
        WaterStationDetailsScreen(item, onBackClick, onBuildRouteClick, modifier, details.saved, details.saving, details.saveError, state::save)
    } else if (details.error) {
        com.ecodala.core.ui.components.EcoErrorState("Unable to load this location.", state::load, modifier.statusBarsPadding())
    } else {
        androidx.compose.material3.CircularProgressIndicator(modifier.statusBarsPadding())
    }
}

@Composable
fun WaterStationDetailsScreen(
    station: WaterStation,
    onBackClick: () -> Unit,
    onBuildRouteClick: () -> Unit,
    modifier: Modifier = Modifier,
    reportSent: Boolean = false,
    saving: Boolean = false,
    failed: Boolean = false,
    onSave: (String, Int) -> Unit = { _, _ -> }
) {
    var selectedIssue by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<WaterStationIssueType?>(null) }
    var userRating by androidx.compose.runtime.saveable.rememberSaveable { mutableIntStateOf(5) }
    val strings = LocalEcoStrings.current

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            TopBar(onBackClick)
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Hero(station)
                InfoCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(station.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(station.address, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${strings.gps}: ${station.latitude}, ${station.longitude}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = EcoTypeScale.Size12)
                        }
                        StatusBadge(station.status)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Metric(Icons.Filled.LocationOn, if (station.distanceMeters > 0) "${station.distanceMeters} m" else "—", strings.distance, Modifier.weight(1f))
                        Metric(Icons.Filled.Star, if (station.rating > 0) String.format(java.util.Locale.getDefault(), "%.1f", station.rating) else "—", strings.rating, Modifier.weight(1f))
                        Metric(Icons.Filled.WaterDrop, strings.waterStationTypeName(station.waterType), strings.type, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("${strings.workingHours}: ${station.workingHours}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(
                    onClick = onBuildRouteClick,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EcoPalette.Blue46)
                ) {
                    Icon(Icons.Filled.Route, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(strings.buildRouteWithMaps, fontWeight = FontWeight.Bold)
                }
                ContributionCard(selectedIssue, { selectedIssue = it }, userRating, { userRating = it }, reportSent) {
                    selectedIssue?.let { onSave(strings.waterStationIssueName(it), userRating) }
                }
                if (saving) androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                if (failed) Text(stringResource(R.string.note_failed), color = MaterialTheme.colorScheme.error)
                ReviewsCard(station)
            }
        }
    }
}

@Composable
private fun TopBar(onBackClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().height(60.dp), contentAlignment = Alignment.Center) {
        IconButton(onClick = onBackClick, modifier = Modifier.align(Alignment.CenterStart)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = EcoPalette.Blue46)
        }
        Text(LocalEcoStrings.current.waterStations, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Hero(station: WaterStation) {
    Box(
        modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(EcoPalette.Blue94, EcoPalette.Blue46))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = Color.White, modifier = Modifier.size(56.dp))
            Text(station.photoLabel, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContributionCard(
    selectedIssue: WaterStationIssueType?,
    onIssueSelected: (WaterStationIssueType) -> Unit,
    userRating: Int,
    onRatingSelected: (Int) -> Unit,
    reportSent: Boolean,
    onSubmit: () -> Unit
) {
    InfoCard {
        val strings = LocalEcoStrings.current
        Text(strings.waterQualityAndReports, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..5).forEach { rating ->
                Icon(Icons.Filled.Star, contentDescription = null, tint = if (rating <= userRating) EcoPalette.Orange55 else MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(26.dp).clickable { onRatingSelected(rating) })
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            WaterStationIssueType.entries.forEach { issue ->
                IssueChip(issue, selectedIssue == issue) { onIssueSelected(issue) }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = EcoPalette.Blue46)
            Spacer(modifier = Modifier.size(10.dp))
            Text(stringResource(R.string.note_photo_hint), modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)

        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Verified, contentDescription = null, tint = EcoGreen)
            Spacer(modifier = Modifier.size(10.dp))
            Text(strings.verifyStationInformation, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)

        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onSubmit, enabled = selectedIssue != null, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = EcoPalette.Blue46), shape = RoundedCornerShape(12.dp)) {
            Icon(Icons.Filled.Report, contentDescription = null)
            Spacer(modifier = Modifier.size(8.dp))
            Text(stringResource(if (reportSent) R.string.note_saved else R.string.note_save), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ReviewsCard(station: WaterStation) {
    InfoCard {
        Text(LocalEcoStrings.current.reviews, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        station.reviews.forEach { review ->
            Text("${review.userName} - ${review.rating}/5", fontWeight = FontWeight.Bold)
            Text(review.comment, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = EcoTypeScale.Size13)
            Text(review.createdAt, color = EcoGreen, fontSize = EcoTypeScale.Size12, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun InfoCard(content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun Metric(icon: ImageVector, value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = EcoPalette.Blue46, modifier = Modifier.size(18.dp))
        Text(value, fontWeight = FontWeight.Bold)
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = EcoTypeScale.Size11)
    }
}

@Composable
private fun StatusBadge(status: WaterStationStatus) {
    val color = when (status) {
        WaterStationStatus.Available -> EcoPalette.Blue46
        WaterStationStatus.Unknown -> EcoPalette.Orange55
        WaterStationStatus.TemporarilyUnavailable, WaterStationStatus.Maintenance -> EcoPalette.Red51
    }
    Text(LocalEcoStrings.current.waterStationStatusName(status), modifier = Modifier.clip(RoundedCornerShape(18.dp)).background(color.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 6.dp), color = color, fontWeight = FontWeight.Bold, fontSize = EcoTypeScale.Size12)
}

@Composable
private fun IssueChip(issue: WaterStationIssueType, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = LocalEcoStrings.current.waterStationIssueName(issue),
        modifier = Modifier.clip(RoundedCornerShape(18.dp)).background(if (selected) EcoPalette.Blue46 else MaterialTheme.colorScheme.surfaceVariant).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp),
        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
        fontSize = EcoTypeScale.Size12
    )
}
