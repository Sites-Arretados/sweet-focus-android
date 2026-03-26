package com.xiloapps.sweetfocus.domain.logic

import com.xiloapps.sweetfocus.domain.model.DailyStreak
import java.time.LocalDate

object DailyStreakCalculator {
    fun update(current: DailyStreak?, today: LocalDate): DailyStreak {
        val lastSessionDate = current?.lastSessionDate
        val streak = when {
            lastSessionDate == null -> 1
            lastSessionDate == today -> current.currentStreak
            lastSessionDate == today.minusDays(1) -> current.currentStreak + 1
            else -> 1
        }

        return DailyStreak(
            currentStreak = streak,
            lastSessionDate = today
        )
    }
}
