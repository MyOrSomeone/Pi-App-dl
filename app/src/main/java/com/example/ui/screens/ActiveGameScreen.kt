package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppPreferences
import com.example.data.PiDigitsProvider
import com.example.data.PrecisionCatalog
import com.example.game.GameMode
import com.example.game.GameSessionState
import com.example.game.RunSummary
import com.example.ui.components.BrassMeridianRule
import com.example.ui.components.HeartLivesRow
import com.example.ui.components.ObservatoryBadge
import com.example.ui.components.PiLiveGeometryCanvas
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalObservatoryPalette
import kotlin.math.roundToInt

@Composable
fun ActiveGameScreen(
    state: GameSessionState,
    preferences: AppPreferences,
    onDigitPressed: (Char) -> Unit,
    onToggleHint: () -> Unit,
    onTogglePeek: () -> Unit,
    onToggleSoundQuick: () -> Unit,
    onOpenSettings: () -> Unit,
    onFinishEarly: () -> Unit,
    onRestart: () -> Unit,
    onPracticeBlock: (Int) -> Unit,
    onExit: () -> Unit,
) {
    val palette = LocalObservatoryPalette.current
    var showExitConfirm by remember { mutableStateOf(false) }

    BackHandler {
        if (!state.isFinished && state.score > 0 && state.isRunning) {
            showExitConfirm = true
        } else {
            onExit()
        }
    }

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(state.errorFlashId) {
        if (state.errorFlashId > 0) {
            val sequence = listOf(-14f, 12f, -9f, 6f, -3f, 0f)
            for (target in sequence) {
                shakeOffset.animateTo(target, tween(durationMillis = 34))
            }
        }
    }

    val currentTier = remember(state.activePrecisionCount) {
        PrecisionCatalog.tierForDigits(state.activePrecisionCount)
    }
    val nextTier = remember(state.activePrecisionCount) {
        PrecisionCatalog.nextTierForDigits(state.activePrecisionCount)
    }
    val tierProgress by animateFloatAsState(
        targetValue = PrecisionCatalog.progressToNextTier(state.activePrecisionCount),
        animationSpec = spring(stiffness = 280f),
        label = "tier_progress",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Minimal Top Instrument Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (!state.isFinished && state.score > 0 && state.isRunning) {
                            showExitConfirm = true
                        } else onExit()
                    },
                    modifier = Modifier.testTag("game_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
                Column {
                    Text(
                        text = localizedModeTitle(state.mode),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (state.dailyTarget != null) {
                        Text(
                            text = "Défi · ${state.score}/${state.dailyTarget}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.score >= state.dailyTarget) palette.correct else MaterialTheme.colorScheme.primary,
                        )
                    } else if (state.mode == GameMode.BLOCK_PRACTICE) {
                        Text(
                            text = PiDigitsProvider.blockAt(state.activeBlockIndex).rangeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (state.mode.hasLives && state.maxLives <= 5 && !state.isFinished) {
                    HeartLivesRow(
                        remaining = state.livesRemaining,
                        total = state.maxLives,
                        modifier = Modifier.padding(end = 6.dp),
                    )
                }
                IconButton(
                    onClick = onToggleSoundQuick,
                    modifier = Modifier.testTag("game_quick_mute_button"),
                ) {
                    Icon(
                        imageVector = if (preferences.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = stringResource(
                            if (preferences.soundEnabled) R.string.cd_sound_on else R.string.cd_sound_off
                        ),
                        tint = if (preferences.soundEnabled) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("game_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        // Single calm precision hairline strip
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${currentTier.shortTitle} · ${currentTier.errorSummary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.nasaTeal,
                )
                if (nextTier != null) {
                    Text(
                        text = "${(nextTier.requiredDigits - state.activePrecisionCount).coerceAtLeast(0)} → ${nextTier.shortTitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkMuted,
                    )
                }
            }
            LinearProgressIndicator(
                progress = { tierProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = palette.hairline,
            )
        }

        // Quiet milestone toast
        AnimatedVisibility(
            visible = state.milestoneBanner != null,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Text(
                text = state.milestoneBanner.orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                color = palette.goldHighlight,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
            )
        }

        // Center Stage with live random geometric representation of π
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
            contentAlignment = Alignment.Center,
        ) {
            if (state.isFinished && state.summary != null) {
                RunSummaryPanel(
                    summary = state.summary,
                    onRestart = onRestart,
                    onPracticeBlock = onPracticeBlock,
                    onExit = onExit,
                )
            } else if (state.mode == GameMode.CHUNK_BLITZ && state.blitzRevealing) {
                ChunkBlitzPreviewCard(
                    blockIndex = state.activeBlockIndex,
                    digits = state.blitzPreviewDigits,
                    remainingMs = state.blitzRevealRemainingMs,
                )
            } else if (state.mode.isQuizMode && state.quizPrompt != null) {
                QuizStageCard(state = state)
            } else {
                SequentialStage(
                    state = state,
                    showIndexGuides = preferences.showIndexGuides,
                )
            }
        }

        // Clean flat mechanical keypad
        if (!state.isFinished) {
            if (state.mode.supportsHint || state.mode.isQuizMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when {
                            state.hintDigit != null -> "Indice : ${state.hintDigit}"
                            state.mode.isQuizMode && state.quizPrompt?.showClue == true -> "Masquer l'indice"
                            state.mode.isQuizMode -> "Indice"
                            else -> "Indice"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { onToggleHint() }
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                            .testTag("game_hint_button"),
                    )
                    if (state.mode.supportsHint) {
                        Text(
                            text = if (state.peekVisible) "Masquer la dizaine" else "Aperçu 10 chiffres",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.nasaTeal,
                            modifier = Modifier
                                .clickable { onTogglePeek() }
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                                .testTag("game_peek_button"),
                        )
                    }
                    if (state.mode == GameMode.ENDLESS_ZEN && state.score > 0) {
                        Text(
                            text = "Enregistrer",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .clickable { onFinishEarly() }
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                                .testTag("game_save_exit_button"),
                        )
                    }
                }
            }

            EditorialKeypad(
                enabled = !(state.mode == GameMode.CHUNK_BLITZ && state.blitzRevealing),
                hintDigit = state.hintDigit,
                onDigitPressed = onDigitPressed,
            )
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Quitter la partie ?") },
            text = {
                Text("Vous avez saisi ${state.score} décimales. Voulez-vous enregistrer cette manche ?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        onFinishEarly()
                    },
                ) {
                    Text("Enregistrer", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        onExit()
                    },
                ) {
                    Text("Abandonner", color = palette.mistake)
                }
            },
        )
    }
}

@Composable
private fun SequentialStage(
    state: GameSessionState,
    showIndexGuides: Boolean,
) {
    val palette = LocalObservatoryPalette.current
    val scrollState = rememberScrollState()
    LaunchedEffect(state.enteredDigits.length) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val caption = when (state.mode) {
        GameMode.TIME_ATTACK -> "%.1fs".format(state.remainingTimeMs / 1000f)
        GameMode.BEAT_RECALL -> "%.1fs".format(state.beatRemainingMs / 1000f)
        GameMode.BLOCK_PRACTICE -> "${state.enteredDigits.length} / 10"
        GameMode.REVERSE_RECALL -> "← #${(state.cursorIndex + 1).toString().padStart(3, '0')}"
        else -> if (state.combo >= 5) "SÉRIE ×${state.combo}" else "DÉCIMALES"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Random geometric representation of π (Chord Circle / Radial Spiral / Radian Wave)
        PiLiveGeometryCanvas(
            digits = state.enteredDigits,
            style = state.visualStyle,
            scoreText = "${state.score}",
            captionText = caption,
        )

        if (state.mode == GameMode.BEAT_RECALL) {
            LinearProgressIndicator(
                progress = { (state.beatRemainingMs.toFloat() / state.beatMaxMs).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(3.dp),
                color = if (state.beatRemainingMs < 800L) palette.mistake else MaterialTheme.colorScheme.primary,
                trackColor = palette.hairline,
            )
        }

        AnimatedVisibility(visible = state.peekVisible) {
            val blk = PiDigitsProvider.blockForPosition(state.cursorIndex + 1)
            Text(
                text = "${blk.rangeLabel}  ·  ${blk.firstHalf}  ${blk.secondHalf}",
                fontFamily = JetBrainsMono,
                fontSize = 14.sp,
                color = palette.nasaTeal,
            )
        }

        // Clean hairline typographic tape with TIGHT 5-digit grouping
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BrassMeridianRule(color = if (state.errorFlashId > 0 && state.mistakes > 0) palette.mistake else palette.hairlineBrass)

            if (showIndexGuides) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val pos1 = state.cursorIndex + 1
                    Text(
                        text = if (state.mode == GameMode.REVERSE_RECALL) "POSITION #${pos1.toString().padStart(3, '0')} ←"
                        else "POSITION #${pos1.toString().padStart(3, '0')}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkMuted,
                    )
                    Text(
                        text = "DIZAINE ${((pos1 - 1) / 10) + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkMuted,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.mode != GameMode.BLOCK_PRACTICE && state.mode != GameMode.REVERSE_RECALL) {
                    Text(
                        text = "3.",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 26.sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else if (state.mode == GameMode.REVERSE_RECALL) {
                    Text(
                        text = "← ",
                        fontFamily = JetBrainsMono,
                        fontSize = 22.sp,
                        color = palette.copper,
                    )
                }

                // Tightly grouped 5-digit chunks: `14159 26535 89793`
                state.enteredDigits.forEachIndexed { idx, ch ->
                    val isBlind = state.mode == GameMode.BLINDFOLD && idx < state.blindfoldMaskAfterIndex
                    if (idx > 0 && idx % 5 == 0) {
                        Spacer(modifier = Modifier.width(if (idx % 10 == 0) 14.dp else 8.dp))
                    }
                    Text(
                        text = if (isBlind) "·" else ch.toString(),
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Medium,
                        fontSize = 24.sp,
                        color = if (isBlind) palette.inkMuted
                        else MaterialTheme.colorScheme.onBackground,
                    )
                }

                // Crisp minimalist cursor underscore
                Text(
                    text = state.hintDigit?.toString() ?: "_",
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = palette.goldHighlight,
                    modifier = Modifier.padding(start = 2.dp),
                )
            }

            BrassMeridianRule(color = palette.hairline)
        }
    }
}

@Composable
private fun QuizStageCard(state: GameSessionState) {
    val palette = LocalObservatoryPalette.current
    val prompt = state.quizPrompt ?: return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ObservatoryBadge("RÉSOLUS · ${state.score}", MaterialTheme.colorScheme.primary)

        BrassMeridianRule(color = palette.hairlineBrass)

        Spacer(modifier = Modifier.height(6.dp))

        when (state.mode) {
            GameMode.MISSING_DIGIT -> {
                Text(
                    text = "GROUPE ${prompt.title}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.nasaTeal,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = prompt.contextLeft,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 26.sp,
                    )
                    Text(
                        text = " ? ",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = palette.goldHighlight,
                    )
                    Text(
                        text = prompt.contextRight,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 26.sp,
                    )
                }
            }

            GameMode.SEQUENCE_SNIPER -> {
                Text(
                    text = "CHIFFRE SUIVANT",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkMuted,
                )
                Text(
                    text = "${prompt.title} → ?",
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Medium,
                    fontSize = 36.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            else -> {
                Text(
                    text = "POSITION DÉCIMALE",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkMuted,
                )
                Text(
                    text = "${prompt.title} : ?",
                    style = MaterialTheme.typography.displayLarge,
                    color = palette.goldHighlight,
                )
            }
        }

        Text(
            text = prompt.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        AnimatedVisibility(visible = prompt.showClue) {
            Text(
                text = prompt.clueText,
                style = MaterialTheme.typography.labelMedium,
                color = palette.nasaTeal,
            )
        }

        if (state.quizFeedback != null) {
            Text(
                text = state.quizFeedback,
                style = MaterialTheme.typography.labelMedium,
                color = if (state.quizFeedback.startsWith("Correct")) palette.correct else palette.mistake,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        BrassMeridianRule()
    }
}

@Composable
private fun ChunkBlitzPreviewCard(
    blockIndex: Int,
    digits: String,
    remainingMs: Long,
) {
    val palette = LocalObservatoryPalette.current
    val blk = PiDigitsProvider.blockAt(blockIndex)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ObservatoryBadge("MÉMORISEZ · ${blk.rangeLabel}", palette.goldHighlight)
        Text(
            text = "${digits.take(5)}  ${digits.drop(5)}",
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Medium,
            fontSize = 32.sp,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onBackground,
        )
        LinearProgressIndicator(
            progress = { (remainingMs / 4_500f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth(0.65f)
                .height(2.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = palette.hairline,
        )
        Text(
            text = "Masqué dans %.1fs".format(remainingMs / 1000f),
            style = MaterialTheme.typography.labelSmall,
            color = palette.inkMuted,
        )
    }
}

@Composable
private fun EditorialKeypad(
    enabled: Boolean,
    hintDigit: Char?,
    onDigitPressed: (Char) -> Unit,
) {
    val rows = listOf(
        listOf('1', '2', '3'),
        listOf('4', '5', '6'),
        listOf('7', '8', '9'),
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                row.forEach { digit ->
                    EditorialKey(
                        digit = digit,
                        enabled = enabled,
                        highlighted = hintDigit == digit,
                        modifier = Modifier.weight(1f),
                        onClick = { onDigitPressed(digit) },
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Spacer(modifier = Modifier.weight(1f))
            EditorialKey(
                digit = '0',
                enabled = enabled,
                highlighted = hintDigit == '0',
                modifier = Modifier.weight(1f),
                onClick = { onDigitPressed('0') },
            )
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun EditorialKey(
    digit: Char,
    enabled: Boolean,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalObservatoryPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessHigh),
        label = "key_scale_$digit",
    )

    Surface(
        modifier = modifier
            .height(60.dp)
            .scale(scale)
            .clip(RoundedCornerShape(6.dp))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = palette.goldHighlight),
                onClick = onClick,
            )
            .testTag("keypad_digit_$digit"),
        shape = RoundedCornerShape(6.dp),
        color = when {
            highlighted -> MaterialTheme.colorScheme.primaryContainer
            pressed -> palette.keypadPressed
            else -> palette.keypadSurface
        },
        border = BorderStroke(
            width = if (highlighted) 1.4.dp else 0.8.dp,
            color = if (highlighted) palette.goldHighlight else palette.hairline,
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit.toString(),
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Medium,
                fontSize = 25.sp,
                color = if (!enabled) palette.inkMuted
                else if (highlighted) palette.goldHighlight
                else MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun RunSummaryPanel(
    summary: RunSummary,
    onRestart: () -> Unit,
    onPracticeBlock: (Int) -> Unit,
    onExit: () -> Unit,
) {
    val palette = LocalObservatoryPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (summary.isNewBest) ObservatoryBadge("NOUVEAU RECORD", palette.goldHighlight)
            if (summary.isFlawless) ObservatoryBadge("SANS FAUTE", palette.correct)
            if (summary.dailyTargetMet) ObservatoryBadge("DÉFI VALIDÉ", palette.nasaTeal)
        }

        Text(
            text = "${summary.score}",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 56.sp),
            color = palette.goldHighlight,
        )
        Text(
            text = "${localizedModeTitle(summary.mode)} · Précédent : ${summary.previousBest}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        BrassMeridianRule(color = palette.hairlineBrass)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            SummaryStat("PRÉCISION", "${summary.accuracy.toInt()}%")
            SummaryStat("ERREURS", "${summary.mistakes}", if (summary.mistakes == 0) palette.correct else palette.mistake)
            SummaryStat("DURÉE", "%.1fs".format(summary.durationMs / 1000f))
        }

        BrassMeridianRule()

        Text(
            text = "${summary.precisionTier.title} · ${summary.precisionTier.errorSummary}",
            style = MaterialTheme.typography.bodySmall,
            color = palette.nasaTeal,
            textAlign = TextAlign.Center,
        )

        if (summary.expectedDigit != null && summary.mistakePosition != null && summary.surroundingBlockIndex != null) {
            val blk = PiDigitsProvider.blockAt(summary.surroundingBlockIndex)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "À #${summary.mistakePosition} : saisi '${summary.wrongDigit}' · attendu '${summary.expectedDigit}'",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mistake,
                )
                Text(
                    text = "${blk.firstHalf}  ${blk.secondHalf}",
                    fontFamily = JetBrainsMono,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onExit,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, palette.hairline),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("summary_exit_button"),
            ) {
                Text("Accueil")
            }
            Button(
                onClick = onRestart,
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .weight(1.3f)
                    .height(48.dp)
                    .testTag("summary_retry_button"),
            ) {
                Text("Rejouer", fontWeight = FontWeight.SemiBold)
            }
        }

        if (summary.surroundingBlockIndex != null) {
            TextButton(
                onClick = { onPracticeBlock(summary.surroundingBlockIndex) },
                modifier = Modifier.testTag("summary_drill_block_button"),
            ) {
                Text(
                    text = "Travailler le bloc ${PiDigitsProvider.blockAt(summary.surroundingBlockIndex).rangeLabel}",
                    color = palette.nasaTeal,
                )
            }
        }
    }
}

@Composable
private fun SummaryStat(
    label: String,
    value: String,
    color: Color = MaterialTheme.colorScheme.onBackground,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = LocalObservatoryPalette.current.inkMuted)
    }
}
