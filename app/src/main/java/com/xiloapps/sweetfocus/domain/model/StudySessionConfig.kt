package com.xiloapps.sweetfocus.domain.model

data class StudySessionConfig private constructor(
    val subject: String,
    val mode: SessionMode,
    val focusMinutes: Int,
    val breakMinutes: Int,
    val totalFocusSessions: Int
) {
    companion object {
        const val MAX_DURATION_MINUTES = 99

        operator fun invoke(
            subject: String,
            mode: SessionMode,
            focusMinutes: Int,
            breakMinutes: Int,
            totalFocusSessions: Int
        ): StudySessionConfig = StudySessionConfig(
            subject = subject,
            mode = mode,
            focusMinutes = focusMinutes.coerceAtMost(MAX_DURATION_MINUTES),
            breakMinutes = breakMinutes.coerceAtMost(MAX_DURATION_MINUTES),
            totalFocusSessions = totalFocusSessions
        )
    }
}
