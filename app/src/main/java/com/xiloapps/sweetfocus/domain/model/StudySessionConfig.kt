package com.xiloapps.sweetfocus.domain.model

data class StudySessionConfig(
    val subject: String,
    val focusMinutes: Int,
    val breakMinutes: Int,
    val totalFocusSessions: Int
)
