package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PrecisionCatalog
import com.example.game.DailyChallengeSpec
import com.example.game.GameMode
import com.example.game.RecordsSummary
import com.example.ui.components.BrassMeridianRule
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalObservatoryPalette

/**
 * Calm, museum-grade Home screen with stark typographic hierarchy,
 * generous negative space, and zero icon-in-colored-square clutter.
 */
@Composable
fun PlayHubScreen(
    dailySpec: DailyChallengeSpec,
    records: RecordsSummary,
    onLaunchMode: (GameMode, Int, Int) -> Unit,
    onLaunchDaily: () -> Unit,
    onOpenModesDirectory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPrecisionLab: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalObservatoryPalette.current
    val currentTier = remember(records.highestOverallDigits) {
        PrecisionCatalog.tierForDigits(records.highestOverallDigits)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
            .padding(top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        // Quiet editorial masthead
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Pi Meridian",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("play_settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(21.dp),
                )
            }
        }

        // Seamless etched circle hero canvas matching exact charcoal rag background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
                .background(if (palette.isDark) Color(0xFF141311) else MaterialTheme.colorScheme.surface)
        ) {
            if (palette.isDark) {
                Image(
                    painter = painterResource(id = R.drawable.img_pi_atlas_hero_1798034999278),
                    contentDescription = stringResource(R.string.cd_hero_observatory),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color(0xE8141311),
                                0.50f to Color(0x88141311),
                                1.0f to Color(0x00141311),
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(horizontal = if (palette.isDark) 4.dp else 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "π  ·  CONSTANTE",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "3.14159…",
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Medium,
                    fontSize = 36.sp,
                    letterSpacing = (-1).sp,
                    color = if (palette.isDark) Color(0xFFF2ECE0) else MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier
                        .clickable { onOpenPrecisionLab() }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = if (records.highestOverallDigits > 0)
                            "Record ${records.highestOverallDigits} · ${currentTier.shortTitle}"
                        else "Précision · Explorer l'échelle NASA",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (palette.isDark) Color(0xFFBEB5A6) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        // Primary Action Pair — Monumental hierarchy, zero clutter
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Flawless Best column
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SANS FAUTE",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${records.bestFlawlessSuddenDeath}",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                // Three Lives Best column
                Column(modifier = Modifier.weight(1f)) {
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
                            text = "TROIS VIES",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "${records.bestThreeLives}",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = { onLaunchMode(GameMode.SUDDEN_DEATH, 0, 30) },
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("mode_card_sudden_death"),
                ) {
                    Text(
                        text = "Mort Subite",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                OutlinedButton(
                    onClick = { onLaunchMode(GameMode.THREE_LIVES, 0, 30) },
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, palette.hairlineBrass),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onBackground,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("mode_card_three_lives"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = palette.heartActive,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Trois Vies",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }

        // Single-line hairline editorial Daily Challenge row
        Column {
            BrassMeridianRule()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLaunchDaily() }
                    .padding(vertical = 18.dp)
                    .testTag("daily_challenge_card"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "DÉFI DU JOUR",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (records.dailyStreak > 0) {
                            Text(
                                text = "· Série ${records.dailyStreak} j",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkMuted,
                            )
                        }
                        if (records.isTodayDailyDone) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Terminé",
                                tint = palette.correct,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                    Text(
                        text = "${dailySpec.mode.title} — objectif ${dailySpec.targetScore}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Lancer le défi du jour",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            BrassMeridianRule()

            // Dedicated Modes Directory entry — keeps Home serene and uncluttered
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenModesDirectory() }
                    .padding(vertical = 18.dp)
                    .testTag("open_modes_directory_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "INDEX DES MODES",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Explorer les 12 modes de jeu",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Ouvrir la liste des modes",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
            BrassMeridianRule()
        }
    }
}
