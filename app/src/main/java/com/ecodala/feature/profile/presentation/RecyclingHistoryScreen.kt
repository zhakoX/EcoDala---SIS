package com.ecodala.feature.profile.presentation

import com.ecodala.core.ui.theme.EcoTypeScale
import com.ecodala.core.ui.theme.EcoPalette
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.ecodala.R
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel
import com.ecodala.core.data.dummy.DummyEcoData
import com.ecodala.core.domain.model.WasteSubmission
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.localization.LocalEcoStrings
import com.ecodala.core.ui.components.EcoErrorState
import com.ecodala.core.ui.components.EcoInlineLoading
import com.ecodala.core.ui.theme.EcoDalaTheme
import com.ecodala.core.ui.theme.EcoGreen

@Composable
fun RecyclingHistoryRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecyclingHistoryViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RecyclingHistoryScreen(
        uiState = uiState,
        onTypeSelected = viewModel::onTypeSelected,
        onRetryClick = viewModel::refresh,
        onEdit = viewModel::editComment,
        onDelete = viewModel::delete,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun RecyclingHistoryScreen(
    uiState: RecyclingHistoryUiState,
    onTypeSelected: (WasteType?) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRetryClick: () -> Unit = {},
    onEdit: (String, String) -> Unit = { _, _ -> },
    onDelete: (String) -> Unit = {}
) {
    var editId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }
    var note by rememberSaveable { mutableStateOf("") }
    var originalNote by rememberSaveable { mutableStateOf("") }
    editId?.let { id ->
        val discard = com.ecodala.core.navigation.confirmation(R.string.discard_draft) { editId = null }
        val closeEditor = { if (note == originalNote) editId = null else discard() }
        androidx.compose.material3.AlertDialog(onDismissRequest = closeEditor,
            title = { Text(stringResource(R.string.edit_note)) },
            text = { androidx.compose.material3.OutlinedTextField(note, { note = it.take(1000) }) },
            confirmButton = { androidx.compose.material3.TextButton({ onEdit(id, note); editId = null }) { Text(stringResource(R.string.save_action)) } },
            dismissButton = { androidx.compose.material3.TextButton(closeEditor) { Text(stringResource(R.string.cancel_action)) } })
    }
    deleteId?.let { id ->
        androidx.compose.material3.AlertDialog(onDismissRequest = { deleteId = null },
            title = { Text(stringResource(R.string.delete_question)) },
            confirmButton = { androidx.compose.material3.TextButton({ onDelete(id); deleteId = null }) { Text(stringResource(R.string.delete_entry)) } },
            dismissButton = { androidx.compose.material3.TextButton({ deleteId = null }) { Text(stringResource(R.string.cancel_action)) } })
    }
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            RecyclingHistoryTopBar(onBackClick = onBackClick)

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp)
            ) {
                item {
                    HistorySummaryCard(
                        totalKg = uiState.totalQuantityKg,
                        totalPoints = uiState.totalPoints,
                        totalSubmissions = uiState.submissions.size
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    if (uiState.isLoading) {
                        EcoInlineLoading(label = "Refreshing history...")
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    uiState.errorMessage?.let { message ->
                        EcoErrorState(
                            message = message,
                            onRetryClick = onRetryClick
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    FilterRow(
                        selectedType = uiState.selectedType,
                        onTypeSelected = onTypeSelected
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = LocalEcoStrings.current.recentSubmissions,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                }
                if (!uiState.isLoading && uiState.errorMessage == null && uiState.filteredSubmissions.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.History, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Text(stringResource(R.string.no_entries))
                        }
                    }
                }
                items(uiState.filteredSubmissions, key = { it.id }) { submission ->
                    HistoryCard(submission = submission)
                    Row {
                        androidx.compose.material3.TextButton({
                            originalNote = submission.comment.orEmpty()
                            note = originalNote
                            editId = submission.id
                         }) { Text(stringResource(R.string.edit_note)) }
                        androidx.compose.material3.TextButton({ deleteId = submission.id }) { Text(stringResource(R.string.delete_entry)) }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun RecyclingHistoryTopBar(onBackClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = androidx.compose.ui.res.stringResource(com.ecodala.R.string.navigate_back),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Text(
            text = LocalEcoStrings.current.recyclingHistory,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Icon(
            imageVector = Icons.Filled.History,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 18.dp)
                .size(22.dp)
        )
    }
}

@Composable
private fun HistorySummaryCard(
    totalKg: Int,
    totalPoints: Int,
    totalSubmissions: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = EcoGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 7.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = LocalEcoStrings.current.yourImpact,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = LocalEcoStrings.current.impactSubtitle,
                color = Color.White.copy(alpha = 0.76f),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryTile("$totalKg kg", LocalEcoStrings.current.wasteLabel, Modifier.weight(1f))
                SummaryTile(totalPoints.toString(), androidx.compose.ui.res.stringResource(com.ecodala.R.string.history_points), Modifier.weight(1f))
                SummaryTile(totalSubmissions.toString(), LocalEcoStrings.current.submit, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SummaryTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.72f),
            fontSize = EcoTypeScale.Size11
        )
    }
}

@Composable
private fun FilterRow(
    selectedType: WasteType?,
    onTypeSelected: (WasteType?) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            FilterChip(
            label = LocalEcoStrings.current.all,
            selected = selectedType == null,
            onClick = { onTypeSelected(null) }
        )
        }
        items(listOf(WasteType.Plastic, WasteType.Paper, WasteType.Glass, WasteType.Batteries, WasteType.Electronics), key = { it.name }) { type ->
            FilterChip(
                label = LocalEcoStrings.current.wasteTypeName(type),
                selected = selectedType == type,
                onClick = { onTypeSelected(type) }
            )
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Text(
        text = label,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) EcoGreen else MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        color = if (selected) Color.White else MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun HistoryCard(submission: WasteSubmission) {
    val strings = LocalEcoStrings.current
    val visual = submission.wasteType.visual()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(visual.background, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = null,
                    tint = visual.tint,
                    modifier = Modifier.size(23.dp)
                )
            }

            Spacer(modifier = Modifier.size(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.wasteTypeName(submission.wasteType),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "+${strings.points(submission.earnedPoints)}",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${formatQuantity(submission.quantity)} ${com.ecodala.core.ui.components.unitLabel(submission.unit)} • ${localizeSubmissionDate(submission.createdAt, strings)}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )

                submission.comment?.let {
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = localizeSubmissionComment(it, strings),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.size(10.dp))

            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun localizeSubmissionDate(value: String, strings: com.ecodala.core.localization.EcoStrings): String {
    val parts = value.split(",", limit = 2)
    return if (parts.size == 2) {
        "${strings.localizedDate(parts[0].trim())},${parts[1]}"
    } else {
        strings.localizedDate(value)
    }
}

private fun localizeSubmissionComment(value: String, strings: com.ecodala.core.localization.EcoStrings): String {
    return when (strings.languageTag) {
        "ru" -> when (value) {
            "Bottles from campus cleanup" -> "Бутылки после уборки кампуса"
            "Old notebooks and printed sheets" -> "Старые тетради и распечатки"
            "Used AA batteries" -> "Использованные батарейки AA"
            "Old chargers" -> "Старые зарядные устройства"
            else -> value
        }
        "kk" -> when (value) {
            "Bottles from campus cleanup" -> "Кампус тазалауынан қалған бөтелкелер"
            "Old notebooks and printed sheets" -> "Ескі дәптерлер мен баспа қағаздар"
            "Used AA batteries" -> "Қолданылған AA батареялар"
            "Old chargers" -> "Ескі қуаттағыштар"
            else -> value
        }
        else -> value
    }
}

private fun formatQuantity(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
}

private data class HistoryVisual(
    val icon: ImageVector,
    val background: Color,
    val tint: Color
)

private fun WasteType.visual(): HistoryVisual {
    return when (this) {
        WasteType.Plastic -> HistoryVisual(Icons.Filled.Recycling, EcoPalette.Blue93, EcoPalette.Blue61Variant2)
        WasteType.Paper -> HistoryVisual(Icons.AutoMirrored.Filled.InsertDriveFile, EcoPalette.Orange92, EcoPalette.Orange62Variant2)
        WasteType.Glass -> HistoryVisual(Icons.Filled.WineBar, EcoPalette.Cyan91, EcoPalette.Cyan38)
        WasteType.Batteries -> HistoryVisual(Icons.Filled.BatteryChargingFull, EcoPalette.Yellow89, EcoPalette.Yellow43)
        WasteType.Electronics -> HistoryVisual(Icons.Filled.Memory, EcoPalette.Violet93, EcoPalette.Blue66)
        WasteType.Organic -> HistoryVisual(Icons.Filled.Spa, EcoPalette.Green93, EcoGreen)
        WasteType.Metal -> HistoryVisual(Icons.Filled.Recycling, EcoPalette.Neutral92, EcoPalette.Blue44)
    }
}

@Preview(name = "Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun RecyclingHistoryScreenPreview() {
    EcoDalaTheme(darkTheme = androidx.compose.foundation.isSystemInDarkTheme()) {
        RecyclingHistoryScreen(
            uiState = RecyclingHistoryUiState(DummyEcoData.wasteSubmissions),
            onTypeSelected = {},
            onBackClick = {}
        )
    }
}
