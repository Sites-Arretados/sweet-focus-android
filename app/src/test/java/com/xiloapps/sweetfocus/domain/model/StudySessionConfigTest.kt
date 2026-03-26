package com.xiloapps.sweetfocus.domain.model

import org.junit.Assert.assertEquals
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
}
