package com.ecodala.feature.map.presentation

import com.ecodala.core.ui.theme.EcoPalette
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel
import com.ecodala.core.data.dummy.DummyEcoData
import com.ecodala.core.domain.model.RecyclingPoint
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.localization.LocalEcoStrings
import com.ecodala.core.ui.theme.EcoDalaTheme
import com.ecodala.core.ui.theme.EcoGreen

@Composable
fun RecyclingPointDetailsRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecyclingPointDetailsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    if (uiState.loading) {
        androidx.compose.material3.CircularProgressIndicator(modifier.statusBarsPadding())
    }
    uiState.error?.let { message ->
        com.ecodala.core.ui.components.EcoErrorState(message, viewModel::load, modifier.statusBarsPadding())
    }
    uiState.point?.let { point ->
        RecyclingPointDetailsScreen(
            point = point,
            onBackClick = onBackClick,
            onBuildRouteClick = { context.directions(point.latitude, point.longitude) },
            onCallClick = { context.openDialer(point.phone) },
            onShareClick = { context.sharePoint(point) },
            modifier = modifier
        )
    }
}

@Composable
fun RecyclingPointDetailsScreen(
    point: RecyclingPoint,
    onBackClick: () -> Unit,
    onBuildRouteClick: () -> Unit,
    onCallClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            DetailsTopBar(
                onBackClick = onBackClick,
                onShareClick = onShareClick
            )

            FacilityHero()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(top = 20.dp, bottom = 28.dp)
            ) {
                Text(
                    text = point.name,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                PointInfoRow(Icons.Filled.LocationOn, point.locationLabel())
                MapInfo(point.id, point.latitude, point.longitude, point.facts)
                if (point.phone.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    PointInfoRow(Icons.Filled.Phone, point.phone)
                }
                if (point.openingHours.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    PointInfoRow(Icons.Filled.AccessTime, point.openingHours)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = LocalEcoStrings.current.acceptedWasteTypes,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (point.acceptedWasteTypes.isEmpty()) {
                    Text(androidx.compose.ui.res.stringResource(com.ecodala.R.string.materials_unknown),
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    AcceptedWasteGrid(types = point.acceptedWasteTypes)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onBuildRouteClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EcoGreen,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Route,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = LocalEcoStrings.current.buildRoute,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (point.phone.isNotBlank()) OutlinedActionButton(
                        label = LocalEcoStrings.current.call,
                        icon = Icons.Filled.Call,
                        onClick = onCallClick,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedActionButton(
                        label = LocalEcoStrings.current.share,
                        icon = Icons.Filled.Share,
                        onClick = onShareClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun DetailsTopBar(onBackClick: () -> Unit, onShareClick: () -> Unit) {
    androidx.compose.material3.TopAppBar(
        title = {},
        modifier = Modifier.height(70.dp).padding(horizontal = 10.dp),
        windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, androidx.compose.ui.res.stringResource(com.ecodala.R.string.navigate_back))
            }
        },
        actions = {
            IconButton(onClick = onShareClick) {
                Icon(Icons.Filled.Share, LocalEcoStrings.current.share)
            }
        }
    )
}

@Composable
private fun FacilityHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(124.dp)
            .background(EcoPalette.Green90),
        contentAlignment = Alignment.BottomEnd
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawFacilityImage()
        }
    }
}

@Composable
private fun PointInfoRow(
    icon: ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.size(10.dp))
        Text(
            text = text,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun AcceptedWasteGrid(types: List<WasteType>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        types.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowItems.forEach { type ->
                    WasteTypeCard(
                        type = type,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun WasteTypeCard(
    type: WasteType,
    modifier: Modifier = Modifier
) {
    val spec = type.visualSpec()
    Row(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(spec.background, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = spec.icon,
                contentDescription = null,
                tint = spec.tint,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.size(10.dp))

        Text(
            text = LocalEcoStrings.current.wasteTypeName(type),
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )

        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
private fun OutlinedActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = label,
            fontWeight = FontWeight.Bold
        )
    }
}

private data class WasteVisualSpec(
    val icon: ImageVector,
    val background: Color,
    val tint: Color
)

private fun WasteType.visualSpec(): WasteVisualSpec {
    return when (this) {
        WasteType.Plastic -> WasteVisualSpec(Icons.Filled.Recycling, EcoPalette.Blue93, EcoPalette.Blue61Variant2)
        WasteType.Paper -> WasteVisualSpec(Icons.AutoMirrored.Filled.InsertDriveFile, EcoPalette.Orange92, EcoPalette.Orange62Variant2)
        WasteType.Glass -> WasteVisualSpec(Icons.Filled.WineBar, EcoPalette.Cyan91, EcoPalette.Cyan38)
        WasteType.Batteries -> WasteVisualSpec(Icons.Filled.BatteryChargingFull, EcoPalette.Yellow89, EcoPalette.Yellow43)
        WasteType.Electronics -> WasteVisualSpec(Icons.Filled.Memory, EcoPalette.Violet93, EcoPalette.Blue66)
        WasteType.Organic -> WasteVisualSpec(Icons.Filled.Recycling, EcoPalette.Green93, EcoGreen)
        WasteType.Metal -> WasteVisualSpec(Icons.Filled.Recycling, EcoPalette.Neutral92, EcoPalette.Blue44)
    }
}

private fun DrawScope.drawFacilityImage() {
    drawRect(
        brush = Brush.verticalGradient(
            listOf(EcoPalette.Cyan85, EcoPalette.Cyan81, EcoPalette.Yellow90)
        )
    )
    repeat(6) { index ->
        val y = 22.dp.toPx() + index * 15.dp.toPx()
        drawLine(
            color = Color.White.copy(alpha = 0.35f),
            start = Offset(0f, y),
            end = Offset(size.width, y - 20.dp.toPx()),
            strokeWidth = 2.dp.toPx()
        )
    }
    drawRect(
        color = EcoPalette.Yellow87,
        topLeft = Offset(0f, size.height * 0.70f),
        size = Size(size.width, size.height * 0.30f)
    )
    drawRoundRect(
        color = EcoPalette.Green22Variant2,
        topLeft = Offset(size.width * 0.18f, size.height * 0.40f),
        size = Size(size.width * 0.70f, size.height * 0.34f),
        cornerRadius = CornerRadius(2.dp.toPx())
    )
    drawRect(
        color = EcoPalette.Green15,
        topLeft = Offset(size.width * 0.76f, size.height * 0.54f),
        size = Size(size.width * 0.07f, size.height * 0.20f)
    )
    drawCircle(
        color = EcoPalette.Green43,
        radius = 38.dp.toPx(),
        center = Offset(size.width * 0.05f, size.height * 0.67f)
    )
    drawPath(
        path = Path().apply {
            moveTo(0f, size.height * 0.72f)
            cubicTo(size.width * 0.18f, size.height * 0.68f, size.width * 0.42f, size.height * 0.72f, size.width, size.height * 0.66f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        },
        color = EcoPalette.Yellow78
    )
}

private fun Context.openDialer(phone: String) {
    val intent = Intent(Intent.ACTION_DIAL, "tel:$phone".toUri())
    try {
        startActivity(intent)
    } catch (_: android.content.ActivityNotFoundException) {
        android.widget.Toast.makeText(this, phone, android.widget.Toast.LENGTH_LONG).show()
    }
}

private fun Context.sharePoint(point: RecyclingPoint) {
    val text = "${point.name}\n${point.address}\nhttps://www.google.com/maps/search/?api=1&query=${point.latitude},${point.longitude}"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    startActivity(Intent.createChooser(intent, "Share recycling point"))
}

@Preview(name = "Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun RecyclingPointDetailsScreenPreview() {
    EcoDalaTheme(darkTheme = androidx.compose.foundation.isSystemInDarkTheme()) {
        RecyclingPointDetailsScreen(
            point = DummyEcoData.recyclingPoints.first(),
            onBackClick = {},
            onBuildRouteClick = {},
            onCallClick = {},
            onShareClick = {}
        )
    }
}
