package com.xiloapps.sweetfocus.domain.logic

import com.xiloapps.sweetfocus.domain.model.StudySession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatisticsCalculatorTest {

    @Test
    fun calculate_withEmptySessions_returnsZeroStats() {
        val stats = StatisticsCalculator.calculate(emptyList())
        
        assertEquals(0, stats.totalFocusMinutes)
        assertEquals(0, stats.totalSessions)
        assertTrue(stats.minutesBySubject.isEmpty())
    }

    @Test
    fun calculate_withMultipleSessions_returnsCorrectTotal() {
        val sessions = listOf(
            createSession("1", "Math", 25),
            createSession("2", "Science", 30),
            createSession("3", "Math", 15)
        )
        
        val stats = StatisticsCalculator.calculate(sessions)
        
        assertEquals(70, stats.totalFocusMinutes)
        assertEquals(3, stats.totalSessions)
    }

    @Test
    fun calculate_withMultipleSessions_groupsBySubjectCorrectly() {
        val sessions = listOf(
            createSession("1", "Math", 25),
            createSession("2", "Science", 30),
            createSession("3", "Math", 15)
        )
        
        val stats = StatisticsCalculator.calculate(sessions)
        
        assertEquals(40, stats.minutesBySubject["Math"])
        assertEquals(30, stats.minutesBySubject["Science"])
        assertEquals(2, stats.minutesBySubject.size)
    }

    private fun createSession(id: String, subject: String, minutes: Int) = StudySession(
        id = id,
        subject = subject,
        focusMinutes = minutes,
        breakMinutes = 5,
        totalFocusSessions = 1,
        completedAt = System.currentTimeMillis()
    )
}
