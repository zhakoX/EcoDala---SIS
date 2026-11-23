package com.ecodala.presentation.submit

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ecodala.domain.model.WasteType
import com.ecodala.presentation.waste_photo.WastePhotoSection
import com.ecodala.core.localization.LocalEcoStrings
import com.ecodala.core.localization.approvedPoints
import com.ecodala.core.localization.submissionFailed
import com.ecodala.core.localization.submittedForReview
import com.ecodala.core.localization.submittingWaste
import com.ecodala.core.ui.theme.EcoDalaTheme
import com.ecodala.core.ui.theme.EcoGreen
import androidx.compose.material.icons.automirrored.filled.ArrowBack

@Composable
fun SubmitWasteRoute(
    onBackClick: () -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SubmitWasteViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SubmitWasteScreen(
        uiState = uiState,
        onWasteTypeChange = viewModel::onWasteTypeChange,
        onQuantityDecrease = viewModel::decreaseQuantity,
        onQuantityIncrease = viewModel::increaseQuantity,
        onUnitChange = viewModel::onUnitChange,
        onCommentChange = viewModel::onCommentChange,
        onBackClick = onBackClick,
        onSubmitClick = {
            if (uiState.submitMessage == SubmitWasteMessage.Approved) onSubmitClick()
            else viewModel.submitWaste()
        },
        modifier = modifier,
        photoContent = { WastePhotoSection() }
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
    onBackClick: () -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier,
    photoContent: @Composable () -> Unit = {}
) {
    val strings = LocalEcoStrings.current
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            SubmitTopBar(onBackClick = onBackClick)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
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
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuantityStepper(
                            quantity = uiState.quantity,
                            onDecrease = onQuantityDecrease,
                            onIncrease = onQuantityIncrease,
                            modifier = Modifier.weight(1f)
                        )
                        UnitSelector(
                            selectedUnit = uiState.unit,
                            onUnitSelected = onUnitChange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                FormSection {
                    FieldLabel("Photo Confirmation")
                    photoContent()
                }

                FormSection {
                    FieldLabel(strings.commentOptional)
                    CommentBox(
                        value = uiState.comment,
                        onValueChange = onCommentChange
                    )
                }

                Button(
                    onClick = onSubmitClick,
                    enabled = !uiState.isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2D8B39),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = when {
                            uiState.isSubmitting -> strings.submittingWaste
                            uiState.submitMessage == SubmitWasteMessage.Approved -> strings.continueAction
                            else -> strings.submitWithPoints(uiState.rewardPoints)
                        },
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
                uiState.submitMessage?.let { message ->
                    val isError = message == SubmitWasteMessage.SubmissionFailed
                    Text(
                        text = strings.submitMessageText(message, uiState.submitMessagePoints),
                        color = if (isError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            EcoGreen
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SubmitTopBar(onBackClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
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
            .padding(16.dp),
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
private fun WasteTypeSelector(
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
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
        Icon(imageVector = icon,
            contentDescription = if (icon == Icons.Filled.Add) "Increase quantity" else "Decrease quantity",
            tint = EcoGreen, modifier = Modifier.size(24.dp))
    }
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
            label = selectedUnit,
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            listOf("kg", "g", "pcs", "bag").forEach { unit ->
                DropdownMenuItem(
                    text = { Text(unit) },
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
            tint = Color(0xFF717B73)
        )
    }
}

private fun com.ecodala.core.localization.EcoStrings.submitMessageText(
    message: SubmitWasteMessage,
    points: Int
): String {
    return when (message) {
        SubmitWasteMessage.SubmissionFailed -> submissionFailed
        SubmitWasteMessage.Approved -> approvedPoints(points)
        SubmitWasteMessage.SubmittedForReview -> submittedForReview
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
            .height(108.dp)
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
                fontSize = 14.sp
            ),
            decorationBox = { innerTextField ->
                if (value.isEmpty()) {
                    Text(
                        text = LocalEcoStrings.current.addNote,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
                innerTextField()
            }
        )
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun SubmitWasteScreenPreview() {
    EcoDalaTheme {
        SubmitWasteScreen(
            uiState = SubmitWasteUiState(),
            onWasteTypeChange = {},
            onQuantityDecrease = {},
            onQuantityIncrease = {},
            onUnitChange = {},
            onCommentChange = {},
            onBackClick = {},
            onSubmitClick = {}
        )
    }
}
