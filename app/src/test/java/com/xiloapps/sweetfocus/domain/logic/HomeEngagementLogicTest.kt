package com.xiloapps.sweetfocus.domain.logic

import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.ui.screens.home.HomeStreakState
import com.xiloapps.sweetfocus.ui.screens.home.HomeStreakStateResolver
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeEngagementLogicTest {

    private val zoneId: ZoneId = ZoneId.of("UTC")
    private val today: LocalDate = LocalDate.of(2026, 4, 29)

    @Test
    fun `streak state resolves zero single and multiple day variants`() {
        assertEquals(HomeStreakState.ZERO, HomeStreakStateResolver.resolve(0))
        assertEquals(HomeStreakState.SINGLE_DAY, HomeStreakStateResolver.resolve(1))
        assertEquals(HomeStreakState.MULTIPLE_DAYS, HomeStreakStateResolver.resolve(4))
    }

    @Test
    fun `nudge selects progress message when session exists today`() {
        val nudgeType = HomeNudgeSelector.select(
            sessions = listOf(session("1", today)),
            today = today,
            currentStreak = 2,
            zoneId = zoneId
        )

        assertEquals(HomeNudgeType.PROGRESS_TODAY, nudgeType)
    }

    @Test
    fun `nudge selects streak reminder when streak exists and no session today`() {
        val nudgeType = HomeNudgeSelector.select(
            sessions = listOf(session("1", today.minusDays(1))),
            today = today,
            currentStreak = 3,
            zoneId = zoneId
        )

        assertEquals(HomeNudgeType.KEEP_STREAK, nudgeType)
    }

    @Test
    fun `nudge selects start today when no streak and no session today`() {
        val nudgeType = HomeNudgeSelector.select(
            sessions = emptyList(),
            today = today,
            currentStreak = 0,
            zoneId = zoneId
        )

        assertEquals(HomeNudgeType.START_TODAY, nudgeType)
    }

    @Test
    fun `milestone evaluator returns newly reached supported milestone once`() {
        assertEquals(
            7,
            StreakMilestoneEvaluator.newlyReachedMilestone(7, acknowledgedMilestones = setOf(3))
        )
        assertNull(
            StreakMilestoneEvaluator.newlyReachedMilestone(7, acknowledgedMilestones = setOf(3, 7))
        )
        assertNull(
            StreakMilestoneEvaluator.newlyReachedMilestone(5, acknowledgedMilestones = emptySet())
        )
    }

    private fun session(id: String, date: LocalDate): StudySession {
        return StudySession(
            id = id,
            subject = "Subject $id",
            focusMinutes = 25,
            breakMinutes = 5,
            totalFocusSessions = 1,
            completedAt = date.atTime(12, 0).atZone(zoneId).toInstant().toEpochMilli()
        )
    }
}
