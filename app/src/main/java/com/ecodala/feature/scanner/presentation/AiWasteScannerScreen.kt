package com.ecodala.feature.scanner.presentation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import org.koin.androidx.compose.koinViewModel
import com.ecodala.core.domain.model.RecyclingPoint
import com.ecodala.core.domain.model.WasteType
import com.ecodala.core.localization.cameraCaptureFailed
import com.ecodala.core.localization.submitFrameHint
import com.ecodala.core.localization.LocalEcoStrings
import com.ecodala.core.ui.components.EcoCameraCapturePanel
import com.ecodala.core.ui.theme.EcoDalaTheme
import com.ecodala.core.ui.theme.EcoGreen

@Composable
fun AiWasteScannerRoute(
    onBackClick: () -> Unit,
    onConfirm: (String, WasteType) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AiWasteScannerViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AiWasteScannerScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onScanClick = viewModel::capture,
        onTypeSelected = viewModel::select,
        onConfirm = onConfirm,
        modifier = modifier
    )
}

@Composable
fun AiWasteScannerScreen(
    uiState: AiWasteScannerUiState,
    onBackClick: () -> Unit,
    onScanClick: (String?) -> Unit,
    onTypeSelected: (WasteType) -> Unit,
    onConfirm: (String, WasteType) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCamera by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) {
            showCamera = true
        } else {
            onScanClick(null)
        }
    }
    fun openCameraScanner() {
        if (hasCameraPermission) {
            showCamera = true
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            ScannerTopBar(onBackClick = onBackClick)
            Spacer(modifier = Modifier.height(18.dp))
            ScannerHeroCard(
                onScanClick = ::openCameraScanner
            )
            if (uiState.cameraError) com.ecodala.core.ui.components.EcoFormError(LocalEcoStrings.current.cameraCaptureFailed)
            if (showCamera) {
                Spacer(modifier = Modifier.height(14.dp))
                EcoCameraCapturePanel(
                    title = LocalEcoStrings.current.photoConfirmation,
                    frameHint = LocalEcoStrings.current.submitFrameHint,
                    captureLabel = androidx.compose.ui.res.stringResource(com.ecodala.R.string.capture_photo),
                    onCloseClick = { showCamera = false },
                    onCaptured = { photoPath ->
                        showCamera = false
                        onScanClick(photoPath)
                    },
                    onCaptureFailed = {
                        showCamera = false
                        onScanClick(null)
                    }
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            uiState.photoPath?.let { path ->
                Text(LocalEcoStrings.current.wasteType, style = MaterialTheme.typography.titleMedium)
                com.ecodala.feature.submit.presentation.WasteTypeSelector(uiState.category, onTypeSelected)
                Button(onClick = { onConfirm(path, uiState.category) }, modifier = Modifier.fillMaxWidth()) {
                    Text(androidx.compose.ui.res.stringResource(com.ecodala.R.string.save_action))
                }
            }
        }
    }
}

@Composable
private fun ScannerTopBar(onBackClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = EcoGreen)
        }
        Text(
            text = LocalEcoStrings.current.photoConfirmation,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ScannerHeroCard(
    onScanClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(EcoGreen.copy(alpha = 0.13f))
                    .clickable(onClick = onScanClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = null,
                    tint = EcoGreen,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = LocalEcoStrings.current.photoConfirmation,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = androidx.compose.ui.res.stringResource(com.ecodala.R.string.manual_category),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onScanClick,
                colors = ButtonDefaults.buttonColors(containerColor = EcoGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(androidx.compose.ui.res.stringResource(com.ecodala.R.string.capture_photo), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(name = "Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun AiWasteScannerScreenPreview() {
    EcoDalaTheme(darkTheme = androidx.compose.foundation.isSystemInDarkTheme()) {
        AiWasteScannerScreen(
            uiState = AiWasteScannerUiState(photoPath = "preview"),
            onBackClick = {},
            onTypeSelected = {},
            onConfirm = { _, _ -> },
            onScanClick = {}
        )
    }
}
