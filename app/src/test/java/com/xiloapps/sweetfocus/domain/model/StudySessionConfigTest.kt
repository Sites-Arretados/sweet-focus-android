package com.xiloapps.sweetfocus.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudySessionConfigTest {

    @Test
    fun `invoke clamps focus and break minutes to ninety nine`() {
        val config = StudySessionConfig(
            subject = "Math",
            mode = SessionMode.TIMER,
            focusMinutes = 120,
            breakMinutes = 140,
            totalFocusSessions = 3
        )

        assertEquals(StudySessionConfig.MAX_DURATION_MINUTES, config.focusMinutes)
        assertEquals(StudySessionConfig.MAX_DURATION_MINUTES, config.breakMinutes)
    }

    @Test
    fun `createOrNull returns null for invalid timer config`() {
        val config = StudySessionConfig.createOrNull(
            subject = "A",
            mode = SessionMode.TIMER,
            focusMinutes = 0,
            breakMinutes = 5,
            totalFocusSessions = 0
        )

        assertNull(config)
    }

    @Test
    fun `isValid is false for zero minute config created directly`() {
        val config = StudySessionConfig(
            subject = "Math",
            mode = SessionMode.TIMER,
            focusMinutes = 0,
            breakMinutes = 0,
            totalFocusSessions = 0
        )

        assertFalse(config.isValid)
    }

    @Test
    fun `createOrNull trims subject and accepts valid stopwatch config`() {
        val config = StudySessionConfig.createOrNull(
            subject = "  Reading  ",
            mode = SessionMode.STOPWATCH,
            focusMinutes = 25,
            breakMinutes = 0,
            totalFocusSessions = 1
        )

        assertTrue(config?.isValid == true)
        assertEquals("Reading", config?.subject)
    }
}
