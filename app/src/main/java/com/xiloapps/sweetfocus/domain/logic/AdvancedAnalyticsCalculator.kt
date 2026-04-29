package com.xiloapps.sweetfocus.domain.logic

import com.xiloapps.sweetfocus.domain.model.StudySession
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
private data class LocalStudySession(
    val session: StudySession,
    val date: LocalDate,
    val time: LocalTime,
    val month: YearMonth
)

object AdvancedAnalyticsCalculator {
    private const val REQUIRED_SESSIONS_FOR_INSIGHTS = 5

    fun calculate(
        sessions: List<StudySession>,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): AdvancedAnalyticsSummary {
        val sortedSessions = sessions.sortedBy { it.completedAt }
        val localSessions = sortedSessions.map { session ->
            val date = SessionDateHelper.resolveLocalDate(session.completedAt, zoneId)
            LocalStudySession(
                session = session,
                date = date,
                time = java.time.Instant.ofEpochMilli(session.completedAt).atZone(zoneId).toLocalTime(),
                month = YearMonth.from(date)
            )
        }

        val basicStats = StatisticsCalculator.calculate(sortedSessions)
        val currentWeek = SessionDateHelper.startOfWeek(today)
        val previousWeekStart = currentWeek.minusWeeks(1)
        val previousWeekEnd = currentWeek.minusDays(1)
        val currentWeekEnd = currentWeek.plusDays(6)
        val currentMonth = YearMonth.from(today)
        val previousMonth = currentMonth.minusMonths(1)

        val weeklyTrend = calculatePeriodTrend(
            localSessions = localSessions,
            currentStart = currentWeek,
            currentEnd = currentWeekEnd,
            previousStart = previousWeekStart,
            previousEnd = previousWeekEnd
        )
        val monthlyTrend = calculateMonthTrend(
            localSessions = localSessions,
            currentMonth = currentMonth,
            previousMonth = previousMonth
        )

        val currentWeekDailyTotals = DayOfWeek.values().toList().map { day ->
            AnalyticsBucket(
                key = day,
                value = localSessions
                    .filter { !it.date.isBefore(currentWeek) && !it.date.isAfter(currentWeekEnd) && it.date.dayOfWeek == day }
                    .sumOf { it.session.focusMinutes },
                sessions = localSessions.count { !it.date.isBefore(currentWeek) && !it.date.isAfter(currentWeekEnd) && it.date.dayOfWeek == day }
            )
        }

        val weekdayTotals = DayOfWeek.values().toList().map { day ->
            AnalyticsBucket(
                key = day,
                value = localSessions.filter { it.date.dayOfWeek == day }.sumOf { it.session.focusMinutes },
                sessions = localSessions.count { it.date.dayOfWeek == day }
            )
        }.sortedByDescending { it.value }

        val timeRangeTotals = AnalyticsTimeRange.entries.map { range ->
            val rangeSessions = localSessions.filter { it.time.toAnalyticsRange() == range }
            AnalyticsBucket(
                key = range,
                value = rangeSessions.sumOf { it.session.focusMinutes },
                sessions = rangeSessions.size
            )
        }.sortedByDescending { it.value }

        val monthlyTotals = (3 downTo 0).map { offset ->
            val month = currentMonth.minusMonths(offset.toLong())
            AnalyticsMonthPoint(
                month = month,
                value = localSessions.filter { it.month == month }.sumOf { it.session.focusMinutes }
            )
        }

        val categoryTotals = sortedSessions
            .groupBy { it.subject.trim().ifBlank { "Uncategorized" } }
            .map { (subject, subjectSessions) ->
                AnalyticsBucket(
                    key = subject,
                    value = subjectSessions.sumOf { it.focusMinutes },
                    sessions = subjectSessions.size
                )
            }
            .sortedByDescending { it.value }
            .take(4)

        val dates = localSessions.map { it.date }.distinct().sorted()
        val activeDays = dates.size
        val historicalDays = if (dates.isEmpty()) 0 else (dates.last().toEpochDay() - dates.first().toEpochDay() + 1).toInt()
        val longestStreakDays = calculateLongestStreak(dates)
        val consistencyRate = if (historicalDays <= 0) 0.0 else activeDays.toDouble() / historicalDays.toDouble()
        val bestWeekday = weekdayTotals.firstOrNull()?.key
        val bestTimeRange = timeRangeTotals.firstOrNull()?.key

        return AdvancedAnalyticsSummary(
            basicStats = basicStats,
            weeklyTrend = weeklyTrend,
            monthlyTrend = monthlyTrend,
            currentWeekDailyTotals = currentWeekDailyTotals,
            weekdayTotals = weekdayTotals,
            timeRangeTotals = timeRangeTotals,
            monthlyTotals = monthlyTotals,
            categoryTotals = categoryTotals,
            insights = AnalyticsInsights(
                bestWeekday = bestWeekday,
                bestTimeRange = bestTimeRange,
                longestStreakDays = longestStreakDays,
                consistencyRate = consistencyRate,
                activeDays = activeDays,
                historicalDays = historicalDays,
                isLowData = sortedSessions.size < REQUIRED_SESSIONS_FOR_INSIGHTS,
                requiredSessionsForInsights = REQUIRED_SESSIONS_FOR_INSIGHTS
            )
        )
    }

    private fun calculatePeriodTrend(
        localSessions: List<LocalStudySession>,
        currentStart: LocalDate,
        currentEnd: LocalDate,
        previousStart: LocalDate,
        previousEnd: LocalDate
    ): AnalyticsTrend {
        val currentValue = localSessions
            .filter { !it.date.isBefore(currentStart) && !it.date.isAfter(currentEnd) }
            .sumOf { it.session.focusMinutes }
        val previousValue = localSessions
            .filter { !it.date.isBefore(previousStart) && !it.date.isAfter(previousEnd) }
            .sumOf { it.session.focusMinutes }
        return buildTrend(currentValue, previousValue)
    }

    private fun calculateMonthTrend(
        localSessions: List<LocalStudySession>,
        currentMonth: YearMonth,
        previousMonth: YearMonth
    ): AnalyticsTrend {
        val currentValue = localSessions
            .filter { it.month == currentMonth }
            .sumOf { it.session.focusMinutes }
        val previousValue = localSessions
            .filter { it.month == previousMonth }
            .sumOf { it.session.focusMinutes }
        return buildTrend(currentValue, previousValue)
    }

    private fun buildTrend(currentValue: Int, previousValue: Int): AnalyticsTrend {
        val delta = currentValue - previousValue
        val percent = if (previousValue <= 0) null else (delta.toDouble() / previousValue.toDouble()) * 100.0
        val direction = when {
            delta > 0 -> AnalyticsTrendDirection.UP
            delta < 0 -> AnalyticsTrendDirection.DOWN
            else -> AnalyticsTrendDirection.FLAT
        }

        return AnalyticsTrend(
            currentValue = currentValue,
            previousValue = previousValue,
            delta = delta,
            changePercent = percent,
            direction = direction,
            hasPreviousPeriod = previousValue > 0
        )
    }

    private fun calculateLongestStreak(dates: List<LocalDate>): Int {
        if (dates.isEmpty()) return 0

        var longest = 1
        var current = 1
        for (index in 1 until dates.size) {
            current = if (dates[index] == dates[index - 1].plusDays(1)) {
                current + 1
            } else {
                1
            }
            if (current > longest) {
                longest = current
            }
        }
        return longest
    }

    private fun LocalTime.toAnalyticsRange(): AnalyticsTimeRange {
        return when (hour) {
            in 5..11 -> AnalyticsTimeRange.MORNING
            in 12..16 -> AnalyticsTimeRange.AFTERNOON
            in 17..20 -> AnalyticsTimeRange.EVENING
            else -> AnalyticsTimeRange.NIGHT
        }
    }
}
