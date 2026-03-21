package com.xiloapps.sweetfocus.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey
    val id: String,
    val subject: String,
    val focusMinutes: Int,
    val breakMinutes: Int,
    val totalFocusSessions: Int,
    val completedAt: Long
)
