package com.xiloapps.sweetfocus.domain.model

import kotlin.ConsistentCopyVisibility

@ConsistentCopyVisibility
data class StudySessionConfig private constructor(
    val subject: String,
    val mode: SessionMode,
    val focusMinutes: Int,
    val breakMinutes: Int,
    val totalFocusSessions: Int
) {
    val normalizedSubject: String
        get() = subject.trim()

    val isValid: Boolean
        get() = normalizedSubject.length >= MIN_SUBJECT_LENGTH &&
            focusMinutes in 1..MAX_DURATION_MINUTES &&
            breakMinutes in 0..MAX_DURATION_MINUTES &&
            totalFocusSessions > 0

    companion object {
        const val MAX_DURATION_MINUTES = 99
        const val MIN_SUBJECT_LENGTH = 2

        fun createOrNull(
            subject: String,
            mode: SessionMode,
            focusMinutes: Int,
            breakMinutes: Int,
            totalFocusSessions: Int
        ): StudySessionConfig? {
            val config = StudySessionConfig(
                subject = subject.trim(),
                mode = mode,
                focusMinutes = focusMinutes.coerceAtMost(MAX_DURATION_MINUTES),
                breakMinutes = breakMinutes.coerceAtMost(MAX_DURATION_MINUTES),
                totalFocusSessions = totalFocusSessions
            )

            return config.takeIf { it.isValid }
        }

        fun fromStudySessionOrNull(
            session: StudySession,
            mode: SessionMode = SessionMode.TIMER
        ): StudySessionConfig? = createOrNull(
            subject = session.subject,
            mode = mode,
            focusMinutes = session.focusMinutes,
            breakMinutes = session.breakMinutes,
            totalFocusSessions = session.totalFocusSessions
        )

        operator fun invoke(
            subject: String,
            mode: SessionMode,
            focusMinutes: Int,
            breakMinutes: Int,
            totalFocusSessions: Int
        ): StudySessionConfig = StudySessionConfig(
            subject = subject.trim(),
            mode = mode,
            focusMinutes = focusMinutes.coerceAtMost(MAX_DURATION_MINUTES),
            breakMinutes = breakMinutes.coerceAtMost(MAX_DURATION_MINUTES),
            totalFocusSessions = totalFocusSessions
        )
    }
}
