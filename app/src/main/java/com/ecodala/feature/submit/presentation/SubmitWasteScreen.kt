package com.ecodala.feature.submit.presentation

import com.ecodala.core.ui.theme.EcoPalette
import com.ecodala.core.ui.theme.EcoTypeScale
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.localization.LocalEcoStrings
import com.ecodala.core.localization.submissionFailed
import com.ecodala.core.localization.submitPhotoAttached
import com.ecodala.core.localization.submittingWaste
import com.ecodala.core.ui.components.EcoFormError
import com.ecodala.core.ui.theme.EcoDalaTheme
import com.ecodala.core.ui.theme.EcoGreen

@Composable
fun SubmitWasteRoute(
    onBackClick: () -> Unit,
    onSubmitClick: () -> Unit,
    onOpenCamera: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SubmitWasteViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val guardedBack = com.ecodala.core.navigation.draftBack(
        dirty = uiState.isSubmitting || viewModel.dirty(uiState),
        busy = false,
        back = onBackClick,
        discard = { if (!uiState.isSubmitting) viewModel.resetDraft() },
        message = if (uiState.isSubmitting) com.ecodala.R.string.leave_pending else com.ecodala.R.string.discard_draft
    )
    androidx.compose.runtime.LaunchedEffect(uiState.submitted) {
        if (uiState.submitted) onSubmitClick()
    }

    SubmitWasteScreen(
        uiState = uiState,
        onWasteTypeChange = viewModel::onWasteTypeChange,
        onQuantityDecrease = viewModel::decreaseQuantity,
        onQuantityIncrease = viewModel::increaseQuantity,
        onUnitChange = viewModel::onUnitChange,
        onCommentChange = viewModel::onCommentChange,
        onOpenCamera = onOpenCamera,
        onRemovePhoto = com.ecodala.core.navigation.confirmation(com.ecodala.R.string.confirm_remove, viewModel::removePhoto),
        onBackClick = guardedBack,
        onSubmitClick = viewModel::submitWaste,
        modifier = modifier
    )
}

@Composable
fun SubmitWasteScreen(
    uiState: SubmitWasteUiState,
    onWasteTypeChange: (WasteType) -> Unit,
    onQuantityDecrease: () -> Unit,
    onQuantityIncrease: () -> Unit,
    onUnitChange: (String) -> Unit,
    onCommentChange: (String) -> Unit,
    onOpenCamera: () -> Unit,
    onRemovePhoto: () -> Unit,
    onBackClick: () -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalEcoStrings.current
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
        ) {
            val compactInput = LocalConfiguration.current.screenHeightDp < 480 &&
                WindowInsets.ime.getBottom(LocalDensity.current) > 0
            if (!compactInput) SubmitTopBar(onBackClick = onBackClick)
            if (uiState.isSubmitting) {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    androidx.compose.material3.CircularProgressIndicator()
                    Text(strings.submittingWaste, style = MaterialTheme.typography.titleMedium)
                    Text(androidx.compose.ui.res.stringResource(com.ecodala.R.string.sync_wait))
                }
                return@Column
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FormSection {
                    FieldLabel(strings.wasteType)
                    WasteTypeSelector(
                        selectedType = uiState.wasteType,
                        onTypeSelected = onWasteTypeChange
                    )
                }

                FormSection {
                    FieldLabel(strings.quantity)
                    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val compact = maxWidth < 320.dp
                        @Composable
                        fun QuantityControls(controlModifier: Modifier) {
                            QuantityStepper(uiState.quantity, onQuantityDecrease, onQuantityIncrease, controlModifier)
                            UnitSelector(uiState.unit, onUnitChange, controlModifier)
                        }
                        if (compact) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                QuantityControls(Modifier.fillMaxWidth())
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                QuantityControls(Modifier.weight(1f))
                            }
                        }
                    }
                }

                FormSection {
                    FieldLabel(strings.photoConfirmation)
                    PhotoUploadBox(
                        photoPath = uiState.photoPath,
                        onOpenCamera = onOpenCamera,
                        onRemovePhoto = onRemovePhoto
                    )
                }

                FormSection {
                    FieldLabel(strings.commentOptional)
                    CommentBox(
                        value = uiState.comment,
                        onValueChange = onCommentChange
                    )
                }

                if (uiState.submitFailed) EcoFormError(strings.submissionFailed)
            }
            if (!compactInput) Button(
                onClick = onSubmitClick,
                enabled = !uiState.isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EcoPalette.Green36,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = strings.submitWithPoints(uiState.rewardPoints),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.size(8.dp))
                Icon(
                    imageVector = Icons.Filled.Spa,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SubmitTopBar(onBackClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = androidx.compose.ui.res.stringResource(com.ecodala.R.string.navigate_back),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }

        Text(
            text = LocalEcoStrings.current.submitWaste,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun FormSection(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(4.dp),
        content = content
    )
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

@Composable
internal fun WasteTypeSelector(
    selectedType: WasteType,
    onTypeSelected: (WasteType) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val strings = LocalEcoStrings.current

    Box {
        SelectBox(
            label = strings.wasteTypeName(selectedType),
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            WasteType.entries.forEach { type ->
                DropdownMenuItem(
                    text = { Text(strings.wasteTypeName(type)) },
                    onClick = {
                        onTypeSelected(type)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun QuantityStepper(
    quantity: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepButton(icon = Icons.Filled.Remove, onClick = onDecrease)
        Text(
            text = quantity.toString(),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        StepButton(icon = Icons.Filled.Add, onClick = onIncrease)
    }
}

@Composable
private fun StepButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Icon(
        imageVector = icon,
        contentDescription = androidx.compose.ui.res.stringResource(
            if (icon == Icons.Filled.Add) com.ecodala.R.string.more_quantity else com.ecodala.R.string.less_quantity
        ),
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .size(48.dp)
            .clickable(onClick = onClick)
            .padding(14.dp)
    )
}

@Composable
private fun UnitSelector(
    selectedUnit: String,
    onUnitSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        SelectBox(
            label = com.ecodala.core.ui.components.unitLabel(selectedUnit),
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            listOf("kg", "pcs", "bag").forEach { unit ->
                DropdownMenuItem(
                    text = { Text(com.ecodala.core.ui.components.unitLabel(unit)) },
                    onClick = {
                        onUnitSelected(unit)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SelectBox(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyLarge
        )
        Icon(
            imageVector = Icons.Filled.ExpandMore,
            contentDescription = null,
            tint = EcoPalette.Neutral46
        )
    }
}

@Composable
private fun PhotoUploadBox(
    photoPath: String?,
    onOpenCamera: () -> Unit,
    onRemovePhoto: () -> Unit
) {
    val strings = LocalEcoStrings.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 124.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .dashedBorder(EcoPalette.Green65, 12.dp)
                .clickable(onClick = onOpenCamera),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(EcoGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (photoPath != null) strings.submitPhotoAttached else androidx.compose.ui.res.stringResource(com.ecodala.R.string.capture_photo),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = androidx.compose.ui.res.stringResource(com.ecodala.R.string.manual_category),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (photoPath != null) {
            androidx.compose.material3.TextButton(onClick = onRemovePhoto) {
                Text(androidx.compose.ui.res.stringResource(com.ecodala.R.string.remove_photo))
            }
        }

    }
}

@Composable
private fun CommentBox(
    value: String,
    onValueChange: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxSize(),
            textStyle = TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = EcoTypeScale.Size14
            ),
            decorationBox = { innerTextField ->
                if (value.isEmpty()) {
                    Text(
                        text = LocalEcoStrings.current.addNote,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = EcoTypeScale.Size14
                    )
                }
                innerTextField()
            }
        )
    }
}

private fun Modifier.dashedBorder(color: Color, cornerRadius: androidx.compose.ui.unit.Dp): Modifier {
    return drawBehind {
        drawRoundRect(
            color = color,
            cornerRadius = CornerRadius(cornerRadius.toPx()),
            style = Stroke(
                width = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )
        )
    }
}

@Preview(name = "Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SubmitWasteScreenPreview() {
    EcoDalaTheme(darkTheme = androidx.compose.foundation.isSystemInDarkTheme()) {
        SubmitWasteScreen(
            uiState = SubmitWasteUiState(),
            onWasteTypeChange = {},
            onQuantityDecrease = {},
            onQuantityIncrease = {},
            onUnitChange = {},
            onCommentChange = {},
            onOpenCamera = {},
            onRemovePhoto = {},
            onBackClick = {},
            onSubmitClick = {}
        )
    }
}
