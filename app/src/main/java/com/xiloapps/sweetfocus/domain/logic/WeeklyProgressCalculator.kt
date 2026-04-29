package com.xiloapps.sweetfocus.domain.logic

import com.xiloapps.sweetfocus.domain.model.StudySession
import java.time.LocalDate
import java.time.ZoneId

data class WeeklyProgressSummary(
    val totalFocusMinutes: Int,
    val completedSessions: Int,
    val activeDays: Int
) {
    companion object {
        val Empty = WeeklyProgressSummary(
            totalFocusMinutes = 0,
            completedSessions = 0,
            activeDays = 0
        )
    }
}

object WeeklyProgressCalculator {
    fun calculate(
        sessions: List<StudySession>,
        today: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): WeeklyProgressSummary {
        val weekStart = SessionDateHelper.startOfWeek(today)
        val weekSessions = sessions.filter { session ->
            val sessionDate = SessionDateHelper.resolveLocalDate(session.completedAt, zoneId)
            !sessionDate.isBefore(weekStart) && !sessionDate.isAfter(today)
        }

        if (weekSessions.isEmpty()) {
            return WeeklyProgressSummary.Empty
        }

        return WeeklyProgressSummary(
            totalFocusMinutes = weekSessions.sumOf { it.focusMinutes },
            completedSessions = weekSessions.size,
            activeDays = weekSessions
                .map { SessionDateHelper.resolveLocalDate(it.completedAt, zoneId) }
                .distinct()
                .size
        )
    }
}
