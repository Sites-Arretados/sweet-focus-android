package com.xiloapps.sweetfocus.domain.logic

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

object SessionDateHelper {
    fun resolveLocalDate(
        completedAt: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): LocalDate {
        return Instant.ofEpochMilli(completedAt)
            .atZone(zoneId)
            .toLocalDate()
    }

    fun startOfWeek(date: LocalDate): LocalDate {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }
}
