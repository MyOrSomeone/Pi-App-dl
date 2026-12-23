package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.AppTab
import com.example.game.GameMode
import com.example.game.PiViewModel
import com.example.ui.components.ObservatorySettingsSheet
import com.example.ui.screens.ActiveGameScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.ModesDirectoryScreen
import com.example.ui.screens.PlayHubScreen
import com.example.ui.screens.PrecisionLabScreen
import com.example.ui.screens.RecordsScreen
import com.example.ui.theme.LocalObservatoryPalette
import com.example.ui.theme.PiMeridianTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: PiViewModel = viewModel()
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            val isDark = when (prefs.themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }

            LaunchedEffect(isDark) {
                val style = if (isDark) {
                    SystemBarStyle.dark(Color.Transparent.toArgb())
                } else {
                    SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            PiMeridianTheme(themeMode = prefs.themeMode) {
                PiMeridianApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun PiMeridianApp(viewModel: PiViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val inActiveGame by viewModel.inActiveGame.collectAsStateWithLifecycle()
    val showModesDirectory by viewModel.showModesDirectory.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val recordsSummary by viewModel.recordsSummary.collectAsStateWithLifecycle()
    val recentRecords by viewModel.recentRecords.collectAsStateWithLifecycle()
    val blockMastery by viewModel.blockMasteryMap.collectAsStateWithLifecycle()
    val selectedPrecisionDigits by viewModel.selectedPrecisionDigits.collectAsStateWithLifecycle()
    val settingsOpen by viewModel.settingsSheetOpen.collectAsStateWithLifecycle()
    val palette = LocalObservatoryPalette.current

    if (inActiveGame) {
        ActiveGameScreen(
            state = gameState,
            preferences = prefs,
            onDigitPressed = viewModel::onDigitPressed,
            onToggleHint = viewModel::toggleHint,
            onTogglePeek = viewModel::togglePeekBlock,
            onToggleSoundQuick = viewModel::toggleSound,
            onOpenSettings = viewModel::openSettingsSheet,
            onFinishEarly = viewModel::finishEarly,
            onRestart = viewModel::restartCurrentGame,
            onPracticeBlock = { blk -> viewModel.startGame(GameMode.BLOCK_PRACTICE, blockIndex = blk) },
            onExit = viewModel::exitGame,
        )
    } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail && !showModesDirectory) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.background,
                            tonalElevation = 0.dp,
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = selectedTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) filledTabIcon(tab) else outlinedTabIcon(tab),
                                            contentDescription = tabLabel(tab),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tabLabel(tab),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = palette.goldHighlight,
                                        selectedTextColor = palette.goldHighlight,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = palette.inkMuted,
                                        unselectedTextColor = palette.inkMuted,
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail && !showModesDirectory) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.background,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = selectedTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) filledTabIcon(tab) else outlinedTabIcon(tab),
                                            contentDescription = tabLabel(tab),
                                        )
                                    },
                                    label = { Text(tabLabel(tab), style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = palette.goldHighlight,
                                        selectedTextColor = palette.goldHighlight,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = palette.inkMuted,
                                        unselectedTextColor = palette.inkMuted,
                                    ),
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        if (showModesDirectory) {
                            ModesDirectoryScreen(
                                records = recordsSummary,
                                onLaunchMode = { mode, blockIdx, revStart ->
                                    viewModel.startGame(
                                        mode = mode,
                                        blockIndex = blockIdx,
                                        reverseStart = revStart,
                                    )
                                },
                                onBack = viewModel::closeModesDirectory,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 720.dp),
                            )
                        } else {
                            Crossfade(
                                targetState = selectedTab,
                                label = "main_tab_fade",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 720.dp),
                            ) { tab ->
                                when (tab) {
                                    AppTab.PLAY -> PlayHubScreen(
                                        dailySpec = viewModel.todayDaily,
                                        records = recordsSummary,
                                        onLaunchMode = { mode, blockIdx, revStart ->
                                            viewModel.startGame(
                                                mode = mode,
                                                blockIndex = blockIdx,
                                                reverseStart = revStart,
                                            )
                                        },
                                        onLaunchDaily = viewModel::launchDailyChallenge,
                                        onOpenModesDirectory = viewModel::openModesDirectory,
                                        onOpenSettings = viewModel::openSettingsSheet,
                                        onOpenPrecisionLab = { viewModel.selectTab(AppTab.PRECISION) },
                                    )

                                    AppTab.CATALOG -> CatalogScreen(
                                        blockMastery = blockMastery,
                                        highestBest = recordsSummary.highestOverallDigits,
                                        onPracticeBlock = { blk ->
                                            viewModel.startGame(GameMode.BLOCK_PRACTICE, blockIndex = blk)
                                        },
                                    )

                                    AppTab.PRECISION -> PrecisionLabScreen(
                                        selectedDigits = selectedPrecisionDigits,
                                        highestBest = recordsSummary.highestOverallDigits,
                                        onSelectDigits = viewModel::setPrecisionDigits,
                                        onLaunchTargetRun = {
                                            viewModel.startGame(GameMode.SUDDEN_DEATH)
                                        },
                                    )

                                    AppTab.RECORDS -> RecordsScreen(
                                        recordsSummary = recordsSummary,
                                        recentRecords = recentRecords,
                                        onLaunchMode = { mode -> viewModel.startGame(mode) },
                                        onOpenSettings = viewModel::openSettingsSheet,
                                        onClearRecords = viewModel::clearAllRecords,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (settingsOpen) {
        ObservatorySettingsSheet(
            preferences = prefs,
            onDismiss = viewModel::closeSettingsSheet,
            onToggleSound = viewModel::toggleSound,
            onSoundVolumeChange = viewModel::setSoundVolume,
            onToggleHaptics = viewModel::toggleHaptics,
            onHapticIntensityChange = viewModel::setHapticIntensity,
            onThemeModeChange = viewModel::updateThemeMode,
            onToggleIndexGuides = viewModel::toggleIndexGuides,
            onPreviewSound = { viewModel.feedback.previewSound() },
            inGameContext = inActiveGame,
        )
    }
}

private fun tabLabel(tab: AppTab) = when (tab) {
    AppTab.PLAY -> "Accueil"
    AppTab.CATALOG -> "Catalogue"
    AppTab.PRECISION -> "Précision"
    AppTab.RECORDS -> "Records"
}

private fun filledTabIcon(tab: AppTab) = when (tab) {
    AppTab.PLAY -> Icons.Rounded.PlayArrow
    AppTab.CATALOG -> Icons.Rounded.GridView
    AppTab.PRECISION -> Icons.Rounded.RocketLaunch
    AppTab.RECORDS -> Icons.Rounded.EmojiEvents
}

private fun outlinedTabIcon(tab: AppTab) = when (tab) {
    AppTab.PLAY -> Icons.Outlined.PlayArrow
    AppTab.CATALOG -> Icons.Outlined.GridView
    AppTab.PRECISION -> Icons.Outlined.RocketLaunch
    AppTab.RECORDS -> Icons.Outlined.EmojiEvents
}
