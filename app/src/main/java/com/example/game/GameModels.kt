package com.example.game

import com.example.data.PiDigitsProvider
import com.example.data.PrecisionTier
import java.util.Calendar
import java.util.Locale

enum class GameCategoryGroup(val label: String) {
    CORE("Essentiels"),
    PRACTICE("Mémoire"),
    CHALLENGE("Labo & Défis"),
}

enum class PiVisualStyle(val label: String) {
    CHORD_CIRCLE("Cercle de cordes"),
    SPIRAL("Spirale radiale"),
    WAVE("Onde de radians"),
}

enum class GameMode(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val badge: String,
    val group: GameCategoryGroup,
    val supportsHint: Boolean = false,
    val hasLives: Boolean = false,
    val initialLives: Int = 0,
    val isQuizMode: Boolean = false,
    val isDailyRotationEligible: Boolean = true,
) {
    SUDDEN_DEATH(
        id = "sudden_death",
        title = "Sudden Death",
        shortTitle = "Flawless",
        subtitle = "Zero mistakes allowed. Pure uninterrupted precision.",
        badge = "0 LIVES",
        group = GameCategoryGroup.CORE,
        hasLives = true,
        initialLives = 1,
    ),
    THREE_LIVES(
        id = "three_lives",
        title = "Three Lives",
        shortTitle = "3 Lives",
        subtitle = "Three brass orbs. Push further and track your best.",
        badge = "3 ORBS",
        group = GameCategoryGroup.CORE,
        hasLives = true,
        initialLives = 3,
    ),
    TIME_ATTACK(
        id = "time_attack",
        title = "Time Attack",
        shortTitle = "60s Sprint",
        subtitle = "Race a 60-second chronometer for maximum decimals.",
        badge = "60 SEC",
        group = GameCategoryGroup.CORE,
    ),
    ENDLESS_ZEN(
        id = "endless_zen",
        title = "Endless Zen",
        shortTitle = "Zen",
        subtitle = "No fail state. Peek, practice, and absorb new blocks.",
        badge = "HINTS",
        group = GameCategoryGroup.PRACTICE,
        supportsHint = true,
    ),
    BLOCK_PRACTICE(
        id = "block_practice",
        title = "Block Practice",
        shortTitle = "10-Block",
        subtitle = "Master any 10-digit chunk to earn its star in Catalog.",
        badge = "10 DIGITS",
        group = GameCategoryGroup.PRACTICE,
        supportsHint = true,
    ),
    REVERSE_RECALL(
        id = "reverse_recall",
        title = "Reverse Recall",
        shortTitle = "Reverse",
        subtitle = "Start at a milestone and recite backwards to 3.",
        badge = "BACKWARD",
        group = GameCategoryGroup.PRACTICE,
    ),
    FIND_THE_XTH(
        id = "find_the_xth",
        title = "Find the Xth",
        shortTitle = "Find Xth",
        subtitle = "Answer spot-checks like: Which digit sits at #050?",
        badge = "QUIZ",
        group = GameCategoryGroup.CHALLENGE,
        isQuizMode = true,
        hasLives = true,
        initialLives = 3,
    ),
    MISSING_DIGIT(
        id = "missing_digit",
        title = "Missing Digit",
        shortTitle = "Gap Fill",
        subtitle = "One digit vanishes from a 10-digit group. Restore it.",
        badge = "DECODE",
        group = GameCategoryGroup.CHALLENGE,
        isQuizMode = true,
        hasLives = true,
        initialLives = 3,
    ),
    SEQUENCE_SNIPER(
        id = "sequence_sniper",
        title = "Next After",
        shortTitle = "Next After",
        subtitle = "Given a 4-digit fragment of π, call the next digit.",
        badge = "SNIPER",
        group = GameCategoryGroup.CHALLENGE,
        isQuizMode = true,
        hasLives = true,
        initialLives = 3,
    ),
    CHUNK_BLITZ(
        id = "chunk_blitz",
        title = "Chunk Blitz",
        shortTitle = "Blitz",
        subtitle = "Study a flashing 10-digit block for 4.5s, then recite it.",
        badge = "MEMORY",
        group = GameCategoryGroup.CHALLENGE,
        hasLives = true,
        initialLives = 3,
    ),
    BEAT_RECALL(
        id = "beat_recall",
        title = "Beat Recall",
        shortTitle = "Beat",
        subtitle = "Keep pace with a tightening per-digit pendulum clock.",
        badge = "PULSE",
        group = GameCategoryGroup.CHALLENGE,
        hasLives = true,
        initialLives = 1,
    ),
    BLINDFOLD(
        id = "blindfold",
        title = "Blindfold",
        shortTitle = "Blindfold",
        subtitle = "Entered digits dissolve into dots. Hold π in your mind.",
        badge = "BLIND",
        group = GameCategoryGroup.CHALLENGE,
        hasLives = true,
        initialLives = 1,
    );

    companion object {
        fun fromId(id: String): GameMode = entries.firstOrNull { it.id == id } ?: SUDDEN_DEATH
    }
}

data class DailyChallengeSpec(
    val dateKey: String,
    val mode: GameMode,
    val targetScore: Int,
    val blockIndex: Int? = null,
    val reverseStart: Int = 30,
    val title: String,
    val description: String,
)

object DailyChallengeScheduler {

    private fun dateKeyOf(cal: Calendar): String {
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    private fun epochDayOf(cal: Calendar): Long {
        val clone = cal.clone() as Calendar
        clone.set(Calendar.HOUR_OF_DAY, 12)
        clone.set(Calendar.MINUTE, 0)
        clone.set(Calendar.SECOND, 0)
        clone.set(Calendar.MILLISECOND, 0)
        return clone.timeInMillis / 86_400_000L
    }

    fun todayKey(): String = dateKeyOf(Calendar.getInstance())

    fun specForDate(calendar: Calendar = Calendar.getInstance()): DailyChallengeSpec {
        val seed = epochDayOf(calendar)
        val modes = GameMode.entries.filter { it.isDailyRotationEligible && it != GameMode.ENDLESS_ZEN }
        val mode = modes[(seed % modes.size).toInt().let { if (it < 0) it + modes.size else it }]
        val blockIdx = ((seed * 3) % 10).toInt().let { if (it < 0) it + 10 else it }
        val reverseTarget = listOf(20, 30, 40, 50)[((seed * 7) % 4).toInt().let { if (it < 0) it + 4 else it }]
        val target = when (mode) {
            GameMode.SUDDEN_DEATH -> 20 + ((seed % 3) * 10).toInt()
            GameMode.THREE_LIVES -> 30 + ((seed % 4) * 10).toInt()
            GameMode.TIME_ATTACK -> 35 + ((seed % 3) * 10).toInt()
            GameMode.BLOCK_PRACTICE -> 10
            GameMode.REVERSE_RECALL -> reverseTarget
            GameMode.FIND_THE_XTH -> 8
            GameMode.MISSING_DIGIT -> 10
            GameMode.SEQUENCE_SNIPER -> 8
            GameMode.CHUNK_BLITZ -> 20
            GameMode.BEAT_RECALL -> 20
            GameMode.BLINDFOLD -> 15
            GameMode.ENDLESS_ZEN -> 25
        }
        val title = "Daily • ${mode.title}"
        val desc = when (mode) {
            GameMode.BLOCK_PRACTICE -> "Master block ${PiDigitsProvider.blockAt(blockIdx).rangeLabel} without error."
            GameMode.REVERSE_RECALL -> "Recite $reverseTarget decimals backwards cleanly to 3."
            GameMode.FIND_THE_XTH, GameMode.MISSING_DIGIT, GameMode.SEQUENCE_SNIPER ->
                "Solve $target spot-checks to seal today's meridian."
            else -> "Reach $target digits in ${mode.title} to extend your streak."
        }
        return DailyChallengeSpec(
            dateKey = dateKeyOf(calendar),
            mode = mode,
            targetScore = target,
            blockIndex = if (mode == GameMode.BLOCK_PRACTICE) blockIdx else null,
            reverseStart = reverseTarget,
            title = title,
            description = desc,
        )
    }

    fun computeStreak(completedDateKeys: Set<String>): Int {
        if (completedDateKeys.isEmpty()) return 0
        var streak = 0
        val cursor = Calendar.getInstance()
        if (!completedDateKeys.contains(dateKeyOf(cursor))) {
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }
        while (completedDateKeys.contains(dateKeyOf(cursor))) {
            streak++
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }
}

data class QuizPrompt(
    val title: String,
    val subtitle: String,
    val targetIndex: Int, // 0-based index in PiDigitsProvider.DECIMALS
    val expectedDigit: Char,
    val contextLeft: String = "",
    val contextRight: String = "",
    val clueText: String = "",
    val showClue: Boolean = false,
)

data class RunSummary(
    val mode: GameMode,
    val score: Int,
    val previousBest: Int,
    val isNewBest: Boolean,
    val accuracy: Float,
    val mistakes: Int,
    val durationMs: Long,
    val isFlawless: Boolean,
    val precisionTier: PrecisionTier,
    val wrongDigit: Char? = null,
    val expectedDigit: Char? = null,
    val mistakePosition: Int? = null, // 1-based
    val surroundingBlockIndex: Int? = null,
    val isDailyChallenge: Boolean = false,
    val dailyTargetMet: Boolean = false,
)

data class GameSessionState(
    val mode: GameMode = GameMode.SUDDEN_DEATH,
    val isDailyChallenge: Boolean = false,
    val dailyTarget: Int? = null,
    val activeBlockIndex: Int = 0, // For BLOCK_PRACTICE & CHUNK_BLITZ
    val reverseStartCount: Int = 30, // For REVERSE_RECALL
    val enteredDigits: String = "",
    val cursorIndex: Int = 0, // 0-based next digit index in DECIMALS
    val score: Int = 0,
    val combo: Int = 0,
    val bestCombo: Int = 0,
    val mistakes: Int = 0,
    val livesRemaining: Int = 1,
    val maxLives: Int = 1,
    val remainingTimeMs: Long = 60_000L,
    val totalTimeMs: Long = 60_000L,
    val beatRemainingMs: Long = 3_000L,
    val beatMaxMs: Long = 3_000L,
    val blitzRevealing: Boolean = false,
    val blitzPreviewDigits: String = "",
    val blitzRevealRemainingMs: Long = 4_500L,
    val quizPrompt: QuizPrompt? = null,
    val quizFeedback: String? = null,
    val hintDigit: Char? = null,
    val peekVisible: Boolean = false,
    val errorFlashId: Int = 0,
    val successPulseId: Int = 0,
    val milestoneBanner: String? = null,
    val startedAtMs: Long = 0L,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
    val summary: RunSummary? = null,
    val lastMistakeDigit: Char? = null,
    val lastExpectedDigit: Char? = null,
    val lastMistakePos: Int? = null,
    val blindfoldMaskAfterIndex: Int = 0, // Used by Blindfold mode
    val visualStyle: PiVisualStyle = PiVisualStyle.CHORD_CIRCLE,
) {
    val activePrecisionCount: Int
        get() = when (mode) {
            GameMode.BLOCK_PRACTICE -> (activeBlockIndex * 10) + enteredDigits.length
            GameMode.REVERSE_RECALL -> score
            GameMode.FIND_THE_XTH, GameMode.MISSING_DIGIT, GameMode.SEQUENCE_SNIPER -> score
            else -> enteredDigits.length
        }

    val totalAttempts: Int get() = score + mistakes
    val accuracyPercent: Float
        get() = if (totalAttempts == 0) 100f else (score.toFloat() / totalAttempts) * 100f
}
