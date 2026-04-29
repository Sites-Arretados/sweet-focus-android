package com.xiloapps.sweetfocus.domain.logic

import java.time.DayOfWeek
import java.time.YearMonth

enum class AnalyticsTrendDirection {
    UP,
    DOWN,
    FLAT
}

enum class AnalyticsTimeRange {
    NIGHT,
    MORNING,
    AFTERNOON,
    EVENING
}

data class AnalyticsTrend(
    val currentValue: Int,
    val previousValue: Int,
    val delta: Int,
    val changePercent: Double?,
    val direction: AnalyticsTrendDirection,
    val hasPreviousPeriod: Boolean
)

data class AnalyticsBucket<T>(
    val key: T,
    val value: Int,
    val sessions: Int
)

data class AnalyticsMonthPoint(
    val month: YearMonth,
    val value: Int
)

data class AnalyticsInsights(
    val bestWeekday: DayOfWeek?,
    val bestTimeRange: AnalyticsTimeRange?,
    val longestStreakDays: Int,
    val consistencyRate: Double,
    val activeDays: Int,
    val historicalDays: Int,
    val isLowData: Boolean,
    val requiredSessionsForInsights: Int
)

data class AdvancedAnalyticsSummary(
    val basicStats: StudyStatistics,
    val weeklyTrend: AnalyticsTrend,
    val monthlyTrend: AnalyticsTrend,
    val currentWeekDailyTotals: List<AnalyticsBucket<DayOfWeek>>,
    val weekdayTotals: List<AnalyticsBucket<DayOfWeek>>,
    val timeRangeTotals: List<AnalyticsBucket<AnalyticsTimeRange>>,
    val monthlyTotals: List<AnalyticsMonthPoint>,
    val categoryTotals: List<AnalyticsBucket<String>>,
    val insights: AnalyticsInsights
)
