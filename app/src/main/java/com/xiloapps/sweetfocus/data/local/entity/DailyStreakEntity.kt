package com.xiloapps.sweetfocus.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_streak")
data class DailyStreakEntity(
    @PrimaryKey
    val id: Int = 0,
    val currentStreak: Int,
    val lastSessionDate: String?
)
