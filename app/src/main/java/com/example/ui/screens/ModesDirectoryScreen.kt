package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameCategoryGroup
import com.example.game.GameMode
import com.example.game.RecordsSummary
import com.example.ui.components.BrassMeridianRule
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalObservatoryPalette

/**
 * Dedicated Modes Directory styled like an editorial book index:
 * large tabular index numerals, serif titles, crisp hairline separators,
 * zero colored icon squares.
 */
@Composable
fun ModesDirectoryScreen(
    records: RecordsSummary,
    onLaunchMode: (GameMode, Int, Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalObservatoryPalette.current
    var activeGroup by remember { mutableStateOf(GameCategoryGroup.CORE) }
    var reverseStart by remember { mutableIntStateOf(30) }

    BackHandler(onBack = onBack)

    val displayedModes = remember(activeGroup) {
        GameMode.entries.filter { it.group == activeGroup }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp)
            .padding(top = 10.dp),
    ) {
        // Minimal Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("modes_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = "Modes",
                    style = MaterialTheme.typography.headlineLarge,
                )
                Text(
                    text = "Tracé géométrique tiré au sort à chaque partie",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Underlined editorial text tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            GameCategoryGroup.entries.forEach { group ->
                val selected = activeGroup == group
                Column(
                    modifier = Modifier
                        .clickable { activeGroup = group }
                        .padding(vertical = 8.dp)
                        .testTag("modes_tab_${group.name.lowercase()}"),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = group.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) MaterialTheme.colorScheme.onBackground
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Box(
                        modifier = Modifier
                            .width(if (selected) 36.dp else 0.dp)
                            .height(1.5.dp)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }

        BrassMeridianRule()

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
        ) {
            itemsIndexed(displayedModes, key = { _, m -> m.id }) { idx, mode ->
                val best = records.bestByMode[mode] ?: 0
                val displayNum = (idx + 1).toString().padStart(2, '0')
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onLaunchMode(mode, 0, reverseStart)
                        }
                        .padding(vertical = 18.dp)
                        .testTag("mode_row_${mode.id}"),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = displayNum,
                            fontFamily = JetBrainsMono,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .width(34.dp)
                                .padding(top = 4.dp),
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = localizedModeTitle(mode),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                            Text(
                                text = localizedModeRule(mode),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.padding(start = 12.dp, top = 2.dp),
                        ) {
                            Text(
                                text = if (best > 0) "$best" else "—",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (best > 0) palette.goldHighlight
                                else palette.inkMuted,
                            )
                            Text(
                                text = "RECORD",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkMuted,
                            )
                        }
                    }

                    // Inline minimalist milestone selector exclusively for Reverse Recall
                    if (mode == GameMode.REVERSE_RECALL) {
                        Row(
                            modifier = Modifier.padding(start = 34.dp, top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "DÉPART",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkMuted,
                            )
                            listOf(20, 30, 50, 100).forEach { target ->
                                val selected = reverseStart == target
                                Text(
                                    text = "$target",
                                    fontFamily = JetBrainsMono,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 14.sp,
                                    color = if (selected) palette.goldHighlight
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .clickable { reverseStart = target }
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 34.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = localizedModeTag(mode),
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                            color = if (mode == GameMode.THREE_LIVES) palette.heartActive else MaterialTheme.colorScheme.primary,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = palette.inkMuted,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
                BrassMeridianRule()
            }
        }
    }
}

fun localizedModeTitle(mode: GameMode): String = when (mode) {
    GameMode.SUDDEN_DEATH -> "Mort Subite"
    GameMode.THREE_LIVES -> "Trois Vies"
    GameMode.TIME_ATTACK -> "Chrono 60s"
    GameMode.ENDLESS_ZEN -> "Zen Libre"
    GameMode.BLOCK_PRACTICE -> "Bloc de 10"
    GameMode.REVERSE_RECALL -> "À l'Envers"
    GameMode.FIND_THE_XTH -> "Trouver le Xe"
    GameMode.MISSING_DIGIT -> "Chiffre Manquant"
    GameMode.SEQUENCE_SNIPER -> "Suite Directe"
    GameMode.CHUNK_BLITZ -> "Flash 10"
    GameMode.BEAT_RECALL -> "Cadence"
    GameMode.BLINDFOLD -> "À l'Aveugle"
}

private fun localizedModeRule(mode: GameMode): String = when (mode) {
    GameMode.SUDDEN_DEATH -> "Aucune erreur permise. Score sans faute indépendant."
    GameMode.THREE_LIVES -> "Trois cœurs pour repousser votre record."
    GameMode.TIME_ATTACK -> "Soixante secondes pour aligner un maximum de décimales."
    GameMode.ENDLESS_ZEN -> "Sans échec, avec indices et aperçu par dizaine."
    GameMode.BLOCK_PRACTICE -> "Maîtrisez une décade précise pour la valider au catalogue."
    GameMode.REVERSE_RECALL -> "Remontez le fil des décimales jusqu'au 3."
    GameMode.FIND_THE_XTH -> "Retrouvez la décimale exacte à une position donnée (ex. #050)."
    GameMode.MISSING_DIGIT -> "Un chiffre disparaît d'un groupe de dix : complétez-le."
    GameMode.SEQUENCE_SNIPER -> "Devant 4 chiffres tirés de π, donnez le suivant."
    GameMode.CHUNK_BLITZ -> "Mémorisez une dizaine flashée pendant 4,5 s puis saisissez-la."
    GameMode.BEAT_RECALL -> "Tenez le rythme d'un pendule qui accélère à chaque dizaine."
    GameMode.BLINDFOLD -> "Les décimales saisies s'effacent aussitôt en points."
}

private fun localizedModeTag(mode: GameMode): String = when (mode) {
    GameMode.SUDDEN_DEATH -> "0 ERREUR"
    GameMode.THREE_LIVES -> "3 CŒURS"
    GameMode.TIME_ATTACK -> "60 SEC"
    GameMode.ENDLESS_ZEN -> "INDICES"
    GameMode.BLOCK_PRACTICE -> "10 CHIFFRES"
    GameMode.REVERSE_RECALL -> "INVERSION"
    GameMode.FIND_THE_XTH -> "QUIZ INDEX"
    GameMode.MISSING_DIGIT -> "COMPLÉTION"
    GameMode.SEQUENCE_SNIPER -> "SÉQUENCE"
    GameMode.CHUNK_BLITZ -> "MÉMOIRE FLASH"
    GameMode.BEAT_RECALL -> "PENDULE"
    GameMode.BLINDFOLD -> "AVEUGLE"
}

fun iconForMode(mode: GameMode): ImageVector = when (mode) {
    GameMode.SUDDEN_DEATH -> Icons.Rounded.Bolt
    GameMode.THREE_LIVES -> Icons.Rounded.Favorite
    GameMode.TIME_ATTACK -> Icons.Rounded.Timer
    GameMode.ENDLESS_ZEN -> Icons.Rounded.SelfImprovement
    GameMode.BLOCK_PRACTICE -> Icons.Rounded.GridView
    GameMode.REVERSE_RECALL -> Icons.Rounded.History
    GameMode.FIND_THE_XTH -> Icons.Rounded.Quiz
    GameMode.MISSING_DIGIT -> Icons.Rounded.Psychology
    GameMode.SEQUENCE_SNIPER -> Icons.Rounded.Speed
    GameMode.CHUNK_BLITZ -> Icons.Rounded.AutoAwesome
    GameMode.BEAT_RECALL -> Icons.Rounded.MusicNote
    GameMode.BLINDFOLD -> Icons.Rounded.VisibilityOff
}
