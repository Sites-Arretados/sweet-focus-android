package com.xiloapps.sweetfocus.domain.logic

import com.xiloapps.sweetfocus.domain.model.DailyStreak
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class DailyStreakCalculatorTest {

    @Test
    fun `first session sets streak to one`() {
        val result = DailyStreakCalculator.update(
            current = null,
            today = LocalDate.of(2026, 3, 25)
        )

        assertEquals(1, result.currentStreak)
        assertEquals(LocalDate.of(2026, 3, 25), result.lastSessionDate)
    }

    @Test
    fun `multiple sessions on same day do not increment streak`() {
        val result = DailyStreakCalculator.update(
            current = DailyStreak(1, LocalDate.of(2026, 3, 25)),
            today = LocalDate.of(2026, 3, 25)
        )

        assertEquals(1, result.currentStreak)
    }

    @Test
    fun `next day increments streak`() {
        val result = DailyStreakCalculator.update(
            current = DailyStreak(2, LocalDate.of(2026, 3, 24)),
            today = LocalDate.of(2026, 3, 25)
        )

        assertEquals(3, result.currentStreak)
    }

    @Test
    fun `skipping a day resets streak`() {
        val result = DailyStreakCalculator.update(
            current = DailyStreak(4, LocalDate.of(2026, 3, 23)),
            today = LocalDate.of(2026, 3, 25)
        )

        assertEquals(1, result.currentStreak)
    }

    @Test
    fun `date boundary across months increments correctly`() {
        val result = DailyStreakCalculator.update(
            current = DailyStreak(6, LocalDate.of(2026, 1, 31)),
            today = LocalDate.of(2026, 2, 1)
        )

        assertEquals(7, result.currentStreak)
    }
}
