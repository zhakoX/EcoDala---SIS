package com.ecodala.feature.map.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.ecodala.core.data.dummy.DummyEcoData
import com.ecodala.core.ui.theme.EcoDalaTheme
import androidx.compose.ui.unit.dp
import com.ecodala.R
import com.ecodala.core.domain.model.RecyclingPoint

@Composable
internal fun RecyclingPointList(state: MapUiState, retry: () -> Unit, close: () -> Unit,
    openToilet: (com.ecodala.core.domain.model.Biotoilet) -> Unit = {},
    openWater: (com.ecodala.core.domain.model.WaterStation) -> Unit = {},
    open: (RecyclingPoint) -> Unit) {
    val rows = when (state.mapLayer) {
        MapLayer.Biotoilets -> state.filteredBiotoilets.map {
            MapRow(it.id, it.name, it.address.ifBlank { "%.5f, %.5f".format(java.util.Locale.ROOT, it.latitude, it.longitude) }, it.distanceMeters) { openToilet(it) }
        }
        MapLayer.WaterStations -> state.filteredWaterStations.map {
            MapRow(it.id, it.name, it.address.ifBlank { "%.5f, %.5f".format(java.util.Locale.ROOT, it.latitude, it.longitude) }, it.distanceMeters) { openWater(it) }
        }
        else -> state.filteredPoints.map {
            MapRow(it.id, it.name, it.locationLabel(), it.distanceMeters, it.acceptedWasteTypes) { open(it) }
        }
    }
    AlertDialog(onDismissRequest = close, title = { Text(mapText("Results", "Результаты", "Нәтижелер") + " · " + rows.size) },
        text = {
            androidx.compose.foundation.layout.Column {
            if (state.offline && !state.isLoading) SavedPoints(retry)
            when {
                state.isLoading -> CircularProgressIndicator()
                state.errorMessage != null -> com.ecodala.core.ui.components.EcoErrorState(stringResource(R.string.data_failed), retry)
                rows.isEmpty() -> Text(stringResource(R.string.no_points))
                else -> LazyColumn(Modifier.heightIn(max = 440.dp)) {
                    items(rows, key = { it.id }) { point ->
                        Column(Modifier.fillMaxWidth().clickable { point.select() }.heightIn(min = 48.dp).padding(vertical = 8.dp)) {
                            Text(point.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                            Text(distanceLabel(point.distanceMeters))
                            if (point.address.isNotBlank()) Text(point.address, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            val strings = com.ecodala.core.localization.LocalEcoStrings.current
                            if (point.acceptedWasteTypes.isNotEmpty()) {
                                Text(point.acceptedWasteTypes.joinToString(" · ") { strings.wasteTypeName(it) },
                                    color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
        },
        confirmButton = { TextButton(onClick = close) { Text(stringResource(android.R.string.cancel)) } })
}

@Preview(name = "Loading", showBackground = true)
@Composable
private fun RecyclingListLoadingPreview() = PreviewRecyclingList(MapUiState(isLoading = true))

@Preview(name = "Content", showBackground = true)
@Composable
private fun RecyclingListContentPreview() = PreviewRecyclingList(MapUiState(allPoints = DummyEcoData.recyclingPoints))

@Preview(name = "Empty", showBackground = true)
@Composable
private fun RecyclingListEmptyPreview() = PreviewRecyclingList(MapUiState())

@Preview(name = "Error", showBackground = true)
@Composable
private fun RecyclingListErrorPreview() =
    PreviewRecyclingList(MapUiState(errorMessage = "Unable to load recycling points."))

@Preview(name = "Content — Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun RecyclingListDarkPreview() =
    PreviewRecyclingList(MapUiState(allPoints = DummyEcoData.recyclingPoints), dark = true)

@Composable
private fun PreviewRecyclingList(state: MapUiState, dark: Boolean = false) {
    EcoDalaTheme(darkTheme = dark) {
        RecyclingPointList(state, retry = {}, close = {}, open = {})
    }
}

@androidx.compose.runtime.Composable
internal fun SavedPoints(retry: () -> Unit) {
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
        androidx.compose.material3.TextButton(onClick = retry) {
            Text(stringResource(R.string.saved_map) + " · " + stringResource(R.string.data_retry))
        }
    }
}


internal fun RecyclingPoint.locationLabel(): String = address.ifBlank {
    "%.5f, %.5f".format(java.util.Locale.ROOT, latitude, longitude)
}

private data class MapRow(
    val id: String,
    val name: String,
    val address: String,
    val distanceMeters: Int?,
    val acceptedWasteTypes: List<com.ecodala.core.domain.model.WasteType> = emptyList(),
    val select: () -> Unit
)
