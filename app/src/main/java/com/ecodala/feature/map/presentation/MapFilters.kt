package com.ecodala.feature.map.presentation

import com.ecodala.core.ui.theme.EcoPalette
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material.icons.filled.WaterDrop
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
import com.ecodala.core.domain.model.EcoReportStatus
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.localization.LocalEcoStrings
import com.ecodala.core.localization.accessible
import com.ecodala.core.localization.biotoilets
import com.ecodala.core.localization.ecoReportStatusName
import com.ecodala.core.localization.ecoReports
import com.ecodala.core.localization.free
import com.ecodala.core.localization.freeOnly
import com.ecodala.core.localization.highSeverity
import com.ecodala.core.localization.paid
import com.ecodala.core.localization.refill
import com.ecodala.core.localization.waterStations
import com.ecodala.core.ui.theme.EcoGreen

@Composable
internal fun WasteFilterRow(
    selectedLayer: MapLayer,
    onMapLayerSelected: (MapLayer) -> Unit,
    selectedWasteType: WasteType?,
    onWasteTypeSelected: (WasteType?) -> Unit,
    biotoiletFilter: BiotoiletFilter,
    onBiotoiletFilterToggle: (BiotoiletFilterOption) -> Unit,
    waterStationFilter: WaterStationFilter,
    onWaterStationFilterToggle: (WaterStationFilterOption) -> Unit,
    ecoReportFilter: EcoReportFilter,
    onEcoReportFilterToggle: (EcoReportFilterOption) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val strings = LocalEcoStrings.current
        FilterChip(
            label = mapText("Recycling", "Переработка", "Қайта өңдеу"),
            icon = Icons.Filled.Recycling,
            selected = selectedLayer == MapLayer.Recycling,
            colors = simpleFilterColors(),
            onClick = { onMapLayerSelected(MapLayer.Recycling) }
        )
        FilterChip(
            label = strings.biotoilets,
            icon = Icons.Filled.Wc,
            selected = selectedLayer == MapLayer.Biotoilets,
            colors = FilterChipColors(
                selectedContainer = EcoPalette.Cyan24,
                unselectedContainer = EcoPalette.Cyan92,
                selectedContent = Color.White,
                unselectedContent = EcoPalette.Cyan24
            ),
            onClick = { onMapLayerSelected(MapLayer.Biotoilets) }
        )
        FilterChip(
            label = strings.waterStations,
            icon = Icons.Filled.WaterDrop,
            selected = selectedLayer == MapLayer.WaterStations,
            colors = FilterChipColors(
                selectedContainer = EcoPalette.Blue46,
                unselectedContainer = EcoPalette.Blue94,
                selectedContent = Color.White,
                unselectedContent = EcoPalette.Blue46
            ),
            onClick = { onMapLayerSelected(MapLayer.WaterStations) }
        )
        FilterChip(
            label = strings.ecoReports,
            icon = Icons.Filled.Delete,
            selected = selectedLayer == MapLayer.EcoReports,
            colors = FilterChipColors(
                selectedContainer = EcoPalette.Orange46,
                unselectedContainer = EcoPalette.Orange95,
                selectedContent = Color.White,
                unselectedContent = EcoPalette.Orange46
            ),
            onClick = { onMapLayerSelected(MapLayer.EcoReports) }
        )
    }
    androidx.compose.runtime.key(selectedLayer) {
        androidx.compose.foundation.layout.Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val strings = LocalEcoStrings.current
            if (selectedLayer == MapLayer.EcoReports) {
                FilterChip(
                    label = strings.active,
                    icon = Icons.Filled.Delete,
                    selected = ecoReportFilter.activeOnly,
                    colors = ecoReportFilterColors(),
                    onClick = { onEcoReportFilterToggle(EcoReportFilterOption.Active) }
                )
                FilterChip(
                    label = strings.highSeverity,
                    icon = Icons.Filled.Report,
                    selected = ecoReportFilter.highSeverityOnly,
                    colors = ecoReportFilterColors(),
                    onClick = { onEcoReportFilterToggle(EcoReportFilterOption.HighSeverity) }
                )
                FilterChip(
                    label = strings.ecoReportStatusName(EcoReportStatus.Verified),
                    icon = Icons.Filled.CheckCircle,
                    selected = ecoReportFilter.verifiedOnly,
                    colors = ecoReportFilterColors(),
                    onClick = { onEcoReportFilterToggle(EcoReportFilterOption.Verified) }
                )
                FilterChip(
                    label = strings.ecoReportStatusName(EcoReportStatus.Resolved),
                    icon = Icons.Filled.CheckCircle,
                    selected = ecoReportFilter.resolvedOnly,
                    colors = ecoReportFilterColors(),
                    onClick = { onEcoReportFilterToggle(EcoReportFilterOption.Resolved) }
                )
                return@Row
            }
            if (selectedLayer == MapLayer.WaterStations) {
                FilterChip(
                    label = strings.freeOnly,
                    icon = Icons.Filled.WaterDrop,
                    selected = waterStationFilter.freeOnly,
                    colors = waterFilterColors(),
                    onClick = { onWaterStationFilterToggle(WaterStationFilterOption.Free) }
                )
                FilterChip(
                    label = "24/7",
                    icon = Icons.Filled.CheckCircle,
                    selected = waterStationFilter.listed24,
                    colors = waterFilterColors(),
                    onClick = { onWaterStationFilterToggle(WaterStationFilterOption.Listed24) }
                )
                FilterChip(
                    label = mapText("Bottle refill", "Набрать в бутылку", "Бөтелкеге құю"),
                    icon = Icons.Filled.WaterDrop,
                    selected = waterStationFilter.refillOnly,
                    colors = waterFilterColors(),
                    onClick = { onWaterStationFilterToggle(WaterStationFilterOption.Refill) }
                )
                return@Row
            }
            if (selectedLayer == MapLayer.Biotoilets) {
                FilterChip(
                    label = strings.free,
                    icon = Icons.Filled.Wc,
                    selected = biotoiletFilter.freeOnly,
                    colors = simpleFilterColors(),
                    onClick = { onBiotoiletFilterToggle(BiotoiletFilterOption.Free) }
                )
                FilterChip(
                    label = strings.paid,
                    icon = Icons.Filled.Wc,
                    selected = biotoiletFilter.paidOnly,
                    colors = simpleFilterColors(),
                    onClick = { onBiotoiletFilterToggle(BiotoiletFilterOption.Paid) }
                )
                FilterChip(
                    label = strings.accessible,
                    icon = Icons.Filled.CheckCircle,
                    selected = biotoiletFilter.accessibleOnly,
                    colors = simpleFilterColors(),
                    onClick = { onBiotoiletFilterToggle(BiotoiletFilterOption.Accessible) }
                )
                FilterChip(
                    label = "24/7",
                    icon = Icons.Filled.CheckCircle,
                    selected = biotoiletFilter.listed24,
                    colors = simpleFilterColors(),
                    onClick = { onBiotoiletFilterToggle(BiotoiletFilterOption.Listed24) }
                )
                return@Row
            }
            FilterChip(
                label = strings.all,
                icon = Icons.Filled.Recycling,
                selected = selectedWasteType == null,
                colors = simpleFilterColors(),
                onClick = { onWasteTypeSelected(null) }
            )
            FilterChip(
                label = strings.wasteTypeName(WasteType.Plastic),
                icon = Icons.Filled.LocalDrink,
                selected = selectedWasteType == WasteType.Plastic,
                colors = WasteType.Plastic.filterChipColors(),
                onClick = { onWasteTypeSelected(WasteType.Plastic) }
            )
            FilterChip(
                label = strings.wasteTypeName(WasteType.Glass),
                icon = Icons.Filled.WineBar,
                selected = selectedWasteType == WasteType.Glass,
                colors = WasteType.Glass.filterChipColors(),
                onClick = { onWasteTypeSelected(WasteType.Glass) }
            )
            FilterChip(
                label = strings.wasteTypeName(WasteType.Paper),
                icon = Icons.AutoMirrored.Filled.InsertDriveFile,
                selected = selectedWasteType == WasteType.Paper,
                colors = WasteType.Paper.filterChipColors(),
                onClick = { onWasteTypeSelected(WasteType.Paper) }
            )
            FilterChip(
                label = strings.wasteTypeName(WasteType.Batteries),
                icon = Icons.Filled.Recycling,
                selected = selectedWasteType == WasteType.Batteries,
                colors = WasteType.Batteries.filterChipColors(),
                onClick = { onWasteTypeSelected(WasteType.Batteries) }
            )
            for (type in WasteType.values().filter { it !in setOf(WasteType.Plastic, WasteType.Paper, WasteType.Batteries, WasteType.Glass) }) {
                FilterChip(label = strings.wasteTypeName(type), icon = Icons.Filled.Recycling,
                    selected = selectedWasteType == type, colors = type.filterChipColors(),
                    onClick = { onWasteTypeSelected(type) })
            }
        }
    }
}

private fun ecoReportFilterColors(): FilterChipColors {
    return FilterChipColors(
        selectedContainer = EcoPalette.Orange46,
        unselectedContainer = Color.White,
        selectedContent = Color.White,
        unselectedContent = EcoPalette.Orange46
    )
}

private fun waterFilterColors(): FilterChipColors {
    return FilterChipColors(
        selectedContainer = EcoPalette.Blue46,
        unselectedContainer = Color.White,
        selectedContent = Color.White,
        unselectedContent = EcoPalette.Blue46
    )
}

private fun simpleFilterColors(): FilterChipColors {
    return FilterChipColors(
        selectedContainer = EcoGreen,
        unselectedContainer = Color.White,
        selectedContent = Color.White,
        unselectedContent = EcoGreen
    )
}

@Composable
private fun FilterChip(
    label: String,
    icon: ImageVector,
    selected: Boolean = false,
    colors: FilterChipColors,
    onClick: () -> Unit
) {
    val containerColor = if (selected) colors.selectedContainer else colors.unselectedContainer
    val contentColor = if (selected) colors.selectedContent else colors.unselectedContent

    Row(
        modifier = Modifier
            .height(38.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.size(6.dp))
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

private data class FilterChipColors(
    val selectedContainer: Color,
    val unselectedContainer: Color,
    val selectedContent: Color,
    val unselectedContent: Color
)

private fun WasteType.filterChipColors(): FilterChipColors {
    return when (this) {
        WasteType.Plastic -> FilterChipColors(
            selectedContainer = EcoPalette.Green27,
            unselectedContainer = EcoPalette.Green94Variant3,
            selectedContent = Color.White,
            unselectedContent = EcoPalette.Green27
        )
        WasteType.Glass -> FilterChipColors(
            selectedContainer = EcoPalette.Cyan27,
            unselectedContainer = EcoPalette.Cyan92,
            selectedContent = Color.White,
            unselectedContent = EcoPalette.Cyan27
        )
        WasteType.Paper -> FilterChipColors(
            selectedContainer = EcoPalette.Orange42,
            unselectedContainer = EcoPalette.Orange92Variant3,
            selectedContent = Color.White,
            unselectedContent = EcoPalette.Orange33
        )
        WasteType.Batteries -> FilterChipColors(
            selectedContainer = EcoPalette.Blue59,
            unselectedContainer = EcoPalette.Blue96,
            selectedContent = Color.White,
            unselectedContent = EcoPalette.Blue53
        )
        WasteType.Electronics -> FilterChipColors(
            selectedContainer = EcoPalette.Blue33,
            unselectedContainer = EcoPalette.Neutral94,
            selectedContent = Color.White,
            unselectedContent = EcoPalette.Blue33
        )
        WasteType.Organic -> FilterChipColors(
            selectedContainer = EcoPalette.Green36Variant3,
            unselectedContainer = EcoPalette.Green92,
            selectedContent = Color.White,
            unselectedContent = EcoPalette.Green36Variant3
        )
        WasteType.Metal -> FilterChipColors(
            selectedContainer = EcoPalette.Blue46Variant2,
            unselectedContainer = EcoPalette.Neutral93,
            selectedContent = Color.White,
            unselectedContent = EcoPalette.Blue46Variant2
        )
    }
}
