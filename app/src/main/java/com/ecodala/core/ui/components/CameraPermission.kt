package com.ecodala.core.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.ecodala.R

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

@Composable
fun cameraRequest(onGranted: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val permission = Manifest.permission.CAMERA
    fun granted() = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    var denied by rememberSaveable { mutableStateOf(false) }
    val settings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (granted()) onGranted() else denied = true
    }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) onGranted() else denied = true
    }
    if (denied) {
        val retry = context.activity()?.let { ActivityCompat.shouldShowRequestPermissionRationale(it, permission) } == true
        AlertDialog(
            onDismissRequest = { denied = false },
            text = { Text(stringResource(R.string.camera_why)) },
            confirmButton = {
                TextButton(onClick = {
                    denied = false
                    if (retry) request.launch(permission)
                    else settings.launch(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)))
                }) { Text(stringResource(if (retry) R.string.data_retry else R.string.camera_settings)) }
            },
            dismissButton = {
                TextButton(onClick = { denied = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
    return { if (granted()) onGranted() else request.launch(permission) }
}
