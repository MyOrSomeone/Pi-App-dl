package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppPreferences
import com.example.ui.theme.LocalObservatoryPalette

/**
 * Quiet editorial horizontal hairline rule with minimal central notch.
 */
@Composable
fun BrassMeridianRule(
    modifier: Modifier = Modifier,
    color: Color = LocalObservatoryPalette.current.hairline,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color)
    )
}

/**
 * Explicit Heart icons for lives — unambiguous, crisp, classic vermilion.
 * Replaces confusing orbs/dots.
 */
@Composable
fun HeartLivesRow(
    remaining: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val palette = LocalObservatoryPalette.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0 until total.coerceAtMost(5)) {
            val alive = i < remaining
            val scale by animateFloatAsState(
                targetValue = if (alive) 1f else 0.85f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                label = "heart_scale_$i",
            )
            val tint by animateColorAsState(
                targetValue = if (alive) palette.heartActive else palette.heartEmpty,
                label = "heart_tint_$i",
            )
            Icon(
                imageVector = if (alive) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (alive) "Vie active" else "Vie perdue",
                tint = tint,
                modifier = Modifier
                    .size(20.dp)
                    .scale(scale),
            )
        }
    }
}

/**
 * Restrained typographic label without heavy boxed borders.
 */
@Composable
fun ObservatoryBadge(
    text: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.SemiBold,
        ),
        color = accentColor,
        modifier = modifier,
    )
}

/**
 * Clean editorial Instrument Controls sheet — accessible globally AND mid-game
 * so sound can be muted/adjusted independently while listening to music.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObservatorySettingsSheet(
    preferences: AppPreferences,
    onDismiss: () -> Unit,
    onToggleSound: () -> Unit,
    onSoundVolumeChange: (Float) -> Unit,
    onToggleHaptics: () -> Unit,
    onHapticIntensityChange: (String) -> Unit,
    onThemeModeChange: (String) -> Unit,
    onToggleIndexGuides: () -> Unit,
    onPreviewSound: () -> Unit,
    inGameContext: Boolean = false,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val palette = LocalObservatoryPalette.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .width(36.dp)
                    .height(2.dp)
                    .background(palette.hairlineBrass)
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = if (inGameContext) "Instrument" else "Réglages",
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Text(
                        text = "Le son n'interrompt pas votre musique",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
            }

            BrassMeridianRule()

            // Sound row
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = if (preferences.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = null,
                            tint = if (preferences.soundEnabled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text("Effets sonores", style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (preferences.soundEnabled) "${(preferences.soundVolume * 100).toInt()}% · indépendant"
                                else "Coupé",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Switch(
                        checked = preferences.soundEnabled,
                        onCheckedChange = { onToggleSound() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.testTag("settings_sound_switch"),
                    )
                }
                if (preferences.soundEnabled) {
                    Slider(
                        value = preferences.soundVolume,
                        onValueChange = onSoundVolumeChange,
                        onValueChangeFinished = onPreviewSound,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.goldHighlight,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = palette.hairline,
                        ),
                        modifier = Modifier.testTag("settings_volume_slider"),
                    )
                }
            }

            HorizontalDivider(color = palette.hairline)

            // Haptics row
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Vibration,
                            contentDescription = null,
                            tint = if (preferences.hapticsEnabled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text("Retour haptique", style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (preferences.hapticsEnabled) "Vibrations fines au toucher"
                                else "Désactivé",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Switch(
                        checked = preferences.hapticsEnabled,
                        onCheckedChange = { onToggleHaptics() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.testTag("settings_haptics_switch"),
                    )
                }

                if (preferences.hapticsEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("SOFT" to "Doux", "CRISP" to "Net", "STRONG" to "Fort").forEach { (key, label) ->
                            val selected = preferences.hapticIntensity == key
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onHapticIntensityChange(key) }
                                    .testTag("haptic_intensity_$key"),
                                shape = RoundedCornerShape(6.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else Color.Transparent,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else palette.hairline,
                                ),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) palette.goldHighlight
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = palette.hairline)

            // Theme picker
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Apparence",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val options = listOf(
                        Triple("SYSTEM", "Système", Icons.Rounded.Contrast),
                        Triple("DARK", "Charbon", Icons.Rounded.DarkMode),
                        Triple("LIGHT", "Papier", Icons.Rounded.LightMode),
                    )
                    options.forEach { (key, label, icon) ->
                        val selected = preferences.themeMode == key
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onThemeModeChange(key) }
                                .testTag("theme_option_$key"),
                            shape = RoundedCornerShape(6.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else Color.Transparent,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else palette.hairline,
                            ),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = if (selected) palette.goldHighlight
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) palette.goldHighlight
                                    else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = palette.hairline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Repères de position", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Afficher les index (#010, #020) en jeu",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = preferences.showIndexGuides,
                    onCheckedChange = { onToggleIndexGuides() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }
    }
}
