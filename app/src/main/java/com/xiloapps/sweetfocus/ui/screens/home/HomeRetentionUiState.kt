package com.xiloapps.sweetfocus.ui.screens.home

import com.xiloapps.sweetfocus.domain.logic.HomeNudgeType
import com.xiloapps.sweetfocus.domain.logic.WeeklyProgressSummary

enum class HomeStreakState {
    ZERO,
    SINGLE_DAY,
    MULTIPLE_DAYS
}

data class HomeRetentionUiState(
    val todaySessions: Int = 0,
    val todayFocusMinutes: Int = 0,
    val totalSessions: Int = 0,
    val currentStreak: Int = 0,
    val streakState: HomeStreakState = HomeStreakState.ZERO,
    val weeklyProgress: WeeklyProgressSummary = WeeklyProgressSummary.Empty,
    val nudgeType: HomeNudgeType = HomeNudgeType.START_TODAY
)

object HomeStreakStateResolver {
    fun resolve(currentStreak: Int): HomeStreakState {
        return when {
            currentStreak <= 0 -> HomeStreakState.ZERO
            currentStreak == 1 -> HomeStreakState.SINGLE_DAY
            else -> HomeStreakState.MULTIPLE_DAYS
        }
    }
}
