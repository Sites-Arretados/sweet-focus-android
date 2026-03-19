package com.xiloapps.sweetfocus.domain.model

data class StudySession(
    val id: String,
    val subject: String,
    val focusMinutes: Int,
    val breakMinutes: Int,
    val completedAt: Long
)
