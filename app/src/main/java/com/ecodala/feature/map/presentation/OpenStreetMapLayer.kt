package com.ecodala.feature.map.presentation

import com.ecodala.core.ui.theme.EcoPalette
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.drawable.BitmapDrawable
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import com.ecodala.core.domain.model.RecyclingPoint
import com.ecodala.core.domain.model.Biotoilet
import com.ecodala.core.domain.model.BiotoiletStatus
import com.ecodala.core.domain.model.EcoReport
import com.ecodala.core.domain.model.EcoReportSeverity
import com.ecodala.core.domain.model.EcoReportStatus
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.domain.model.WaterStation
import com.ecodala.core.domain.model.WaterStationStatus
import com.ecodala.core.localization.biotoilets
import com.ecodala.core.localization.ecoReports
import com.ecodala.core.localization.waterStations
import kotlin.math.roundToInt
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.Polygon
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable

@Composable
internal fun OpenStreetMapView(
    initialCenter: GeoPoint,
    points: List<RecyclingPoint>,
    biotoilets: List<Biotoilet>,
    waterStations: List<WaterStation>,
    ecoReports: List<EcoReport>,
    selectedPoint: RecyclingPoint?,
    selectedBiotoilet: Biotoilet?,
    selectedWaterStation: WaterStation?,
    selectedEcoReport: EcoReport?,
    routeDestination: RecyclingPoint?,
    userLocation: GeoPoint?,
    userLocationAccuracyMeters: Float?,
    streetRoutePoints: List<GeoPoint>,
    onMapReady: (MapView) -> Unit,
    onPointSelected: (RecyclingPoint) -> Unit,
    onBiotoiletSelected: (Biotoilet) -> Unit,
    onWaterStationSelected: (WaterStation) -> Unit,
    onEcoReportSelected: (EcoReport) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    AndroidView(
        modifier = modifier,
        factory = {
            Configuration.getInstance().userAgentValue = context.packageName

            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                minZoomLevel = 4.0
                maxZoomLevel = 19.0
                controller.setZoom(13.5)
                controller.setCenter(initialCenter)
                onMapReady(this)
            }
        },
        update = { map ->
            map.overlays.clear()
            if (routeDestination != null && streetRoutePoints.isNotEmpty()) {
                map.overlays.add(
                    Polyline().apply {
                        setPoints(streetRoutePoints)
                        outlinePaint.color = com.ecodala.core.ui.theme.EcoGreen.toArgb()
                        outlinePaint.strokeWidth = 11f
                    }
                )
            }

            userLocation?.let { location ->
                userLocationAccuracyMeters?.let { accuracy ->
                    map.overlays.add(
                        Polygon(map).apply {
                            setPoints(Polygon.pointsAsCircle(location, accuracy.toDouble()))
                            fillPaint.color = com.ecodala.core.ui.theme.EcoGreen.copy(alpha = 38f / 255).toArgb()
                            outlinePaint.color = com.ecodala.core.ui.theme.EcoGreen.copy(alpha = 90f / 255).toArgb()
                            outlinePaint.strokeWidth = 2.5f
                        }
                    )
                }
                map.overlays.add(
                    Marker(map).apply {
                        position = location
                        title = userLocationAccuracyMeters?.let { "You are here (+/- ${it.roundToInt()} m)" } ?: "You are here"
                        icon = createUserLocationMarkerIcon(context)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    }
                )
            }

            points.forEach { point ->
                val isSelected = selectedPoint?.id == point.id
                map.overlays.add(
                    Marker(map).apply {
                        position = point.toGeoPoint()
                        title = point.name
                        snippet = point.address
                        icon = createWasteMarkerIcon(
                            context = context,
                            wasteType = point.acceptedWasteTypes.firstOrNull(),
                            selected = isSelected
                        )
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        alpha = if (isSelected) 1f else 0.86f
                        setOnMarkerClickListener { _, _ ->
                            onPointSelected(point)
                            true
                        }
                    }
                )
            }

            biotoilets.forEach { toilet ->
                val isSelected = selectedBiotoilet?.id == toilet.id
                map.overlays.add(
                    Marker(map).apply {
                        position = toilet.toGeoPoint()
                        title = toilet.name
                        snippet = toilet.address
                        icon = createBiotoiletMarkerIcon(context, toilet.status, isSelected)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        alpha = if (isSelected) 1f else 0.9f
                        setOnMarkerClickListener { _, _ ->
                            onBiotoiletSelected(toilet)
                            true
                        }
                    }
                )
            }

            waterStations.forEach { station ->
                val isSelected = selectedWaterStation?.id == station.id
                map.overlays.add(
                    Marker(map).apply {
                        position = station.toGeoPoint()
                        title = station.name
                        snippet = station.address
                        icon = createWaterStationMarkerIcon(context, station.status, isSelected)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        alpha = if (isSelected) 1f else 0.9f
                        setOnMarkerClickListener { _, _ ->
                            onWaterStationSelected(station)
                            true
                        }
                    }
                )
            }

            ecoReports.forEach { report ->
                val isSelected = selectedEcoReport?.id == report.id
                map.overlays.add(
                    Marker(map).apply {
                        position = report.toGeoPoint()
                        title = report.title
                        snippet = report.address
                        icon = createEcoReportMarkerIcon(context, report.status, report.severity, isSelected)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        alpha = if (isSelected) 1f else 0.9f
                        setOnMarkerClickListener { _, _ ->
                            onEcoReportSelected(report)
                            true
                        }
                    }
                )
            }

            map.invalidate()
        }
    )
}

private fun createWasteMarkerIcon(
    context: Context,
    wasteType: WasteType?,
    selected: Boolean
): BitmapDrawable {
    val width = if (selected) 74 else 62
    val height = if (selected) 84 else 72
    val centerX = width / 2f
    val circleRadius = if (selected) 25f else 21f
    val circleCenterY = circleRadius + 7f
    val bitmap = createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val markerColor = wasteType?.markerColor() ?: android.graphics.Color.rgb(57, 92, 77)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = markerColor
        style = Paint.Style.FILL
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = if (selected) 6f else 4f
    }
    val symbolPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        textSize = if (selected) 25f else 21f
        isFakeBoldText = true
    }

    val pointer = AndroidPath().apply {
        moveTo(centerX - 13f, circleCenterY + circleRadius - 2f)
        lineTo(centerX + 13f, circleCenterY + circleRadius - 2f)
        lineTo(centerX, height - 5f)
        close()
    }

    canvas.drawPath(pointer, fillPaint)
    canvas.drawCircle(centerX, circleCenterY, circleRadius, fillPaint)
    canvas.drawCircle(centerX, circleCenterY, circleRadius, strokePaint)
    canvas.drawText(wasteType?.markerLetter() ?: "♻", centerX, circleCenterY + 8f, symbolPaint)

    return bitmap.toDrawable(context.resources)
}

private fun createBiotoiletMarkerIcon(
    context: Context,
    status: BiotoiletStatus,
    selected: Boolean
): BitmapDrawable {
    val width = if (selected) 74 else 62
    val height = if (selected) 84 else 72
    val centerX = width / 2f
    val circleRadius = if (selected) 25f else 21f
    val circleCenterY = circleRadius + 7f
    val bitmap = createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val markerColor = status.markerColor()

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = markerColor
        style = Paint.Style.FILL
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = if (selected) 6f else 4f
    }
    val symbolPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        textSize = if (selected) 24f else 20f
        isFakeBoldText = true
    }

    val pointer = AndroidPath().apply {
        moveTo(centerX - 13f, circleCenterY + circleRadius - 2f)
        lineTo(centerX + 13f, circleCenterY + circleRadius - 2f)
        lineTo(centerX, height - 5f)
        close()
    }

    canvas.drawPath(pointer, fillPaint)
    canvas.drawCircle(centerX, circleCenterY, circleRadius, fillPaint)
    canvas.drawCircle(centerX, circleCenterY, circleRadius, strokePaint)
    canvas.drawText("WC", centerX, circleCenterY + 7f, symbolPaint)

    return bitmap.toDrawable(context.resources)
}

private fun createWaterStationMarkerIcon(
    context: Context,
    status: WaterStationStatus,
    selected: Boolean
): BitmapDrawable {
    val width = if (selected) 74 else 62
    val height = if (selected) 84 else 72
    val centerX = width / 2f
    val circleRadius = if (selected) 25f else 21f
    val circleCenterY = circleRadius + 7f
    val bitmap = createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val markerColor = status.markerColor()

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = markerColor
        style = Paint.Style.FILL
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = if (selected) 6f else 4f
    }
    val symbolPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        textSize = if (selected) 25f else 21f
        isFakeBoldText = true
    }

    val pointer = AndroidPath().apply {
        moveTo(centerX - 13f, circleCenterY + circleRadius - 2f)
        lineTo(centerX + 13f, circleCenterY + circleRadius - 2f)
        lineTo(centerX, height - 5f)
        close()
    }

    canvas.drawPath(pointer, fillPaint)
    canvas.drawCircle(centerX, circleCenterY, circleRadius, fillPaint)
    canvas.drawCircle(centerX, circleCenterY, circleRadius, strokePaint)
    canvas.drawText("W", centerX, circleCenterY + 8f, symbolPaint)

    return bitmap.toDrawable(context.resources)
}

private fun createEcoReportMarkerIcon(
    context: Context,
    status: EcoReportStatus,
    severity: EcoReportSeverity,
    selected: Boolean
): BitmapDrawable {
    val width = if (selected) 74 else 62
    val height = if (selected) 84 else 72
    val centerX = width / 2f
    val circleRadius = if (selected) 25f else 21f
    val circleCenterY = circleRadius + 7f
    val bitmap = createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val markerColor = status.markerColor(severity)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = markerColor
        style = Paint.Style.FILL
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = if (selected) 6f else 4f
    }
    val symbolPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        textSize = if (selected) 24f else 20f
        isFakeBoldText = true
    }

    val pointer = AndroidPath().apply {
        moveTo(centerX - 13f, circleCenterY + circleRadius - 2f)
        lineTo(centerX + 13f, circleCenterY + circleRadius - 2f)
        lineTo(centerX, height - 5f)
        close()
    }

    canvas.drawPath(pointer, fillPaint)
    canvas.drawCircle(centerX, circleCenterY, circleRadius, fillPaint)
    canvas.drawCircle(centerX, circleCenterY, circleRadius, strokePaint)
    canvas.drawText("!", centerX, circleCenterY + 8f, symbolPaint)

    return bitmap.toDrawable(context.resources)
}

private fun createUserLocationMarkerIcon(context: Context): BitmapDrawable {
    val size = 58
    val center = size / 2f
    val bitmap = createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(58, 33, 150, 243)
        style = Paint.Style.FILL
    }
    val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(33, 150, 243)
        style = Paint.Style.FILL
    }

    canvas.drawCircle(center, center, 26f, haloPaint)
    canvas.drawCircle(center, center, 13f, outlinePaint)
    canvas.drawCircle(center, center, 9f, dotPaint)

    return bitmap.toDrawable(context.resources)
}

private fun WasteType.markerColor(): Int {
    return when (this) {
        WasteType.Plastic -> android.graphics.Color.rgb(14, 124, 70)
        WasteType.Glass -> android.graphics.Color.rgb(0, 137, 123)
        WasteType.Paper -> android.graphics.Color.rgb(183, 121, 31)
        WasteType.Batteries -> android.graphics.Color.rgb(109, 91, 208)
        WasteType.Electronics -> android.graphics.Color.rgb(69, 90, 100)
        WasteType.Organic -> android.graphics.Color.rgb(85, 139, 47)
        WasteType.Metal -> android.graphics.Color.rgb(96, 125, 139)
    }
}

private fun WasteType.markerLetter(): String {
    return when (this) {
        WasteType.Plastic -> "P"
        WasteType.Glass -> "G"
        WasteType.Paper -> "Pa"
        WasteType.Batteries -> "B"
        WasteType.Electronics -> "E"
        WasteType.Organic -> "O"
        WasteType.Metal -> "M"
    }
}

internal fun RecyclingPoint.toGeoPoint(): GeoPoint = GeoPoint(latitude, longitude)
internal fun Biotoilet.toGeoPoint(): GeoPoint = GeoPoint(latitude, longitude)
internal fun WaterStation.toGeoPoint(): GeoPoint = GeoPoint(latitude, longitude)
internal fun EcoReport.toGeoPoint(): GeoPoint = GeoPoint(latitude, longitude)

private fun BiotoiletStatus.markerColor(): Int {
    return when (this) {
        BiotoiletStatus.Open -> android.graphics.Color.rgb(24, 137, 66)
        BiotoiletStatus.Unknown -> android.graphics.Color.rgb(245, 166, 35)
        BiotoiletStatus.Closed,
        BiotoiletStatus.Maintenance -> android.graphics.Color.rgb(211, 47, 47)
    }
}

@Composable
internal fun BiotoiletStatus.statusColor(): Color {
    return when (this) {
        BiotoiletStatus.Open -> EcoPalette.Green32
        BiotoiletStatus.Unknown -> EcoPalette.Orange55
        BiotoiletStatus.Closed,
        BiotoiletStatus.Maintenance -> EcoPalette.Red51
    }
}


private fun WaterStationStatus.markerColor(): Int {
    return when (this) {
        WaterStationStatus.Available -> android.graphics.Color.rgb(25, 118, 210)
        WaterStationStatus.Unknown -> android.graphics.Color.rgb(245, 166, 35)
        WaterStationStatus.TemporarilyUnavailable,
        WaterStationStatus.Maintenance -> android.graphics.Color.rgb(211, 47, 47)
    }
}

@Composable
internal fun WaterStationStatus.statusColor(): Color {
    return when (this) {
        WaterStationStatus.Available -> EcoPalette.Blue46
        WaterStationStatus.Unknown -> EcoPalette.Orange55
        WaterStationStatus.TemporarilyUnavailable,
        WaterStationStatus.Maintenance -> EcoPalette.Red51
    }
}



private fun EcoReportStatus.markerColor(severity: EcoReportSeverity): Int {
    return when (this) {
        EcoReportStatus.Resolved -> android.graphics.Color.rgb(46, 125, 50)
        EcoReportStatus.Rejected -> android.graphics.Color.rgb(117, 117, 117)
        EcoReportStatus.InProgress -> android.graphics.Color.rgb(245, 166, 35)
        EcoReportStatus.Submitted,
        EcoReportStatus.Verified -> if (severity == EcoReportSeverity.High) {
            android.graphics.Color.rgb(211, 47, 47)
        } else {
            android.graphics.Color.rgb(216, 67, 21)
        }
    }
}

@Composable
internal fun EcoReportStatus.statusColor(severity: EcoReportSeverity): Color {
    return when (this) {
        EcoReportStatus.Resolved -> EcoPalette.Green34
        EcoReportStatus.Rejected -> EcoPalette.Neutral46Variant2
        EcoReportStatus.InProgress -> EcoPalette.Orange55
        EcoReportStatus.Submitted,
        EcoReportStatus.Verified -> if (severity == EcoReportSeverity.High) EcoPalette.Red51 else EcoPalette.Orange46
    }
}
