package com.xiloapps.sweetfocus.domain.logic

import com.xiloapps.sweetfocus.domain.model.StudySession
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class WeeklyProgressCalculatorTest {

    private val zoneId: ZoneId = ZoneId.of("UTC")

    @Test
    fun `calculate counts only sessions inside current Monday-start week`() {
        val today = LocalDate.of(2026, 4, 29)
        val sessions = listOf(
            session("1", 30, LocalDate.of(2026, 4, 27)),
            session("2", 45, LocalDate.of(2026, 4, 28)),
            session("3", 15, LocalDate.of(2026, 4, 28)),
            session("4", 50, LocalDate.of(2026, 4, 26))
        )

        val summary = WeeklyProgressCalculator.calculate(sessions, today, zoneId)

        assertEquals(90, summary.totalFocusMinutes)
        assertEquals(3, summary.completedSessions)
        assertEquals(2, summary.activeDays)
    }

    @Test
    fun `calculate returns empty summary when no sessions exist this week`() {
        val today = LocalDate.of(2026, 4, 29)
        val sessions = listOf(session("1", 25, LocalDate.of(2026, 4, 20)))

        val summary = WeeklyProgressCalculator.calculate(sessions, today, zoneId)

        assertEquals(0, summary.totalFocusMinutes)
        assertEquals(0, summary.completedSessions)
        assertEquals(0, summary.activeDays)
    }

    @Test
    fun `startOfWeek resolves Monday for current week`() {
        val date = LocalDate.of(2026, 4, 29)

        assertEquals(LocalDate.of(2026, 4, 27), SessionDateHelper.startOfWeek(date))
    }

    @Test
    fun `resolveLocalDate uses provided timezone`() {
        val completedAt = LocalDate.of(2026, 4, 29)
            .atStartOfDay(ZoneId.of("Asia/Tokyo"))
            .toInstant()
            .toEpochMilli()

        val resolvedDate = SessionDateHelper.resolveLocalDate(completedAt, ZoneId.of("Asia/Tokyo"))

        assertEquals(LocalDate.of(2026, 4, 29), resolvedDate)
    }

    private fun session(
        id: String,
        focusMinutes: Int,
        date: LocalDate
    ): StudySession {
        return StudySession(
            id = id,
            subject = "Subject $id",
            focusMinutes = focusMinutes,
            breakMinutes = 5,
            totalFocusSessions = 1,
            completedAt = date.atTime(12, 0).atZone(zoneId).toInstant().toEpochMilli()
        )
    }
}
