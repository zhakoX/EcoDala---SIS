package com.ecodala.core.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ecodala.R

internal class DraftGuard {
    var intercept: (((() -> Unit)) -> Unit)? = null
    fun navigate(action: () -> Unit) {
        intercept?.invoke(action) ?: action()
    }
}

internal val LocalDraftGuard = staticCompositionLocalOf { DraftGuard() }

@Composable
internal fun confirmation(message: Int, action: () -> Unit): () -> Unit {
    var visible by rememberSaveable { mutableStateOf(false) }
    if (visible) {
        AlertDialog(
            onDismissRequest = { visible = false },
            text = { Text(stringResource(message)) },
            confirmButton = {
                TextButton(onClick = {
                    if (visible) {
                        visible = false
                        action()
                    }
                }) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { visible = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
    return { visible = true }
}

@Composable
internal fun draftBack(
    dirty: Boolean,
    busy: Boolean,
    back: () -> Unit,
    discard: () -> Unit = {},
    message: Int = R.string.discard_draft
): () -> Unit {
    val guard = LocalDraftGuard.current
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    val ask = confirmation(message) {
        if (!busy) {
            discard()
            (pending ?: back)()
            pending = null
        }
    }
    val intercept: (() -> Unit) -> Unit = { action ->
        if (!busy) {
            if (dirty) {
                pending = action
                ask()
            } else action()
        }
    }
    val latest by rememberUpdatedState(intercept)
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, guard) {
        val handler: (() -> Unit) -> Unit = { latest(it) }
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) guard.intercept = handler
            if (event == androidx.lifecycle.Lifecycle.Event.ON_PAUSE && guard.intercept === handler) {
                guard.intercept = null
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            if (guard.intercept === handler) guard.intercept = null
        }
    }
    BackHandler(dirty || busy) { intercept(back) }
    return { intercept(back) }
}
