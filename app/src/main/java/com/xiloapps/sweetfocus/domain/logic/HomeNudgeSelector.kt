package com.xiloapps.sweetfocus.domain.logic

import com.xiloapps.sweetfocus.domain.model.StudySession
import java.time.LocalDate
import java.time.ZoneId

enum class HomeNudgeType {
    START_TODAY,
    KEEP_STREAK,
    PROGRESS_TODAY
}

object HomeNudgeSelector {
    fun select(
        sessions: List<StudySession>,
        today: LocalDate,
        currentStreak: Int,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): HomeNudgeType {
        val hasSessionToday = sessions.any { session ->
            SessionDateHelper.resolveLocalDate(session.completedAt, zoneId) == today
        }

        return when {
            hasSessionToday -> HomeNudgeType.PROGRESS_TODAY
            currentStreak > 0 -> HomeNudgeType.KEEP_STREAK
            else -> HomeNudgeType.START_TODAY
        }
    }
}
