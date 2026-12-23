package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PiDao {
    @Query("SELECT * FROM game_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<GameRecord>>

    @Query("SELECT * FROM game_records ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentRecords(limit: Int = 25): Flow<List<GameRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: GameRecord)

    @Query("DELETE FROM game_records")
    suspend fun clearAllRecords()

    @Query("SELECT * FROM block_mastery ORDER BY blockIndex ASC")
    fun getAllBlockMastery(): Flow<List<BlockMastery>>

    @Query("SELECT * FROM block_mastery WHERE blockIndex = :blockIndex LIMIT 1")
    suspend fun getBlockMasteryOnce(blockIndex: Int): BlockMastery?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBlockMastery(mastery: BlockMastery)

    @Query("SELECT * FROM daily_completions ORDER BY dateKey DESC")
    fun getAllDailyCompletions(): Flow<List<DailyCompletion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyCompletion(completion: DailyCompletion)

    @Query("SELECT * FROM app_preferences WHERE id = 1 LIMIT 1")
    fun observePreferences(): Flow<AppPreferences?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePreferences(preferences: AppPreferences)
}
