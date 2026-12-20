package com.ecodala.feature.leaderboard.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ecodala.R
import com.ecodala.core.domain.model.Faculty
import com.ecodala.core.domain.model.LeaderboardEntry
import com.ecodala.core.localization.LocalEcoStrings

@Composable
internal fun MyRankingCard(
    me: LeaderboardEntry,
    participants: Int,
    faculty: Faculty?,
    saving: Boolean,
    saveFailed: Boolean,
    onFaculty: (Faculty?) -> Unit
) {
    var picking by rememberSaveable(me.userId) { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.rank_my_rank), style = MaterialTheme.typography.labelLarge)
                    Text("#${me.rank}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(LocalEcoStrings.current.points(me.points), style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.rank_participants, participants), style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(me.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                FilledTonalButton(onClick = { picking = true }, enabled = !saving) {
                    if (saving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text(faculty?.let { "${it.name}  ▾" } ?: stringResource(R.string.rank_choose_faculty))
                }
            }
            if (saveFailed) Text(stringResource(R.string.rank_save_failed), color = colors.error)
        }
    }
    if (picking) {
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text(stringResource(R.string.rank_choose_faculty)) },
            text = {
                Column {
                    (Faculty.values().toList() + null).forEach { choice ->
                        TextButton(
                            onClick = {
                                picking = false
                                if (choice != faculty) onFaculty(choice)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(selected = choice == faculty, onClick = null)
                            Spacer(Modifier.width(12.dp))
                            Text(choice?.name ?: stringResource(R.string.rank_none), Modifier.weight(1f))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { picking = false }) { Text(stringResource(R.string.cancel_action)) }
            }
        )
    }
}
