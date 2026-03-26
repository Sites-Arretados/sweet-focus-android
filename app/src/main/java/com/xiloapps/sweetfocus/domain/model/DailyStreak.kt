package com.xiloapps.sweetfocus.domain.model

import java.time.LocalDate

data class DailyStreak(
    val currentStreak: Int,
    val lastSessionDate: LocalDate?
)
