package com.ecodala.presentation.waste_photo

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun WastePhotoSection(
    modifier: Modifier = Modifier,
    viewModel: WastePhotoViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context.findActivity()
    var showRationale by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        viewModel.onPhotoResult(bitmap)
    }

    fun launchCameraSafely() {
        try {
            cameraLauncher.launch(null)
        } catch (error: ActivityNotFoundException) {
            Log.e("WastePhoto", "Camera app not found", error)
            viewModel.onCameraLaunchFailed()
        } catch (error: SecurityException) {
            Log.e("WastePhoto", "Camera access failed", error)
            viewModel.onCameraLaunchFailed()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showSettings = false
            launchCameraSafely()
        } else {
            showSettings = activity != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(
                    activity, Manifest.permission.CAMERA
                )
            viewModel.onPermissionDenied()
        }
    }

    fun requestPermission() {
        try {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        } catch (error: IllegalStateException) {
            Log.e("WastePhoto", "Permission request failed", error)
            viewModel.onCameraLaunchFailed()
        }
    }

    fun checkAndLaunch() {
        if (!viewModel.beginCapture()) return
        when {
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED -> {
                showSettings = false
                launchCameraSafely()
            }
            activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                activity, Manifest.permission.CAMERA
            ) -> showRationale = true
            else -> requestPermission()
        }
    }

    if (showRationale) {
        AlertDialog(
            onDismissRequest = {
                showRationale = false
                viewModel.onPermissionDenied()
            },
            title = { Text("Доступ к камере") },
            text = { Text("Разрешите доступ к камере, чтобы сделать фото отходов в этой форме.") },
            confirmButton = {
                TextButton(onClick = {
                    showRationale = false
                    requestPermission()
                }) { Text("Продолжить") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRationale = false
                    viewModel.onPermissionDenied()
                }) { Text("Отмена") }
            }
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (val current = state) {
            WastePhotoUiState.Idle -> {
                Text("Сделайте фото отходов перед сдачей")
                Button(onClick = { checkAndLaunch() }) { Text("Сделать фото") }
            }
            WastePhotoUiState.Loading -> {
                CircularProgressIndicator()
                Text("Ожидаем результат съёмки…")
            }
            is WastePhotoUiState.Error -> {
                Text(current.message, color = MaterialTheme.colorScheme.error)
                Button(onClick = { checkAndLaunch() }) { Text("Повторить") }
                if (showSettings) {
                    Text("Если запрос больше не появляется, разрешите доступ к камере в настройках приложения.")
                    TextButton(onClick = {
                        try {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null)
                                )
                            )
                        } catch (error: ActivityNotFoundException) {
                            Log.e("WastePhoto", "App settings unavailable", error)
                            viewModel.onCameraLaunchFailed()
                        }
                    }) { Text("Открыть настройки") }
                }
            }
            is WastePhotoUiState.Success -> {
                Image(
                    bitmap = current.photo.asImageBitmap(),
                    contentDescription = "Фото отходов",
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentScale = ContentScale.Fit
                )
                Text("Фото добавлено", color = MaterialTheme.colorScheme.primary)
                Button(onClick = { checkAndLaunch() }) { Text("Переснять") }
            }
        }
    }
}

private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
