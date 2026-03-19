package com.xiloapps.sweetfocus.domain.logic

import com.xiloapps.sweetfocus.domain.model.StudySession

data class StudyStatistics(
    val totalFocusMinutes: Int,
    val totalSessions: Int,
    val minutesBySubject: Map<String, Int>
)

object StatisticsCalculator {
    fun calculate(sessions: List<StudySession>): StudyStatistics {
        val totalMinutes = sessions.sumOf { it.focusMinutes }
        val totalSessions = sessions.size
        val bySubject = sessions.groupBy { it.subject }
            .mapValues { entry -> entry.value.sumOf { it.focusMinutes } }

        return StudyStatistics(
            totalFocusMinutes = totalMinutes,
            totalSessions = totalSessions,
            minutesBySubject = bySubject
        )
    }
}
