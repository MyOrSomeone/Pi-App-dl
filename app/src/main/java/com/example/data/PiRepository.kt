package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PiRepository(private val dao: PiDao) {

    val allRecords: Flow<List<GameRecord>> = dao.getAllRecords()
    val recentRecords: Flow<List<GameRecord>> = dao.getRecentRecords(30)
    val allBlockMastery: Flow<List<BlockMastery>> = dao.getAllBlockMastery()
    val dailyCompletions: Flow<List<DailyCompletion>> = dao.getAllDailyCompletions()

    val preferences: Flow<AppPreferences> = dao.observePreferences().map { it ?: AppPreferences() }

    suspend fun recordRun(record: GameRecord) {
        dao.insertRecord(record)
    }

    suspend fun updateBlockMastery(
        blockIndex: Int,
        streakAchieved: Int,
        isCleanClear: Boolean,
    ) {
        val current = dao.getBlockMasteryOnce(blockIndex) ?: BlockMastery(blockIndex = blockIndex)
        val newCleanClears = if (isCleanClear) current.cleanClears + 1 else current.cleanClears
        val updated = current.copy(
            attempts = current.attempts + 1,
            cleanClears = newCleanClears,
            bestStreak = maxOf(current.bestStreak, streakAchieved),
            isMastered = current.isMastered || isCleanClear,
            lastPracticedAt = System.currentTimeMillis(),
        )
        dao.upsertBlockMastery(updated)
    }

    suspend fun saveDailyCompletion(
        dateKey: String,
        modeId: String,
        targetScore: Int,
        achievedScore: Int,
    ) {
        dao.upsertDailyCompletion(
            DailyCompletion(
                dateKey = dateKey,
                modeId = modeId,
                targetScore = targetScore,
                achievedScore = achievedScore,
            )
        )
    }

    suspend fun updatePreferences(preferences: AppPreferences) {
        dao.savePreferences(preferences)
    }

    suspend fun clearRecords() {
        dao.clearAllRecords()
    }
}
