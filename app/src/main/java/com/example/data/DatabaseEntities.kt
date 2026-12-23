package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_records")
data class GameRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val modeId: String,
    val score: Int, // digits recalled / correct answers
    val accuracy: Float, // 0f..100f
    val mistakesCount: Int,
    val durationMs: Long,
    val isFlawless: Boolean,
    val blockIndex: Int? = null,
    val precisionTierId: String,
    val isDailyChallenge: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "block_mastery")
data class BlockMastery(
    @PrimaryKey val blockIndex: Int, // 0..99
    val attempts: Int = 0,
    val cleanClears: Int = 0,
    val bestStreak: Int = 0,
    val isMastered: Boolean = false,
    val lastPracticedAt: Long = 0L,
)

@Entity(tableName = "daily_completions")
data class DailyCompletion(
    @PrimaryKey val dateKey: String, // YYYY-MM-DD
    val modeId: String,
    val targetScore: Int,
    val achievedScore: Int,
    val completedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "app_preferences")
data class AppPreferences(
    @PrimaryKey val id: Int = 1,
    val themeMode: String = "SYSTEM", // SYSTEM, DARK, LIGHT
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.72f, // 0f..1f independent of media volume
    val hapticsEnabled: Boolean = true,
    val hapticIntensity: String = "CRISP", // SOFT, CRISP, STRONG
    val showIndexGuides: Boolean = true,
)
