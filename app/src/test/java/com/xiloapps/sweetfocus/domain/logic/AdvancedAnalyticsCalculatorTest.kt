package com.xiloapps.sweetfocus.domain.logic

import com.xiloapps.sweetfocus.domain.model.StudySession
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdvancedAnalyticsCalculatorTest {
    private val zoneId = ZoneId.of("UTC")
    private val today = LocalDate.of(2026, 4, 29)

    @Test
    fun calculate_withCrossPeriodSessions_returnsTrendsAndBuckets() {
        val sessions = listOf(
            createSession("1", today.minusDays(2), LocalTime.of(9, 0), "Math", 60),
            createSession("2", today.minusDays(1), LocalTime.of(10, 0), "Science", 30),
            createSession("3", today, LocalTime.of(11, 0), "Math", 45),
            createSession("4", today.minusWeeks(1).plusDays(1), LocalTime.of(9, 0), "Math", 20),
            createSession("5", today.minusWeeks(1).plusDays(2), LocalTime.of(14, 0), "Science", 20),
            createSession("6", today.minusMonths(1).plusDays(2), LocalTime.of(8, 0), "Math", 25)
        )

        val summary = AdvancedAnalyticsCalculator.calculate(sessions, today = today, zoneId = zoneId)

        assertEquals(135, summary.weeklyTrend.currentValue)
        assertEquals(40, summary.weeklyTrend.previousValue)
        assertEquals(AnalyticsTrendDirection.UP, summary.weeklyTrend.direction)
        assertEquals(7, summary.currentWeekDailyTotals.size)
        assertEquals(DayOfWeek.MONDAY, summary.currentWeekDailyTotals.first().key)
        assertEquals(4, summary.monthlyTotals.size)
        assertFalse(summary.insights.isLowData)
        assertEquals(AnalyticsTimeRange.MORNING, summary.insights.bestTimeRange)
    }

    @Test
    fun calculate_withRepeatedSessionsOnSameDay_countsDistinctActiveDays() {
        val sessions = listOf(
            createSession("1", today.minusDays(2), LocalTime.of(9, 0), "Math", 30),
            createSession("2", today.minusDays(2), LocalTime.of(11, 0), "Math", 15),
            createSession("3", today.minusDays(1), LocalTime.of(10, 0), "Science", 45),
            createSession("4", today, LocalTime.of(13, 0), "Science", 20)
        )

        val summary = AdvancedAnalyticsCalculator.calculate(sessions, today = today, zoneId = zoneId)

        assertEquals(3, summary.insights.activeDays)
        assertEquals(3, summary.insights.longestStreakDays)
        assertEquals(2, summary.categoryTotals.size)
        assertTrue(summary.categoryTotals.first().value >= summary.categoryTotals.last().value)
    }

    @Test
    fun calculate_withFewSessions_marksLowData() {
        val sessions = listOf(
            createSession("1", today.minusDays(1), LocalTime.of(9, 0), "Math", 20),
            createSession("2", today, LocalTime.of(10, 0), "Science", 25)
        )

        val summary = AdvancedAnalyticsCalculator.calculate(sessions, today = today, zoneId = zoneId)

        assertTrue(summary.insights.isLowData)
        assertEquals(5, summary.insights.requiredSessionsForInsights)
        assertEquals(2, summary.basicStats.totalSessions)
    }

    private fun createSession(
        id: String,
        date: LocalDate,
        time: LocalTime,
        subject: String,
        minutes: Int
    ) = StudySession(
        id = id,
        subject = subject,
        focusMinutes = minutes,
        breakMinutes = 5,
        totalFocusSessions = 1,
        completedAt = ZonedDateTime.of(date, time, zoneId).toInstant().toEpochMilli()
    )
}
