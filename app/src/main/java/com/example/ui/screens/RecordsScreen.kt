package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameRecord
import com.example.data.PrecisionCatalog
import com.example.game.GameMode
import com.example.game.RecordsSummary
import com.example.ui.components.BrassMeridianRule
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalObservatoryPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecordsScreen(
    recordsSummary: RecordsSummary,
    recentRecords: List<GameRecord>,
    onLaunchMode: (GameMode) -> Unit,
    onOpenSettings: () -> Unit,
    onClearRecords: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalObservatoryPalette.current
    var showClearConfirm by remember { mutableStateOf(false) }
    val dateFmt = remember { SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Records", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        text = "Archives locales sur cet appareil",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row {
                    if (recentRecords.isNotEmpty()) {
                        IconButton(onClick = { showClearConfirm = true }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Effacer les records",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("records_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }

        // Monumental side-by-side comparison: Flawless vs Three Lives (zero box soup)
        item {
            BrassMeridianRule(color = palette.hairlineBrass)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onLaunchMode(GameMode.SUDDEN_DEATH) }
                        .testTag("record_flawless_tile"),
                ) {
                    Text(
                        text = "MORT SUBITE · 0 ERREUR",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${recordsSummary.bestFlawlessSuddenDeath}",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Score sans faute",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onLaunchMode(GameMode.THREE_LIVES) }
                        .testTag("record_three_lives_tile"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = palette.heartActive,
                            modifier = Modifier.size(11.dp),
                        )
                        Text(
                            text = "TROIS VIES · 3 CŒURS",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                            color = palette.heartActive,
                        )
                    }
                    Text(
                        text = "${recordsSummary.bestThreeLives}",
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Avec 3 essais",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            BrassMeridianRule()
        }

        // Lifetime stats line
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                PlainStat("PARTIES", "${recordsSummary.totalRuns}")
                PlainStat("DÉCIMALES", "${recordsSummary.totalDigitsRecalled}")
                PlainStat("PALIERS", "${recordsSummary.unlockedTierIds.size}/${PrecisionCatalog.tiers.size}")
                PlainStat("SÉRIE", "${recordsSummary.dailyStreak} j")
            }
            BrassMeridianRule(color = palette.hairlineBrass)
            Spacer(modifier = Modifier.height(24.dp))
            Text("Meilleurs scores par mode", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            BrassMeridianRule()
        }

        items(GameMode.entries, key = { it.id }) { mode ->
            val best = recordsSummary.bestByMode[mode] ?: 0
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLaunchMode(mode) },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = localizedModeTitle(mode),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = if (best > 0) "$best" else "—",
                        fontFamily = JetBrainsMono,
                        fontSize = 15.sp,
                        fontWeight = if (best > 0) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (best > 0) palette.goldHighlight else palette.inkMuted,
                    )
                }
                BrassMeridianRule(color = palette.hairline.copy(alpha = 0.7f))
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Historique récent", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            BrassMeridianRule()
        }

        if (recentRecords.isEmpty()) {
            item {
                Text(
                    text = "Aucune partie enregistrée pour l'instant. Lancez une Mort Subite ou Trois Vies pour inaugurer le registre.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp),
                )
            }
        } else {
            items(recentRecords, key = { it.id }) { run ->
                val mode = GameMode.fromId(run.modeId)
                val tier = PrecisionCatalog.tiers.firstOrNull { it.id == run.precisionTierId }
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(localizedModeTitle(mode), style = MaterialTheme.typography.titleSmall)
                                if (run.isFlawless) {
                                    Text(
                                        text = "SANS FAUTE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.correct,
                                    )
                                }
                            }
                            Text(
                                text = "${dateFmt.format(Date(run.timestamp))} · ${tier?.shortTitle ?: "Raw 3"} · ${run.accuracy.toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "${run.score}",
                            fontFamily = JetBrainsMono,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    BrassMeridianRule(color = palette.hairline.copy(alpha = 0.7f))
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Effacer les records ?") },
            text = {
                Text("Tous les meilleurs scores et l'historique seront supprimés. Les dizaines maîtrisées restent conservées.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearRecords()
                        showClearConfirm = false
                    },
                ) {
                    Text("Effacer", color = palette.mistake)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Annuler")
                }
            },
        )
    }
}

@Composable
private fun PlainStat(label: String, value: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
            color = LocalObservatoryPalette.current.inkMuted,
        )
    }
}
