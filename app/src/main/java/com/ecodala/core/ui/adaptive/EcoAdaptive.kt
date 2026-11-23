package com.ecodala.core.ui.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun isCompactHeight(): Boolean = windowHeight() < 820.dp

@Composable
fun isExtraCompactHeight(): Boolean = windowHeight() < 720.dp

@Composable
fun isCompactWidth(): Boolean {
    val width = LocalWindowInfo.current.containerSize.width
    return with(LocalDensity.current) { width.toDp() < 380.dp }
}

@Composable
private fun windowHeight(): Dp {
    val height = LocalWindowInfo.current.containerSize.height
    return with(LocalDensity.current) { height.toDp() }
}

@Composable
fun horizontalScreenPadding(
    regular: Dp = 22.dp,
    compact: Dp = 16.dp
): Dp = if (isCompactWidth()) compact else regular
