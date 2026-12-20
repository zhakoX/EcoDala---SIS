package com.ecodala.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ecodala.R

@Composable
internal fun unitLabel(unit: String): String = when (unit) {
    "kg" -> stringResource(R.string.unit_kg)
    "pcs" -> stringResource(R.string.unit_pcs)
    "bag" -> stringResource(R.string.unit_bag)
    else -> unit
}
