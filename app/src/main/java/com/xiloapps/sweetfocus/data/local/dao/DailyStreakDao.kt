package com.xiloapps.sweetfocus.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.xiloapps.sweetfocus.data.local.entity.DailyStreakEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyStreakDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyStreak(streak: DailyStreakEntity)

    @Query("SELECT * FROM daily_streak WHERE id = 0 LIMIT 1")
    suspend fun getDailyStreakOnce(): DailyStreakEntity?

    @Query("SELECT * FROM daily_streak WHERE id = 0 LIMIT 1")
    fun observeDailyStreak(): Flow<DailyStreakEntity?>

    @Query("SELECT * FROM daily_streak WHERE id = 0 LIMIT 1")
    suspend fun getDailyStreak(): DailyStreakEntity?

    @Query("DELETE FROM daily_streak")
    suspend fun clearDailyStreak()
}
