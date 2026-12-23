package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.BlockMastery
import com.example.data.DailyCompletion
import com.example.data.GameRecord
import com.example.data.PiDatabase
import com.example.data.PiDigitsProvider
import com.example.data.PiRepository
import com.example.data.PrecisionCatalog
import com.example.feedback.ObservatoryFeedback
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppTab(val label: String) {
    PLAY("Play"),
    CATALOG("Catalog"),
    PRECISION("Precision"),
    RECORDS("Records"),
}

data class RecordsSummary(
    val bestByMode: Map<GameMode, Int> = emptyMap(),
    val bestFlawlessSuddenDeath: Int = 0,
    val bestThreeLives: Int = 0,
    val highestOverallDigits: Int = 0,
    val totalRuns: Int = 0,
    val totalDigitsRecalled: Int = 0,
    val unlockedTierIds: Set<String> = setOf("raw_integer"),
    val dailyStreak: Int = 0,
    val completedDailyKeys: Set<String> = emptySet(),
    val isTodayDailyDone: Boolean = false,
)

class PiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PiRepository(PiDatabase.getInstance(application).piDao())
    val feedback = ObservatoryFeedback(application)

    private val _selectedTab = MutableStateFlow(AppTab.PLAY)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _inActiveGame = MutableStateFlow(false)
    val inActiveGame: StateFlow<Boolean> = _inActiveGame.asStateFlow()

    private val _showModesDirectory = MutableStateFlow(false)
    val showModesDirectory: StateFlow<Boolean> = _showModesDirectory.asStateFlow()

    private val _settingsSheetOpen = MutableStateFlow(false)
    val settingsSheetOpen: StateFlow<Boolean> = _settingsSheetOpen.asStateFlow()

    private val _gameState = MutableStateFlow(GameSessionState())
    val gameState: StateFlow<GameSessionState> = _gameState.asStateFlow()

    private val _selectedPrecisionDigits = MutableStateFlow(15) // Opens on famous NASA Voyager 1
    val selectedPrecisionDigits: StateFlow<Int> = _selectedPrecisionDigits.asStateFlow()

    val todayDaily: DailyChallengeSpec = DailyChallengeScheduler.specForDate()

    val preferences: StateFlow<AppPreferences> = repository.preferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppPreferences())

    val recentRecords: StateFlow<List<GameRecord>> = repository.recentRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val blockMasteryMap: StateFlow<Map<Int, BlockMastery>> = repository.allBlockMastery
        .combine(MutableStateFlow(Unit)) { list, _ -> list.associateBy { it.blockIndex } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val recordsSummary: StateFlow<RecordsSummary> = combine(
        repository.allRecords,
        repository.dailyCompletions,
    ) { records, dailies ->
        computeSummary(records, dailies)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RecordsSummary())

    private var timerJob: Job? = null
    private var bannerJob: Job? = null
    private var blitzJob: Job? = null
    private var blindfoldJob: Job? = null
    private var lastAnnouncedTierId: String = "raw_integer"
    private val random = Random(System.currentTimeMillis())

    init {
        viewModelScope.launch {
            preferences.collect { prefs ->
                feedback.updateSettings(
                    soundEnabled = prefs.soundEnabled,
                    soundVolume = prefs.soundVolume,
                    hapticsEnabled = prefs.hapticsEnabled,
                    hapticIntensity = prefs.hapticIntensity,
                )
            }
        }
    }

    private fun computeSummary(
        records: List<GameRecord>,
        dailies: List<DailyCompletion>,
    ): RecordsSummary {
        val bestByMode = mutableMapOf<GameMode, Int>()
        var highest = 0
        var totalDigits = 0
        var bestFlawless = 0
        var bestThreeLives = 0
        for (rec in records) {
            val mode = GameMode.fromId(rec.modeId)
            val prev = bestByMode[mode] ?: 0
            if (rec.score > prev) bestByMode[mode] = rec.score
            if (rec.score > highest) highest = rec.score
            totalDigits += rec.score
            if (mode == GameMode.SUDDEN_DEATH && rec.isFlawless && rec.score > bestFlawless) {
                bestFlawless = rec.score
            }
            if (mode == GameMode.THREE_LIVES && rec.score > bestThreeLives) {
                bestThreeLives = rec.score
            }
        }
        val unlockedTiers = PrecisionCatalog.tiers
            .filter { highest >= it.requiredDigits }
            .map { it.id }
            .toSet()
            .ifEmpty { setOf("raw_integer") }
        val dailyKeys = dailies.map { it.dateKey }.toSet()
        return RecordsSummary(
            bestByMode = bestByMode,
            bestFlawlessSuddenDeath = bestFlawless,
            bestThreeLives = bestThreeLives,
            highestOverallDigits = highest,
            totalRuns = records.size,
            totalDigitsRecalled = totalDigits,
            unlockedTierIds = unlockedTiers,
            dailyStreak = DailyChallengeScheduler.computeStreak(dailyKeys),
            completedDailyKeys = dailyKeys,
            isTodayDailyDone = dailyKeys.contains(todayDaily.dateKey),
        )
    }

    fun openModesDirectory() {
        feedback.onKeyTap()
        _showModesDirectory.value = true
    }

    fun closeModesDirectory() {
        _showModesDirectory.value = false
    }

    fun selectTab(tab: AppTab) {
        feedback.onKeyTap()
        _showModesDirectory.value = false
        _selectedTab.value = tab
    }

    fun openSettingsSheet() {
        feedback.onKeyTap()
        _settingsSheetOpen.value = true
    }

    fun closeSettingsSheet() {
        _settingsSheetOpen.value = false
    }

    fun setPrecisionDigits(digits: Int) {
        _selectedPrecisionDigits.value = digits.coerceIn(0, 100)
    }

    fun updateThemeMode(themeMode: String) {
        viewModelScope.launch {
            repository.updatePreferences(preferences.value.copy(themeMode = themeMode))
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            val next = !preferences.value.soundEnabled
            repository.updatePreferences(preferences.value.copy(soundEnabled = next))
            if (next) feedback.previewSound()
        }
    }

    fun setSoundVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        feedback.soundVolume = clamped
        viewModelScope.launch {
            repository.updatePreferences(preferences.value.copy(soundVolume = clamped))
        }
    }

    fun toggleHaptics() {
        viewModelScope.launch {
            val next = !preferences.value.hapticsEnabled
            repository.updatePreferences(preferences.value.copy(hapticsEnabled = next))
            if (next) {
                feedback.hapticsEnabled = true
                feedback.previewHaptic()
            }
        }
    }

    fun setHapticIntensity(intensity: String) {
        viewModelScope.launch {
            feedback.hapticIntensity = intensity
            repository.updatePreferences(preferences.value.copy(hapticIntensity = intensity))
            if (preferences.value.hapticsEnabled) feedback.previewHaptic()
        }
    }

    fun toggleIndexGuides() {
        viewModelScope.launch {
            repository.updatePreferences(
                preferences.value.copy(showIndexGuides = !preferences.value.showIndexGuides)
            )
        }
    }

    fun launchDailyChallenge() {
        startGame(
            mode = todayDaily.mode,
            blockIndex = todayDaily.blockIndex ?: 0,
            reverseStart = todayDaily.reverseStart,
            isDaily = true,
            dailyTarget = todayDaily.targetScore,
        )
    }

    fun startGame(
        mode: GameMode,
        blockIndex: Int = 0,
        reverseStart: Int = 30,
        isDaily: Boolean = false,
        dailyTarget: Int? = null,
    ) {
        cancelTimers()
        val safeBlock = blockIndex.coerceIn(0, PiDigitsProvider.TOTAL_BLOCKS - 1)
        val safeReverse = reverseStart.coerceIn(10, PiDigitsProvider.TOTAL_DIGITS)
        val startCursor = when (mode) {
            GameMode.BLOCK_PRACTICE -> safeBlock * PiDigitsProvider.BLOCK_SIZE
            GameMode.REVERSE_RECALL -> safeReverse - 1
            else -> 0
        }
        val initialQuiz = when (mode) {
            GameMode.FIND_THE_XTH -> generateFindXthPrompt(0)
            GameMode.MISSING_DIGIT -> generateMissingDigitPrompt(0)
            GameMode.SEQUENCE_SNIPER -> generateNextAfterPrompt(0)
            else -> null
        }
        val initialLives = if (mode.hasLives) mode.initialLives else 999
        val chosenStyle = PiVisualStyle.entries[random.nextInt(PiVisualStyle.entries.size)]
        lastAnnouncedTierId = PrecisionCatalog.tierForDigits(0).id

        _gameState.value = GameSessionState(
            mode = mode,
            isDailyChallenge = isDaily,
            dailyTarget = dailyTarget,
            activeBlockIndex = safeBlock,
            reverseStartCount = safeReverse,
            cursorIndex = initialQuiz?.targetIndex ?: startCursor,
            livesRemaining = initialLives,
            maxLives = initialLives,
            remainingTimeMs = 60_000L,
            totalTimeMs = 60_000L,
            beatRemainingMs = 3_000L,
            beatMaxMs = 3_000L,
            quizPrompt = initialQuiz,
            startedAtMs = System.currentTimeMillis(),
            isRunning = true,
            isFinished = false,
            visualStyle = chosenStyle,
        )
        _showModesDirectory.value = false
        _inActiveGame.value = true

        when (mode) {
            GameMode.TIME_ATTACK -> startTimeAttackClock()
            GameMode.BEAT_RECALL -> startBeatClock(3_000L)
            GameMode.CHUNK_BLITZ -> beginChunkBlitzPreview(safeBlock)
            else -> Unit
        }
    }

    fun exitGame() {
        cancelTimers()
        _inActiveGame.value = false
    }

    fun restartCurrentGame() {
        val current = _gameState.value
        startGame(
            mode = current.mode,
            blockIndex = current.activeBlockIndex,
            reverseStart = current.reverseStartCount,
            isDaily = current.isDailyChallenge,
            dailyTarget = current.dailyTarget,
        )
    }

    fun toggleHint() {
        val state = _gameState.value
        if (state.isFinished) return
        if (state.mode.supportsHint) {
            val expected = PiDigitsProvider.digitAt(state.cursorIndex)
            feedback.onKeyTap()
            _gameState.update {
                it.copy(hintDigit = if (it.hintDigit == expected) null else expected)
            }
        } else if (state.mode.isQuizMode && state.quizPrompt != null) {
            feedback.onKeyTap()
            _gameState.update {
                it.copy(quizPrompt = it.quizPrompt?.copy(showClue = !(it.quizPrompt.showClue)))
            }
        }
    }

    fun togglePeekBlock() {
        val state = _gameState.value
        if (!state.mode.supportsHint) return
        feedback.onKeyTap()
        _gameState.update { it.copy(peekVisible = !it.peekVisible) }
    }

    fun onDigitPressed(digitChar: Char) {
        val state = _gameState.value
        if (!state.isRunning || state.isFinished) return
        if (state.mode == GameMode.CHUNK_BLITZ && state.blitzRevealing) return

        val expected = if (state.mode.isQuizMode) {
            state.quizPrompt?.expectedDigit ?: return
        } else {
            PiDigitsProvider.digitAt(state.cursorIndex)
        }

        if (digitChar == expected) {
            handleCorrectDigit(state, digitChar)
        } else {
            handleWrongDigit(state, digitChar, expected)
        }
    }

    private fun handleCorrectDigit(state: GameSessionState, digit: Char) {
        val newScore = state.score + 1
        val newCombo = state.combo + 1
        val newBestCombo = maxOf(state.bestCombo, newCombo)
        val newEntered = state.enteredDigits + digit

        // Check precision upgrade for audio + banner
        val newPrecisionCount = when (state.mode) {
            GameMode.BLOCK_PRACTICE -> (state.activeBlockIndex * 10) + newEntered.length
            else -> newScore
        }
        val newTier = PrecisionCatalog.tierForDigits(newPrecisionCount)
        if (newTier.id != lastAnnouncedTierId && newTier.requiredDigits > 0) {
            lastAnnouncedTierId = newTier.id
            feedback.onPrecisionUpgrade()
            showBanner("${newTier.shortTitle} unlocked • ${newTier.errorSummary}")
        } else if (newScore % 10 == 0 && !state.mode.isQuizMode) {
            feedback.onDecadeMilestone()
            showBanner("Decade #${newScore / 10} complete")
        } else {
            feedback.onCorrectDigit(newCombo)
        }

        when (state.mode) {
            GameMode.BLOCK_PRACTICE -> {
                if (newEntered.length >= PiDigitsProvider.BLOCK_SIZE) {
                    _gameState.update {
                        it.copy(
                            enteredDigits = newEntered,
                            score = newScore,
                            combo = newCombo,
                            bestCombo = newBestCombo,
                            hintDigit = null,
                            successPulseId = it.successPulseId + 1,
                        )
                    }
                    viewModelScope.launch {
                        repository.updateBlockMastery(
                            blockIndex = state.activeBlockIndex,
                            streakAchieved = newBestCombo,
                            isCleanClear = state.mistakes == 0,
                        )
                    }
                    finishGame(overrideMistakePos = null)
                } else {
                    _gameState.update {
                        it.copy(
                            enteredDigits = newEntered,
                            cursorIndex = state.cursorIndex + 1,
                            score = newScore,
                            combo = newCombo,
                            bestCombo = newBestCombo,
                            hintDigit = null,
                            successPulseId = it.successPulseId + 1,
                        )
                    }
                }
            }

            GameMode.CHUNK_BLITZ -> {
                val blockPos = newEntered.length % PiDigitsProvider.BLOCK_SIZE
                val completedChunk = blockPos == 0
                if (completedChunk) {
                    val nextBlock = (state.activeBlockIndex + 1).coerceAtMost(PiDigitsProvider.TOTAL_BLOCKS - 1)
                    _gameState.update {
                        it.copy(
                            enteredDigits = newEntered,
                            activeBlockIndex = nextBlock,
                            cursorIndex = nextBlock * PiDigitsProvider.BLOCK_SIZE,
                            score = newScore,
                            combo = newCombo,
                            bestCombo = newBestCombo,
                            hintDigit = null,
                            successPulseId = it.successPulseId + 1,
                        )
                    }
                    showBanner("Block cleared! Memorize #${nextBlock * 10 + 1}–${nextBlock * 10 + 10}")
                    beginChunkBlitzPreview(nextBlock)
                } else {
                    _gameState.update {
                        it.copy(
                            enteredDigits = newEntered,
                            cursorIndex = state.cursorIndex + 1,
                            score = newScore,
                            combo = newCombo,
                            bestCombo = newBestCombo,
                            hintDigit = null,
                            successPulseId = it.successPulseId + 1,
                        )
                    }
                }
            }

            GameMode.REVERSE_RECALL -> {
                if (state.cursorIndex == 0) {
                    _gameState.update {
                        it.copy(
                            enteredDigits = newEntered,
                            score = newScore,
                            combo = newCombo,
                            bestCombo = newBestCombo,
                            successPulseId = it.successPulseId + 1,
                        )
                    }
                    finishGame(overrideMistakePos = null)
                } else {
                    _gameState.update {
                        it.copy(
                            enteredDigits = newEntered,
                            cursorIndex = state.cursorIndex - 1,
                            score = newScore,
                            combo = newCombo,
                            bestCombo = newBestCombo,
                            successPulseId = it.successPulseId + 1,
                        )
                    }
                }
            }

            GameMode.FIND_THE_XTH, GameMode.MISSING_DIGIT, GameMode.SEQUENCE_SNIPER -> {
                val nextPrompt = when (state.mode) {
                    GameMode.FIND_THE_XTH -> generateFindXthPrompt(newScore)
                    GameMode.MISSING_DIGIT -> generateMissingDigitPrompt(newScore)
                    else -> generateNextAfterPrompt(newScore)
                }
                _gameState.update {
                    it.copy(
                        score = newScore,
                        combo = newCombo,
                        bestCombo = newBestCombo,
                        cursorIndex = nextPrompt.targetIndex,
                        quizPrompt = nextPrompt,
                        quizFeedback = "Correct! ${digit} at #${(state.cursorIndex + 1).toString().padStart(3, '0')}",
                        successPulseId = it.successPulseId + 1,
                    )
                }
            }

            GameMode.BEAT_RECALL -> {
                val nextBeatMs = (3_000L - (newScore / 10) * 240L).coerceAtLeast(1_350L)
                _gameState.update {
                    it.copy(
                        enteredDigits = newEntered,
                        cursorIndex = (state.cursorIndex + 1).coerceAtMost(PiDigitsProvider.TOTAL_DIGITS - 1),
                        score = newScore,
                        combo = newCombo,
                        bestCombo = newBestCombo,
                        beatMaxMs = nextBeatMs,
                        beatRemainingMs = nextBeatMs,
                        successPulseId = it.successPulseId + 1,
                    )
                }
                if (newScore >= PiDigitsProvider.TOTAL_DIGITS) finishGame(null)
                else startBeatClock(nextBeatMs)
            }

            GameMode.BLINDFOLD -> {
                _gameState.update {
                    it.copy(
                        enteredDigits = newEntered,
                        cursorIndex = (state.cursorIndex + 1).coerceAtMost(PiDigitsProvider.TOTAL_DIGITS - 1),
                        score = newScore,
                        combo = newCombo,
                        bestCombo = newBestCombo,
                        successPulseId = it.successPulseId + 1,
                    )
                }
                scheduleBlindfoldHide(newEntered.length)
                if (newScore >= PiDigitsProvider.TOTAL_DIGITS) finishGame(null)
            }

            else -> {
                val hitEnd = state.cursorIndex + 1 >= PiDigitsProvider.TOTAL_DIGITS
                _gameState.update {
                    it.copy(
                        enteredDigits = newEntered,
                        cursorIndex = (state.cursorIndex + 1).coerceAtMost(PiDigitsProvider.TOTAL_DIGITS - 1),
                        score = newScore,
                        combo = newCombo,
                        bestCombo = newBestCombo,
                        hintDigit = null,
                        successPulseId = it.successPulseId + 1,
                    )
                }
                if (hitEnd) finishGame(null)
            }
        }
    }

    private fun handleWrongDigit(state: GameSessionState, wrong: Char, expected: Char) {
        feedback.onMistake()
        val newMistakes = state.mistakes + 1
        val mistakePos1Based = state.cursorIndex + 1

        if (state.mode == GameMode.ENDLESS_ZEN) {
            _gameState.update {
                it.copy(
                    mistakes = newMistakes,
                    combo = 0,
                    errorFlashId = it.errorFlashId + 1,
                    lastMistakeDigit = wrong,
                    lastExpectedDigit = expected,
                    lastMistakePos = mistakePos1Based,
                )
            }
            showBanner("Try $expected at #${mistakePos1Based.toString().padStart(3, '0')}")
            return
        }

        if (state.mode == GameMode.BLOCK_PRACTICE) {
            _gameState.update {
                it.copy(
                    mistakes = newMistakes,
                    combo = 0,
                    errorFlashId = it.errorFlashId + 1,
                    lastMistakeDigit = wrong,
                    lastExpectedDigit = expected,
                    lastMistakePos = mistakePos1Based,
                )
            }
            showBanner("Expected $expected • clean run needed to master")
            return
        }

        if (state.mode == GameMode.TIME_ATTACK) {
            val penaltyTime = (state.remainingTimeMs - 2_000L).coerceAtLeast(0L)
            _gameState.update {
                it.copy(
                    mistakes = newMistakes,
                    combo = 0,
                    remainingTimeMs = penaltyTime,
                    errorFlashId = it.errorFlashId + 1,
                    lastMistakeDigit = wrong,
                    lastExpectedDigit = expected,
                    lastMistakePos = mistakePos1Based,
                )
            }
            showBanner("-2s penalty • expected $expected")
            if (penaltyTime <= 0L) finishGame(mistakePos1Based, wrong, expected)
            return
        }

        // Modes with lives (Sudden Death = 1, Three Lives = 3, Beat = 1, Blindfold = 1, Quizzes = 3, Blitz = 3)
        val remainingLives = (state.livesRemaining - 1).coerceAtLeast(0)
        if (remainingLives <= 0) {
            _gameState.update {
                it.copy(
                    mistakes = newMistakes,
                    combo = 0,
                    livesRemaining = 0,
                    errorFlashId = it.errorFlashId + 1,
                    lastMistakeDigit = wrong,
                    lastExpectedDigit = expected,
                    lastMistakePos = mistakePos1Based,
                )
            }
            finishGame(mistakePos1Based, wrong, expected)
        } else {
            val nextPrompt = if (state.mode.isQuizMode) {
                when (state.mode) {
                    GameMode.FIND_THE_XTH -> generateFindXthPrompt(state.score)
                    GameMode.MISSING_DIGIT -> generateMissingDigitPrompt(state.score)
                    else -> generateNextAfterPrompt(state.score)
                }
            } else null

            _gameState.update {
                it.copy(
                    mistakes = newMistakes,
                    combo = 0,
                    livesRemaining = remainingLives,
                    quizPrompt = nextPrompt ?: it.quizPrompt,
                    cursorIndex = nextPrompt?.targetIndex ?: it.cursorIndex,
                    quizFeedback = if (state.mode.isQuizMode) "Was $expected at #$mistakePos1Based" else null,
                    errorFlashId = it.errorFlashId + 1,
                    lastMistakeDigit = wrong,
                    lastExpectedDigit = expected,
                    lastMistakePos = mistakePos1Based,
                )
            }
            showBanner("$remainingLives ${if (remainingLives == 1) "orb" else "orbs"} left • expected $expected")
        }
    }

    fun finishEarly() {
        val state = _gameState.value
        if (state.isRunning && !state.isFinished && state.score > 0) {
            finishGame(null)
        } else {
            exitGame()
        }
    }

    private fun finishGame(
        overrideMistakePos: Int?,
        wrongDigit: Char? = null,
        expectedDigit: Char? = null,
    ) {
        cancelTimers()
        val state = _gameState.value
        val durationMs = (System.currentTimeMillis() - state.startedAtMs).coerceAtLeast(1L)
        val isFlawless = state.mistakes == 0 && state.score > 0
        val prevBest = recordsSummary.value.bestByMode[state.mode] ?: 0
        val isNewBest = state.score > prevBest && state.score > 0
        val precisionTier = PrecisionCatalog.tierForDigits(state.activePrecisionCount)
        val dailyMet = state.isDailyChallenge && state.dailyTarget != null && state.score >= state.dailyTarget

        val mistakeBlock = overrideMistakePos?.let { ((it - 1) / 10).coerceIn(0, 99) }

        val summary = RunSummary(
            mode = state.mode,
            score = state.score,
            previousBest = prevBest,
            isNewBest = isNewBest,
            accuracy = state.accuracyPercent,
            mistakes = state.mistakes,
            durationMs = durationMs,
            isFlawless = isFlawless,
            precisionTier = precisionTier,
            wrongDigit = wrongDigit ?: state.lastMistakeDigit,
            expectedDigit = expectedDigit ?: state.lastExpectedDigit,
            mistakePosition = overrideMistakePos,
            surroundingBlockIndex = mistakeBlock ?: state.activeBlockIndex,
            isDailyChallenge = state.isDailyChallenge,
            dailyTargetMet = dailyMet,
        )

        if (isNewBest || dailyMet) {
            feedback.onNewRecord()
        }

        _gameState.update {
            it.copy(
                isRunning = false,
                isFinished = true,
                summary = summary,
            )
        }

        if (state.score > 0) {
            viewModelScope.launch {
                repository.recordRun(
                    GameRecord(
                        modeId = state.mode.id,
                        score = state.score,
                        accuracy = state.accuracyPercent,
                        mistakesCount = state.mistakes,
                        durationMs = durationMs,
                        isFlawless = isFlawless,
                        blockIndex = if (state.mode == GameMode.BLOCK_PRACTICE) state.activeBlockIndex else null,
                        precisionTierId = precisionTier.id,
                        isDailyChallenge = state.isDailyChallenge,
                    )
                )
                if (dailyMet) {
                    repository.saveDailyCompletion(
                        dateKey = todayDaily.dateKey,
                        modeId = state.mode.id,
                        targetScore = state.dailyTarget ?: state.score,
                        achievedScore = state.score,
                    )
                }
            }
        }
    }

    private fun startTimeAttackClock() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(50L)
                val s = _gameState.value
                if (!s.isRunning || s.isFinished) break
                val next = (s.remainingTimeMs - 50L).coerceAtLeast(0L)
                _gameState.update { it.copy(remainingTimeMs = next) }
                if (next <= 0L) {
                    finishGame(null)
                    break
                }
            }
        }
    }

    private fun startBeatClock(maxMs: Long) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var remaining = maxMs
            while (remaining > 0L) {
                delay(40L)
                val s = _gameState.value
                if (!s.isRunning || s.isFinished) return@launch
                remaining = (remaining - 40L).coerceAtLeast(0L)
                _gameState.update { it.copy(beatRemainingMs = remaining) }
            }
            val s = _gameState.value
            if (s.isRunning && !s.isFinished) {
                val expected = PiDigitsProvider.digitAt(s.cursorIndex)
                handleWrongDigit(s, '⏱', expected)
            }
        }
    }

    private fun beginChunkBlitzPreview(blockIndex: Int) {
        blitzJob?.cancel()
        val block = PiDigitsProvider.blockAt(blockIndex)
        _gameState.update {
            it.copy(
                blitzRevealing = true,
                blitzPreviewDigits = block.digits,
                blitzRevealRemainingMs = 4_500L,
            )
        }
        blitzJob = viewModelScope.launch {
            var left = 4_500L
            while (left > 0L) {
                delay(50L)
                if (!_gameState.value.isRunning || _gameState.value.isFinished) return@launch
                left = (left - 50L).coerceAtLeast(0L)
                _gameState.update { it.copy(blitzRevealRemainingMs = left) }
            }
            _gameState.update { it.copy(blitzRevealing = false) }
        }
    }

    private fun scheduleBlindfoldHide(targetLength: Int) {
        blindfoldJob?.cancel()
        blindfoldJob = viewModelScope.launch {
            delay(850L)
            _gameState.update {
                it.copy(blindfoldMaskAfterIndex = maxOf(it.blindfoldMaskAfterIndex, targetLength))
            }
        }
    }

    private fun showBanner(message: String) {
        bannerJob?.cancel()
        _gameState.update { it.copy(milestoneBanner = message) }
        bannerJob = viewModelScope.launch {
            delay(2_200L)
            _gameState.update { it.copy(milestoneBanner = null) }
        }
    }

    private fun cancelTimers() {
        timerJob?.cancel()
        blitzJob?.cancel()
        blindfoldJob?.cancel()
    }

    private fun generateFindXthPrompt(currentScore: Int): QuizPrompt {
        val maxPool = (25 + currentScore * 8).coerceAtMost(200)
        val idx = random.nextInt(0, maxPool)
        val pos = idx + 1
        val block = PiDigitsProvider.blockForPosition(pos)
        val inBlockOffset = (idx % 10) + 1
        val clueDigitLeft = if (idx > 0) PiDigitsProvider.digitAt(idx - 1).toString() else "3."
        return QuizPrompt(
            title = "#${pos.toString().padStart(3, '0')}",
            subtitle = "Which decimal sits at position $pos after the dot?",
            targetIndex = idx,
            expectedDigit = PiDigitsProvider.digitAt(idx),
            clueText = "Digit $inBlockOffset of ${block.rangeLabel} • follows '$clueDigitLeft'",
        )
    }

    private fun generateMissingDigitPrompt(currentScore: Int): QuizPrompt {
        val maxBlock = (3 + currentScore / 2).coerceAtMost(25)
        val blockIdx = random.nextInt(0, maxBlock)
        val block = PiDigitsProvider.blockAt(blockIdx)
        val gap = random.nextInt(0, 10)
        val globalIdx = blockIdx * 10 + gap
        return QuizPrompt(
            title = block.rangeLabel,
            subtitle = "Restore the missing digit in this 10-digit group",
            targetIndex = globalIdx,
            expectedDigit = block.digits[gap],
            contextLeft = block.digits.substring(0, gap),
            contextRight = block.digits.substring(gap + 1),
            clueText = "Position #${globalIdx + 1} (${gap + 1}th in this decade)",
        )
    }

    private fun generateNextAfterPrompt(currentScore: Int): QuizPrompt {
        val maxIdx = (30 + currentScore * 10).coerceAtMost(250)
        val targetIdx = random.nextInt(4, maxIdx)
        val snippet = PiDigitsProvider.DECIMALS.substring(targetIdx - 4, targetIdx)
        return QuizPrompt(
            title = snippet,
            subtitle = "What single digit immediately follows this sequence?",
            targetIndex = targetIdx,
            expectedDigit = PiDigitsProvider.digitAt(targetIdx),
            contextLeft = snippet,
            clueText = "Appears ending at #${targetIdx.toString().padStart(3, '0')}",
        )
    }

    fun clearAllRecords() {
        viewModelScope.launch { repository.clearRecords() }
    }

    override fun onCleared() {
        cancelTimers()
        super.onCleared()
    }
}
